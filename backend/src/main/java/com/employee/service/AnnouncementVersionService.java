package com.employee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employee.dto.VersionVO;
import com.employee.entity.Announcement;
import com.employee.entity.AnnouncementVersion;
import com.employee.entity.Employee;
import com.employee.entity.SystemMessage;
import com.employee.mapper.AnnouncementMapper;
import com.employee.mapper.AnnouncementReadRecordMapper;
import com.employee.mapper.AnnouncementVersionMapper;
import com.employee.mapper.EmployeeMapper;
import com.employee.mapper.SystemMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnouncementVersionService {
    private final AnnouncementVersionMapper versionMapper;
    private final AnnouncementMapper announcementMapper;
    private final SystemMessageMapper systemMessageMapper;
    private final EmployeeMapper employeeMapper;
    private final AnnouncementReadRecordMapper readRecordMapper;

    @Transactional
    public void saveVersion(Announcement announcement, String revisionNote, Long revisedBy, String revisedByName) {
        AnnouncementVersion version = new AnnouncementVersion();
        version.setAnnouncementId(announcement.getId());
        version.setVersionNumber(announcement.getCurrentVersion());
        version.setTitle(announcement.getTitle());
        version.setContent(announcement.getContent());
        version.setRevisionNote(revisionNote);
        version.setRevisedBy(revisedBy);
        version.setRevisedByName(revisedByName);
        versionMapper.insert(version);
    }

    @Transactional
    public void notifyReadersAboutUpdate(Long announcementId, String versionLabel, String revisionNote) {
        List<Long> readEmployeeIds = readRecordMapper.selectReadEmployeeIds(announcementId);
        for (Long empId : readEmployeeIds) {
            SystemMessage msg = new SystemMessage();
            msg.setRecipientId(empId);
            msg.setRecipientType(2);
            msg.setTitle("公告内容已更新 - " + versionLabel);
            msg.setContent(revisionNote != null ? revisionNote : "公告内容已更新，请查看最新版本。");
            msg.setMessageType("ANNOUNCEMENT_UPDATE");
            msg.setRelatedId(announcementId);
            msg.setIsRead(0);
            systemMessageMapper.insert(msg);
        }
    }

    public List<VersionVO> getVersionHistory(Long announcementId) {
        LambdaQueryWrapper<AnnouncementVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementVersion::getAnnouncementId, announcementId)
               .orderByDesc(AnnouncementVersion::getVersionNumber);
        List<AnnouncementVersion> versions = versionMapper.selectList(wrapper);
        return versions.stream().map(v -> {
            VersionVO vo = new VersionVO();
            vo.setId(v.getId());
            vo.setAnnouncementId(v.getAnnouncementId());
            vo.setVersionNumber(v.getVersionNumber());
            vo.setVersionLabel("v" + v.getVersionNumber());
            vo.setTitle(v.getTitle());
            vo.setContent(v.getContent());
            vo.setRevisionNote(v.getRevisionNote());
            vo.setRevisedBy(v.getRevisedBy());
            vo.setRevisedByName(v.getRevisedByName());
            vo.setCreatedAt(v.getCreatedAt());
            return vo;
        }).collect(Collectors.toList());
    }

    public VersionVO getVersion(Long announcementId, Integer versionNumber) {
        LambdaQueryWrapper<AnnouncementVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementVersion::getAnnouncementId, announcementId)
               .eq(AnnouncementVersion::getVersionNumber, versionNumber);
        AnnouncementVersion version = versionMapper.selectOne(wrapper);
        if (version != null) {
            VersionVO vo = new VersionVO();
            vo.setId(version.getId());
            vo.setAnnouncementId(version.getAnnouncementId());
            vo.setVersionNumber(version.getVersionNumber());
            vo.setVersionLabel("v" + version.getVersionNumber());
            vo.setTitle(version.getTitle());
            vo.setContent(version.getContent());
            vo.setRevisionNote(version.getRevisionNote());
            vo.setRevisedBy(version.getRevisedBy());
            vo.setRevisedByName(version.getRevisedByName());
            vo.setCreatedAt(version.getCreatedAt());
            return vo;
        }

        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement != null && announcement.getCurrentVersion() != null
                && versionNumber != null && versionNumber.equals(announcement.getCurrentVersion())) {
            VersionVO vo = new VersionVO();
            vo.setAnnouncementId(announcementId);
            vo.setVersionNumber(announcement.getCurrentVersion());
            vo.setVersionLabel("v" + announcement.getCurrentVersion());
            vo.setTitle(announcement.getTitle());
            vo.setContent(announcement.getContent());
            vo.setRevisionNote("当前版本");
            vo.setCreatedAt(announcement.getUpdatedAt() != null ? announcement.getUpdatedAt() : announcement.getCreatedAt());
            return vo;
        }

        return null;
    }
}
