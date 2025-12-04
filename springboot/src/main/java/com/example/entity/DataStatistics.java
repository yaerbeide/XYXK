package com.example.entity;

import lombok.Data;
import java.util.Date;

@Data
public class DataStatistics {
    private Integer id;
    private String type;
    private Integer relatedId;
    private String dataJson;
    private Date statDate;
    private Date createdTime;
}
