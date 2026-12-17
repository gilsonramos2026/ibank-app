package com.ibank.controller;

import com.ibank.domain.enums.BillType;
import com.ibank.dto.bill.request.PayBillRequest;
import com.ibank.dto.bill.response.BillTypeResponse;
import com.ibank.dto.bill.response.InvoiceResponse;
import com.ibank.dto.bill.response.PayBillResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.BillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bills")
@RequiredArgsConstructor
@Tag(name = "Bills", description = "Pagamento de contas (luz, agua, internet, gas, TV)")
public class BillController {

    private final BillService billService;

    @GetMapping("/types")
    @Operation(summary = "Tipos de conta disponiveis")
    public List<BillTypeResponse> types() {
        return billService.types();
    }

    @GetMapping("/lookup")
    @Operation(summary = "Consulta a fatura pelo codigo do cliente (demo: PE04000123, WT88001, NET550021)")
    public InvoiceResponse lookup(
            @RequestParam BillType type,
            @RequestParam String customerCode
    ) {
        return billService.lookup(type, customerCode);
    }

    @PostMapping("/pay")
    @Operation(summary = "Paga a fatura com uma conta do usuario")
    public PayBillResponse pay(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody PayBillRequest request
    ) {
        return billService.pay(user.id(), request);
    }
}
