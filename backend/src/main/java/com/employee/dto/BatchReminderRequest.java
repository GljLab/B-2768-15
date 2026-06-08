package com.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量催办请求")
public class BatchReminderRequest {

    @NotNull(message = "公告ID不能为空")
    @Schema(description = "公告ID")
    private Long announcementId;

    @Schema(description = "按部门筛选(部门ID列表)")
    private List<Long> departmentIds;

    @Schema(description = "指定员工ID列表")
    private List<Long> employeeIds;
}
