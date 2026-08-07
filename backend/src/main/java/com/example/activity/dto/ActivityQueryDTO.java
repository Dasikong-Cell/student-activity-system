package com.example.activity.dto;

import lombok.Data;

@Data
public class ActivityQueryDTO {
    private Integer page = 1;
    private Integer size = 10;
    private String keyword;
    private String category;
    private String status;
}
