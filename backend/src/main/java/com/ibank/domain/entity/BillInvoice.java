package com.ibank.domain.entity;

import com.ibank.domain.enums.BillType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.*;

/** Fatura de concessionária (simulada) que o usuário consulta pelo código do cliente. */
@Entity
@Table(
        name = "bill_invoices",
        indexes = @Index(name = "idx_invoice_lookup", columnList = "type, customerCode")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private BillType type;

    @Column(nullable = false, length = 30)
    private String customerCode;

    @Column(nullable = false)
    private String customerName;

    private String address;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false, length = 20)
    private String period;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Builder.Default
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal fee = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false)
    private LocalDate dueDate;

    @Builder.Default
    @Column(nullable = false)
    private boolean paid = false;

    private Instant paidAt;
}