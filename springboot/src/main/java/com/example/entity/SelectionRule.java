package com.example.entity;
import lombok.Data;
import java.util.Date;

@Data
public class SelectionRule {
    private Integer id;
    private String term;
    private Date preStart;
    private Date preEnd;
    private Date selStart;
    private Date selEnd;
    private Date dropStart;
    private Date dropEnd;
    private Integer minCredits;
    private Integer maxCredits;
}
