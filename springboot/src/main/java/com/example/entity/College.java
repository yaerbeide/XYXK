
package com.example.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * <功能简要> <br>
 * <College>
 *
 * @since 1.0.0
 */
@Data
public class College implements Serializable {
    private static final long serialVersionUID = 1L;

    /** ID */
    private Integer id;
    private String name;
    private String content;

}