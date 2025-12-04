<template>
  <div class="manager-container">
    <!--  头部  -->
    <div class="manager-header">
      <div class="manager-header-left">
        <img src="@/assets/imgs/jiaowuguanli.png" style="width: 25px;height: 25px;margin-right: 10px"/>
        <div style="font-size: 16px;color: white">XY选课系统</div>
      </div>

      <div class="manager-header-center">
        <el-breadcrumb separator-class="el-icon-arrow-right">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: $route.path }">{{ $route.meta.name }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div class="manager-header-right">
        <el-popover placement="bottom" width="300" trigger="click">
          <div slot="reference" class="notification-bell" style="margin-right: 20px; cursor: pointer; position: relative; display: flex; align-items: center">
            <i class="el-icon-bell" style="font-size: 20px; color: white"></i>
            <span v-if="unreadCount > 0" style="position: absolute; top: -8px; right: -8px; background: #F56C6C; color: white; border-radius: 10px; padding: 0 4px; font-size: 12px; height: 16px; line-height: 16px; min-width: 16px; text-align: center">{{ unreadCount }}</span>
          </div>
          <div class="notification-list" style="max-height: 300px; overflow-y: auto">
            <div v-if="notifications.length === 0" style="text-align: center; padding: 10px; color: #999">暂无通知</div>
            <div v-for="item in notifications" :key="item.id" style="padding: 10px; border-bottom: 1px solid #eee">
              <div style="font-weight: bold; margin-bottom: 4px; display: flex; justify-content: space-between">
                <span :style="{color: item.isRead ? '#999' : '#333'}">{{ item.title }}</span>
                <i class="el-icon-close" @click.stop="delNotification(item.id)" style="cursor:pointer; color: #ccc"></i>
              </div>
              <div style="color: #666; font-size: 13px; margin-bottom: 4px">{{ item.content }}</div>
              <div style="display: flex; justify-content: space-between; align-items: center">
                <span style="color: #999; font-size: 12px">{{ item.createdTime }}</span>
                <el-button v-if="!item.isRead" type="text" size="mini" @click="readNotification(item.id)">标为已读</el-button>
              </div>
            </div>
          </div>
        </el-popover>
        <el-dropdown placement="bottom">
          <div class="avatar">
            <img :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
            <div>{{ user.name ||  '管理员' }}</div>
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="goToPerson">个人信息</el-dropdown-item>
            <el-dropdown-item @click.native="$router.push('/password')">修改密码</el-dropdown-item>
            <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </div>

    <!--  主体  -->
    <div class="manager-main">
      <!--  侧边栏  -->
      <div class="manager-main-left">
        <el-menu  router style="border: none" :default-active="$route.path">
          <el-menu-item index="/home">
            <i class="el-icon-s-home" style="font-size: 20px; margin-right: 5px"></i>
            <span slot="title">系统首页</span>
          </el-menu-item>
         
          <el-submenu index="administration" v-if="this.user.role !== 'STUDENT'">
            <template slot="title">
              <i class="el-icon-office-building" style="font-size: 20px; margin-right: 5px"></i>
              <span>行政管理</span>
            </template>
            <el-menu-item index="/college">学院信息</el-menu-item>
            <el-menu-item index="/speciality">专业信息</el-menu-item>

            <el-menu-item index="/classes">班级信息</el-menu-item>
          </el-submenu>
             

            



       


           <el-submenu index="facility" v-if="this.user.role !== 'STUDENT'">
            <template slot="title">
              <i class="el-icon-location" style="font-size: 20px; margin-right: 5px"></i>
              <span>场地管理</span>
            </template>
            <el-menu-item index="/floor">楼层信息</el-menu-item>
            <el-menu-item index="/classroom">教室信息</el-menu-item>
          </el-submenu>

             <el-submenu index="user" v-if="this.user.role === 'ADMIN'">
            <template slot="title">
              <i class="el-icon-s-custom" style="font-size: 20px; margin-right: 5px"></i>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/admin">管理员信息</el-menu-item>
            <el-menu-item index="/teacher">教师信息</el-menu-item>
            <el-menu-item index="/student">学生信息</el-menu-item>
          </el-submenu>

          <el-submenu index="course" v-if="this.user.role !== 'STUDENT'">
            <template slot="title">
              <i class="el-icon-collection" style="font-size: 20px; margin-right: 5px"></i>
              <span>课程管理</span>
            </template>
            <el-menu-item index="/course">{{ user.role === 'TEACHER' ? '我的授课' : '课程信息' }}</el-menu-item>
            <el-menu-item v-if="this.user.role==='TEACHER'" index="/courseStatistics">课程统计</el-menu-item>
            <el-menu-item v-if="this.user.role==='ADMIN'" index="/courseAudit">课程审核</el-menu-item>
            <el-menu-item v-if="this.user.role==='ADMIN'" index="/scheduleConfig">排课配置</el-menu-item>
             <el-menu-item v-if="this.user.role==='TEACHER'" index="/schedule">我的课表</el-menu-item>
          </el-submenu>

          <el-menu-item v-if="this.user.role==='STUDENT'" index="/course">
             <i class="el-icon-search" style="font-size: 20px; margin-right: 5px"></i>
             <span slot="title">课程查询</span>
          </el-menu-item>
          <el-menu-item v-if="this.user.role==='STUDENT'" index="/schedule">
             <i class="el-icon-date" style="font-size: 20px; margin-right: 5px"></i>
             <span slot="title">我的课表</span>
          </el-menu-item>
         
          
         
          
          
          
        </el-menu>
      </div>

      <!--  数据表格  -->
      <div class="manager-main-right">
        <router-view @update:user="updateUser" />
      </div>
    </div>

  </div>
</template>

<script>
export default {
  name: "Manager",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      notifications: [],
      unreadCount: 0,
      timer: null
    }
  },
  created() {
    if (!this.user.id) {
      this.$router.push('/login')
    } else {
      this.loadNotifications()
      this.timer = setInterval(this.loadNotifications, 30000) // Poll every 30s
    }
  },
  beforeDestroy() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    loadNotifications() {
      if (!this.user.id) return
      this.$request.get('/notification/selectAll', { params: { userId: this.user.id, role: this.user.role } }).then(res => {
        this.notifications = res.data || []
        this.unreadCount = this.notifications.filter(n => !n.isRead).length
      })
    },
    readNotification(id) {
      this.$request.put('/notification/read/' + id).then(res => {
        if (res.code === '200') this.loadNotifications()
      })
    },
    delNotification(id) {
      this.$request.delete('/notification/delete/' + id).then(res => {
        if (res.code === '200') this.loadNotifications()
      })
    },
    updateUser() {
      this.user = JSON.parse(localStorage.getItem('user') || '{}')   // 重新获取下用户的最新信息
    },
    goToPerson() {
      if (this.user.role === 'ADMIN') {
        this.$router.push('/adminPerson')
      }
      if (this.user.role === 'TEACHER') {
        this.$router.push('/teacherPerson')
      }
      if (this.user.role === 'STUDENT') {
        this.$router.push('/studentPerson')
      }
    },
    logout() {
      localStorage.removeItem('user')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
@import "@/assets/css/manager.css";
</style>
