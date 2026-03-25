package com.watchdesk.controller;

import com.watchdesk.dto.customer.CustomerCreateRequest;
import com.watchdesk.dto.customer.CustomerResponse;
import com.watchdesk.dto.customer.CustomerUpdateRequest;
import com.watchdesk.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> getAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String grade,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<CustomerResponse> result;
        if (keyword != null && !keyword.isBlank()) {
            result = customerService.search(keyword, pageable);
        } else if (branchId != null) {
            result = customerService.getByBranch(branchId, pageable);
        } else if (grade != null && !grade.isBlank()) {
            result = customerService.getByGrade(grade, pageable);
        } else {
            result = customerService.getAll(pageable);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getById(id));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(
            @Valid @RequestBody CustomerCreateRequest request,
            Authentication auth) {
        Long userId = (Long) auth.getCredentials();
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(request, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CustomerUpdateRequest request,
            Authentication auth) {
        Long userId = (Long) auth.getCredentials();
        return ResponseEntity.ok(customerService.update(id, request, userId));
    }

    @PatchMapping("/{id}/grade")
    public ResponseEntity<CustomerResponse> updateGrade(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        Long userId = (Long) auth.getCredentials();
        String grade = body.get("grade");
        if (grade == null || grade.isBlank()) {
            throw new IllegalArgumentException("등급은 필수입니다");
        }
        return ResponseEntity.ok(customerService.updateGrade(id, grade, userId));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getCredentials();
        customerService.deactivate(id, userId);
        return ResponseEntity.noContent().build();
    }
}
