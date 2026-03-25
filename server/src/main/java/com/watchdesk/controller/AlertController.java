package com.watchdesk.controller;

import com.watchdesk.entity.Alert;
import com.watchdesk.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<Page<Alert>> getAlerts(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        if (branchId != null) {
            return ResponseEntity.ok(alertService.getAlertsByBranch(branchId, pageable));
        } else if (from != null && to != null) {
            return ResponseEntity.ok(alertService.getAlertsByDateRange(from, to, pageable));
        }
        return ResponseEntity.ok(alertService.getAlerts(pageable));
    }

    @PostMapping
    public ResponseEntity<Alert> createAlert(@RequestBody Map<String, Object> body) {
        Long customerId = Long.valueOf(body.get("customerId").toString());
        Long branchId = Long.valueOf(body.get("branchId").toString());
        String alertType = body.containsKey("alertType") ? body.get("alertType").toString() : "manual";
        return ResponseEntity.status(HttpStatus.CREATED).body(alertService.createAlert(customerId, branchId, alertType));
    }

    @PatchMapping("/{id}/acknowledge")
    public ResponseEntity<Alert> acknowledge(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getCredentials();
        return ResponseEntity.ok(alertService.acknowledge(id, userId));
    }
}
