package com.employee.controller;

import com.employee.common.Result;
import com.employee.dto.AnnouncementAnalyticsVO;
import com.employee.dto.InfluenceReportVO;
import com.employee.dto.PendingAnnouncementVO;
import com.employee.dto.ReadDurationRequest;
import com.employee.service.AnnouncementAnalyticsService;
import com.employee.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "公告分析数据", description = "公告阅读行为分析与数据洞察接口")
public class AnnouncementAnalyticsController {
    private final AnnouncementAnalyticsService analyticsService;
    private final JwtUtil jwtUtil;

    @PostMapping("/api/employee/announcements/read-duration")
    @Operation(summary = "上报阅读时长", description = "员工上报公告阅读时长")
    public Result<String> reportReadDuration(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ReadDurationRequest request) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        analyticsService.recordReadDuration(request.getAnnouncementId(), employeeId,
                request.getEnterTime(), request.getLeaveTime(), request.getDurationSeconds());
        return Result.success("上报成功");
    }

    @GetMapping("/api/admin/announcements/{id}/analytics")
    @Operation(summary = "获取分析数据", description = "管理员获取公告阅读分析数据")
    public Result<AnnouncementAnalyticsVO> getAnalytics(@PathVariable Long id) {
        return Result.success(analyticsService.getAnalytics(id));
    }

    @GetMapping("/api/admin/announcements/influence-report")
    @Operation(summary = "获取影响力报告", description = "获取公告影响力分析报告")
    public Result<InfluenceReportVO> getInfluenceReport() {
        return Result.success(analyticsService.getInfluenceReport());
    }

    @GetMapping("/api/employee/announcements/pending")
    @Operation(summary = "获取待办公告", description = "员工获取待办(需确认且即将过期)的公告列表")
    public Result<List<PendingAnnouncementVO>> getPendingAnnouncements(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        return Result.success(analyticsService.getPendingAnnouncements(employeeId));
    }
}
