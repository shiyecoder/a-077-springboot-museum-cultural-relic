package com.museum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.museum.entity.Consultation;
import com.museum.mapper.ConsultationMapper;
import com.museum.service.ConsultationService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class ConsultationServiceImpl extends ServiceImpl<ConsultationMapper, Consultation> implements ConsultationService {

    @Override
    public Page<Consultation> getMyConsultations(Long userId, Long current, Long size) {
        Page<Consultation> page = new Page<>(current, size);
        LambdaQueryWrapper<Consultation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consultation::getUserId, userId);
        wrapper.orderByDesc(Consultation::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Page<Consultation> getAllConsultations(Long current, Long size, String status) {
        Page<Consultation> page = new Page<>(current, size);
        LambdaQueryWrapper<Consultation> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Consultation::getStatus, status);
        }
        wrapper.orderByDesc(Consultation::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public void replyConsultation(Long id, String answer, Long adminId) {
        Consultation consultation = this.getById(id);
        if (consultation == null) {
            throw new RuntimeException("咨询记录不存在");
        }
        consultation.setAnswer(answer);
        consultation.setAdminId(adminId);
        consultation.setStatus("已回复");
        consultation.setReplyTime(LocalDateTime.now());
        this.updateById(consultation);
    }
}












