package com.watchdesk.service;

import com.watchdesk.dto.branch.BranchCreateRequest;
import com.watchdesk.dto.branch.BranchResponse;
import com.watchdesk.entity.Branch;
import com.watchdesk.exception.ResourceNotFoundException;
import com.watchdesk.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final ActivityLogService activityLogService;

    public List<BranchResponse> getAll() {
        return branchRepository.findAll().stream().map(BranchResponse::from).toList();
    }

    public List<BranchResponse> getActive() {
        return branchRepository.findByIsActiveTrue().stream().map(BranchResponse::from).toList();
    }

    public BranchResponse getById(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("지점을 찾을 수 없습니다: " + id));
        return BranchResponse.from(branch);
    }

    @Transactional
    public BranchResponse create(BranchCreateRequest request, Long userId) {
        Branch branch = Branch.builder()
                .name(request.getName())
                .address(request.getAddress())
                .build();
        branch = branchRepository.save(branch);

        activityLogService.log(userId, "CREATE", "branch", branch.getId(),
                java.util.Map.of("name", branch.getName()));

        return BranchResponse.from(branch);
    }

    @Transactional
    public BranchResponse update(Long id, BranchCreateRequest request, Long userId) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("지점을 찾을 수 없습니다: " + id));

        if (request.getName() != null) branch.setName(request.getName());
        if (request.getAddress() != null) branch.setAddress(request.getAddress());

        branch = branchRepository.save(branch);

        activityLogService.log(userId, "UPDATE", "branch", branch.getId(),
                java.util.Map.of("name", branch.getName()));

        return BranchResponse.from(branch);
    }
}
