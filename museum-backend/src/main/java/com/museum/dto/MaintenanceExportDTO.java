package com.museum.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MaintenanceExportDTO {
    @ExcelProperty("文物ID")
    private Long artifactId;

    @ExcelProperty("维护类型")
    private String maintenanceType;

    @ExcelProperty("维护日期")
    private LocalDate maintenanceDate;

    @ExcelProperty("维护人员")
    private String maintenancePerson;

    @ExcelProperty("维护内容")
    private String maintenanceContent;

    @ExcelProperty("维护结果")
    private String maintenanceResult;

    @ExcelProperty("维护费用")
    private BigDecimal cost;
}












