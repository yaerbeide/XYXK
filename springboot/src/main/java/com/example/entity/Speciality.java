/**
 * Copyright (C), 2024-10-15
 * FileName: Speciality
 * Author:   李某
 * Date:     2024/10/15 17:22
 * Description: Speciality
 */
package com.example.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * <功能简要> <br>
 * <Speciality>
 * @since 1.0.0
 */
@Data
public class Speciality implements Serializable {
    private static final long serialVersionUID = 1L;

    /** ID */
    private Integer id;
    private String name;
    private String content;
    private Integer collegeId;
    private Integer score;

    private String collegeName;

}