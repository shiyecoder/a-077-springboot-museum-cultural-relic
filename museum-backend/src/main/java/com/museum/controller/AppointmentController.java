package com.museum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.common.PageResult;
import com.museum.common.Result;
import com.museum.entity.Appointment;
import com.museum.service.AppointmentService;
import com.museum.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<Void> createAppointment(@RequestBody Appointment appointment, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            appointment.setUserId(userId);
            appointment.setStatus("待审核");
            appointmentService.save(appointment);
            return Result.success("预约成功，等待审核");
        } catch (Exception e) {
            return Result.error("预约失败：" + e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result<PageResult<Appointment>> getMyAppointments(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            Page<Appointment> page = appointmentService.getMyAppointments(userId, current, size);
            PageResult<Appointment> pageResult = new PageResult<>(page.getTotal(), page.getRecords());
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error("获取预约列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<PageResult<Appointment>> getAllAppointments(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String status) {
        Page<Appointment> page = appointmentService.getAllAppointments(current, size, status);
        PageResult<Appointment> pageResult = new PageResult<>(page.getTotal(), page.getRecords());
        return Result.success(pageResult);
    }

    @PutMapping("/{id}/audit")
    public Result<Void> auditAppointment(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String remark,
            HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long auditBy = jwtUtil.getUserIdFromToken(token);
            appointmentService.auditAppointment(id, status, auditBy, remark);
            return Result.success("审核成功");
        } catch (Exception e) {
            return Result.error("审核失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> cancelAppointment(@PathVariable Long id) {
        Appointment appointment = appointmentService.getById(id);
        if (appointment == null) {
            return Result.error("预约记录不存在");
        }
        appointment.setStatus("已取消");
        appointmentService.updateById(appointment);
        return Result.success("取消成功");
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getAppointmentStatistics() {
        Map<String, Object> statistics = appointmentService.getAppointmentStatistics();
        return Result.success(statistics);
    }
}

