package com.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "评论VO")
public class CommentVO {

    @Schema(description = "评论ID")
    private Long id;

    @Schema(description = "公告ID")
    private Long announcementId;

    @Schema(description = "父评论ID")
    private Long parentId;

    @Schema(description = "回复的评论ID")
    private Long replyToId;

    @Schema(description = "评论者ID")
    private Long authorId;

    @Schema(description = "评论者姓名")
    private String authorName;

    @Schema(description = "评论者类型")
    private Integer authorType;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "是否匿名")
    private Integer isAnonymous;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "是否官方回复")
    private Integer isOfficial;

    @Schema(description = "当前用户是否已点赞")
    private Integer isLiked;

    @Schema(description = "回复的评论者姓名")
    private String replyToAuthorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "回复列表")
    private List<CommentVO> replies;
}
