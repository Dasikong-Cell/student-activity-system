package com.example.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("activities")
public class Activity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private String category;

    private String location;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime registrationStartTime;

    private LocalDateTime registrationEndTime;

    private Integer needReview;

    private String qrToken;

    private Integer maxParticipants;

    private Integer currentParticipants;

    private String coverImage;

    private Long organizerId;

    private String status;

    private Double checkinLat;

    private Double checkinLng;

    private Integer checkinRadius;

    @Version
    private Integer version;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
