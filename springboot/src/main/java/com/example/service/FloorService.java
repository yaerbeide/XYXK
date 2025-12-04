package com.example.service;

import com.example.entity.Floor;
import com.example.mapper.FloorMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class FloorService {
    @Resource
    private FloorMapper mapper;

    public void add(Floor floor) { mapper.insert(floor); }
    public void deleteById(Integer id) { mapper.deleteById(id); }
    public void deleteBatch(java.util.List<Integer> ids) { for (Integer id : ids) { mapper.deleteById(id); } }
    public void updateById(Floor floor) { mapper.updateById(floor); }
    public Floor selectById(Integer id) { return mapper.selectById(id); }
    public List<Floor> selectAll(Floor floor) { return mapper.selectAll(floor); }
    public PageInfo<Floor> selectPage(Floor floor, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Floor> list = mapper.selectAll(floor);
        return PageInfo.of(list);
    }
}
