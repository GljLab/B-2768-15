package com.employee.controller;

import com.employee.common.Result;
import com.employee.dto.BatchReminderRequest;
import com.employee.service.AnnouncementReminderService;
import com.employee.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/announcements")
@RequiredArgsConstructor
@Tag(name = "公告催办管理", description = "管理员公告催办接口")
public class AnnouncementReminderController {
    private final AnnouncementReminderService reminderService;
    private final JwtUtil jwtUtil;

    @PostMapping("/batch-reminder")
    @Operation(summary = "批量催办", description = "管理员对未确认员工批量发送催办消息")
    public Result<Integer> batchReminder(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody BatchReminderRequest request) {
        String token = authHeader.substring(7);
        Long adminId = jwtUtil.getAdminIdFromToken(token);
        int count = reminderService.sendBatchReminder(adminId, request);
        return Result.success(count);
    }
}
