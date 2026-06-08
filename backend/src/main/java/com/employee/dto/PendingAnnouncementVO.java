package com.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "待办公告VO")
public class PendingAnnouncementVO {

    @Schema(description = "公告ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "重要程度")
    private Integer importance;

    @Schema(description = "是否需要确认")
    private Integer isForceConfirm;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "截止时间")
    private LocalDateTime expiryDateTime;

    @Schema(description = "剩余确认时间(小时)")
    private Double remainingHours;

    @Schema(description = "是否已读")
    private Integer isRead;

    @Schema(description = "是否已确认")
    private Integer isConfirmed;
}
