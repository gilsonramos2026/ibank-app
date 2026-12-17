package com.ibank.service.impl;

import com.ibank.domain.entity.BankTransaction;
import com.ibank.dto.common.response.PageResponse;
import com.ibank.dto.transaction.request.TransactionFilter;
import com.ibank.dto.transaction.response.TransactionResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.TransactionMapper;
import com.ibank.repository.BankTransactionRepository;
import com.ibank.service.TransactionService;
import jakarta.persistence.criteria.Predicate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final BankTransactionRepository transactions;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> search(Long userId, TransactionFilter f, Pageable pageable) {
        if (f != null && f.from() != null && f.to() != null && f.from().isAfter(f.to())) {
            throw ApiException.badRequest("A data inicial nao pode ser maior que a data final");
        }

        Pageable effective = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );

        return PageResponse.from(
                transactions.findAll(spec(userId, f), effective).map(TransactionMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse get(Long userId, Long transactionId) {
        return transactions.findByIdAndAccountOwnerId(transactionId, userId)
                .map(TransactionMapper::toResponse)
                .orElseThrow(() -> ApiException.notFound("Transacao nao encontrada"));
    }

    private Specification<BankTransaction> spec(Long userId, TransactionFilter f) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("account").get("owner").get("id"), userId));

            if (f != null) {
                if (f.accountId() != null) {
                    p.add(cb.equal(root.get("account").get("id"), f.accountId()));
                }
                if (f.type() != null) {
                    p.add(cb.equal(root.get("type"), f.type()));
                }
                if (f.direction() != null) {
                    p.add(cb.equal(root.get("direction"), f.direction()));
                }
                if (f.category() != null) {
                    p.add(cb.equal(root.get("category"), f.category()));
                }
                if (f.from() != null) {
                    p.add(cb.greaterThanOrEqualTo(
                            root.get("createdAt"),
                            f.from().atStartOfDay(ZoneOffset.UTC).toInstant()
                    ));
                }
                if (f.to() != null) {
                    p.add(cb.lessThan(
                            root.get("createdAt"),
                            f.to().plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()
                    ));
                }
                if (f.q() != null && !f.q().isBlank()) {
                    String like = "%" + f.q().trim().toLowerCase() + "%";
                    p.add(cb.or(
                            cb.like(cb.lower(root.get("description")), like),
                            cb.like(cb.lower(root.get("counterpartName")), like),
                            cb.like(cb.lower(root.get("reference")), like)
                    ));
                }
            }

            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}