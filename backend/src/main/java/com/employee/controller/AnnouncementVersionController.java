package com.employee.controller;

import com.employee.common.Result;
import com.employee.dto.VersionVO;
import com.employee.service.AnnouncementVersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
@Tag(name = "公告版本管理", description = "公告版本历史与对比接口")
public class AnnouncementVersionController {
    private final AnnouncementVersionService versionService;

    @GetMapping("/{id}/versions")
    @Operation(summary = "获取版本历史", description = "获取公告的版本历史列表")
    public Result<List<VersionVO>> getVersionHistory(@PathVariable Long id) {
        return Result.success(versionService.getVersionHistory(id));
    }

    @GetMapping("/{id}/versions/{versionNumber}")
    @Operation(summary = "获取指定版本", description = "获取公告的指定版本内容")
    public Result<VersionVO> getVersion(@PathVariable Long id, @PathVariable Integer versionNumber) {
        return Result.success(versionService.getVersion(id, versionNumber));
    }
}
