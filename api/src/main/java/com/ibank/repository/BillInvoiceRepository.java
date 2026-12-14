package com.ibank.repository;

import com.ibank.domain.entity.BillInvoice;
import com.ibank.domain.enums.BillType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BillInvoiceRepository extends JpaRepository<BillInvoice, Long> {

    Optional<BillInvoice> findFirstByTypeAndCustomerCodeIgnoreCaseOrderByDueDateDesc(BillType type, String
            customerCode);

    /** Lock para impedir que a mesma fatura seja paga duas vezes ao mesmo tempo. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from BillInvoice i where i.id = :id")
    Optional<BillInvoice> lockById(@Param("id") Long id);

}
