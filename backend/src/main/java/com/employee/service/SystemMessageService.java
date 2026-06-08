package com.employee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employee.dto.SystemMessageVO;
import com.employee.entity.SystemMessage;
import com.employee.mapper.SystemMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SystemMessageService {
    private final SystemMessageMapper systemMessageMapper;

    public List<SystemMessageVO> getMessages(Long recipientId, Integer recipientType) {
        LambdaQueryWrapper<SystemMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemMessage::getRecipientId, recipientId)
               .eq(SystemMessage::getRecipientType, recipientType)
               .orderByDesc(SystemMessage::getCreatedAt)
               .last("LIMIT 50");
        List<SystemMessage> messages = systemMessageMapper.selectList(wrapper);
        return messages.stream().map(m -> {
            SystemMessageVO vo = new SystemMessageVO();
            vo.setId(m.getId());
            vo.setTitle(m.getTitle());
            vo.setContent(m.getContent());
            vo.setMessageType(m.getMessageType());
            vo.setRelatedId(m.getRelatedId());
            vo.setIsRead(m.getIsRead());
            vo.setCreatedAt(m.getCreatedAt());
            return vo;
        }).collect(Collectors.toList());
    }

    public int getUnreadCount(Long recipientId, Integer recipientType) {
        LambdaQueryWrapper<SystemMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemMessage::getRecipientId, recipientId)
               .eq(SystemMessage::getRecipientType, recipientType)
               .eq(SystemMessage::getIsRead, 0);
        return Math.toIntExact(systemMessageMapper.selectCount(wrapper));
    }

    @Transactional
    public void markAsRead(Long messageId) {
        SystemMessage msg = systemMessageMapper.selectById(messageId);
        if (msg != null && msg.getIsRead() == 0) {
            msg.setIsRead(1);
            msg.setReadTime(java.time.LocalDateTime.now());
            systemMessageMapper.updateById(msg);
        }
    }

    @Transactional
    public void markAllAsRead(Long recipientId, Integer recipientType) {
        LambdaQueryWrapper<SystemMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemMessage::getRecipientId, recipientId)
               .eq(SystemMessage::getRecipientType, recipientType)
               .eq(SystemMessage::getIsRead, 0);
        List<SystemMessage> messages = systemMessageMapper.selectList(wrapper);
        for (SystemMessage msg : messages) {
            msg.setIsRead(1);
            msg.setReadTime(java.time.LocalDateTime.now());
            systemMessageMapper.updateById(msg);
        }
    }
}
