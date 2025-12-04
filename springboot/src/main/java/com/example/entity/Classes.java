package com.example.entity;

import lombok.Data;

import java.io.Serializable;
@Data
public class Classes implements Serializable {
    private static final long serialVersionUID = 1L;

    /** ID */
    private Integer id;
    private String name;
    private String content;
    private Integer teacherId;
    private Integer specialityId;

    private String teacherName;
    private String specialityName;

}