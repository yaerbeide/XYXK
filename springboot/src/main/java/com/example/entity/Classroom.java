package com.example.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class Classroom implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String name;
    private Integer capacity;
    private Integer floorId;
    private String content;
    private String floorName;
    private String building;
}

