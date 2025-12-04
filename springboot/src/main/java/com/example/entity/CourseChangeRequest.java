package com.example.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class CourseChangeRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private Integer courseId;
    private String proposedTime;
    private String proposedPlace;
    private String reason;
    private String status;
    private Integer teacherId;
    private String auditRemark;
    private Date createdTime;
    private Date updatedTime;
}

