package com.museum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.museum.entity.Appointment;
import com.museum.entity.Artifact;
import com.museum.mapper.AppointmentMapper;
import com.museum.service.AppointmentService;
import com.museum.service.AppointmentStatisticsService;
import com.museum.service.ArtifactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentService {

    @Autowired
    private AppointmentStatisticsService appointmentStatisticsService;
    
    @Autowired
    private ArtifactService artifactService;

    @Override
    public Page<Appointment> getMyAppointments(Long userId, Long current, Long size) {
        Page<Appointment> page = new Page<>(current, size);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getUserId, userId);
        wrapper.orderByDesc(Appointment::getCreateTime);
        Page<Appointment> result = this.page(page, wrapper);
        // 填充文物信息
        fillArtifactInfo(result.getRecords());
        return result;
    }

    @Override
    public Page<Appointment> getAllAppointments(Long current, Long size, String status) {
        Page<Appointment> page = new Page<>(current, size);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Appointment::getStatus, status);
        }
        wrapper.orderByDesc(Appointment::getCreateTime);
        Page<Appointment> result = this.page(page, wrapper);
        // 填充文物信息
        fillArtifactInfo(result.getRecords());
        return result;
    }
    
    /**
     * 填充预约记录中的文物信息
     */
    private void fillArtifactInfo(List<Appointment> appointments) {
        if (appointments == null || appointments.isEmpty()) {
            return;
        }
        // 收集所有文物ID
        List<Long> artifactIds = appointments.stream()
                .map(Appointment::getArtifactId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        if (artifactIds.isEmpty()) {
            return;
        }
        
        // 批量查询文物信息
        List<Artifact> artifacts = artifactService.listByIds(artifactIds);
        Map<Long, Artifact> artifactMap = artifacts.stream()
                .collect(Collectors.toMap(Artifact::getId, artifact -> artifact));
        
        // 为每个预约记录设置文物信息
        appointments.forEach(appointment -> {
            if (appointment.getArtifactId() != null) {
                appointment.setArtifact(artifactMap.get(appointment.getArtifactId()));
            }
        });
    }

    @Override
    public void auditAppointment(Long id, String status, Long auditBy, String remark) {
        Appointment appointment = this.getById(id);
        if (appointment == null) {
            throw new RuntimeException("预约记录不存在");
        }
        appointment.setStatus(status);
        appointment.setAuditBy(auditBy);
        appointment.setAuditTime(LocalDateTime.now());
        if (remark != null) {
            appointment.setRemark(remark);
        }
        appointment.setUpdateTime(LocalDateTime.now());
        this.updateById(appointment);
    }

    @Override
    public Map<String, Object> getAppointmentStatistics() {
        return appointmentStatisticsService.getAppointmentStatistics();
    }
}

