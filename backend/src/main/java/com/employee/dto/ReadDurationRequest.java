package com.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "阅读时长上报请求")
public class ReadDurationRequest {

    @NotNull(message = "公告ID不能为空")
    @Schema(description = "公告ID")
    private Long announcementId;

    @Schema(description = "进入页面时间")
    private LocalDateTime enterTime;

    @Schema(description = "离开页面时间")
    private LocalDateTime leaveTime;

    @Schema(description = "阅读时长(秒)")
    private Integer durationSeconds;
}
