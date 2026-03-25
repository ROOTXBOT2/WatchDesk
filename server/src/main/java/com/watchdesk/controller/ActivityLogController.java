package com.watchdesk.controller;

import com.watchdesk.entity.ActivityLog;
import com.watchdesk.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    @GetMapping
    public ResponseEntity<Page<ActivityLog>> getLogs(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        if (branchId != null) {
            return ResponseEntity.ok(activityLogService.getLogsByBranch(branchId, pageable));
        } else if (userId != null) {
            return ResponseEntity.ok(activityLogService.getLogsByUser(userId, pageable));
        } else if (from != null && to != null) {
            return ResponseEntity.ok(activityLogService.getLogsByDateRange(from, to, pageable));
        }
        return ResponseEntity.ok(activityLogService.getLogs(pageable));
    }
}
