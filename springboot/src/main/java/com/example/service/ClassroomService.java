package com.example.service;

import com.example.entity.Classroom;
import com.example.mapper.ClassroomMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ClassroomService {
    @Resource
    private ClassroomMapper mapper;

    public void add(Classroom classroom) { mapper.insert(classroom); }
    public void deleteById(Integer id) { mapper.deleteById(id); }
    public void deleteBatch(java.util.List<Integer> ids) { for (Integer id : ids) { mapper.deleteById(id); } }
    public void updateById(Classroom classroom) { mapper.updateById(classroom); }
    public Classroom selectById(Integer id) { return mapper.selectById(id); }
    public List<Classroom> selectAll(Classroom classroom) { return mapper.selectAll(classroom); }
    public PageInfo<Classroom> selectPage(Classroom classroom, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Classroom> list = mapper.selectAll(classroom);
        return PageInfo.of(list);
    }
}
