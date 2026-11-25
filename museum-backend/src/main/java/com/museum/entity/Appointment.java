package com.museum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("appointment")
public class Appointment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long artifactId;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private Integer visitorCount = 1;
    private String contactPhone;
    private String status; // 待审核、已通过、已拒绝、已取消
    private String remark;
    private String borrowMuseum; // 借出到哪个博物馆
    private LocalDateTime auditTime;
    private Long auditBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联的文物信息（非数据库字段）
    @TableField(exist = false)
    private Artifact artifact;
}











