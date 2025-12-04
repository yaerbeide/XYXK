<template>
  <div class="container">
    <video class="bg-video" src="/videos/Login_vide0.mp4" autoplay muted loop playsinline></video>
    <div style="width: 400px; padding: 30px;  border-radius: 5px;">
      <div v-if="!isRegister" style="text-align: center; font-size: 20px; margin-bottom: 20px; color: white;font-weight: bold">登录</div>
      <div v-else style="text-align: center; font-size: 20px; margin-bottom: 20px; color: white;font-weight: bold">注册</div>

      <el-form v-if="!isRegister" :model="loginForm" :rules="loginRules" ref="loginFormRef">
        <el-form-item prop="username">
          <el-input prefix-icon="el-icon-user" placeholder="请输入账号" v-model="loginForm.username"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input prefix-icon="el-icon-lock" placeholder="请输入密码" show-password  v-model="loginForm.password"></el-input>
        </el-form-item>
        <el-form-item prop="role">
          <el-select style="width: 100%" v-model="loginForm.role" >
            <el-option value="ADMIN" label="管理员"></el-option>
            <el-option value="STUDENT" label="学生"></el-option>
            <el-option value="TEACHER" label="老师"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button style="width: 100%; background-color: #333; border-color: #333; color: white" @click="login">登 录</el-button>
        </el-form-item>
        <div style="display: flex; align-items: center">
          <div style="flex: 1"></div>
          <div style="flex: 1; text-align: right;color: #e1dcfa">
            还没有账号？请 <a href="javascript:void(0)" style="font-size: 16px;color: #03dc6c" @click="isRegister = true">注册</a>
          </div>
        </div>
      </el-form>

      <el-form v-else :model="registerForm" :rules="registerRules" ref="registerFormRef">
        <el-form-item prop="username">
          <el-input prefix-icon="el-icon-user" placeholder="请输入账号" v-model="registerForm.username"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input prefix-icon="el-icon-lock" placeholder="请输入密码" show-password  v-model="registerForm.password"></el-input>
        </el-form-item>
        <el-form-item prop="confirmPass">
          <el-input prefix-icon="el-icon-lock" placeholder="请确认密码" show-password  v-model="registerForm.confirmPass"></el-input>
        </el-form-item>
        <el-form-item prop="role">
          <el-select style="width: 100%" v-model="registerForm.role" >
            <el-option value="STUDENT" label="学生"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button style="width: 100%; background-color: #333; border-color: #333; color: white" @click="register">注 册</el-button>
        </el-form-item>
        <div style="display: flex; align-items: center">
          <div style="flex: 1"></div>
          <div style="flex: 1; text-align: right;color: #e1dcfa">
            已有账号？请 <a href="javascript:void(0)" style="font-size: 16px;color: #03de6d" @click="isRegister = false">登录</a>
          </div>
        </div>
      </el-form>
    </div>
    <div style="width: 10px;height: 300px;color: white;position: absolute;top: 10px;left:50px;font-size: 30px">
      欢迎使用XY选课系统
    </div>

  </div>
</template>

<script>
export default {
  name: "Login",
  data() {
    return {
      isRegister: false,
      loginForm: {},
      registerForm: {},
      loginRules: {
        username: [
          { required: true, message: '请输入账号', trigger: 'blur' },
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' },
        ]
      },
      registerRules: {
        username: [
          { required: true, message: '请输入账号', trigger: 'blur' },
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
        ],
        confirmPass: [
          { validator: (rule, value, callback) => {
              if (value === '') {
                callback(new Error('请确认密码'))
              } else if (value !== this.registerForm.password) {
                callback(new Error('两次输入的密码不一致'))
              } else {
                callback()
              }
            }, trigger: 'blur' }
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' },
        ]
      }
    }
  },
  created() {

  },
  methods: {
    login() {
      this.$refs['loginFormRef'].validate((valid) => {
        if (valid) {
          this.$request.post('/login', this.loginForm).then(res => {
            if (res.code === '200') {
              localStorage.setItem("user", JSON.stringify(res.data))  // 存储用户数据
              this.$router.push('/')  // 跳转主页
              this.$message.success('登录成功')
            } else {
              this.$message.error(res.msg)
            }
          })
        }
      })
    },
    register() {
      this.$refs['registerFormRef'].validate((valid) => {
        if (valid) {
          this.$request.post('/register', this.registerForm).then(res => {
            if (res.code === '200') {
              this.isRegister = false
              this.$message.success('注册成功')
            } else {
              this.$message.error(res.msg)
            }
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.container {
  height: 100vh;
  overflow: hidden;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
}
.bg-video {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: -1;
}
a {
  color: #2a60c9;
}
</style>