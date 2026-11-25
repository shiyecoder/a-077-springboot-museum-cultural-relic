package com.museum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.museum.entity.Appointment;

import java.util.Map;

public interface AppointmentService extends IService<Appointment> {
    Page<Appointment> getMyAppointments(Long userId, Long current, Long size);
    Page<Appointment> getAllAppointments(Long current, Long size, String status);
    void auditAppointment(Long id, String status, Long auditBy, String remark);
    Map<String, Object> getAppointmentStatistics();
}

