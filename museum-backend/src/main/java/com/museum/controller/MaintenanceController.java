package com.museum.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.common.PageResult;
import com.museum.common.Result;
import com.museum.dto.MaintenanceExportDTO;
import com.museum.entity.Maintenance;
import com.museum.service.MaintenanceService;
import com.museum.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

@RestController
@RequestMapping("/maintenance")
public class MaintenanceController {

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<Void> addMaintenance(@RequestBody Maintenance maintenance, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            maintenance.setCreateBy(userId);
            maintenanceService.save(maintenance);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<PageResult<Maintenance>> getMaintenanceList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long artifactId,
            @RequestParam(required = false) String maintenanceType,
            @RequestParam(required = false) String maintenancePerson,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<Maintenance> page = maintenanceService.getMaintenanceList(current, size, artifactId, maintenanceType, maintenancePerson, startDate, endDate);
        PageResult<Maintenance> pageResult = new PageResult<>(page.getTotal(), page.getRecords());
        return Result.success(pageResult);
    }

    @PutMapping("/{id}")
    public Result<Void> updateMaintenance(@PathVariable Long id, @RequestBody Maintenance maintenance) {
        maintenance.setId(id);
        maintenanceService.updateById(maintenance);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteMaintenance(@PathVariable Long id) {
        maintenanceService.removeById(id);
        return Result.success("删除成功");
    }

    @GetMapping("/export")
    public void exportMaintenance(
            @RequestParam(required = false) Long artifactId,
            @RequestParam(required = false) String maintenanceType,
            @RequestParam(required = false) String maintenancePerson,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletResponse response) {
        try {
            List<MaintenanceExportDTO> list = maintenanceService.getMaintenanceListForExport(
                    artifactId, maintenanceType, maintenancePerson, startDate, endDate);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("维护记录", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            EasyExcel.write(response.getOutputStream(), MaintenanceExportDTO.class)
                    .sheet("维护记录")
                    .doWrite(list);
        } catch (IOException e) {
            throw new RuntimeException("导出失败", e);
        }
    }
}

