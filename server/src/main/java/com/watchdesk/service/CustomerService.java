package com.watchdesk.service;

import com.watchdesk.dto.customer.CustomerCreateRequest;
import com.watchdesk.dto.customer.CustomerResponse;
import com.watchdesk.dto.customer.CustomerUpdateRequest;
import com.watchdesk.entity.Branch;
import com.watchdesk.entity.Customer;
import com.watchdesk.entity.User;
import com.watchdesk.exception.ResourceNotFoundException;
import com.watchdesk.repository.BranchRepository;
import com.watchdesk.repository.CustomerRepository;
import com.watchdesk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final ActivityLogService activityLogService;

    @Transactional
    public CustomerResponse create(CustomerCreateRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다: " + userId));

        Branch branch = user.getBranch();

        Customer customer = Customer.builder()
                .name(request.getName())
                .gender(request.getGender())
                .features(request.getFeatures())
                .reason(request.getReason())
                .grade(request.getGrade() != null ? request.getGrade() : "blacklist")
                .registeredBy(user)
                .branch(branch)
                .build();

        customer = customerRepository.save(customer);

        activityLogService.log(userId, "CREATE", "customer", customer.getId(),
                Map.of("name", customer.getName(), "grade", customer.getGrade()));

        return CustomerResponse.from(customer);
    }

    public Page<CustomerResponse> getAll(Pageable pageable) {
        return customerRepository.findByIsActiveTrue(pageable).map(CustomerResponse::from);
    }

    public Page<CustomerResponse> search(String keyword, Pageable pageable) {
        return customerRepository.searchByKeyword(keyword, pageable).map(CustomerResponse::from);
    }

    public Page<CustomerResponse> getByBranch(Long branchId, Pageable pageable) {
        return customerRepository.findByBranchId(branchId, pageable).map(CustomerResponse::from);
    }

    public Page<CustomerResponse> getByGrade(String grade, Pageable pageable) {
        return customerRepository.findByGrade(grade, pageable).map(CustomerResponse::from);
    }

    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("고객을 찾을 수 없습니다: " + id));
        return CustomerResponse.from(customer);
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerUpdateRequest request, Long userId) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("고객을 찾을 수 없습니다: " + id));

        if (request.getName() != null) customer.setName(request.getName());
        if (request.getGender() != null) customer.setGender(request.getGender());
        if (request.getFeatures() != null) customer.setFeatures(request.getFeatures());
        if (request.getReason() != null) customer.setReason(request.getReason());

        customer = customerRepository.save(customer);

        activityLogService.log(userId, "UPDATE", "customer", customer.getId(),
                Map.of("name", customer.getName()));

        return CustomerResponse.from(customer);
    }

    @Transactional
    public CustomerResponse updateGrade(Long id, String grade, Long userId) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("고객을 찾을 수 없습니다: " + id));

        String oldGrade = customer.getGrade();
        customer.setGrade(grade);
        customer = customerRepository.save(customer);

        activityLogService.log(userId, "GRADE_CHANGE", "customer", customer.getId(),
                Map.of("oldGrade", oldGrade, "newGrade", grade));

        return CustomerResponse.from(customer);
    }

    @Transactional
    public void deactivate(Long id, Long userId) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("고객을 찾을 수 없습니다: " + id));

        customer.setIsActive(false);
        customerRepository.save(customer);

        activityLogService.log(userId, "DEACTIVATE", "customer", customer.getId(),
                Map.of("name", customer.getName()));
    }
}
