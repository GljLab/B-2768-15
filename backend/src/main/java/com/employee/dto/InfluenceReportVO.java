package com.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "公告影响力报告VO")
public class InfluenceReportVO {

    @Schema(description = "影响力排行数据")
    private List<InfluenceItemVO> items;

    @Data
    @Schema(description = "影响力项VO")
    public static class InfluenceItemVO {
        @Schema(description = "类别名称")
        private String categoryName;

        @Schema(description = "重要程度")
        private Integer importance;

        @Schema(description = "平均阅读率")
        private Double avgReadRate;

        @Schema(description = "平均确认率")
        private Double avgConfirmRate;

        @Schema(description = "平均评论数")
        private Double avgCommentCount;

        @Schema(description = "平均阅读时长(秒)")
        private Double avgReadDuration;

        @Schema(description = "公告数量")
        private Integer announcementCount;
    }
}
