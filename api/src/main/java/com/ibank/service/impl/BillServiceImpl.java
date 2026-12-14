package com.ibank.service.impl;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.entity.BillInvoice;
import com.ibank.domain.enums.BillType;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.bill.request.PayBillRequest;
import com.ibank.dto.bill.response.BillTypeResponse;
import com.ibank.dto.bill.response.InvoiceResponse;
import com.ibank.dto.bill.response.PayBillResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.BillMapper;
import com.ibank.repository.BillInvoiceRepository;
import com.ibank.service.AccountService;
import com.ibank.service.BillService;
import com.ibank.service.LedgerService;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final BillInvoiceRepository invoices;
    private final AccountService accountService;
    private final LedgerService ledger;
    private final BillMapper billMapper;

    @Override
    public List<BillTypeResponse> types() {
        return Arrays.stream(BillType.values())
                .map(type -> new BillTypeResponse(type, type.getLabel()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse lookup(BillType type, String customerCode) {
        Objects.requireNonNull(type, "Bill type is required");
        if (customerCode == null || customerCode.isBlank()) {
            throw ApiException.badRequest("Customer code is required");
        }

        return invoices
                .findFirstByTypeAndCustomerCodeIgnoreCaseOrderByDueDateDesc(type, customerCode.trim())
                .map(billMapper::toInvoiceResponse)
                .orElseThrow(() -> ApiException.notFound("No bill found for this customer code"));
    }

    @Override
    @Transactional
    public PayBillResponse pay(Long userId, PayBillRequest req) {
        Objects.requireNonNull(userId, "User ID is required");
        Objects.requireNonNull(req, "Payment request is required");

        Account account = accountService.getOwnedForUpdate(userId, req.accountId());
        BillInvoice invoice = invoices.lockById(req.invoiceId())
                .orElseThrow(() -> ApiException.notFound("Bill not found"));

        if (invoice.isPaid()) {
            throw ApiException.conflict("This bill has already been paid");
        }

        if (!Objects.equals(invoice.getCurrency(), account.getCurrency())) {
            throw ApiException.unprocessable(
                    "This bill must be paid with an account in " + invoice.getCurrency()
            );
        }

        BankTransaction tx = ledger.debit(
                account,
                invoice.getAmount(),
                invoice.getFee(),
                TransactionType.BILL_PAYMENT,
                TransactionCategory.BILLS,
                invoice.getType().getLabel() + " bill " + invoice.getPeriod(),
                invoice.getProvider(),
                invoice.getCustomerCode()
        );

        Instant paidAt = Instant.now();
        invoice.setPaid(true);
        invoice.setPaidAt(paidAt);

        return new PayBillResponse(
                tx.getReference(),
                billMapper.toInvoiceResponse(invoice),
                account.getId(),
                paidAt
        );
    }
}