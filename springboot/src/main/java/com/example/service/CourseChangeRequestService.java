package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Course;
import com.example.entity.CourseChangeRequest;
import com.example.mapper.CourseChangeRequestMapper;
import com.example.mapper.CourseMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Date;

@Service
public class CourseChangeRequestService {
    @Resource
    private CourseChangeRequestMapper mapper;
    @Resource
    private CourseMapper courseMapper;

    public void add(CourseChangeRequest r) {
        if (ObjectUtil.isNotEmpty(r.getProposedTime())) {
            try { Date d = DateUtil.parse(r.getProposedTime()); r.setProposedTime(DateUtil.format(d, "yyyy-MM-dd HH:mm:ss")); } catch (Exception ignored) {}
        }
        mapper.insert(r);
    }

    public void deleteById(Integer id) {
        mapper.deleteById(id);
    }

    public void updateById(CourseChangeRequest r) {
        if (ObjectUtil.isNotEmpty(r.getProposedTime())) {
            try { Date d = DateUtil.parse(r.getProposedTime()); r.setProposedTime(DateUtil.format(d, "yyyy-MM-dd HH:mm:ss")); } catch (Exception ignored) {}
        }
        mapper.updateById(r);
    }

    public CourseChangeRequest selectById(Integer id) {
        return mapper.selectById(id);
    }

    public List<CourseChangeRequest> selectAll(CourseChangeRequest r) {
        return mapper.selectAll(r);
    }

    public PageInfo<CourseChangeRequest> selectPage(CourseChangeRequest r, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<CourseChangeRequest> list = mapper.selectAll(r);
        return PageInfo.of(list);
    }

    public void approve(Integer id) {
        CourseChangeRequest r = mapper.selectById(id);
        if (r == null) return;
        r.setStatus("APPROVED");
        mapper.updateById(r);
        Course c = courseMapper.selectById(r.getCourseId());
        if (c != null) {
            c.setPlace(r.getProposedPlace());
            courseMapper.updateById(c);
        }
    }

    public void reject(Integer id, String remark) {
        CourseChangeRequest r = mapper.selectById(id);
        if (r == null) return;
        r.setStatus("REJECTED");
        r.setAuditRemark(remark);
        mapper.updateById(r);
    }
}
