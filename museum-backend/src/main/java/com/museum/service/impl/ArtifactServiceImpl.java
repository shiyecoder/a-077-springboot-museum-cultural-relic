package com.museum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.museum.entity.Artifact;
import com.museum.mapper.ArtifactMapper;
import com.museum.service.ArtifactService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;

@Service
public class ArtifactServiceImpl extends ServiceImpl<ArtifactMapper, Artifact> implements ArtifactService {

    @Override
    public Page<Artifact> getArtifactList(Long current, Long size, String keyword, Long categoryId, String dynasty, String material, String status) {
        Page<Artifact> page = new Page<>(current, size);
        LambdaQueryWrapper<Artifact> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索：在名称或描述中搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Artifact::getName, keyword)
                    .or().like(Artifact::getDescription, keyword)
                    .or().like(Artifact::getHistory, keyword));
        }
        
        // 分类筛选
        if (categoryId != null) {
            wrapper.eq(Artifact::getCategoryId, categoryId);
        }
        
        // 朝代筛选：使用模糊匹配，支持"汉"匹配"汉代"、"唐"匹配"唐代"等
        if (StringUtils.hasText(dynasty)) {
            wrapper.like(Artifact::getDynasty, dynasty);
        }
        
        // 材质筛选
        if (StringUtils.hasText(material)) {
            wrapper.eq(Artifact::getMaterial, material);
        }
        
        // 状态筛选（如果传入了status参数才筛选，不传则显示所有状态）
        if (StringUtils.hasText(status)) {
            wrapper.eq(Artifact::getStatus, status);
        }
        
        wrapper.orderByDesc(Artifact::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Artifact getArtifactDetail(Long id) {
        Artifact artifact = this.getById(id);
        if (artifact != null) {
            incrementViewCount(id);
        }
        return artifact;
    }

    @Override
    public void incrementViewCount(Long id) {
        Artifact artifact = this.getById(id);
        if (artifact != null) {
            artifact.setViewCount(artifact.getViewCount() + 1);
            this.updateById(artifact);
        }
    }

    @Override
    public void borrowArtifact(Long id, String museumName) {
        Artifact artifact = this.getById(id);
        if (artifact == null) {
            throw new RuntimeException("文物不存在");
        }
        if ("已借出".equals(artifact.getBorrowedStatus())) {
            throw new RuntimeException("该文物已经借出，无法重复借出");
        }
        artifact.setStatus("已借出");
        artifact.setBorrowedStatus("已借出");
        artifact.setBorrowedMuseum(museumName);
        artifact.setBorrowedTime(LocalDateTime.now());
        artifact.setReturnTime(null);
        artifact.setUpdateTime(LocalDateTime.now());
        this.updateById(artifact);
    }

    @Override
    public void returnArtifact(Long id) {
        Artifact artifact = this.getById(id);
        if (artifact == null) {
            throw new RuntimeException("文物不存在");
        }
        if (!"已借出".equals(artifact.getBorrowedStatus())) {
            throw new RuntimeException("该文物未借出，无法归还");
        }
        artifact.setStatus("在展"); // 归还后默认状态为"在展"
        artifact.setBorrowedStatus("在馆");
        artifact.setReturnTime(LocalDateTime.now());
        artifact.setBorrowedMuseum(null);
        artifact.setUpdateTime(LocalDateTime.now());
        this.updateById(artifact);
    }
}










