package com.ibank.service;

import com.ibank.domain.enums.BranchType;
import com.ibank.dto.branch.response.BranchResponse;

import java.util.List;

public interface BranchService {


    List<BranchResponse> search(BranchType type, String q);

    BranchResponse get(Long id);
}

