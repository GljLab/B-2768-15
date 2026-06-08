package com.employee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employee.dto.CommentRequest;
import com.employee.dto.CommentVO;
import com.employee.entity.AnnouncementComment;
import com.employee.entity.CommentLike;
import com.employee.entity.Employee;
import com.employee.entity.SystemMessage;
import com.employee.mapper.AnnouncementCommentMapper;
import com.employee.mapper.CommentLikeMapper;
import com.employee.mapper.EmployeeMapper;
import com.employee.mapper.SystemMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnouncementCommentService {
    private final AnnouncementCommentMapper commentMapper;
    private final CommentLikeMapper likeMapper;
    private final EmployeeMapper employeeMapper;
    private final SystemMessageMapper systemMessageMapper;

    @Transactional
    public CommentVO addComment(Long announcementId, Long authorId, String authorName,
                                Integer authorType, CommentRequest request) {
        AnnouncementComment comment = new AnnouncementComment();
        comment.setAnnouncementId(announcementId);
        comment.setAuthorId(authorId);
        comment.setAuthorName(authorName);
        comment.setAuthorType(authorType);
        comment.setContent(request.getContent());
        comment.setIsAnonymous(request.getIsAnonymous() != null && request.getIsAnonymous() ? 1 : 0);
        comment.setLikeCount(0);
        comment.setIsOfficial(0);
        comment.setIsDeleted(0);
        comment.setMentionIds(request.getMentionIds());

        if (request.getParentId() != null) {
            comment.setParentId(request.getParentId());
            comment.setReplyToId(request.getReplyToId());
            AnnouncementComment parent = commentMapper.selectById(request.getParentId());
            if (parent != null && parent.getParentId() == null) {
                if (request.getIsOfficial() != null && request.getIsOfficial()) {
                    comment.setIsOfficial(1);
                } else if (authorType == 1 || isPublisherOrAdmin(announcementId, authorId, authorType)) {
                    comment.setIsOfficial(1);
                }
            }
        }

        commentMapper.insert(comment);

        if (request.getMentionIds() != null && !request.getMentionIds().isEmpty()) {
            String[] mentionIdArr = request.getMentionIds().split(",");
            for (String mid : mentionIdArr) {
                try {
                    Long mentionedId = Long.parseLong(mid.trim());
                    SystemMessage msg = new SystemMessage();
                    msg.setRecipientId(mentionedId);
                    msg.setRecipientType(2);
                    msg.setTitle("您在公告中被@");
                    msg.setContent(authorName + " 在公告评论中@了您");
                    msg.setMessageType("COMMENT_MENTION");
                    msg.setRelatedId(announcementId);
                    msg.setIsRead(0);
                    systemMessageMapper.insert(msg);
                } catch (NumberFormatException ignored) {}
            }
        }

        if (request.getParentId() != null) {
            AnnouncementComment parent = commentMapper.selectById(request.getParentId());
            if (parent != null && !parent.getAuthorId().equals(authorId)) {
                SystemMessage msg = new SystemMessage();
                msg.setRecipientId(parent.getAuthorId());
                msg.setRecipientType(parent.getAuthorType());
                msg.setTitle("您的评论收到回复");
                msg.setContent(authorName + " 回复了您的评论");
                msg.setMessageType("COMMENT_REPLY");
                msg.setRelatedId(announcementId);
                msg.setIsRead(0);
                systemMessageMapper.insert(msg);
            }
        }

        return convertToVO(comment, authorId, authorType);
    }

    public List<CommentVO> getComments(Long announcementId, Long userId, Integer userType, String sortBy) {
        LambdaQueryWrapper<AnnouncementComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementComment::getAnnouncementId, announcementId)
               .isNull(AnnouncementComment::getParentId)
               .eq(AnnouncementComment::getIsDeleted, 0);

        if ("hot".equals(sortBy)) {
            wrapper.orderByDesc(AnnouncementComment::getLikeCount)
                   .orderByDesc(AnnouncementComment::getCreatedAt);
        } else {
            wrapper.orderByDesc(AnnouncementComment::getCreatedAt);
        }

        List<AnnouncementComment> comments = commentMapper.selectList(wrapper);
        List<CommentVO> result = new ArrayList<>();
        for (AnnouncementComment comment : comments) {
            CommentVO vo = convertToVO(comment, userId, userType);
            vo.setReplies(getReplies(comment.getId(), userId, userType));
            result.add(vo);
        }
        return result;
    }

    private List<CommentVO> getReplies(Long parentId, Long userId, Integer userType) {
        LambdaQueryWrapper<AnnouncementComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementComment::getParentId, parentId)
               .eq(AnnouncementComment::getIsDeleted, 0)
               .orderByDesc(AnnouncementComment::getIsOfficial)
               .orderByAsc(AnnouncementComment::getCreatedAt);

        List<AnnouncementComment> replies = commentMapper.selectList(wrapper);
        return replies.stream().map(r -> convertToVO(r, userId, userType)).collect(Collectors.toList());
    }

    public List<CommentVO> getHotQA(Long announcementId, Long userId, Integer userType) {
        LambdaQueryWrapper<AnnouncementComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementComment::getAnnouncementId, announcementId)
               .isNull(AnnouncementComment::getParentId)
               .eq(AnnouncementComment::getIsDeleted, 0)
               .orderByDesc(AnnouncementComment::getLikeCount)
               .last("LIMIT 3");

        List<AnnouncementComment> comments = commentMapper.selectList(wrapper);
        List<CommentVO> result = new ArrayList<>();
        for (AnnouncementComment comment : comments) {
            CommentVO vo = convertToVO(comment, userId, userType);
            vo.setReplies(getReplies(comment.getId(), userId, userType));
            result.add(vo);
        }
        return result;
    }

    @Transactional
    public void toggleLike(Long commentId, Long userId, Integer userType) {
        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, commentId)
               .eq(CommentLike::getUserId, userId)
               .eq(CommentLike::getUserType, userType);

        CommentLike existing = likeMapper.selectOne(wrapper);
        AnnouncementComment comment = commentMapper.selectById(commentId);
        if (comment == null) return;

        if (existing != null) {
            likeMapper.deleteById(existing.getId());
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
        } else {
            CommentLike like = new CommentLike();
            like.setCommentId(commentId);
            like.setUserId(userId);
            like.setUserType(userType);
            likeMapper.insert(like);
            comment.setLikeCount(comment.getLikeCount() + 1);
        }
        commentMapper.updateById(comment);
    }

    @Transactional
    public void deleteComment(Long commentId, Long operatorId, String reason) {
        AnnouncementComment comment = commentMapper.selectById(commentId);
        if (comment == null) return;
        comment.setIsDeleted(1);
        comment.setDeleteReason(reason);
        comment.setDeletedBy(operatorId);
        comment.setDeletedAt(java.time.LocalDateTime.now());
        commentMapper.updateById(comment);
    }

    private boolean isPublisherOrAdmin(Long announcementId, Long authorId, Integer authorType) {
        return authorType == 1;
    }

    private CommentVO convertToVO(AnnouncementComment comment, Long userId, Integer userType) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setAnnouncementId(comment.getAnnouncementId());
        vo.setParentId(comment.getParentId());
        vo.setReplyToId(comment.getReplyToId());
        vo.setAuthorId(comment.getAuthorId());
        vo.setAuthorName(comment.getIsAnonymous() == 1 ? "匿名用户" : comment.getAuthorName());
        vo.setAuthorType(comment.getAuthorType());
        vo.setContent(comment.getContent());
        vo.setIsAnonymous(comment.getIsAnonymous());
        vo.setLikeCount(comment.getLikeCount());
        vo.setIsOfficial(comment.getIsOfficial());
        vo.setCreatedAt(comment.getCreatedAt());

        if (comment.getReplyToId() != null) {
            AnnouncementComment replyTo = commentMapper.selectById(comment.getReplyToId());
            if (replyTo != null) {
                vo.setReplyToAuthorName(replyTo.getIsAnonymous() == 1 ? "匿名用户" : replyTo.getAuthorName());
            }
        }

        LambdaQueryWrapper<CommentLike> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(CommentLike::getCommentId, comment.getId())
                   .eq(CommentLike::getUserId, userId)
                   .eq(CommentLike::getUserType, userType);
        vo.setIsLiked(likeMapper.selectCount(likeWrapper) > 0 ? 1 : 0);

        return vo;
    }
}
