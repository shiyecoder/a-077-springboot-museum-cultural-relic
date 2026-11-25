package com.museum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.museum.entity.Maintenance;
import com.museum.dto.MaintenanceExportDTO;

import java.util.List;

public interface MaintenanceService extends IService<Maintenance> {
    Page<Maintenance> getMaintenanceList(Long current, Long size, Long artifactId, String maintenanceType, String maintenancePerson, String startDate, String endDate);
    List<MaintenanceExportDTO> getMaintenanceListForExport(Long artifactId, String maintenanceType, String maintenancePerson, String startDate, String endDate);
}

