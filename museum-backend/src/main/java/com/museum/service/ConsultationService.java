package com.museum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.museum.entity.Consultation;

public interface ConsultationService extends IService<Consultation> {
    Page<Consultation> getMyConsultations(Long userId, Long current, Long size);
    Page<Consultation> getAllConsultations(Long current, Long size, String status);
    void replyConsultation(Long id, String answer, Long adminId);
}












