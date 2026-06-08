package com.employee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employee.dto.AnnouncementAnalyticsVO;
import com.employee.dto.InfluenceReportVO;
import com.employee.dto.PendingAnnouncementVO;
import com.employee.entity.Announcement;
import com.employee.entity.AnnouncementReadDuration;
import com.employee.entity.AnnouncementReadRecord;
import com.employee.entity.AnnouncementReadTrend;
import com.employee.entity.AnnouncementVersion;
import com.employee.entity.Department;
import com.employee.entity.Employee;
import com.employee.mapper.AnnouncementMapper;
import com.employee.mapper.AnnouncementReadDurationMapper;
import com.employee.mapper.AnnouncementReadRecordMapper;
import com.employee.mapper.AnnouncementReadTrendMapper;
import com.employee.mapper.AnnouncementVersionMapper;
import com.employee.mapper.DepartmentMapper;
import com.employee.mapper.EmployeeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnouncementAnalyticsService {
    private final AnnouncementReadDurationMapper durationMapper;
    private final AnnouncementReadRecordMapper readRecordMapper;
    private final AnnouncementMapper announcementMapper;
    private final AnnouncementReadTrendMapper trendMapper;
    private final AnnouncementVersionMapper versionMapper;
    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;

    public void recordReadDuration(Long announcementId, Long employeeId,
                                   LocalDateTime enterTime, LocalDateTime leaveTime, Integer durationSeconds) {
        AnnouncementReadDuration duration = new AnnouncementReadDuration();
        duration.setAnnouncementId(announcementId);
        duration.setEmployeeId(employeeId);
        duration.setEnterTime(enterTime);
        duration.setLeaveTime(leaveTime);
        duration.setDurationSeconds(durationSeconds != null ? durationSeconds : 0);
        duration.setIsValid(durationSeconds != null && durationSeconds <= 7200 ? 1 : 0);
        durationMapper.insert(duration);
    }

    public AnnouncementAnalyticsVO getAnalytics(Long announcementId) {
        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null) return null;

        AnnouncementAnalyticsVO vo = new AnnouncementAnalyticsVO();
        vo.setAnnouncementId(announcementId);
        vo.setTitle(announcement.getTitle());

        LambdaQueryWrapper<AnnouncementReadDuration> durationWrapper = new LambdaQueryWrapper<>();
        durationWrapper.eq(AnnouncementReadDuration::getAnnouncementId, announcementId)
                       .eq(AnnouncementReadDuration::getIsValid, 1);
        List<AnnouncementReadDuration> durations = durationMapper.selectList(durationWrapper);
        int avgDuration = durations.isEmpty() ? 0 :
                (int) durations.stream().mapToInt(AnnouncementReadDuration::getDurationSeconds).average().orElse(0);
        vo.setAvgReadDuration(avgDuration);

        String content = announcement.getContent();
        int wordCount = content != null ? content.replaceAll("<[^>]*>", "").length() : 0;
        vo.setWordCount(wordCount);
        vo.setIsLikelySkimmed(wordCount > 0 && avgDuration > 0 && (wordCount / (avgDuration / 60.0)) > 200);

        vo.setDeptEfficiencyList(getDeptEfficiency(announcementId));
        vo.setReadTrendList(getReadTrend(announcementId));
        vo.setVersionReadAnalysis(getVersionReadAnalysis(announcementId));

        return vo;
    }

    private List<AnnouncementAnalyticsVO.DeptReadEfficiencyVO> getDeptEfficiency(Long announcementId) {
        List<Department> departments = departmentMapper.selectList(null);
        List<AnnouncementAnalyticsVO.DeptReadEfficiencyVO> result = new ArrayList<>();

        for (Department dept : departments) {
            LambdaQueryWrapper<AnnouncementReadRecord> readWrapper = new LambdaQueryWrapper<>();
            readWrapper.eq(AnnouncementReadRecord::getAnnouncementId, announcementId)
                       .eq(AnnouncementReadRecord::getDepartmentId, dept.getId());
            List<AnnouncementReadRecord> records = readRecordMapper.selectList(readWrapper);

            if (records.isEmpty()) continue;

            int totalCount = records.size();
            int readCount = (int) records.stream().filter(r -> r.getIsRead() == 1).count();
            double avgConfirmHours = records.stream()
                    .filter(r -> r.getIsConfirmed() == 1 && r.getConfirmTime() != null)
                    .mapToLong(r -> java.time.Duration.between(
                            r.getCreatedAt() != null ? r.getCreatedAt() : r.getConfirmTime().minusHours(24),
                            r.getConfirmTime()).toHours())
                    .average().orElse(0);

            AnnouncementAnalyticsVO.DeptReadEfficiencyVO vo = new AnnouncementAnalyticsVO.DeptReadEfficiencyVO();
            vo.setDepartmentId(dept.getId());
            vo.setDepartmentName(dept.getName());
            vo.setReadRate(totalCount > 0 ? (readCount * 100.0 / totalCount) : 0);
            vo.setAvgConfirmHours(avgConfirmHours);
            vo.setReadCount(readCount);
            vo.setTotalCount(totalCount);
            result.add(vo);
        }

        result.sort((a, b) -> Double.compare(b.getReadRate(), a.getReadRate()));
        return result;
    }

    private List<AnnouncementAnalyticsVO.ReadTrendPointVO> getReadTrend(Long announcementId) {
        LambdaQueryWrapper<AnnouncementReadTrend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementReadTrend::getAnnouncementId, announcementId)
               .orderByAsc(AnnouncementReadTrend::getStatTime);
        List<AnnouncementReadTrend> trends = trendMapper.selectList(wrapper);
        return trends.stream().map(t -> {
            AnnouncementAnalyticsVO.ReadTrendPointVO vo = new AnnouncementAnalyticsVO.ReadTrendPointVO();
            vo.setStatTime(t.getStatTime().toString());
            vo.setCumulativeReadCount(t.getCumulativeReadCount());
            vo.setCumulativeConfirmCount(t.getCumulativeConfirmCount());
            return vo;
        }).collect(Collectors.toList());
    }

    private List<AnnouncementAnalyticsVO.VersionReadAnalysisVO> getVersionReadAnalysis(Long announcementId) {
        LambdaQueryWrapper<AnnouncementVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementVersion::getAnnouncementId, announcementId)
               .orderByAsc(AnnouncementVersion::getVersionNumber);
        List<AnnouncementVersion> versions = versionMapper.selectList(wrapper);

        return versions.stream().map(v -> {
            AnnouncementAnalyticsVO.VersionReadAnalysisVO vo = new AnnouncementAnalyticsVO.VersionReadAnalysisVO();
            vo.setVersionNumber(v.getVersionNumber());
            vo.setVersionLabel("v" + v.getVersionNumber());
            vo.setReadCount(0);
            vo.setReadLatestCount(0);
            return vo;
        }).collect(Collectors.toList());
    }

    public InfluenceReportVO getInfluenceReport() {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getPublishStatus, 1);
        List<Announcement> announcements = announcementMapper.selectList(wrapper);

        InfluenceReportVO report = new InfluenceReportVO();
        List<InfluenceReportVO.InfluenceItemVO> items = new ArrayList<>();

        java.util.Map<String, List<Announcement>> grouped = announcements.stream()
                .collect(Collectors.groupingBy(a -> a.getCategoryId() + "_" + a.getImportance()));

        for (java.util.Map.Entry<String, List<Announcement>> entry : grouped.entrySet()) {
            List<Announcement> group = entry.getValue();
            Announcement first = group.get(0);

            double avgReadRate = 0, avgConfirmRate = 0, avgCommentCount = 0, avgReadDuration = 0;
            int totalRead = 0, totalConfirm = 0, totalPeople = 0;
            for (Announcement ann : group) {
                int readCount = announcementMapper.countReadByAnnouncementId(ann.getId());
                int totalCount = announcementMapper.countTotalByAnnouncementId(ann.getId());
                int confirmedCount = readRecordMapper.countConfirmedByAnnouncementId(ann.getId());
                totalRead += readCount;
                totalConfirm += confirmedCount;
                totalPeople += totalCount;
            }
            avgReadRate = totalPeople > 0 ? (totalRead * 100.0 / totalPeople) : 0;
            avgConfirmRate = totalPeople > 0 ? (totalConfirm * 100.0 / totalPeople) : 0;

            InfluenceReportVO.InfluenceItemVO item = new InfluenceReportVO.InfluenceItemVO();
            item.setCategoryName(first.getCategoryName() != null ? first.getCategoryName() : "未分类");
            item.setImportance(first.getImportance());
            item.setAvgReadRate(avgReadRate);
            item.setAvgConfirmRate(avgConfirmRate);
            item.setAvgCommentCount(0.0);
            item.setAvgReadDuration(0.0);
            item.setAnnouncementCount(group.size());
            items.add(item);
        }

        report.setItems(items);
        return report;
    }

    public List<PendingAnnouncementVO> getPendingAnnouncements(Long employeeId) {
        LambdaQueryWrapper<AnnouncementReadRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementReadRecord::getEmployeeId, employeeId)
               .eq(AnnouncementReadRecord::getIsConfirmed, 0);
        List<AnnouncementReadRecord> records = readRecordMapper.selectList(wrapper);

        List<PendingAnnouncementVO> result = new ArrayList<>();
        for (AnnouncementReadRecord record : records) {
            Announcement ann = announcementMapper.selectById(record.getAnnouncementId());
            if (ann == null || ann.getPublishStatus() != 1) continue;

            PendingAnnouncementVO vo = new PendingAnnouncementVO();
            vo.setId(ann.getId());
            vo.setTitle(ann.getTitle());
            vo.setImportance(ann.getImportance());
            vo.setIsForceConfirm(ann.getIsForceConfirm());
            vo.setIsRead(record.getIsRead());
            vo.setIsConfirmed(record.getIsConfirmed());

            if (ann.getExpiryDate() != null) {
                vo.setExpiryDateTime(ann.getExpiryDate().atTime(23, 59, 59));
                double hours = java.time.Duration.between(LocalDateTime.now(), vo.getExpiryDateTime()).toHours();
                vo.setRemainingHours(Math.max(0, hours));
            }

            result.add(vo);
        }

        result.sort((a, b) -> {
            if (a.getIsForceConfirm() != b.getIsForceConfirm()) return b.getIsForceConfirm() - a.getIsForceConfirm();
            if (a.getRemainingHours() != null && b.getRemainingHours() != null) {
                return Double.compare(a.getRemainingHours(), b.getRemainingHours());
            }
            return 0;
        });

        return result;
    }
}
