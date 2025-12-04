package com.example.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String code;
    private String name;
    private Integer credit;
    private Integer hours;
    private String type;
    private String assessment;
    private Integer collegeId;
    private String intro;
    private String prereq;
    private String introDraft;
    private String prereqDraft;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date pendingStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date pendingEndTime;
    private String pendingPlace;
    private String editReason;
    private String time;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
    private String place;
    private Integer maxEnroll;
    private Integer teacherId;
    private String status;
    private String auditRemark;
    private Integer editPending;
    private Integer selectedCount;
    private Integer createdBy;
    private Date createdTime;
    private Date updatedTime;
    private String collegeName;
    private String teacherName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTimeFrom;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTimeTo;
}
