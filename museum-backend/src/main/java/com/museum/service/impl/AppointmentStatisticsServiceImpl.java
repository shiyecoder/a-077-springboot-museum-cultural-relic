package com.museum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.museum.entity.Appointment;
import com.museum.mapper.AppointmentMapper;
import com.museum.service.AppointmentStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class AppointmentStatisticsServiceImpl implements AppointmentStatisticsService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Override
    public Map<String, Object> getAppointmentStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 总预约数
        long totalCount = appointmentMapper.selectCount(null);
        statistics.put("totalCount", totalCount);

        // 各状态预约数
        long pendingCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>().eq(Appointment::getStatus, "待审核")
        );
        long approvedCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>().eq(Appointment::getStatus, "已通过")
        );
        long rejectedCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>().eq(Appointment::getStatus, "已拒绝")
        );
        long cancelledCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>().eq(Appointment::getStatus, "已取消")
        );
        statistics.put("pendingCount", pendingCount);
        statistics.put("approvedCount", approvedCount);
        statistics.put("rejectedCount", rejectedCount);
        statistics.put("cancelledCount", cancelledCount);

        // 今日预约数
        long todayCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getAppointmentDate, LocalDate.now())
        );
        statistics.put("todayCount", todayCount);

        // 本周预约数
        LocalDate weekStart = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
        long weekCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>()
                        .ge(Appointment::getAppointmentDate, weekStart)
                        .le(Appointment::getAppointmentDate, LocalDate.now())
        );
        statistics.put("weekCount", weekCount);

        // 本月预约数
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        long monthCount = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>()
                        .ge(Appointment::getAppointmentDate, monthStart)
                        .le(Appointment::getAppointmentDate, LocalDate.now())
        );
        statistics.put("monthCount", monthCount);

        return statistics;
    }
}












