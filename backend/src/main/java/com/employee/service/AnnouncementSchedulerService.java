package com.employee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employee.entity.Announcement;
import com.employee.entity.AnnouncementReadRecord;
import com.employee.entity.AnnouncementReadTrend;
import com.employee.entity.Employee;
import com.employee.entity.SystemMessage;
import com.employee.mapper.AnnouncementMapper;
import com.employee.mapper.AnnouncementReadRecordMapper;
import com.employee.mapper.AnnouncementReadTrendMapper;
import com.employee.mapper.EmployeeMapper;
import com.employee.mapper.SystemMessageMapper;
import com.employee.mapper.AnnouncementTargetMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementSchedulerService {
    private final AnnouncementMapper announcementMapper;
    private final AnnouncementReadRecordMapper readRecordMapper;
    private final AnnouncementReadTrendMapper trendMapper;
    private final SystemMessageMapper systemMessageMapper;
    private final AnnouncementTargetMapper targetMapper;
    private final EmployeeMapper employeeMapper;
    private final AnnouncementReminderService reminderService;
    private final AnnouncementService announcementService;

    @Scheduled(cron = "0 * * * * ?")
    @Transactional
    public void publishScheduledAnnouncements() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getPublishStatus, 3)
               .isNotNull(Announcement::getScheduledPublishTime)
               .le(Announcement::getScheduledPublishTime, now);
        List<Announcement> scheduled = announcementMapper.selectList(wrapper);

        for (Announcement ann : scheduled) {
            ann.setPublishStatus(1);
            ann.setPublishTime(now);
            announcementMapper.updateById(ann);
            announcementService.createReadRecords(ann.getId());

            LambdaQueryWrapper<AnnouncementReadRecord> readWrapper = new LambdaQueryWrapper<>();
            readWrapper.eq(AnnouncementReadRecord::getAnnouncementId, ann.getId());
            List<AnnouncementReadRecord> records = readRecordMapper.selectList(readWrapper);
            for (AnnouncementReadRecord record : records) {
                SystemMessage msg = new SystemMessage();
                msg.setRecipientId(record.getEmployeeId());
                msg.setRecipientType(2);
                msg.setTitle("新公告：" + ann.getTitle());
                msg.setContent(ann.getTitle());
                msg.setMessageType("ANNOUNCEMENT_PUBLISH");
                msg.setRelatedId(ann.getId());
                msg.setIsRead(0);
                systemMessageMapper.insert(msg);
            }
        }
    }

    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void dailyUnreadSummary() {
        List<Employee> employees = employeeMapper.selectList(null);
        for (Employee emp : employees) {
            int unreadCount = readRecordMapper.countUnreadByEmployeeId(emp.getId());
            if (unreadCount > 5) {
                SystemMessage msg = new SystemMessage();
                msg.setRecipientId(emp.getId());
                msg.setRecipientType(2);
                msg.setTitle("您有" + unreadCount + "条未读公告");
                msg.setContent("您当前有" + unreadCount + "条未读公告，请尽快查看。");
                msg.setMessageType("ANNOUNCEMENT_REMINDER");
                msg.setIsRead(0);
                systemMessageMapper.insert(msg);
            }
        }
    }

    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void autoReminder() {
        reminderService.autoReminderForUrgentAnnouncements();
    }

    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void recordReadTrend() {
        LocalDateTime now = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getPublishStatus, 1);
        List<Announcement> announcements = announcementMapper.selectList(wrapper);

        for (Announcement ann : announcements) {
            int readCount = announcementMapper.countReadByAnnouncementId(ann.getId());
            int confirmedCount = readRecordMapper.countConfirmedByAnnouncementId(ann.getId());

            LambdaQueryWrapper<AnnouncementReadTrend> trendWrapper = new LambdaQueryWrapper<>();
            trendWrapper.eq(AnnouncementReadTrend::getAnnouncementId, ann.getId())
                        .eq(AnnouncementReadTrend::getStatTime, now);
            AnnouncementReadTrend existing = trendMapper.selectOne(trendWrapper);

            if (existing != null) {
                existing.setCumulativeReadCount(readCount);
                existing.setCumulativeConfirmCount(confirmedCount);
                trendMapper.updateById(existing);
            } else {
                AnnouncementReadTrend trend = new AnnouncementReadTrend();
                trend.setAnnouncementId(ann.getId());
                trend.setStatTime(now);
                trend.setCumulativeReadCount(readCount);
                trend.setCumulativeConfirmCount(confirmedCount);
                trendMapper.insert(trend);
            }
        }
    }
}
