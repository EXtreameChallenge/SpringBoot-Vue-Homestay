<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-logo">
        <svg width="28" height="28" viewBox="0 0 76 65" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M37.5274 0L75.0548 65H0L37.5274 0Z" fill="#B8865C"/>
        </svg>
        <span class="login-brand">民宿管理系统</span>
      </div>
      <h2 class="login-title">创建新账号</h2>
      <p class="login-subtitle">填写以下信息完成注册</p>
      <el-form :model="regForm" :rules="rules" size="default" @keyup.enter="register()">
        <el-form-item prop="username">
          <el-input v-model="regForm.username" :prefix-icon="User" placeholder="用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="regForm.password" :prefix-icon="Unlock" type="password" show-password placeholder="密码" />
        </el-form-item>
        <el-form-item prop="confirmPwd">
          <el-input v-model="regForm.confirmPwd" :prefix-icon="Unlock" type="password" show-password placeholder="确认密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width: 100%" @click="register()">注册</el-button>
        </el-form-item>
        <div style="text-align:center;font-size:13px;color:#7C7468">
          已有账号？<span style="color:#B8865C;cursor:pointer;text-decoration:underline" @click="$router.push('/login')">去登录</span>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script lang="ts">
import request from '@/utils/request';
import { defineComponent, reactive, ref } from 'vue';
import { User, Unlock } from '@element-plus/icons-vue';
import router from "@/router/index";
import { ElMessage, FormRules } from "element-plus";

export default defineComponent({
  name: 'Register',
  setup() {
    const regForm = reactive({
      username: '',
      password: '',
      confirmPwd: ''
    })

    const rules = reactive<FormRules>({
      username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
      password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
      confirmPwd: [{ required: true, message: '请再次输入密码', trigger: 'blur' }]
    })

    const register = () => {
      if (!regForm.username || !regForm.password) {
        ElMessage.error('请填写用户名和密码')
        return
      }
      if (regForm.password !== regForm.confirmPwd) {
        ElMessage.error('两次密码不一致')
        return
      }
      request.post('/sys/user/register', {
        username: regForm.username,
        password: regForm.password
      }).then((res: any) => {
        if (res.code === '200') {
          ElMessage.success('注册成功，请登录')
          router.push('/login')
        } else {
          ElMessage.error(res.msg || '注册失败')
        }
      }).catch(() => {
        ElMessage.error('服务器连接失败')
      })
    }

    return {
      regForm,
      rules,
      User,
      Unlock,
      register
    }
  }
})
</script>

<style scoped>
.login-page {
  margin: 0;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background-color: #FAF9F5;
  background-image: radial-gradient(circle at 30% 20%, rgba(184, 134, 92, 0.06) 0%, transparent 50%),
                    radial-gradient(circle at 70% 80%, rgba(212, 184, 150, 0.08) 0%, transparent 50%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  width: 360px;
  padding: 40px 32px;
  background: #FFFFFF;
  border: 1px solid #E5DDD2;
  border-radius: 14px;
  box-shadow: 0 4px 8px -1px rgba(120, 100, 80, 0.08), 0 2px 4px -2px rgba(120, 100, 80, 0.05);
}

.login-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 32px;
}

.login-brand {
  font-size: 18px;
  font-weight: 700;
  color: #1A1612;
  letter-spacing: -0.01em;
}

.login-title {
  font-size: 20px;
  font-weight: 600;
  color: #1A1612;
  margin: 0 0 8px 0;
}

.login-subtitle {
  font-size: 13px;
  color: #7C7468;
  margin: 0 0 24px 0;
}

.login-card :deep(.el-form-item) {
  margin-bottom: 16px;
}
</style>
