package com.museum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.museum.entity.Artifact;

public interface ArtifactService extends IService<Artifact> {
    Page<Artifact> getArtifactList(Long current, Long size, String keyword, Long categoryId, String dynasty, String material, String status);
    Artifact getArtifactDetail(Long id);
    void incrementViewCount(Long id);
    void borrowArtifact(Long id, String museumName);
    void returnArtifact(Long id);
}










