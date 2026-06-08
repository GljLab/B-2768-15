package com.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "评论请求")
public class CommentRequest {

    @NotBlank(message = "评论内容不能为空")
    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "父评论ID(一级评论为null)")
    private Long parentId;

    @Schema(description = "回复的评论ID")
    private Long replyToId;

    @Schema(description = "是否匿名: true=是, false=否")
    private Boolean isAnonymous;

    @Schema(description = "@的人员ID列表(逗号分隔)")
    private String mentionIds;

    @Schema(description = "是否官方回复: true=是, false=否")
    private Boolean isOfficial;
}
