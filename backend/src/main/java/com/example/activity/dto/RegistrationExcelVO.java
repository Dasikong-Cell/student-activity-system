package com.example.activity.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class RegistrationExcelVO {

    @ExcelProperty("序号")
    private Integer index;

    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("姓名")
    private String nickname;

    @ExcelProperty("院系")
    private String department;

    @ExcelProperty("专业")
    private String major;

    @ExcelProperty("联系方式")
    private String phone;

    @ExcelProperty("报名时间")
    private String registerTime;

    @ExcelProperty("审核状态")
    private String auditStatus;

    @ExcelProperty("签到时间")
    private String checkinTime;
}
