package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.entity.Account;
import com.example.entity.Course;
import com.example.exception.CustomException;
import com.example.mapper.CourseMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.annotation.PostConstruct;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class CourseService {
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private DataSource dataSource;

    @PostConstruct
    public void init() {
        ensureCourseColumns();
    }

    private void ensureCourseColumns() {
        try (Connection conn = dataSource.getConnection(); Statement st = conn.createStatement()) {
            st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS edit_pending TINYINT DEFAULT 0");
            st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS pending_start_time DATETIME NULL");
            st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS pending_end_time DATETIME NULL");
            st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS pending_place VARCHAR(255) NULL");
            st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS edit_reason VARCHAR(255) NULL");
        } catch (Exception ignored) {}
    }

    public void add(Course course) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"ADMIN".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅管理员可录入课程");
        }
        Course db = courseMapper.selectByCode(course.getCode());
        if (ObjectUtil.isNotNull(db)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        if (ObjectUtil.isEmpty(course.getStatus())) {
            course.setStatus("PUBLISHED");
        }
        if (ObjectUtil.isEmpty(course.getSelectedCount())) {
            course.setSelectedCount(0);
        }
        if (ObjectUtil.isNotEmpty(course.getStartTime())) { course.setStartTime(DateUtil.parse(DateUtil.format(course.getStartTime(), "yyyy-MM-dd HH:mm:ss"))); }
        if (ObjectUtil.isNotEmpty(course.getEndTime())) { course.setEndTime(DateUtil.parse(DateUtil.format(course.getEndTime(), "yyyy-MM-dd HH:mm:ss"))); }
        if (ObjectUtil.isNotEmpty(course.getStartTime()) || ObjectUtil.isNotEmpty(course.getEndTime())) {
            String st = course.getStartTime() == null ? "" : DateUtil.format(course.getStartTime(), "yyyy-MM-dd HH:mm:ss");
            String et = course.getEndTime() == null ? "" : DateUtil.format(course.getEndTime(), "yyyy-MM-dd HH:mm:ss");
            course.setTime((st + " ~ " + et).trim());
        }
        course.setCreatedBy(user.getId());
        course.setCreatedTime(new Date());
        courseMapper.insert(course);
    }

    public void deleteById(Integer id) {
        courseMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            courseMapper.deleteById(id);
        }
    }

    public void updateById(Course course) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        Course db = courseMapper.selectById(course.getId());
        if (ObjectUtil.isNull(db)) { throw new CustomException(ResultCodeEnum.PARAM_ERROR); }
        if ("ADMIN".equals(user.getRole())) {
            if (ObjectUtil.isEmpty(db.getCreatedBy()) || !user.getId().equals(db.getCreatedBy())) {
                throw new CustomException("403", "仅可编辑自己录入的课程");
            }
        } else if ("TEACHER".equals(user.getRole())) {
            if (ObjectUtil.isEmpty(db.getTeacherId()) || !user.getId().equals(db.getTeacherId())) {
                throw new CustomException("403", "仅可编辑本人授课课程");
            }
        } else {
            throw new CustomException("403", "无权限操作");
        }
        if (ObjectUtil.isNotEmpty(course.getStartTime())) { course.setStartTime(DateUtil.parse(DateUtil.format(course.getStartTime(), "yyyy-MM-dd HH:mm:ss"))); }
        if (ObjectUtil.isNotEmpty(course.getEndTime())) { course.setEndTime(DateUtil.parse(DateUtil.format(course.getEndTime(), "yyyy-MM-dd HH:mm:ss"))); }
        if (ObjectUtil.isNotEmpty(course.getStartTime()) || ObjectUtil.isNotEmpty(course.getEndTime())) {
            String st = course.getStartTime() == null ? "" : DateUtil.format(course.getStartTime(), "yyyy-MM-dd HH:mm:ss");
            String et = course.getEndTime() == null ? "" : DateUtil.format(course.getEndTime(), "yyyy-MM-dd HH:mm:ss");
            course.setTime((st + " ~ " + et).trim());
        }
        course.setUpdatedTime(new Date());
        courseMapper.updateById(course);
    }

    public Course selectById(Integer id) {
        Course c = courseMapper.selectById(id);
        if (c != null) { fillStartEndFromTime(c); }
        return c;
    }

    public List<Course> selectAll(Course course) {
        List<Course> list = courseMapper.selectAll(course);
        for (Course c : list) { fillStartEndFromTime(c); }
        return list;
    }

    public PageInfo<Course> selectPage(Course course, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Course> list = courseMapper.selectAll(course);
        for (Course c : list) { fillStartEndFromTime(c); }
        return PageInfo.of(list);
    }

    public void submitAudit(Integer id) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"TEACHER".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅教师可提交审核");
        }
        Course c = courseMapper.selectById(id);
        if (ObjectUtil.isNull(c)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        if (ObjectUtil.isEmpty(c.getTeacherId()) || !user.getId().equals(c.getTeacherId())) {
            throw new CustomException("403", "无权限操作，仅课程授课教师可提交审核");
        }
        // 教师提交审核仅用于详情修改，不涉及发布审核
        c.setAuditRemark(null);
        c.setUpdatedTime(new Date());
        c.setEditPending(1);
        courseMapper.updateById(c);
    }

    public void auditApprove(Integer id) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"ADMIN".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅管理员可审核通过");
        }
        Course c = courseMapper.selectById(id);
        if (ObjectUtil.isNull(c)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        if (ObjectUtil.equal(c.getEditPending(), 1)) {
            if (ObjectUtil.isNotEmpty(c.getIntroDraft())) { c.setIntro(c.getIntroDraft()); }
            if (ObjectUtil.isNotEmpty(c.getPrereqDraft())) { c.setPrereq(c.getPrereqDraft()); }
            if (ObjectUtil.isNotEmpty(c.getPendingStartTime())) { c.setStartTime(DateUtil.parse(DateUtil.format(c.getPendingStartTime(), "yyyy-MM-dd HH:mm:ss"))); }
            if (ObjectUtil.isNotEmpty(c.getPendingEndTime())) { c.setEndTime(DateUtil.parse(DateUtil.format(c.getPendingEndTime(), "yyyy-MM-dd HH:mm:ss"))); }
            if (ObjectUtil.isNotEmpty(c.getPendingStartTime()) || ObjectUtil.isNotEmpty(c.getPendingEndTime())) {
                String st = c.getStartTime() == null ? "" : DateUtil.format(c.getStartTime(), "yyyy-MM-dd HH:mm:ss");
                String et = c.getEndTime() == null ? "" : DateUtil.format(c.getEndTime(), "yyyy-MM-dd HH:mm:ss");
                c.setTime((st + " ~ " + et).trim());
            }
            if (ObjectUtil.isNotEmpty(c.getPendingPlace())) { c.setPlace(c.getPendingPlace()); }
            c.setPendingStartTime(null);
            c.setPendingEndTime(null);
            c.setPendingPlace(null);
            c.setEditReason(null);
            c.setEditPending(0);
            c.setAuditRemark(null);
            c.setUpdatedTime(new Date());
        } else {
            c.setStatus("PUBLISHED");
            c.setAuditRemark(null);
        }
        courseMapper.updateById(c);
    }

    public void auditReject(Integer id, String remark) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"ADMIN".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅管理员可驳回");
        }
        Course c = courseMapper.selectById(id);
        if (ObjectUtil.isNull(c)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        if (ObjectUtil.equal(c.getEditPending(), 1)) {
            c.setEditPending(0);
            c.setAuditRemark(remark);
            c.setPendingStartTime(null);
            c.setPendingEndTime(null);
            c.setPendingPlace(null);
            c.setEditReason(null);
            c.setUpdatedTime(new Date());
        }
        courseMapper.updateById(c);
    }

    public void end(Integer id) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"ADMIN".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅管理员可结束课程");
        }
        Course c = courseMapper.selectById(id);
        if (ObjectUtil.isNull(c)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        c.setStatus("ENDED");
        courseMapper.updateById(c);
    }

    public void teacherSubmitChange(Course course) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"TEACHER".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅教师可提交变更");
        }
        Course db = courseMapper.selectById(course.getId());
        if (ObjectUtil.isNull(db)) { throw new CustomException(ResultCodeEnum.PARAM_ERROR); }
        if (ObjectUtil.isEmpty(db.getTeacherId()) || !user.getId().equals(db.getTeacherId())) {
            throw new CustomException("403", "仅可提交本人授课课程的变更");
        }
        if (ObjectUtil.isNotEmpty(course.getPendingStartTime())) { db.setPendingStartTime(DateUtil.parse(DateUtil.format(course.getPendingStartTime(), "yyyy-MM-dd HH:mm:ss"))); }
        if (ObjectUtil.isNotEmpty(course.getPendingEndTime())) { db.setPendingEndTime(DateUtil.parse(DateUtil.format(course.getPendingEndTime(), "yyyy-MM-dd HH:mm:ss"))); }
        db.setPendingPlace(course.getPendingPlace());
        db.setEditReason(course.getEditReason());
        db.setEditPending(1);
        db.setAuditRemark(null);
        db.setUpdatedTime(new Date());
        courseMapper.updateById(db);
    }

    public void teacherUpdateDetail(Course course) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"TEACHER".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅教师可编辑课程详情");
        }
        Course db = courseMapper.selectById(course.getId());
        if (ObjectUtil.isNull(db)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        if (ObjectUtil.isEmpty(db.getTeacherId()) || !user.getId().equals(db.getTeacherId())) {
            throw new CustomException("403", "无权限操作，仅课程授课教师可编辑详情");
        }
        db.setIntro(course.getIntro());
        db.setPrereq(course.getPrereq());
        courseMapper.updateById(db);
    }

    public void teacherSaveDraft(Course course) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"TEACHER".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅教师可保存草稿");
        }
        Course db = courseMapper.selectById(course.getId());
        if (ObjectUtil.isNull(db)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        if (ObjectUtil.isEmpty(db.getTeacherId()) || !user.getId().equals(db.getTeacherId())) {
            throw new CustomException("403", "无权限操作，仅课程授课教师可保存草稿");
        }
        db.setIntroDraft(course.getIntroDraft());
        db.setPrereqDraft(course.getPrereqDraft());
        db.setUpdatedTime(new Date());
        courseMapper.updateById(db);
    }

    public void teacherSubmitDetail(Integer id) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!"TEACHER".equals(user.getRole())) {
            throw new CustomException("403", "无权限操作，仅教师可提交修改");
        }
        Course db = courseMapper.selectById(id);
        if (ObjectUtil.isNull(db)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        if (ObjectUtil.isEmpty(db.getTeacherId()) || !user.getId().equals(db.getTeacherId())) {
            throw new CustomException("403", "无权限操作，仅课程授课教师可提交修改");
        }
        db.setEditPending(1);
        db.setAuditRemark(null);
        db.setUpdatedTime(new Date());
        courseMapper.updateById(db);
    }

    public String export(Course course) {
        List<Course> list = courseMapper.selectAll(course);
        for (Course c : list) { fillStartEndFromTime(c); }

        List<java.util.Map<String, Object>> rows = new ArrayList<>();
        for (Course c : list) {
            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("课程代码", c.getCode());
            row.put("课程名称", c.getName());
            row.put("学分", c.getCredit());
            row.put("学时", c.getHours());
            row.put("课程类型", c.getType());
            row.put("考核方式", c.getAssessment());
            row.put("所属院系", c.getCollegeName());
            row.put("简介", c.getIntro());
            row.put("先修课程", c.getPrereq());
            row.put("开始时间", c.getStartTime() != null ? DateUtil.format(c.getStartTime(), "yyyy-MM-dd HH:mm:ss") : "");
            row.put("结束时间", c.getEndTime() != null ? DateUtil.format(c.getEndTime(), "yyyy-MM-dd HH:mm:ss") : "");
            row.put("上课地点", c.getPlace());
            row.put("最大人数", c.getMaxEnroll());
            row.put("授课教师", c.getTeacherName());
            row.put("状态", c.getStatus());
            rows.add(row);
        }

        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.write(rows, true);

        String fileName = "course_export_" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        String path = System.getProperty("user.dir") + "/files/" + fileName;
        File dir = new File(System.getProperty("user.dir") + "/files/");
        if (!dir.exists()) dir.mkdirs();
        writer.flush(new File(path));
        writer.close();
        String http = "http://" + "localhost" + ":" + "9090" + "/files/";
        return http + fileName;
    }

    public void importExcel(MultipartFile file) {
        try {
            InputStream in = file.getInputStream();
            ExcelReader reader = ExcelUtil.getReader(in);
            List<List<Object>> rows = reader.read(1);
            List<Course> list = new ArrayList<>();
            for (List<Object> row : rows) {
                Course c = new Course();
                c.setCode(row.get(0) == null ? null : row.get(0).toString());
                c.setName(row.get(1) == null ? null : row.get(1).toString());
                c.setCredit(row.get(2) == null ? null : Integer.valueOf(row.get(2).toString()));
                c.setHours(row.get(3) == null ? null : Integer.valueOf(row.get(3).toString()));
                c.setType(row.get(4) == null ? null : row.get(4).toString());
                c.setAssessment(row.get(5) == null ? null : row.get(5).toString());
                c.setCollegeId(row.get(6) == null ? null : Integer.valueOf(row.get(6).toString()));
                c.setIntro(row.get(7) == null ? null : row.get(7).toString());
                c.setPrereq(row.get(8) == null ? null : row.get(8).toString());
                c.setStartTime(row.get(9) == null ? null : DateUtil.parse(row.get(9).toString()));
                c.setEndTime(row.get(10) == null ? null : DateUtil.parse(row.get(10).toString()));
                c.setPlace(row.get(11) == null ? null : row.get(11).toString());
                c.setMaxEnroll(row.get(12) == null ? null : Integer.valueOf(row.get(12).toString()));
                c.setTeacherId(row.get(13) == null ? null : Integer.valueOf(row.get(13).toString()));
                c.setStatus("DRAFT");
                list.add(c);
            }
            for (Course c : list) {
                if (ObjectUtil.isNotEmpty(c.getStartTime())) { c.setStartTime(DateUtil.parse(DateUtil.format(c.getStartTime(), "yyyy-MM-dd HH:mm:ss"))); }
                if (ObjectUtil.isNotEmpty(c.getEndTime())) { c.setEndTime(DateUtil.parse(DateUtil.format(c.getEndTime(), "yyyy-MM-dd HH:mm:ss"))); }
                if (ObjectUtil.isNotEmpty(c.getStartTime()) || ObjectUtil.isNotEmpty(c.getEndTime())) {
                    String st = c.getStartTime() == null ? "" : DateUtil.format(c.getStartTime(), "yyyy-MM-dd HH:mm:ss");
                    String et = c.getEndTime() == null ? "" : DateUtil.format(c.getEndTime(), "yyyy-MM-dd HH:mm:ss");
                    c.setTime((st + " ~ " + et).trim());
                }
                add(c);
            }
        } catch (Exception e) {
            throw new CustomException(ResultCodeEnum.SYSTEM_ERROR);
        }
    }

    private void fillStartEndFromTime(Course c) {
        String t = c.getTime();
        if (ObjectUtil.isEmpty(t)) return;
        String[] parts = t.split("~");
        if (parts.length >= 1) {
            String st = parts[0].trim();
            if (st.length() > 0) {
                try { c.setStartTime(DateUtil.parse(st)); } catch (Exception ignored) {}
            }
        }
        if (parts.length >= 2) {
            String et = parts[1].trim();
            if (et.length() > 0) {
                try { c.setEndTime(DateUtil.parse(et)); } catch (Exception ignored) {}
            }
        }
    }
}
