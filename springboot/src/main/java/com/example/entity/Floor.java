package com.example.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class Floor implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String building;
    private String name;
    private Integer floorNo;
    private String content;
}

