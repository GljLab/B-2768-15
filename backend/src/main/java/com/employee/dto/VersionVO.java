package com.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "版本VO")
public class VersionVO {

    @Schema(description = "版本ID")
    private Long id;

    @Schema(description = "公告ID")
    private Long announcementId;

    @Schema(description = "版本号")
    private Integer versionNumber;

    @Schema(description = "版本标签")
    private String versionLabel;

    @Schema(description = "标题快照")
    private String title;

    @Schema(description = "内容快照")
    private String content;

    @Schema(description = "修订说明")
    private String revisionNote;

    @Schema(description = "修订人ID")
    private Long revisedBy;

    @Schema(description = "修订人姓名")
    private String revisedByName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "修订时间")
    private LocalDateTime createdAt;
}
