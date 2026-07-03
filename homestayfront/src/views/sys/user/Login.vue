<!-- 登录 -->
<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-logo">
        <svg width="28" height="28" viewBox="0 0 76 65" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M37.5274 0L75.0548 65H0L37.5274 0Z" fill="#B8865C"/>
        </svg>
        <span class="login-brand">民宿管理系统</span>
      </div>
      <h2 class="login-title">登录到你的账户</h2>
      <p class="login-subtitle">输入你的凭证来访问管理后台</p>
      <el-form :model="loginForm" :rules="rules" size="default" @keyup.enter="login()">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" :prefix-icon="User" placeholder="用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" :prefix-icon="Unlock" type="password" show-password placeholder="密码" />
        </el-form-item>
        <el-form-item>
          <div style="display: flex; gap: 10px;">
            <el-input :prefix-icon="Key" v-model="loginForm.validCode"
              style="width: 50%;" placeholder="验证码"></el-input>
            <ValidCode @imgCode="createImgCode" />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" style="width: 100%" @click="login()">登录</el-button>
        </el-form-item>
        <div style="text-align:center;font-size:13px;color:#7C7468">
          还没有账号？<span style="color:#B8865C;cursor:pointer;text-decoration:underline" @click="$router.push('/register')">立即注册</span>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script lang='ts'>
import request from '@/utils/request';
import ValidCode from '@/components/ValidCode.vue';
import { defineComponent, reactive, ref, onMounted } from 'vue';
import store from '@/store';
// import { useRoute, useRouter } from 'vue-router'
import { User, Unlock, Key } from '@element-plus/icons-vue'
import router from "@/router/index";
import { ElMessage, FormRules } from "element-plus";
export default defineComponent({
  name: 'Login',
  components: {
    ValidCode
  },
  setup() {
    const formItem: any = reactive({
      username: '',
      password: '',
      validCode: ''
    })
    const loginForm = ref(formItem)

    //判断是否输入
    const rules = reactive<FormRules>({
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
      ],
      password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
    })

    //验证码生成并获取子级组件中的验证码
    const imgCode = ref('')
    const createImgCode = (data: any) => {  //获取子级组件返回的验证码，进行比对
      imgCode.value = data
    }
    const login = () => {
      if (!loginForm.value.validCode) {
        ElMessage.error('验证码为空')
        return
      } else {
        if (loginForm.value.validCode.toLowerCase() == imgCode.value.toLowerCase()) {  //全部转小写在进行比对
          request.post('/sys/user/login', loginForm.value).then((res: any) => {
            if (res.code === '0' || res.code === '200') {
              ElMessage({
                message: '登录成功',
                type: 'success',
              })
              store.commit('SET_TOKEN', res.data.tokenInfo.tokenValue)
              store.commit('SET_MENULIST', res.data.menuList)
              store.commit('SET_USERINFO', res.data.user)
              router.push('/back') //登陆成功跳转到主页
            } else {
              ElMessage.error(res.msg)
            }
          }).catch(err => {
            ElMessage.error('服务器连接失败')

          })

        } else {
          ElMessage.error('验证码错误')
        }


      }

    }
    // window.location.reload()
    onMounted(() => {
      isLogin()
    })

    //本地有token和后台用户信息则转发到后台首页
    const isLogin = () => {
      const user = store.getters.GET_USERINFO
      const token = store.getters.GET_TOKEN
      if (user != 0 &&  token != 0) {
        router.push('/back')
      }
    }


    return {
      loginForm,
      rules,
      User,
      Unlock,
      Key,
      login,
      imgCode,
      createImgCode,
    };
  }

});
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

/* Form spacing */
.login-card :deep(.el-form-item) {
  margin-bottom: 16px;
}

</style>


