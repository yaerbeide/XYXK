<template>
  <div>
    <!-- Admin View -->
    <div v-if="user.role === 'ADMIN'">
      <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
        <el-radio-group v-model="activeTab" size="medium" fill="#409EFF">
          <el-radio-button label="overview"><i class="el-icon-s-data"></i> 概览大屏</el-radio-button>
          <el-radio-button label="course"><i class="el-icon-reading"></i> 课程透视</el-radio-button>
          <el-radio-button label="college"><i class="el-icon-school"></i> 院系分析</el-radio-button>
        </el-radio-group>
        <el-button type="text" icon="el-icon-refresh" @click="refreshAll">刷新数据</el-button>
      </div>

      <!-- Overview Tab -->
      <div v-if="activeTab === 'overview'" class="dashboard-container">
        <!-- Key Metrics -->
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-card blue-gradient">
              <div class="stat-icon"><i class="el-icon-s-flag"></i></div>
              <div class="stat-info">
                <div class="stat-label">全校选课完成率</div>
                <div class="stat-value">{{ overview.completionRate }}%</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card green-gradient">
              <div class="stat-icon"><i class="el-icon-circle-check"></i></div>
              <div class="stat-info">
                <div class="stat-label">热门课程数 (满额)</div>
                <div class="stat-value">{{ overview.fullCourseCount || '-' }}</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card orange-gradient">
              <div class="stat-icon"><i class="el-icon-warning-outline"></i></div>
              <div class="stat-info">
                <div class="stat-label">预警课程数 (退课>30%)</div>
                <div class="stat-value">{{ overview.warnCourseCount || '-' }}</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card purple-gradient">
              <div class="stat-icon"><i class="el-icon-user-solid"></i></div>
              <div class="stat-info">
                <div class="stat-label">总选课人次</div>
                <div class="stat-value">{{ overview.totalSelection || '-' }}</div>
              </div>
            </div>
          </el-col>
        </el-row>

        <!-- Charts -->
        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="14">
            <el-card shadow="hover" class="chart-card">
              <div slot="header" class="chart-header">
                <span><i class="el-icon-s-marketing"></i> 热门课程 Top 10 (满额率)</span>
              </div>
              <div id="chartFull" style="height: 350px"></div>
            </el-card>
          </el-col>
          <el-col :span="10">
            <el-card shadow="hover" class="chart-card">
              <div slot="header" class="chart-header">
                <span><i class="el-icon-pie-chart"></i> 选课状态分布</span>
              </div>
              <div id="chartStatus" style="height: 350px"></div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px">
           <el-col :span="24">
            <el-card shadow="hover" class="chart-card">
              <div slot="header" class="chart-header">
                <span style="color: #F56C6C"><i class="el-icon-warning"></i> 退课率预警 Top 10</span>
              </div>
              <div id="chartDrop" style="height: 300px"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- Course Tab -->
      <div v-if="activeTab === 'course'" class="dashboard-container">
        <el-row :gutter="20">
          <el-col :span="16">
             <el-card shadow="hover" class="chart-card">
              <div slot="header" class="chart-header">
                <span><i class="el-icon-scatter-plot"></i> 课程热度分布 (容量 vs 选课率)</span>
                <el-tag size="mini" type="info">点的大小代表退课率</el-tag>
              </div>
              <div id="chartCourseScatter" style="height: 450px"></div>
            </el-card>
          </el-col>
          <el-col :span="8">
             <el-card shadow="hover" class="chart-card">
              <div slot="header" class="chart-header">
                <span>课程类型占比</span>
              </div>
              <div id="chartCourseType" style="height: 450px"></div>
            </el-card>
          </el-col>
        </el-row>

        <div class="search-bar" style="margin-top: 20px">
          <span class="search-label">数据明细查询</span>
          <el-input placeholder="输入课程名称搜索" style="width: 250px" v-model="courseName" size="small" prefix-icon="el-icon-search" clearable @clear="loadCourseStats"></el-input>
          <el-button type="primary" size="small" style="margin-left: 10px" @click="loadCourseStats">查询</el-button>
          <el-button type="warning" plain size="small" icon="el-icon-download" @click="exportReport('COURSE')">导出报表</el-button>
        </div>
        
        <el-table :data="courseData" stripe border height="600" style="margin-top: 10px; border-radius: 4px; overflow: hidden;">
          <el-table-column prop="name" label="课程名称" min-width="150" fixed></el-table-column>
          <el-table-column prop="code" label="课程代码" width="120"></el-table-column>
          <el-table-column prop="type" label="类型" width="100">
            <template v-slot="scope"><el-tag size="mini" :type="scope.row.type==='必修'?'danger':'success'">{{scope.row.type}}</el-tag></template>
          </el-table-column>
          <el-table-column prop="selected" label="已选" width="100" sortable>
             <template v-slot="scope">
               <span style="font-weight: bold; color: #409EFF">{{ scope.row.selected }}</span>
             </template>
          </el-table-column>
          <el-table-column prop="max" label="容量" width="100"></el-table-column>
          <el-table-column prop="selectRate" label="选课率" width="180" sortable>
            <template v-slot="scope">
              <el-progress :percentage="scope.row.selectRate" :color="customColors"></el-progress>
            </template>
          </el-table-column>
          <el-table-column prop="drop" label="退课人数" width="100"></el-table-column>
          <el-table-column prop="dropRate" label="退课率" width="100" sortable>
            <template v-slot="scope">
              <span :style="{color: scope.row.dropRate > 30 ? 'red' : '#67C23A', fontWeight: 'bold'}">{{ scope.row.dropRate }}%</span>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- College Tab -->
      <div v-if="activeTab === 'college'" class="dashboard-container">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-card shadow="hover" class="chart-card">
              <div slot="header" class="chart-header">
                <span><i class="el-icon-data-analysis"></i> 院系综合指标对比</span>
              </div>
              <div id="chartCollegeBar" style="height: 400px"></div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-card shadow="never" :body-style="{ padding: '0' }" style="margin-top: 20px; border: none; border-radius: 8px; overflow: hidden;">
          <el-table 
            :data="collegeData" 
            stripe 
            height="600"
            :header-cell-style="{background:'#f5f7fa',color:'#606266',fontWeight:'600', fontSize: '14px'}"
            style="width: 100%">
            
            <!-- 展开行：专业详情 -->
            <el-table-column type="expand">
              <template v-slot="props">
                <div class="sub-table-container">
                  <div class="sub-title">
                    <i class="el-icon-s-grid" style="color: #409EFF; margin-right: 5px"></i> 
                    <span style="font-weight: 600; color: #303133">{{ props.row.name }} - 各专业数据洞察</span>
                  </div>
                  <el-table 
                    :data="props.row.specialities" 
                    size="small" 
                    :header-cell-style="{background:'#eef1f6',color:'#606266', fontWeight: 'bold'}"
                    style="width: 100%; border-radius: 4px; overflow: hidden;">
                    <el-table-column prop="name" label="专业名称" min-width="150">
                      <template v-slot="scope">
                        <span style="font-weight: 500; color: #303133">{{ scope.row.name }}</span>
                      </template>
                    </el-table-column>
                    <el-table-column prop="completionRate" label="选课完成率" min-width="200">
                      <template v-slot="scope">
                        <div style="display: flex; align-items: center;">
                          <el-progress :percentage="Number(scope.row.completionRate)" :stroke-width="8" :color="customColors" style="width: 120px; margin-right: 10px;" :show-text="false"></el-progress>
                          <span style="font-size: 13px; color: #606266; min-width: 40px">{{ scope.row.completionRate }}%</span>
                        </div>
                      </template>
                    </el-table-column>
                    <el-table-column prop="avgCredits" label="平均已选学分" width="140" align="center">
                      <template v-slot="scope">
                        <el-tag size="mini" effect="plain" type="info" style="font-weight: bold">{{ scope.row.avgCredits }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="fullRate" label="课程满额率" width="160" align="center">
                      <template v-slot="scope">
                        <span :style="{color: scope.row.fullRate > 80 ? '#E6A23C' : '#606266', fontWeight: scope.row.fullRate > 80 ? 'bold' : 'normal'}">{{ scope.row.fullRate }}%</span>
                      </template>
                    </el-table-column>
                    <el-table-column prop="warnRatio" label="预警课程占比" width="160" align="center">
                      <template v-slot="scope">
                        <el-tag size="mini" :type="scope.row.warnRatio > 0 ? 'danger' : 'success'" effect="light">
                          {{ scope.row.warnRatio }}%
                        </el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </template>
            </el-table-column>

            <!-- 主表列 -->
            <el-table-column prop="name" label="学院名称" min-width="180">
              <template v-slot="scope">
                <div style="display: flex; align-items: center;">
                  <div class="college-icon-box"><i class="el-icon-school"></i></div>
                  <span style="font-weight: 600; font-size: 15px; margin-left: 10px; color: #303133">{{ scope.row.name }}</span>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column label="规模概览" width="200">
              <template v-slot="scope">
                  <div style="display: flex; align-items: center; color: #606266; font-size: 13px;">
                    <span style="display: flex; align-items: center; margin-right: 15px"><i class="el-icon-user" style="margin-right: 4px"></i> {{ scope.row.studentCount }}</span>
                    <span style="display: flex; align-items: center"><i class="el-icon-reading" style="margin-right: 4px"></i> {{ scope.row.courseCount }}</span>
                  </div>
              </template>
            </el-table-column>

            <el-table-column label="课程构成" min-width="250">
              <template v-slot="scope">
                <div style="display: flex; flex-wrap: wrap; gap: 6px;">
                  <el-tooltip v-for="(count, type) in scope.row.courseTypeCount" :key="type" :content="type + ': ' + count + '门'" placement="top">
                    <el-tag size="mini" type="info" effect="plain" style="border: 1px solid #e4e7ed; background: #fff; color: #606266">
                      {{ type }} <span style="color: #409EFF; font-weight: bold; margin-left: 2px">{{ count }}</span>
                    </el-tag>
                  </el-tooltip>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column prop="completionRate" label="院系选课完成率" width="220">
                <template v-slot="scope">
                  <div style="padding-right: 20px">
                     <el-progress :percentage="Number(scope.row.completionRate)" :stroke-width="10" :color="customColors"></el-progress>
                  </div>
                </template>
            </el-table-column>
            
            <el-table-column label="预警指标" width="160" align="center">
                <template v-slot="scope">
                  <div v-if="scope.row.warnCourseCount > 0" style="color: #F56C6C; display: flex; align-items: center; justify-content: center; background: #fef0f0; padding: 4px 10px; border-radius: 12px; display: inline-flex">
                    <i class="el-icon-warning"></i>
                    <span style="font-weight: bold; margin: 0 4px">{{ scope.row.warnCourseCount }}</span>
                    <span style="font-size: 12px; opacity: 0.9"> ({{ scope.row.warnCourseRatio }}%)</span>
                  </div>
                  <div v-else style="color: #67C23A; display: flex; align-items: center; justify-content: center">
                    <i class="el-icon-circle-check" style="margin-right: 4px"></i> 正常
                  </div>
                </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </div>
    
    <!-- Other Roles View -->
    <div v-else>
      <el-card class="welcome-card">
        <div style="text-align: center; padding: 60px 20px; color: #666">
          <img src="@/assets/logo.png" style="width: 80px; margin-bottom: 20px; opacity: 0.8" v-if="false">
          <h1 style="font-size: 32px; color: #303133; margin-bottom: 10px">欢迎使用小云选课管理系统</h1>
          <p style="font-size: 16px; color: #909399">
            当前登录身份：<el-tag effect="dark" size="medium">{{ user.role === 'TEACHER' ? '教师' : '学生' }}</el-tag> 
            <span style="margin-left: 10px; font-weight: bold">{{ user.name }}</span>
          </p>
          <div style="margin-top: 40px; display: flex; justify-content: center; gap: 20px">
            <el-button type="primary" plain size="medium" icon="el-icon-reading" @click="$router.push('/course')">浏览课程</el-button>
            <el-button v-if="user.role==='STUDENT'" type="success" plain size="medium" icon="el-icon-date" @click="$router.push('/schedule')">我的课表</el-button>
            <el-button v-if="user.role==='TEACHER'" type="warning" plain size="medium" icon="el-icon-s-data" @click="$router.push('/courseStatistics')">课程统计</el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Home',
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      activeTab: 'overview',
      overview: {
        completionRate: 0,
        fullCourseCount: 0,
        warnCourseCount: 0,
        totalSelection: 0
      },
      courseName: '',
      courseData: [],
      collegeData: [],
      charts: [],
      customColors: [
        {color: '#f56c6c', percentage: 20},
        {color: '#e6a23c', percentage: 60},
        {color: '#67c23a', percentage: 100}
      ]
    }
  },
  mounted() {
    if (this.user.role === 'ADMIN') {
      this.refreshAll()
    }
  },
  watch: {
    activeTab(val) {
      if (this.user.role === 'ADMIN') {
        this.$nextTick(() => {
          this.initCharts()
        })
      }
    }
  },
  beforeDestroy() {
    this.charts.forEach(c => {
      if (c && !c.isDisposed()) {
        c.dispose()
      }
    })
    this.charts = []
  },
  methods: {
    refreshAll() {
      this.loadOverview()
      this.loadCourseStats()
      this.loadCollegeStats()
    },
    loadOverview() {
      this.$request.get('/statistics/overview').then(res => {
        if (res.code === '200') {
          this.overview = res.data || {}
          this.$nextTick(() => {
            this.initCharts()
          })
        }
      })
    },
    loadCourseStats() {
      this.$request.get('/statistics/course', { params: { name: this.courseName } }).then(res => {
        if (res.code === '200') {
          this.courseData = res.data || []
          this.$nextTick(() => { this.initCharts() })
        }
      })
    },
    loadCollegeStats() {
      this.$request.get('/statistics/college').then(res => {
        if (res.code === '200') {
          this.collegeData = res.data || []
          this.$nextTick(() => { this.initCharts() })
        }
      })
    },
    initCharts() {
      // Dispose old charts first to avoid conflicts or memory leaks
      this.charts.forEach(c => {
        if (c && !c.isDisposed()) {
          c.dispose()
        }
      })
      this.charts = []

      if (this.activeTab === 'overview') {
        this.initOverviewCharts()
      } else if (this.activeTab === 'course') {
        this.initCourseCharts()
      } else if (this.activeTab === 'college') {
        this.initCollegeCharts()
      }
    },
    initOverviewCharts() {
      if (!this.overview.topFull) return
      
      // 1. Top 10 Full
      const chartFullDom = document.getElementById('chartFull')
      if (chartFullDom) {
        const chart = echarts.init(chartFullDom)
        this.charts.push(chart)
        chart.setOption({
          tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
          grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
          xAxis: { type: 'category', data: this.overview.topFull.map(i => i.name), axisLabel: { interval: 0, rotate: 30, width: 100, overflow: 'truncate' } },
          yAxis: { type: 'value', name: '满额率(%)' },
          series: [{ 
            data: this.overview.topFull.map(i => i.fullRate), 
            type: 'bar', 
            barWidth: '40%',
            itemStyle: { 
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#83bff6' },
                { offset: 0.5, color: '#188df0' },
                { offset: 1, color: '#188df0' }
              ])
            } 
          }]
        })
      }

      // 2. Status Pie (Mock distribution based on top data)
      const chartStatusDom = document.getElementById('chartStatus')
      if (chartStatusDom) {
        const chart = echarts.init(chartStatusDom)
        this.charts.push(chart)
        chart.setOption({
          tooltip: { trigger: 'item' },
          legend: { top: '5%', left: 'center' },
          series: [{
            name: '选课概况',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
            label: { show: false, position: 'center' },
            emphasis: { label: { show: true, fontSize: '20', fontWeight: 'bold' } },
            data: [
              { value: this.overview.completionRate, name: '已完成选课' },
              { value: 100 - this.overview.completionRate, name: '未完成选课' },
            ]
          }]
        })
      }

      // 3. Drop Rate Top 10
      const chartDropDom = document.getElementById('chartDrop')
      if (chartDropDom) {
        const chart = echarts.init(chartDropDom)
        this.charts.push(chart)
        chart.setOption({
          tooltip: { trigger: 'axis' },
          grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
          xAxis: { type: 'category', data: this.overview.topDrop.map(i => i.name), axisLabel: { interval: 0, rotate: 30 } },
          yAxis: { type: 'value', name: '退课率(%)' },
          series: [{ 
            data: this.overview.topDrop.map(i => i.dropRate), 
            type: 'line', 
            smooth: true,
            areaStyle: { opacity: 0.3 },
            itemStyle: { color: '#F56C6C' } 
          }]
        })
      }
    },
    initCourseCharts() {
      // Scatter Chart: Capacity vs Select Rate
      const scatterDom = document.getElementById('chartCourseScatter')
      if (scatterDom && this.courseData.length) {
        const chart = echarts.init(scatterDom)
        this.charts.push(chart)
        // Data: [max, selectRate, dropRate, name, type]
        const data = this.courseData.map(c => [
          Number(c.max) || 0, 
          Number(c.selectRate) || 0, 
          Number(c.dropRate) || 0, 
          c.name || '未知', 
          c.type || '-'
        ])
        chart.setOption({
          tooltip: {
            formatter: function (obj) {
              var value = obj.value;
              // Check if value exists and has enough elements to avoid undefined error
              if (!value || value.length < 5) return '';
              return '<div style="border-bottom: 1px solid rgba(255,255,255,.3); font-size: 18px;padding-bottom: 7px;margin-bottom: 7px">'
                  + (value[3] || '-') + ' (' + (value[4] || '-') + ')'
                  + '</div>'
                  + '容量：' + (value[0] || 0) + '<br>'
                  + '选课率：' + (value[1] || 0) + '%<br>'
                  + '退课率：' + (value[2] || 0) + '%<br>';
            }
          },
          xAxis: { type: 'value', name: '课程容量', splitLine: { show: false } },
          yAxis: { type: 'value', name: '选课率(%)', splitLine: { show: false } },
          visualMap: [
            {
              left: 'right',
              top: '10%',
              dimension: 2, // Drop Rate size
              min: 0,
              max: 50,
              itemWidth: 30,
              itemHeight: 120,
              calculable: true,
              precision: 0.1,
              text: ['退课率高', '退课率低'],
              textGap: 30,
              inRange: {
                symbolSize: [10, 30], // size mapping
                colorLightness: [1, 0.5]
              },
              outOfRange: {
                symbolSize: [10, 30],
                color: ['rgba(255,255,255,.2)']
              },
              controller: {
                inRange: { color: ['#c23531'] },
                outOfRange: { color: ['#444'] }
              }
            }
          ],
          series: [{
            name: '课程分布',
            type: 'scatter',
            itemStyle: { opacity: 0.8, shadowBlur: 10, shadowOffsetX: 0, shadowOffsetY: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' },
            data: data
          }]
        })
      }

      // Type Pie
      const typeDom = document.getElementById('chartCourseType')
      if (typeDom && this.courseData.length) {
        const chart = echarts.init(typeDom)
        this.charts.push(chart)
        const typeMap = {}
        this.courseData.forEach(c => {
           const t = c.type || '其他'
           typeMap[t] = (typeMap[t] || 0) + 1
        })
        const data = Object.keys(typeMap).map(k => ({ name: k, value: typeMap[k] }))
        
        chart.setOption({
          tooltip: { trigger: 'item' },
          legend: { top: 'bottom' },
          series: [{
             name: '课程类型',
             type: 'pie',
             radius: [20, 100],
             center: ['50%', '50%'],
             roseType: 'area',
             itemStyle: { borderRadius: 8 },
             data: data
          }]
        })
      }
    },
    initCollegeCharts() {
      const barDom = document.getElementById('chartCollegeBar')
      if (barDom && this.collegeData.length) {
        // Dynamic height: min 400px, or 80px per college
        const dynamicHeight = Math.max(400, this.collegeData.length * 80)
        barDom.style.height = dynamicHeight + 'px'

        const chart = echarts.init(barDom)
        this.charts.push(chart)
        const names = this.collegeData.map(c => c.name || '未知')
        chart.setOption({
          tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
          legend: { 
            data: ['选课完成率', '课程满额率'],
            top: 'bottom',
            padding: [0, 0, 10, 0]
          },
          grid: { left: '3%', right: '10%', bottom: '10%', containLabel: true },
          xAxis: { type: 'value', max: 100 },
          yAxis: { 
            type: 'category', 
            data: names,
            axisLabel: { interval: 0 } // Ensure all names are shown
          },
          series: [
            {
              name: '选课完成率',
              type: 'bar',
              barGap: '20%', // Gap between bars in same category
              barCategoryGap: '40%', // Gap between categories (colleges)
              data: this.collegeData.map(c => Number(c.completionRate) || 0),
              itemStyle: { color: '#67C23A' },
              label: { show: true, position: 'right', formatter: '{c}%' }
            },
            {
              name: '课程满额率',
              type: 'bar',
              data: this.collegeData.map(c => Number(c.fullRate) || 0),
              itemStyle: { color: '#E6A23C' },
              label: { show: true, position: 'right', formatter: '{c}%' }
            }
          ]
        })
        chart.resize() // Ensure resize after height change
      }
    },
    exportReport(type) {
      window.open(this.$request.defaults.baseURL + '/statistics/export/' + type)
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 10px;
}
.stat-card {
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  color: #fff;
  margin-bottom: 10px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  transition: all 0.3s;
}
.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.2);
}
.blue-gradient { background: linear-gradient(135deg, #36D1DC 0%, #5B86E5 100%); }
.green-gradient { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
.orange-gradient { background: linear-gradient(135deg, #fce38a 0%, #f38181 100%); }
.purple-gradient { background: linear-gradient(135deg, #c33764 0%, #1d2671 100%); }

.stat-icon {
  font-size: 48px;
  opacity: 0.8;
  margin-right: 15px;
}
.stat-info {
  flex: 1;
}
.stat-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 5px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
}
.chart-card {
  border-radius: 8px;
  margin-bottom: 20px;
}
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  color: #303133;
}
.search-bar {
  display: flex;
  align-items: center;
  background: #f5f7fa;
  padding: 10px 15px;
  border-radius: 4px;
  margin-bottom: 10px;
}
.search-label {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  margin-right: 15px;
}
.welcome-card {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5 url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%239C92AC' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
}
.sub-table-container {
  padding: 20px;
  background-color: #fdfdfd;
  border-radius: 8px;
  box-shadow: inset 0 0 10px rgba(0,0,0,0.02);
}
.sub-title {
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  font-size: 14px;
}
.college-icon-box {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #e6f7ff 0%, #bae7ff 100%);
  color: #1890ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

::v-deep .el-table__body-wrapper {
  overscroll-behavior: contain;
}
</style>
