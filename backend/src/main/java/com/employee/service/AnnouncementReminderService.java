package com.employee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employee.dto.BatchReminderRequest;
import com.employee.entity.Announcement;
import com.employee.entity.AnnouncementReadRecord;
import com.employee.entity.AnnouncementReminderRecord;
import com.employee.entity.Employee;
import com.employee.entity.SystemMessage;
import com.employee.mapper.AnnouncementMapper;
import com.employee.mapper.AnnouncementReadRecordMapper;
import com.employee.mapper.AnnouncementReminderRecordMapper;
import com.employee.mapper.EmployeeMapper;
import com.employee.mapper.SystemMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementReminderService {
    private final AnnouncementReminderRecordMapper reminderRecordMapper;
    private final SystemMessageMapper systemMessageMapper;
    private final AnnouncementReadRecordMapper readRecordMapper;
    private final EmployeeMapper employeeMapper;
    private final AnnouncementMapper announcementMapper;

    @Transactional
    public int sendBatchReminder(Long adminId, BatchReminderRequest request) {
        Announcement announcement = announcementMapper.selectById(request.getAnnouncementId());
        if (announcement == null) return 0;

        List<AnnouncementReadRecord> unconfirmed;
        if (request.getEmployeeIds() != null && !request.getEmployeeIds().isEmpty()) {
            LambdaQueryWrapper<AnnouncementReadRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AnnouncementReadRecord::getAnnouncementId, request.getAnnouncementId())
                   .eq(AnnouncementReadRecord::getIsConfirmed, 0)
                   .in(AnnouncementReadRecord::getEmployeeId, request.getEmployeeIds());
            unconfirmed = readRecordMapper.selectList(wrapper);
        } else if (request.getDepartmentIds() != null && !request.getDepartmentIds().isEmpty()) {
            LambdaQueryWrapper<AnnouncementReadRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AnnouncementReadRecord::getAnnouncementId, request.getAnnouncementId())
                   .eq(AnnouncementReadRecord::getIsConfirmed, 0)
                   .in(AnnouncementReadRecord::getDepartmentId, request.getDepartmentIds());
            unconfirmed = readRecordMapper.selectList(wrapper);
        } else {
            LambdaQueryWrapper<AnnouncementReadRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AnnouncementReadRecord::getAnnouncementId, request.getAnnouncementId())
                   .eq(AnnouncementReadRecord::getIsConfirmed, 0);
            unconfirmed = readRecordMapper.selectList(wrapper);
        }

        int count = 0;
        LocalDateTime now = LocalDateTime.now();
        for (AnnouncementReadRecord record : unconfirmed) {
            if (getReminderCount(request.getAnnouncementId(), record.getEmployeeId()) >= 3) continue;
            LocalDateTime lastTime = getLastReminderTime(request.getAnnouncementId(), record.getEmployeeId());
            if (lastTime != null && lastTime.plusHours(4).isAfter(now)) continue;

            AnnouncementReminderRecord reminder = new AnnouncementReminderRecord();
            reminder.setAnnouncementId(request.getAnnouncementId());
            reminder.setEmployeeId(record.getEmployeeId());
            reminder.setEmployeeName(record.getEmployeeName());
            reminder.setReminderType(1);
            reminder.setReminderMethod(1);
            reminder.setReminderTime(now);
            reminderRecordMapper.insert(reminder);

            SystemMessage msg = new SystemMessage();
            msg.setRecipientId(record.getEmployeeId());
            msg.setRecipientType(2);
            msg.setTitle("催办提醒：" + announcement.getTitle());
            msg.setContent("您有一条公告需要确认，请尽快查看。");
            msg.setMessageType("URGE_CONFIRM");
            msg.setRelatedId(request.getAnnouncementId());
            msg.setIsRead(0);
            systemMessageMapper.insert(msg);
            count++;
        }
        return count;
    }

    @Transactional
    public void autoReminderForUrgentAnnouncements() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threeDaysLater = now.plusDays(3);
        LocalDateTime oneDayLater = now.plusDays(1);
        LocalDateTime todayMorning8 = now.toLocalDate().atTime(8, 0);

        LambdaQueryWrapper<Announcement> announcementWrapper = new LambdaQueryWrapper<>();
        announcementWrapper.eq(Announcement::getPublishStatus, 1)
                           .eq(Announcement::getIsForceConfirm, 1)
                           .isNotNull(Announcement::getExpiryDate);
        List<Announcement> announcements = announcementMapper.selectList(announcementWrapper);

        for (Announcement ann : announcements) {
            LocalDateTime expiryDateTime = ann.getExpiryDate().atTime(23, 59, 59);
            boolean shouldRemind = false;
            if (expiryDateTime.isBefore(threeDaysLater) && expiryDateTime.isAfter(now)) {
                shouldRemind = true;
            }
            if (expiryDateTime.isBefore(oneDayLater) && expiryDateTime.isAfter(now)) {
                shouldRemind = true;
            }
            if (now.isAfter(todayMorning8) && now.isBefore(todayMorning8.plusMinutes(5))) {
                if (expiryDateTime.toLocalDate().isEqual(now.toLocalDate())) {
                    shouldRemind = true;
                }
            }
            if (!shouldRemind) continue;

            LambdaQueryWrapper<AnnouncementReadRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AnnouncementReadRecord::getAnnouncementId, ann.getId())
                   .eq(AnnouncementReadRecord::getIsConfirmed, 0);
            List<AnnouncementReadRecord> unconfirmed = readRecordMapper.selectList(wrapper);

            for (AnnouncementReadRecord record : unconfirmed) {
                if (getReminderCount(ann.getId(), record.getEmployeeId()) >= 3) continue;
                LocalDateTime lastTime = getLastReminderTime(ann.getId(), record.getEmployeeId());
                if (lastTime != null && lastTime.plusHours(4).isAfter(now)) continue;

                AnnouncementReminderRecord reminder = new AnnouncementReminderRecord();
                reminder.setAnnouncementId(ann.getId());
                reminder.setEmployeeId(record.getEmployeeId());
                reminder.setEmployeeName(record.getEmployeeName());
                reminder.setReminderType(2);
                reminder.setReminderMethod(1);
                reminder.setReminderTime(now);
                reminderRecordMapper.insert(reminder);

                SystemMessage msg = new SystemMessage();
                msg.setRecipientId(record.getEmployeeId());
                msg.setRecipientType(2);
                msg.setTitle("催办提醒：" + ann.getTitle());
                msg.setContent("您有一条公告即将到期，请尽快确认。");
                msg.setMessageType("ANNOUNCEMENT_REMINDER");
                msg.setRelatedId(ann.getId());
                msg.setIsRead(0);
                systemMessageMapper.insert(msg);
            }
        }
    }

    private int getReminderCount(Long announcementId, Long employeeId) {
        LambdaQueryWrapper<AnnouncementReminderRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementReminderRecord::getAnnouncementId, announcementId)
               .eq(AnnouncementReminderRecord::getEmployeeId, employeeId);
        return Math.toIntExact(reminderRecordMapper.selectCount(wrapper));
    }

    private LocalDateTime getLastReminderTime(Long announcementId, Long employeeId) {
        LambdaQueryWrapper<AnnouncementReminderRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementReminderRecord::getAnnouncementId, announcementId)
               .eq(AnnouncementReminderRecord::getEmployeeId, employeeId)
               .orderByDesc(AnnouncementReminderRecord::getReminderTime)
               .last("LIMIT 1");
        AnnouncementReminderRecord last = reminderRecordMapper.selectOne(wrapper);
        return last != null ? last.getReminderTime() : null;
    }
}
