package com.example.job;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Course;
import com.example.service.CourseService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Component
public class CourseStatusJob {
    @Resource
    private CourseService courseService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void refreshStatuses() {
        List<Course> list = courseService.selectAll(new Course());
        Date now = new Date();
        for (Course c : list) {
            Date start = c.getStartTime();
            Date end = c.getEndTime();
            String status = c.getStatus();
            boolean changed = false;
            if (ObjectUtil.isNotNull(end) && now.after(end)) {
                if (!"ENDED".equals(status)) { c.setStatus("ENDED"); changed = true; }
            } else if (ObjectUtil.isNotNull(start) && !now.before(start)) {
                if (!"PUBLISHED".equals(status)) { c.setStatus("PUBLISHED"); c.setAuditRemark(null); changed = true; }
            }
            if (changed) { c.setUpdatedTime(now); courseService.updateById(c); }
        }
    }
}
