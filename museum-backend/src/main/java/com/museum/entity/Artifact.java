package com.museum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("artifact")
public class Artifact {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long categoryId;
    private String dynasty;
    private String material;
    private String size;
    private String description;
    private String history;
    private String imageUrl; // JSON格式存储多张图片
    private String status; // 在展、维护中、库房、已借出
    private String location;
    private String borrowedStatus; // 借出状态：在馆、已借出
    private String borrowedMuseum; // 借出到哪个博物馆
    private LocalDateTime borrowedTime; // 借出时间
    private LocalDateTime returnTime; // 归还时间
    private Integer viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Long createBy;
}










