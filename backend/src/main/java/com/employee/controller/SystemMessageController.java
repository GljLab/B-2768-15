package com.employee.controller;

import com.employee.common.Result;
import com.employee.dto.SystemMessageVO;
import com.employee.service.SystemMessageService;
import com.employee.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "系统消息", description = "系统消息通知接口")
public class SystemMessageController {
    private final SystemMessageService systemMessageService;
    private final JwtUtil jwtUtil;

    @GetMapping("/api/employee/system-messages")
    @Operation(summary = "获取员工消息列表", description = "获取员工的系统消息列表")
    public Result<List<SystemMessageVO>> getEmployeeMessages(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        return Result.success(systemMessageService.getMessages(employeeId, 2));
    }

    @GetMapping("/api/employee/system-messages/unread-count")
    @Operation(summary = "获取员工未读消息数", description = "获取员工未读消息数量")
    public Result<Map<String, Object>> getEmployeeUnreadCount(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("unreadCount", systemMessageService.getUnreadCount(employeeId, 2));
        return Result.success(result);
    }

    @PostMapping("/api/employee/system-messages/{id}/read")
    @Operation(summary = "标记消息已读", description = "标记指定消息为已读")
    public Result<String> markAsRead(@PathVariable Long id) {
        systemMessageService.markAsRead(id);
        return Result.success("操作成功");
    }

    @PostMapping("/api/employee/system-messages/read-all")
    @Operation(summary = "全部标记已读", description = "将所有消息标记为已读")
    public Result<String> markAllAsRead(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        systemMessageService.markAllAsRead(employeeId, 2);
        return Result.success("操作成功");
    }
}
