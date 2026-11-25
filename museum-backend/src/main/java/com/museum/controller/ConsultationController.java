package com.museum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.common.PageResult;
import com.museum.common.Result;
import com.museum.entity.Consultation;
import com.museum.service.ConsultationService;
import com.museum.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/consultation")
public class ConsultationController {

    @Autowired
    private ConsultationService consultationService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<Void> createConsultation(@RequestBody Consultation consultation, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            consultation.setUserId(userId);
            consultation.setStatus("待回复");
            consultationService.save(consultation);
            return Result.success("提交成功");
        } catch (Exception e) {
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result<PageResult<Consultation>> getMyConsultations(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            Page<Consultation> page = consultationService.getMyConsultations(userId, current, size);
            PageResult<Consultation> pageResult = new PageResult<>(page.getTotal(), page.getRecords());
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error("获取咨询列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<PageResult<Consultation>> getAllConsultations(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String status) {
        Page<Consultation> page = consultationService.getAllConsultations(current, size, status);
        PageResult<Consultation> pageResult = new PageResult<>(page.getTotal(), page.getRecords());
        return Result.success(pageResult);
    }

    @PutMapping("/{id}/reply")
    public Result<Void> replyConsultation(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody,
            HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long adminId = jwtUtil.getUserIdFromToken(token);
            String answer = requestBody.get("answer");
            consultationService.replyConsultation(id, answer, adminId);
            return Result.success("回复成功");
        } catch (Exception e) {
            return Result.error("回复失败：" + e.getMessage());
        }
    }
}












