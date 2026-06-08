package com.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Schema(description = "公告分析数据VO")
public class AnnouncementAnalyticsVO {

    @Schema(description = "公告ID")
    private Long announcementId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "平均阅读时长(秒)")
    private Integer avgReadDuration;

    @Schema(description = "公告字数")
    private Integer wordCount;

    @Schema(description = "是否可能快速划过")
    private Boolean isLikelySkimmed;

    @Schema(description = "部门阅读效率对比")
    private List<DeptReadEfficiencyVO> deptEfficiencyList;

    @Schema(description = "阅读趋势数据")
    private List<ReadTrendPointVO> readTrendList;

    @Schema(description = "版本阅读分析")
    private List<VersionReadAnalysisVO> versionReadAnalysis;

    @Data
    @Schema(description = "部门阅读效率VO")
    public static class DeptReadEfficiencyVO {
        @Schema(description = "部门ID")
        private Long departmentId;

        @Schema(description = "部门名称")
        private String departmentName;

        @Schema(description = "阅读率")
        private Double readRate;

        @Schema(description = "平均确认时效(小时)")
        private Double avgConfirmHours;

        @Schema(description = "已阅人数")
        private Integer readCount;

        @Schema(description = "总人数")
        private Integer totalCount;
    }

    @Data
    @Schema(description = "阅读趋势数据点VO")
    public static class ReadTrendPointVO {
        @Schema(description = "时间点")
        private String statTime;

        @Schema(description = "累计阅读人数")
        private Integer cumulativeReadCount;

        @Schema(description = "累计确认人数")
        private Integer cumulativeConfirmCount;
    }

    @Data
    @Schema(description = "版本阅读分析VO")
    public static class VersionReadAnalysisVO {
        @Schema(description = "版本号")
        private Integer versionNumber;

        @Schema(description = "版本标签")
        private String versionLabel;

        @Schema(description = "只看了该版本的人数")
        private Integer readCount;

        @Schema(description = "已看最新版本的人数")
        private Integer readLatestCount;
    }
}
