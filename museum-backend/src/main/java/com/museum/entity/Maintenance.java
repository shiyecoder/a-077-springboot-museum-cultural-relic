package com.museum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("maintenance")
public class Maintenance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long artifactId;
    private String maintenanceType; // 日常维护、定期检查、修复处理
    private LocalDate maintenanceDate;
    private String maintenancePerson;
    private String maintenanceContent;
    private String maintenanceResult;
    private BigDecimal cost;
    private LocalDateTime createTime;
    private Long createBy;
    
    // 关联的文物信息（非数据库字段）
    @TableField(exist = false)
    private Artifact artifact;
}











