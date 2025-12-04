<template>
  <div>
    <div class="search">
      <el-input placeholder="课程名称" style="width: 200px" v-model="name"></el-input>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="reset">重置</el-button>
    </div>
    <div class="table" @wheel.prevent @touchmove.prevent>
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="序号" width="80" align="center" sortable></el-table-column>
        <el-table-column prop="code" label="课程代码"></el-table-column>
        <el-table-column prop="name" label="课程名称"></el-table-column>
        <el-table-column prop="teacherName" label="教师"></el-table-column>
        <el-table-column prop="time" label="上课时间">
          <template v-slot="scope">
            {{ scope.row.time ? scope.row.time.split(' ')[0] : '' }}
          </template>
        </el-table-column>
        <!-- <el-table-column prop="place" label="上课地点"></el-table-column> -->
        <el-table-column prop="pendingStartTime" label="拟变更开始">
          <template v-slot="scope">
            {{ scope.row.pendingStartTime ? scope.row.pendingStartTime.split(' ')[0] : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="pendingEndTime" label="拟变更结束">
          <template v-slot="scope">
            {{ scope.row.pendingEndTime ? scope.row.pendingEndTime.split(' ')[0] : '' }}
          </template>
        </el-table-column>
        <!-- <el-table-column prop="pendingPlace" label="拟变更地点"></el-table-column> -->
        <el-table-column prop="editReason" label="修改理由"></el-table-column>
        <el-table-column label="操作" width="220" align="center">
          <template v-slot="scope">
            <el-button size="mini" type="primary" plain @click="approve(scope.row)">通过</el-button>
            <el-button size="mini" type="danger" plain @click="openReject(scope.row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum" :page-sizes="[5,10,20]" :page-size="pageSize" layout="total, prev, pager, next" :total="total"></el-pagination>
      </div>
    </div>
    <el-dialog title="驳回原因" :visible.sync="rejectVisible" width="30%">
      <el-input type="textarea" v-model="rejectRemark" :rows="4"></el-input>
      <div slot="footer" class="dialog-footer">
        <el-button @click="rejectVisible=false">取 消</el-button>
        <el-button type="primary" @click="doReject">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "CourseAudit",
  data() { return { tableData: [], pageNum: 1, pageSize: 10, total: 0, name: null, rejectVisible: false, currentRow: null, rejectRemark: '' } },
  created() { this.load(1) },
  methods: {
    load(pageNum) { if (pageNum) this.pageNum = pageNum; this.$request.get('/course/selectPage', { params: { pageNum: this.pageNum, pageSize: this.pageSize, name: this.name, editPending: 1 } }).then(res => { this.tableData = res.data?.list; this.total = res.data?.total }) },
    reset() { this.name = null; this.load(1) },
    handleCurrentChange(pageNum) { this.load(pageNum) },
    approve(row) { this.$request.put('/course/audit/approve/' + row.id).then(res => { if (res.code === '200') { this.$message.success('已通过'); this.load(1) } else { this.$message.error(res.msg) } }) },
    openReject(row) { this.currentRow = row; this.rejectVisible = true },
    doReject() { this.$request.put('/course/audit/reject/' + this.currentRow.id, { auditRemark: this.rejectRemark }).then(res => { if (res.code === '200') { this.$message.success('已驳回'); this.rejectVisible=false; this.load(1) } else { this.$message.error(res.msg) } }) }
  }
}
</script>

<style scoped>
.table { overscroll-behavior: contain; }
</style>
