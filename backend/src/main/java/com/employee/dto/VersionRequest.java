package com.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "版本修订请求")
public class VersionRequest {

    @NotBlank(message = "修订说明不能为空")
    @Schema(description = "修订说明")
    private String revisionNote;
}
