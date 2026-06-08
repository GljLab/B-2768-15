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
import java.util.Map;

@RestController
@RequestMapping("/api/admin/announcements")
@RequiredArgsConstructor
@Tag(name = "公告评论(管理端)", description = "管理端公告评论管理接口")
public class AdminAnnouncementCommentController {
    private final AnnouncementCommentService commentService;
    private final JwtUtil jwtUtil;

    @PostMapping("/{id}/comments")
    @Operation(summary = "管理员发表评论", description = "管理员对公告发表评论或官方回复")
    public Result<CommentVO> addComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request) {
        String token = authHeader.substring(7);
        Long adminId = jwtUtil.getAdminIdFromToken(token);
        CommentVO vo = commentService.addComment(id, adminId, "管理员", 1, request);
        return Result.success(vo);
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "获取评论列表", description = "管理员获取公告的评论列表")
    public Result<List<CommentVO>> getComments(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id,
            @RequestParam(defaultValue = "latest") String sortBy) {
        String token = authHeader.substring(7);
        Long adminId = jwtUtil.getAdminIdFromToken(token);
        return Result.success(commentService.getComments(id, adminId, 1, sortBy));
    }

    @DeleteMapping("/comments/{commentId}")
    @Operation(summary = "删除评论", description = "管理员删除不当评论，需填写删除原因")
    public Result<String> deleteComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long commentId,
            @RequestBody Map<String, String> body) {
        String token = authHeader.substring(7);
        Long adminId = jwtUtil.getAdminIdFromToken(token);
        String reason = body.get("reason");
        commentService.deleteComment(commentId, adminId, reason);
        return Result.success("删除成功");
    }

    @PostMapping("/comments/{commentId}/like")
    @Operation(summary = "点赞/取消点赞", description = "管理员对评论进行点赞或取消点赞")
    public Result<String> toggleLike(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long commentId) {
        String token = authHeader.substring(7);
        Long adminId = jwtUtil.getAdminIdFromToken(token);
        commentService.toggleLike(commentId, adminId, 1);
        return Result.success("操作成功");
    }
}
