package com.example.mapper;
import com.example.entity.SelectionRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SelectionRuleMapper {
    @Select("select * from selection_rule order by id desc limit 1")
    SelectionRule selectLatest();
}
