package com.museum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.museum.entity.*;
import com.museum.mapper.*;
import com.museum.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ArtifactMapper artifactMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private MaintenanceMapper maintenanceMapper;

    @Autowired
    private ConsultationMapper consultationMapper;

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 用户统计
        long userCount = userMapper.selectCount(null);
        long activeUserCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 1)
        );
        statistics.put("userCount", userCount);
        statistics.put("activeUserCount", activeUserCount);

        // 文物统计
        long artifactCount = artifactMapper.selectCount(null);
        long onDisplayCount = artifactMapper.selectCount(
                new LambdaQueryWrapper<Artifact>().eq(Artifact::getStatus, "在展")
        );
        // 维护中包括原来的"维护中"和"修复中"状态
        long maintenanceCount = artifactMapper.selectCount(
                new LambdaQueryWrapper<Artifact>()
                        .eq(Artifact::getStatus, "维护中")
                        .or()
                        .eq(Artifact::getStatus, "修复中")
        );
        statistics.put("artifactCount", artifactCount);
        statistics.put("onDisplayCount", onDisplayCount);
        statistics.put("maintenanceCount", maintenanceCount);
        statistics.put("repairCount", 0L); // 保留字段以兼容前端，但值为0

        // 预约统计
        long appointmentCount = appointmentMapper.selectCount(null);
        long pendingAppointmentCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>().eq(Appointment::getStatus, "待审核")
        );
        long approvedAppointmentCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>().eq(Appointment::getStatus, "已通过")
        );
        long todayAppointmentCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getAppointmentDate, LocalDate.now())
        );
        statistics.put("appointmentCount", appointmentCount);
        statistics.put("pendingAppointmentCount", pendingAppointmentCount);
        statistics.put("approvedAppointmentCount", approvedAppointmentCount);
        statistics.put("todayAppointmentCount", todayAppointmentCount);

        // 维护统计
        long maintenanceRecordCount = maintenanceMapper.selectCount(null);
        long dailyMaintenanceCount = maintenanceMapper.selectCount(
                new LambdaQueryWrapper<Maintenance>().eq(Maintenance::getMaintenanceType, "日常维护")
        );
        long regularCheckCount = maintenanceMapper.selectCount(
                new LambdaQueryWrapper<Maintenance>().eq(Maintenance::getMaintenanceType, "定期检查")
        );
        long repairRecordCount = maintenanceMapper.selectCount(
                new LambdaQueryWrapper<Maintenance>().eq(Maintenance::getMaintenanceType, "修复处理")
        );
        statistics.put("maintenanceRecordCount", maintenanceRecordCount);
        statistics.put("dailyMaintenanceCount", dailyMaintenanceCount);
        statistics.put("regularCheckCount", regularCheckCount);
        statistics.put("repairRecordCount", repairRecordCount);

        // 咨询统计
        long consultationCount = consultationMapper.selectCount(null);
        long pendingConsultationCount = consultationMapper.selectCount(
                new LambdaQueryWrapper<Consultation>().eq(Consultation::getStatus, "待回复")
        );
        long repliedConsultationCount = consultationMapper.selectCount(
                new LambdaQueryWrapper<Consultation>().eq(Consultation::getStatus, "已回复")
        );
        statistics.put("consultationCount", consultationCount);
        statistics.put("pendingConsultationCount", pendingConsultationCount);
        statistics.put("repliedConsultationCount", repliedConsultationCount);

        return statistics;
    }
}










