package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.entity.Beneficiary;
import com.ibank.domain.entity.Transfer;
import com.ibank.domain.enums.OtpPurpose;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.domain.enums.TransferStatus;
import com.ibank.dto.transfer.request.TransferRequest;
import com.ibank.dto.transfer.response.TransferResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.TransferMapper;
import com.ibank.repository.AccountRepository;
import com.ibank.repository.BeneficiaryRepository;
import com.ibank.repository.TransferRepository;
import com.ibank.service.AccountService;
import com.ibank.service.LedgerService;
import com.ibank.service.MessageService;
import com.ibank.service.OtpService;
import com.ibank.service.TransferService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final TransferRepository transfers;
    private final AccountRepository accounts;
    private final BeneficiaryRepository beneficiaries;
    private final AccountService accountService;
    private final LedgerService ledger;
    private final OtpService otpService;
    private final MessageService messages;
    private final TransferMapper mapper;
    private final AppProperties props;

    @Override
    @Transactional
    public TransferResponse initiate(Long userId, TransferRequest req) {
        AppProperties.Banking banking = props.banking();
        Account from = accountService.getOwned(userId, req.fromAccountId());

        if (!from.isActive()) {
            throw ApiException.unprocessable("Source account is not active");
        }

        String toNumber = req.toAccountNumber().trim();
        if (from.getAccountNumber().equals(toNumber)) {
            throw ApiException.badRequest("Cannot transfer to the same account");
        }

        if (req.amount().compareTo(banking.transferLimit()) > 0) {
            throw ApiException.unprocessable(
                    "Amount exceeds the per-transfer limit of " + banking.transferLimit()
            );
        }

        boolean otherBank = StringUtils.hasText(req.bankName())
                && !req.bankName().trim().equalsIgnoreCase(banking.bankName());

        String recipientName;
        BigDecimal fee;

        if (!otherBank) {
            Account dest = accounts.findByAccountNumber(toNumber)
                    .orElseThrow(() -> ApiException.notFound("Destination account not found"));

            if (!dest.isActive()) {
                throw ApiException.unprocessable("Destination account is not active");
            }
            if (!dest.getCurrency().equals(from.getCurrency())) {
                throw ApiException.unprocessable(
                        "Accounts have different currencies. Use Exchange first."
                );
            }

            recipientName = dest.getOwner().getFullName();
            fee = BigDecimal.ZERO;
        } else {
            if (!StringUtils.hasText(req.recipientName())) {
                throw ApiException.badRequest(
                        "Recipient name is required for transfers to other banks"
                );
            }
            recipientName = req.recipientName().trim();
            fee = banking.externalTransferFee();
        }

        if (from.getBalance().compareTo(req.amount().add(fee)) < 0) {
            throw ApiException.unprocessable("Insufficient funds");
        }

        Transfer transfer = transfers.save(Transfer.builder()
                .reference("TF" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase())
                .fromAccount(from)
                .toAccountNumber(toNumber)
                .recipientName(recipientName)
                .bankName(otherBank ? req.bankName().trim() : banking.bankName())
                .amount(req.amount())
                .fee(fee)
                .note(req.note())
                .externalBank(otherBank)
                .saveBeneficiary(req.saveBeneficiary())
                .expiresAt(Instant.now().plus(props.otp().expirationMinutes(), ChronoUnit.MINUTES))
                .build());

        String code = otpService.generate(
                from.getOwner().getEmail(),
                OtpPurpose.TRANSFER,
                userId,
                transfer.getId()
        );

        return mapper.toResponse(transfer, props.otp().exposeInResponse() ? code : null);
    }

    @Override
    @Transactional(noRollbackFor = ApiException.class)
    public TransferResponse confirm(Long userId, Long transferId, String otp) {
        Transfer t = preparePendingTransfer(userId, transferId);

        otpService.validate(
                t.getFromAccount().getOwner().getEmail(),
                OtpPurpose.TRANSFER,
                t.getId(),
                otp,
                true
        );

        return executeTransfer(userId, t);
    }

    @Override
    @Transactional(noRollbackFor = ApiException.class)
    public TransferResponse confirmByBiometric(Long userId, Long transferId) {
        Transfer t = preparePendingTransfer(userId, transferId);
        return executeTransfer(userId, t);
    }

    @Override
    @Transactional
    public TransferResponse resendOtp(Long userId, Long transferId) {
        Transfer t = find(userId, transferId);
        requirePending(t);
        t.setExpiresAt(Instant.now().plus(props.otp().expirationMinutes(), ChronoUnit.MINUTES));
        String code = otpService.generate(
                t.getFromAccount().getOwner().getEmail(),
                OtpPurpose.TRANSFER,
                userId,
                t.getId()
        );
        return mapper.toResponse(t, props.otp().exposeInResponse() ? code : null);
    }

    @Override
    @Transactional
    public TransferResponse cancel(Long userId, Long transferId) {
        Transfer t = find(userId, transferId);
        requirePending(t);
        t.setStatus(TransferStatus.CANCELLED);
        return mapper.toResponse(t);
    }

    @Override
    @Transactional(readOnly = true)
    public TransferResponse get(Long userId, Long transferId) {
        return mapper.toResponse(find(userId, transferId));
    }

    private Transfer preparePendingTransfer(Long userId, Long transferId) {
        Transfer t = find(userId, transferId);
        requirePending(t);

        if (t.getExpiresAt().isBefore(Instant.now())) {
            t.setStatus(TransferStatus.EXPIRED);
            throw ApiException.unprocessable("Transfer expired. Please start again.");
        }
        return t;
    }

    private TransferResponse executeTransfer(Long userId, Transfer t) {
        Account dest = null;
        if (!t.isExternalBank()) {
            dest = accounts.findByAccountNumber(t.getToAccountNumber())
                    .orElseThrow(() -> ApiException.notFound("Destination account not found"));
        }

        // Trava as contas sempre em ordem de id para evitar deadlock
        Long fromId = t.getFromAccount().getId();
        Account from;
        if (dest != null && dest.getId() < fromId) {
            dest = accounts.lockById(dest.getId()).orElseThrow();
            from = accounts.lockById(fromId).orElseThrow();
        } else {
            from = accounts.lockById(fromId).orElseThrow();
            if (dest != null) {
                dest = accounts.lockById(dest.getId()).orElseThrow();
            }
        }

        // Como este método usa noRollbackFor = ApiException.class, toda validação que pode lançar
        // ApiException precisa ocorrer antes do primeiro débito/crédito no ledger.
        if (dest != null && !dest.isActive()) {
            throw ApiException.unprocessable("Destination account is not active");
        }
        if (dest != null && !dest.getCurrency().equals(from.getCurrency())) {
            throw ApiException.unprocessable(
                    "Accounts have different currencies. Use Exchange first."
            );
        }
        if (from.getBalance().compareTo(t.getAmount().add(t.getFee())) < 0) {
            throw ApiException.unprocessable("Insufficient funds");
        }

        String description = StringUtils.hasText(t.getNote())
                ? t.getNote()
                : "Transfer to " + t.getRecipientName();

        BankTransaction debit = ledger.debit(
                from,
                t.getAmount(),
                t.getFee(),
                TransactionType.TRANSFER_OUT,
                TransactionCategory.TRANSFER,
                description,
                t.getRecipientName(),
                t.getToAccountNumber()
        );

        if (dest != null) {
            ledger.credit(
                    dest,
                    t.getAmount(),
                    TransactionType.TRANSFER_IN,
                    TransactionCategory.TRANSFER,
                    "Transfer from " + from.getOwner().getFullName(),
                    from.getOwner().getFullName(),
                    from.getAccountNumber()
            );
            messages.notifyUser(
                    dest.getOwner().getId(),
                    "Money received",
                    "You received " + t.getAmount() + " " + dest.getCurrency() + " from "
                            + from.getOwner().getFullName() + "."
            );
        }

        t.setStatus(TransferStatus.COMPLETED);
        t.setCompletedAt(Instant.now());
        t.setTransactionReference(debit.getReference());

        if (t.isSaveBeneficiary()
                && !beneficiaries.existsByOwnerIdAndAccountNumber(userId, t.getToAccountNumber())) {
            beneficiaries.save(Beneficiary.builder()
                    .owner(from.getOwner())
                    .name(t.getRecipientName())
                    .accountNumber(t.getToAccountNumber())
                    .bankName(t.getBankName())
                    .build());
        }

        messages.notifyUser(
                userId,
                "Transfer completed",
                "You sent " + t.getAmount() + " " + from.getCurrency()
                        + " to " + t.getRecipientName() + ". Ref " + debit.getReference() + "."
        );

        return mapper.toResponse(t);
    }

    private Transfer find(Long userId, Long id) {
        return transfers.findByIdAndFromAccountOwnerId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Transfer not found"));
    }

    private void requirePending(Transfer t) {
        if (t.getStatus() != TransferStatus.PENDING) {
            throw ApiException.conflict(
                    "Transfer is already " + t.getStatus().name().toLowerCase()
            );
        }
    }
}