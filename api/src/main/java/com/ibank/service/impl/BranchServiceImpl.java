package com.ibank.service.impl;

import com.ibank.domain.entity.Branch;
import com.ibank.domain.enums.BranchType;
import com.ibank.dto.branch.response.BranchResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.BranchMapper;
import com.ibank.repository.BranchRepository;
import com.ibank.service.BranchService;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branches;
    private final BranchMapper branchMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> search(BranchType type, String q) {
        Specification<Branch> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (type != null) {
                p.add(cb.equal(root.get("type"), type));
            }
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                p.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("address")), like),
                        cb.like(cb.lower(root.get("city")), like)
                ));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
        return branches.findAll(spec, Sort.by("city", "name")).stream()
                .map(branchMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BranchResponse get(Long id) {
        Branch branch = branches.findById(id)
                .orElseThrow(() -> ApiException.notFound("Agência não encontrada"));
        return branchMapper.toResponse(branch);
    }
}