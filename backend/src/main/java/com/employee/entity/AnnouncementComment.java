package com.employee.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("announcement_comment")
public class AnnouncementComment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long announcementId;

    private Long parentId;

    private Long replyToId;

    private Long authorId;

    private String authorName;

    private Integer authorType;

    private String content;

    private Integer isAnonymous;

    private Integer likeCount;

    private Integer isOfficial;

    private Integer isDeleted;

    private String deleteReason;

    private Long deletedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deletedAt;

    private String mentionIds;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private List<AnnouncementComment> replies;

    @TableField(exist = false)
    private Integer isLiked;

    @TableField(exist = false)
    private String replyToAuthorName;
}
