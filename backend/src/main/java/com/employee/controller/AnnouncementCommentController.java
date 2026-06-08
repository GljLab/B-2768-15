package com.employee.controller;

import com.employee.common.Result;
import com.employee.dto.CommentRequest;
import com.employee.dto.CommentVO;
import com.employee.service.AnnouncementCommentService;
import com.employee.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee/announcements")
@RequiredArgsConstructor
@Tag(name = "公告评论(员工端)", description = "员工端公告评论与问答接口")
public class AnnouncementCommentController {
    private final AnnouncementCommentService commentService;
    private final JwtUtil jwtUtil;

    @PostMapping("/{id}/comments")
    @Operation(summary = "发表评论", description = "员工对公告发表评论或回复")
    public Result<CommentVO> addComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        return Result.success(commentService.addComment(id, employeeId, "员工", 2, request));
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "获取评论列表", description = "获取公告的评论列表，支持按最新或最热排序")
    public Result<List<CommentVO>> getComments(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id,
            @RequestParam(defaultValue = "latest") String sortBy) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        return Result.success(commentService.getComments(id, employeeId, 2, sortBy));
    }

    @GetMapping("/{id}/hot-qa")
    @Operation(summary = "获取热门问答", description = "获取点赞数前3的评论及官方回复")
    public Result<List<CommentVO>> getHotQA(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        return Result.success(commentService.getHotQA(id, employeeId, 2));
    }

    @PostMapping("/comments/{commentId}/like")
    @Operation(summary = "点赞/取消点赞", description = "对评论进行点赞或取消点赞")
    public Result<String> toggleLike(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long commentId) {
        String token = authHeader.substring(7);
        Long employeeId = jwtUtil.getEmployeeIdFromToken(token);
        commentService.toggleLike(commentId, employeeId, 2);
        return Result.success("操作成功");
    }
}
