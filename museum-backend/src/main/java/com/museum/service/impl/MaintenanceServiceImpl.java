package com.museum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.museum.dto.MaintenanceExportDTO;
import com.museum.entity.Artifact;
import com.museum.entity.Maintenance;
import com.museum.mapper.MaintenanceMapper;
import com.museum.service.ArtifactService;
import com.museum.service.MaintenanceService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MaintenanceServiceImpl extends ServiceImpl<MaintenanceMapper, Maintenance> implements MaintenanceService {

    @Autowired
    private ArtifactService artifactService;

    @Override
    public Page<Maintenance> getMaintenanceList(Long current, Long size, Long artifactId, String maintenanceType, String maintenancePerson, String startDate, String endDate) {
        Page<Maintenance> page = new Page<>(current, size);
        LambdaQueryWrapper<Maintenance> wrapper = buildQueryWrapper(artifactId, maintenanceType, maintenancePerson, startDate, endDate);
        wrapper.orderByDesc(Maintenance::getMaintenanceDate);
        Page<Maintenance> result = this.page(page, wrapper);
        // 填充文物信息
        fillArtifactInfo(result.getRecords());
        return result;
    }
    
    /**
     * 填充维护记录中的文物信息
     */
    private void fillArtifactInfo(List<Maintenance> maintenances) {
        if (maintenances == null || maintenances.isEmpty()) {
            return;
        }
        // 收集所有文物ID
        List<Long> artifactIds = maintenances.stream()
                .map(Maintenance::getArtifactId)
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
        
        // 为每个维护记录设置文物信息
        maintenances.forEach(maintenance -> {
            if (maintenance.getArtifactId() != null) {
                maintenance.setArtifact(artifactMap.get(maintenance.getArtifactId()));
            }
        });
    }

    @Override
    public List<MaintenanceExportDTO> getMaintenanceListForExport(Long artifactId, String maintenanceType, String maintenancePerson, String startDate, String endDate) {
        LambdaQueryWrapper<Maintenance> wrapper = buildQueryWrapper(artifactId, maintenanceType, maintenancePerson, startDate, endDate);
        wrapper.orderByDesc(Maintenance::getMaintenanceDate);
        List<Maintenance> maintenanceList = this.list(wrapper);
        
        return maintenanceList.stream().map(maintenance -> {
            MaintenanceExportDTO dto = new MaintenanceExportDTO();
            BeanUtils.copyProperties(maintenance, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private LambdaQueryWrapper<Maintenance> buildQueryWrapper(Long artifactId, String maintenanceType, String maintenancePerson, String startDate, String endDate) {
        LambdaQueryWrapper<Maintenance> wrapper = new LambdaQueryWrapper<>();
        
        if (artifactId != null) {
            wrapper.eq(Maintenance::getArtifactId, artifactId);
        }
        if (StringUtils.hasText(maintenanceType)) {
            wrapper.eq(Maintenance::getMaintenanceType, maintenanceType);
        }
        if (StringUtils.hasText(maintenancePerson)) {
            wrapper.like(Maintenance::getMaintenancePerson, maintenancePerson);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Maintenance::getMaintenanceDate, LocalDate.parse(startDate));
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Maintenance::getMaintenanceDate, LocalDate.parse(endDate));
        }
        
        return wrapper;
    }
}

