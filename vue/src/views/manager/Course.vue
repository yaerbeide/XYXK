<template>
  <div>
    <div class="search">
      <el-input placeholder="课程名称" style="width: 200px" v-model="name"></el-input>
      <el-input placeholder="课程代码" style="width: 200px;margin-left:10px" v-model="code"></el-input>
      <el-select placeholder="课程类型" style="width: 200px;margin-left:10px" v-model="type" clearable>
        <el-option v-for="i in types" :key="i" :label="i" :value="i" />
      </el-select>
      <el-select placeholder="院系" style="width: 200px;margin-left:10px" v-model="collegeId" clearable>
        <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select placeholder="教师" style="width: 200px;margin-left:10px" v-model="teacherId" clearable>
        <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
      </el-select>
     
      <!-- <el-tag type="info" style="margin-left:10px">当前阶段：{{ phaseLabel(currentPhase) }}</el-tag> -->
    </div>
    <div class="search" style="margin-top: 6px;">
    <el-date-picker v-model="timeRange" type="datetimerange" value-format="yyyy-MM-dd HH:mm:ss" start-placeholder="开始时间" end-placeholder="结束时间" range-separator="至" style="width: 420px;margin-left:10px" />
      
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="reset">重置</el-button>
      <el-radio-group v-model="viewMode" size="small" style="margin-left: 10px">
        <el-radio-button label="card">卡片</el-radio-button>
        <el-radio-button label="table">表格</el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="operation">
      <el-button v-if="isAdmin" type="primary" plain @click="handleAdd">新增</el-button>
      <el-button v-if="isAdmin" type="danger" plain @click="delBatch">批量删除</el-button>
      <el-button v-if="isAdmin" type="primary" plain @click="exportExcel">导出Excel</el-button>
      <el-button v-if="isStudent" type="primary" plain style="margin-left: 10px" @click="openRecordsDialog">选课记录</el-button>
    </div>
    <div v-if="viewMode==='table'" class="table" @wheel.prevent @touchmove.prevent>
      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="序号" width="80" align="center" sortable></el-table-column>
        <el-table-column prop="code" label="课程代码"></el-table-column>
        <el-table-column prop="name" label="课程名称"></el-table-column>
        <el-table-column prop="credit" label="学分"></el-table-column>
        <el-table-column prop="hours" label="学时"></el-table-column>
        <el-table-column prop="type" label="类型">
          <template v-slot="scope"><el-tag :type="typeTagType(scope.row.type)">{{ scope.row.type }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="assessment" label="考核方式"></el-table-column>
        <el-table-column prop="collegeName" label="院系"></el-table-column>
        <el-table-column prop="teacherName" label="教师"></el-table-column>
        <el-table-column prop="startTime" label="开始时间">
          <template v-slot="scope">{{ fmtDate(scope.row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间">
          <template v-slot="scope">{{ fmtDate(scope.row.endTime) }}</template>
        </el-table-column>
        <!-- <el-table-column prop="place" label="上课地点"></el-table-column> -->
        <el-table-column prop="selectedCount" label="已选"></el-table-column>
        <el-table-column prop="maxEnroll" label="容量(最大人数)"></el-table-column>
        <el-table-column label="排课状态" width="100">
          <template v-slot="scope"><el-tag :type="scheduleTagType(scope.row.id)">{{ scheduleLabel(scope.row.id) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template v-slot="scope"><el-tag :type="statusTagType(effectiveStatus(scope.row))">{{ statusLabel(effectiveStatus(scope.row)) }}</el-tag></template>
        </el-table-column>
        <el-table-column v-if="isTeacher" label="审核状态">
          <template v-slot="scope"><el-tag :type="auditTagType(scope.row)">{{ auditLabel(scope.row) }}</el-tag></template>
        </el-table-column>
        <el-table-column v-if="isTeacher" prop="auditRemark" label="审核备注"></el-table-column>
        <el-table-column label="操作" width="290" align="center" class-name="actions-col">
          <template v-slot="scope">
            <el-button v-if="!isStudent" size="mini" plain @click="openDetail(scope.row)">详情</el-button>
            
            <el-button v-if="isTeacher" size="mini" type="primary" plain @click="openEditDetail(scope.row)" :disabled="scope.row.editPending === 1">排课修改</el-button>
            <el-button v-if="isStudent" size="mini" type="success" plain @click="openDetailForEnroll(scope.row)">选课</el-button>
            <el-button v-if="isAdmin" size="mini" type="primary" plain @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="isAdmin" size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
            <!-- <el-button v-if="isAdmin && scope.row.status==='PUBLISHED'" size="mini" plain @click="end(scope.row)">结束</el-button> -->
            
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum" :page-sizes="[5,10,20]" :page-size="pageSize" layout="total, prev, pager, next" :total="total"></el-pagination>
      </div>
    </div>

    <div v-else class="cards">
      <el-row :gutter="16">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in tableData" :key="item.id">
          <el-card shadow="hover" class="course-card">
            <div class="card-header">
              <div class="title">{{ item.name }}</div>
            <div class="tags">
              <el-tag :type="typeTagType(item.type)" size="mini">{{ item.type }}</el-tag>
              <el-tag :type="statusTagType(effectiveStatus(item))" size="mini" style="margin-left:4px">{{ statusLabel(effectiveStatus(item)) }}</el-tag>
              <el-tag :type="scheduleTagType(item.id)" size="mini" style="margin-left:4px">{{ scheduleLabel(item.id) }}</el-tag>
            </div>
            </div>
            <div class="subtitle">{{ item.code }}</div>
            <div class="meta">
              <div class="meta-line"><i class="el-icon-user"></i><span>{{ item.teacherName || '-' }}</span></div>
              <div class="meta-line"><i class="el-icon-time"></i><span>开始：{{ fmtDate(item.startTime) || '-' }}</span></div>
              <div class="meta-line"><i class="el-icon-time"></i><span>结束：{{ fmtDate(item.endTime) || '-' }}</span></div>
              <!-- <div class="meta-line"><i class="el-icon-location-outline"></i><span>{{ item.place || '-' }}</span></div> -->
            </div>
            <div class="stats">
              <div class="stat"><span>学分</span><b>{{ item.credit || 0 }}</b></div>
              <div class="stat"><span>学时</span><b>{{ item.hours || 0 }}</b></div>
              <div class="stat"><span>容量</span><b>{{ item.maxEnroll || 0 }}</b></div>
            </div>
            <el-progress :percentage="capacityPercent(item)" :stroke-width="16" :text-inside="true"></el-progress>
            <div class="actions">
              <el-button v-if="!isStudent" size="mini" type="primary" plain @click="openDetail(item)">详情</el-button>
              <el-button v-if="isTeacher" size="mini" type="primary" plain @click="openEditDetail(item)" :disabled="item.editPending === 1">排课修改</el-button>
              <el-button v-if="isStudent" size="mini" type="success" plain @click="openDetailForEnroll(item)">选课</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <div class="pagination">
        <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum" :page-sizes="[8,16,24]" :page-size="pageSize" layout="total, prev, pager, next" :total="total"></el-pagination>
      </div>
    </div>
    <el-dialog title="选课记录" :visible.sync="recordsDialogVisible" width="70%" :close-on-click-modal="false" destroy-on-close>
      <el-table :data="mySelections" stripe>
        <el-table-column prop="id" label="序号" width="80" align="center"></el-table-column>
        <el-table-column prop="code" label="课程代码"></el-table-column>
        <el-table-column prop="name" label="课程名称"></el-table-column>
        <el-table-column prop="credit" label="学分" width="80"></el-table-column>
        <el-table-column prop="hours" label="学时" width="100"></el-table-column>
        <el-table-column prop="type" label="类型">
          <template v-slot="scope"><el-tag :type="typeTagType(scope.row.type)">{{ scope.row.type }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="assessment" label="考核方式"></el-table-column>
        <el-table-column prop="collegeName" label="院系"></el-table-column>
        <el-table-column prop="teacherName" label="教师"></el-table-column>
        <el-table-column prop="selectedCount" label="已选" width="100"></el-table-column>
        <el-table-column prop="maxEnroll" label="容量" width="120"></el-table-column>
        <el-table-column label="选择时间" width="160">
          <template v-slot="scope">{{ fmtDate(scope.row.createdTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center" class-name="actions-col">
          <template v-slot="scope">
            <el-button size="mini" type="danger" plain @click="cancelSelection(scope.row)">退课</el-button>
            <el-button size="mini" plain @click="deleteSelection(scope.row)">删除记录</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button @click="recordsDialogVisible=false">关 闭</el-button>
      </div>
    </el-dialog>
    <el-dialog title="课程" :visible.sync="fromVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="form" label-width="120px" style="padding-right: 50px" :rules="rules" ref="formRef">
        <el-form-item label="课程代码" prop="code"><el-input v-model="form.code"></el-input></el-form-item>
        <el-form-item label="课程名称" prop="name"><el-input v-model="form.name"></el-input></el-form-item>
        <el-form-item label="学分"><el-input v-model.number="form.credit"></el-input></el-form-item>
        <el-form-item label="学时"><el-input v-model.number="form.hours"></el-input></el-form-item>
        <el-form-item label="课程类型"><el-select v-model="form.type" style="width:100%" placeholder="请选择"><el-option v-for="i in types" :key="i" :label="i" :value="i"/></el-select></el-form-item>
        <el-form-item label="考核方式"><el-select v-model="form.assessment" style="width:100%" placeholder="请选择"><el-option v-for="a in assessments" :key="a" :label="a" :value="a"/></el-select></el-form-item>
        <el-form-item label="所属院系"><el-select v-model="form.collegeId" style="width:100%"><el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id"/></el-select></el-form-item>
        <el-form-item label="先修课程"><el-input v-model="form.prereq"></el-input></el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" format="yyyy-MM-dd HH:mm" placeholder="选择开始时间" style="width:100%"/></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" format="yyyy-MM-dd HH:mm" placeholder="选择结束时间" style="width:100%"/></el-form-item>
        <el-form-item label="最大人数"><el-input v-model.number="form.maxEnroll"></el-input></el-form-item>
        <el-form-item v-if="isAdmin" label="授课教师"><el-select v-model="form.teacherId" style="width:100%"><el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id"/></el-select></el-form-item>
        <el-form-item label="课程简介"><el-input type="textarea" v-model="form.intro" :rows="4"></el-input></el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible=false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>
    <el-dialog title="编辑详情" :visible.sync="detailVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="detailForm" label-width="120px" style="padding-right: 50px">
        <el-form-item label="课程简介"><el-input type="textarea" v-model="detailForm.intro" :rows="6"></el-input></el-form-item>
        <el-form-item label="先修课程"><el-input v-model="detailForm.prereq"></el-input></el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailVisible=false">取 消</el-button>
        <el-button type="primary" @click="saveDetail">确 定</el-button>
      </div>
    </el-dialog>
    <el-drawer title="课程详情" :visible.sync="detailDrawerVisible" size="50%" :with-header="true">
      <div class="detail">
        <div class="detail-head">
          <div class="detail-title">{{ detailCourse.name }} <span class="detail-code">{{ detailCourse.code }}</span></div>
          <div class="detail-tags">
            <el-tag :type="typeTagType(detailCourse.type)" size="small">{{ detailCourse.type }}</el-tag>
            <el-tag :type="statusTagType(effectiveStatus(detailCourse))" size="small" style="margin-left:6px">{{ statusLabel(effectiveStatus(detailCourse)) }}</el-tag>
          </div>
        </div>
        <el-row :gutter="16" style="margin-top:10px">
          <el-col :span="12">
            <div class="kv"><span>教师</span><b>{{ detailCourse.teacherName || '-' }}</b></div>
            <div class="kv"><span>院系</span><b>{{ detailCourse.collegeName || '-' }}</b></div>
            <div class="kv"><span>考核</span><b>{{ detailCourse.assessment || '-' }}</b></div>
            <div class="kv"><span>先修</span><b>{{ detailCourse.prereq || '-' }}</b></div>
          </el-col>
          <el-col :span="12">
            <div class="kv"><span>学分</span><b>{{ detailCourse.credit || 0 }}</b></div>
            <div class="kv"><span>学时</span><b>{{ detailCourse.hours || 0 }}</b></div>
            <div class="kv"><span>开始时间</span><b>{{ fmtDate(detailCourse.startTime) || '-' }}</b></div>
            <div class="kv"><span>结束时间</span><b>{{ fmtDate(detailCourse.endTime) || '-' }}</b></div>
            <!-- <div class="kv"><span>地点</span><b>{{ detailCourse.place || '-' }}</b></div> -->
          </el-col>
        </el-row>
        <div style="margin:12px 0">
          <el-progress :percentage="capacityPercent(detailCourse)" :stroke-width="16" :text-inside="true"></el-progress>
        </div>
        <div class="detail-section">
          <div class="section-title">课程简介</div>
          <div class="section-content">{{ detailCourse.intro || '暂无' }}</div>
        </div>
        <div class="detail-section">
          <div class="section-title">排课信息</div>
          <div v-if="detailSchedules && detailSchedules.length">
            <el-table :data="detailSchedules" size="mini" border style="width: 100%">
              <el-table-column label="星期" width="100"><template v-slot="scope">{{ detailDayLabel(scope.row.dayOfWeek) }}</template></el-table-column>
              <el-table-column label="周次" width="140"><template v-slot="scope">{{ scope.row.weekFrom }}-{{ scope.row.weekTo }}</template></el-table-column>
              <el-table-column label="节次" width="140"><template v-slot="scope">{{ detailPeriodLabel(scope.row.periodFrom, scope.row.periodTo) }}</template></el-table-column>
              <el-table-column label="教室"><template v-slot="scope">{{ classroomName(scope.row.classroomId) }}</template></el-table-column>
            </el-table>
          </div>
          <div v-else>
            <el-empty description="暂无排课信息" />
          </div>
        </div>
        <div class="detail-actions" v-if="isStudent" style="margin-top:10px; display:flex; justify-content:flex-end">
          <el-button type="success" @click="confirmEnroll">确认选课</el-button>
        </div>
      </div>
    </el-drawer>
    <el-dialog title="课程时间调整申请" :visible.sync="editDetailVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="editDetailForm" label-width="120px" style="padding-right: 50px">
        <!-- <el-form-item label="课程简介"><el-input type="textarea" v-model="editDetailForm.introDraft" :rows="6"></el-input></el-form-item>
        <el-form-item label="先修课程"><el-input v-model="editDetailForm.prereqDraft"></el-input></el-form-item> -->
        <el-form-item label="开始时间"><el-date-picker v-model="editDetailForm.pendingStartTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="选择开始时间" style="width:100%"/></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="editDetailForm.pendingEndTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="选择结束时间" style="width:100%"/></el-form-item>
        <!-- <el-form-item label="上课地点"><el-input v-model="editDetailForm.pendingPlace" placeholder="输入地点"></el-input></el-form-item> -->
        <el-form-item label="修改理由"><el-input type="textarea" v-model="editDetailForm.editReason" :rows="3" placeholder="填写修改理由"></el-input></el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="editDetailVisible=false">取 消</el-button>
        <el-button type="primary" @click="submitChange">提交修改</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "Course",
      data() {
        return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      name: null,
      code: null,
      type: null,
      collegeId: null,
      teacherName: null,
      time: null,
      types: ['必修', '选修'],
      assessments: ['线上', '线下'],
      colleges: [],
      teachers: [],
      fromVisible: false,
      form: {},
      rules: { code: [{required: true, message: '请输入课程代码', trigger: 'blur'}], name: [{required: true, message: '请输入课程名称', trigger: 'blur'}] },
      ids: [],
      detailVisible: false,
      detailForm: {},
      viewMode: 'table',
      teacherId: null,
      timeRange: null,
      detailDrawerVisible: false,
      detailCourse: {},
      detailSchedules: [],
      classroomDisplayMap: {},
      recordsDialogVisible: false,
      mySelections: [],
      
      refreshTimer: null,
      scheduleStatusMap: {},
      editDetailVisible: false,
      editDetailForm: {}
    }
  },
  computed: {
    isAdmin() { return this.user.role === 'ADMIN' },
    isTeacher() { return this.user.role === 'TEACHER' },
    isStudent() { return this.user.role === 'STUDENT' }
  },
  created() {
    if (this.isTeacher) {
      this.teacherId = this.user.id
    }
    this.load(1)
    this.loadColleges()
    this.loadTeachers()
    
    
    this.startAutoRefresh()
    this.loadScheduleStatus()
  },
  beforeDestroy() {
    if (this.refreshTimer) { clearInterval(this.refreshTimer); this.refreshTimer = null }
  },
  methods: {
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/course/selectPage', { params: { pageNum: this.pageNum, pageSize: this.pageSize, name: this.name, code: this.code, type: this.type, collegeId: this.collegeId, teacherId: this.teacherId, startTimeFrom: this.timeRange && this.timeRange[0], startTimeTo: this.timeRange && this.timeRange[1] } }).then(res => { this.tableData = res.data?.list; this.total = res.data?.total })
      this.loadScheduleStatus()
    },
    loadColleges() {
      this.$request.get('/college/selectAll').then(res => { this.colleges = res.data || [] })
    },
    loadTeachers() {
      this.$request.get('/teacher/selectAll').then(res => { this.teachers = res.data || [] })
    },
    
    
    reset() { this.name = null; this.code = null; this.type = null; this.collegeId = null; this.teacherId = null; this.timeRange = null; this.load(1) },
    handleAdd() { this.form = {}; this.fromVisible = true },
    handleEdit(row) { this.form = JSON.parse(JSON.stringify(row)); this.fromVisible = true },
    save() {
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          
          this.$request({ url: this.form.id ? '/course/update' : '/course/add', method: this.form.id ? 'PUT' : 'POST', data: this.form }).then(res => { if (res.code === '200') { this.$message.success('保存成功'); this.load(1); this.fromVisible = false } else { this.$message.error(res.msg) } })
        }
      })
    },
    del(id) { this.$confirm('您确定删除吗？', '确认删除', {type: 'warning'}).then(() => { this.$request.delete('/course/delete/' + id).then(res => { if (res.code === '200') { this.$message.success('操作成功'); this.load(1) } else { this.$message.error(res.msg) } }) }) },
    handleSelectionChange(rows) { this.ids = rows.map(v => v.id) },
    delBatch() { if (!this.ids.length) { this.$message.warning('请选择数据'); return } this.$confirm('您确定批量删除这些数据吗？', '确认删除', {type: 'warning'}).then(() => { this.$request.delete('/course/delete/batch', { data: this.ids }).then(res => { if (res.code === '200') { this.$message.success('操作成功'); this.load(1) } else { this.$message.error(res.msg) } }) }) },
    handleCurrentChange(pageNum) { this.load(pageNum) },
    submitAudit(row) { this.$request.put('/course/submitAudit/' + row.id).then(res => { if (res.code === '200') { this.$message.success('已提交审核'); this.load(1) } else { this.$message.error(res.msg) } }) },
    end(row) { this.$request.put('/course/end/' + row.id).then(res => { if (res.code === '200') { this.$message.success('已结束'); this.load(1) } else { this.$message.error(res.msg) } }) },
    onImportSuccess() { this.$message.success('导入成功'); this.load(1) },
    exportExcel() { this.$request.get('/course/export', { params: { name: this.name, code: this.code, type: this.type, collegeId: this.collegeId, startTimeFrom: this.timeRange && this.timeRange[0], startTimeTo: this.timeRange && this.timeRange[1] } }).then(res => { if (res.code === '200') { window.open(res.data) } else { this.$message.error(res.msg) } }) },
    editDetail(row) { this.detailForm = { id: row.id, intro: row.intro, prereq: row.prereq }; this.detailVisible = true },
    saveDetail() { this.$request.put('/course/teacher/updateDetail', this.detailForm).then(res => { if (res.code === '200') { this.$message.success('保存成功'); this.detailVisible = false; this.load(1) } else { this.$message.error(res.msg) } }) },
    typeTagType(t) { if (t === '必修') return 'warning'; if (t === '选修') return 'success'; return 'info' },
    statusTagType(s) { if (s === 'PUBLISHED') return 'success'; if (s === 'PENDING') return 'warning'; if (s === 'ENDED') return 'info'; return 'danger' },
    statusLabel(s) { if (s === 'PUBLISHED') return '进行中'; if (s === 'ENDED') return '已结束'; if (s === 'PENDING') return '待审核'; return '草稿' },
    capacityPercent(item) { var max = item.maxEnroll || 0; var sel = item.selectedCount || 0; if (!max) return 0; var p = Math.round(sel * 100 / max); return p > 100 ? 100 : p },
    openDetail(item) { this.detailCourse = item; this.detailDrawerVisible = true; this.loadDetailSchedules(item.id) },
    openDetailForEnroll(item) { this.detailCourse = item; this.detailDrawerVisible = true; this.loadDetailSchedules(item.id) },
    
    phaseLabel(p) { if (p==='PRESELECT') return '预选期'; if (p==='SELECT') return '正选期'; if (p==='DROP') return '补退选期'; return '已关闭' },
    effectiveStatus(row) {
      const now = new Date().getTime()
      const end = row && row.endTime ? new Date(row.endTime).getTime() : null
      const start = row && row.startTime ? new Date(row.startTime).getTime() : null
      if (end && now > end) return 'ENDED'
      if (start && now >= start) return 'PUBLISHED'
      return row && row.status ? row.status : 'DRAFT'
    },
    startAutoRefresh() { this.refreshTimer = setInterval(() => { this.load(this.pageNum) }, 5000) },
    loadScheduleStatus() { this.$request.get('/schedule/statusMap').then(res => { this.scheduleStatusMap = res.data || {} }) },
    scheduleLabel(id) { return this.scheduleStatusMap && this.scheduleStatusMap[id] ? '已排课' : '未排课' },
    scheduleTagType(id) { return this.scheduleStatusMap && this.scheduleStatusMap[id] ? 'success' : 'info' },
    loadDetailSchedules(courseId) { if (!courseId) { this.detailSchedules = []; return } this.$request.get('/schedule/byCourse/' + courseId).then(async res => { this.detailSchedules = res.data || []; const ids = Array.from(new Set((this.detailSchedules || []).map(x=>x.classroomId).filter(Boolean))); const displays = {}; await Promise.all(ids.map(async id => { const r = await this.$request.get('/classroom/selectAll', { params: { id } }); const list = r.data || []; const info = list && list.length ? list[0] : null; const text = info ? `${info.building||''}${info.floorName||''} ${info.name||''}`.trim() : (id || '-') ; displays[id] = text })); this.classroomDisplayMap = displays }) },
    confirmEnroll() {
      if (!this.detailCourse || !this.detailCourse.id) { this.$message.warning('请选择课程'); return }
      const isScheduled = this.scheduleStatusMap && this.scheduleStatusMap[this.detailCourse.id]
      if (!isScheduled) {
        this.$confirm('该课程尚未排课，是否选择？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(() => {
          this.submitEnrollRequest()
        }).catch(() => {})
      } else {
        this.submitEnrollRequest()
      }
    },
    submitEnrollRequest() {
      this.$request.post('/selection/enroll/' + this.detailCourse.id).then(res => { if (res.code === '200') { this.$message.success('选课成功'); this.detailDrawerVisible = false; this.load(1) } else { this.$message.error(res.msg) } })
    },
    openRecordsDialog() { this.recordsDialogVisible = true; this.loadMySelections() },
    loadMySelections() { this.$request.get('/selection/mine').then(async res => { const list = res.data || []; const courseMap = {}; await Promise.all(list.map(async r => { const cr = await this.$request.get('/course/selectAll', { params: { id: r.courseId } }); const arr = cr.data || []; const info = arr && arr.length ? arr[0] : {}; courseMap[r.courseId] = info || {}; })); this.mySelections = list.map(r => { const c = courseMap[r.courseId] || {}; return { ...r, code: c.code, name: c.name || r.courseName, credit: c.credit, hours: c.hours, type: c.type, assessment: c.assessment, collegeName: c.collegeName, teacherName: c.teacherName || r.teacherName, selectedCount: c.selectedCount, maxEnroll: c.maxEnroll } }) }) },
    cancelSelection(row) { const id = row && row.courseId; if (!id) return; this.$confirm('确认退课并释放名额？', '退课确认', { type: 'warning' }).then(() => { this.$request.delete('/selection/cancel/' + id).then(res => { if (res.code === '200') { this.$message.success('已退课'); this.loadMySelections(); this.load(1) } else { this.$message.error(res.msg) } }) }) },
    deleteSelection(row) { const id = row && row.id; if (!id) return; this.$confirm('确认删除该选课记录？', '删除确认', { type: 'warning' }).then(() => { this.$request.delete('/selection/delete/' + id).then(res => { if (res.code === '200') { this.$message.success('已删除'); this.loadMySelections(); this.load(1) } else { this.$message.error(res.msg) } }) }) },
    detailDayLabel(d) { const map = {1:'星期一',2:'星期二',3:'星期三',4:'星期四',5:'星期五',6:'星期六',7:'星期日'}; return map[d] || '-' },
    detailPeriodLabel(from, to) { if (!from) return '-'; const suff = (to && to!==from) ? ('-'+to) : ''; return '第'+from+suff+'小节' },
    classroomName(id) { return (this.classroomDisplayMap && this.classroomDisplayMap[id]) || (id ? String(id) : '-') },
    auditTagType(row) { if (row.editPending === 1) return 'warning'; if (row.auditRemark) return 'danger'; return 'success' },
    auditLabel(row) { if (row.editPending === 1) return '审核中'; if (row.auditRemark) return '驳回'; return '审核通过' },
    openEditDetail(row) { this.editDetailForm = { id: row.id, introDraft: row.introDraft, prereqDraft: row.prereqDraft, pendingStartTime: row.pendingStartTime || row.startTime, pendingEndTime: row.pendingEndTime || row.endTime, pendingPlace: row.pendingPlace || row.place, editReason: row.editReason }; this.editDetailVisible = true },
    submitChange() { this.$request.put('/course/teacher/submitChange', this.editDetailForm).then(res => { if (res.code === '200') { this.$message.success('提交成功，等待审核'); this.editDetailVisible=false; this.load(1) } else { this.$message.error(res.msg) } }) },
    fmtDate(v) { if (!v) return ''; if (typeof v === 'string') { if (v.length >= 10) return v.slice(0, 10) } const d = new Date(v); if (isNaN(d)) return String(v); const y = d.getFullYear(); const m = String(d.getMonth() + 1).padStart(2, '0'); const da = String(d.getDate()).padStart(2, '0'); return y + '-' + m + '-' + da }
  }
}
</script>

<style scoped>
.table { overscroll-behavior: contain; }
.cards { padding-top: 10px }
.course-card { margin-bottom: 16px; box-shadow: 0 6px 20px rgba(0,0,0,0.08); border-radius: 8px }
.card-header { display: flex; align-items: center; justify-content: space-between }
.title { font-size: 16px; font-weight: 600 }
.subtitle { color: #999; margin: 4px 0 8px }
.meta { color: #666; font-size: 13px; line-height: 22px; margin-bottom: 8px }
.meta-line { display: flex; align-items: center }
.meta-line i { margin-right: 6px; color: #999 }
.stats { display: flex; justify-content: space-between; margin-bottom: 10px }
.stat { display: flex; flex-direction: column; align-items: center }
.stat span { color: #999; font-size: 12px }
.actions { margin-top: 10px; display: flex; justify-content: flex-end }
.detail { padding: 10px }
.detail-head { display: flex; align-items: center; justify-content: space-between }
.detail-title { font-size: 18px; font-weight: 600 }
.detail-code { color: #999; margin-left: 8px }
.detail-tags { display: flex; align-items: center }
.kv { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px dashed #eee }
.kv span { color: #999 }
.section-title { font-weight: 600; margin: 10px 0 }
.section-content { color: #666; line-height: 22px }
/* 进度条在卡片内显示不全修复 */
.course-card .el-progress { margin: 8px 0 12px; }
.course-card .el-progress-bar__innerText { line-height: 16px; font-size: 12px; }
.actions-col .cell { display: flex; align-items: center; justify-content: center; flex-wrap: nowrap; white-space: nowrap; }
.actions-col .cell .el-button { margin: 0 4px; }
</style>
