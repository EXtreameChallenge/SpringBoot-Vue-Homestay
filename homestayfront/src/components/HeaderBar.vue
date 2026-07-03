<template>
  <div class="header-bar">
    <div class="header-left">
      <el-link :underline="false" :icon="House" href="/back" class="header-brand">
        民宿信息管理系统
      </el-link>
    </div>

    <div class="header-spacer"></div>

    <div class="header-right">
      <div class="header-switch">
        <el-switch size="small" v-model="isDark" inline-prompt :active-icon="Moon" :inactive-icon="Sunny" />
      </div>
      <div class="header-user">
        <el-avatar :size="28" :src="admin.avatar" @error="errorHandler" class="header-avatar">
          <img src="https://cube.elemecdn.com/e/fd/0fc7d20532fdaf769a25683617711png.png" />
        </el-avatar>
        <el-dropdown>
          <span class="header-dropdown-link">
            欢迎：
            <el-tooltip v-if="tipsShow" placement="left">
              <template #content> {{nickFullName}} </template>
              {{nickName}}
            </el-tooltip>
            <span v-else>{{nickName}}</span>
            <el-icon class="el-icon--right">
              <ArrowDown />
            </el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>
                <el-link :underline="false" style="font-size: 13px;" href="/userInfo">个人信息</el-link>
              </el-dropdown-item>
              <el-dropdown-item style="font-size: 13px; margin-top: 2px;" @click="tuichu()">退出系统
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { ArrowDown, Moon, Sunny, House } from '@element-plus/icons-vue'
import { useDark, useToggle } from '@vueuse/core'
import { onMounted, ref } from "vue";
import router from "@/router";
import store  from '@/store';

export default {
  name: "HeaderBar",
  components: {
    ArrowDown
  },
  setup() {
    const admin: any = ref({})
    const nickName = ref()
    const tipsShow = ref(true)
    const nickFullName =ref()
    const load = () => {
      admin.value = sessionStorage.getItem('userInfo')
      if (admin.value) {
        admin.value = JSON.parse(admin.value)
        nickName.value = admin.value['username']
        if (nickName.value.length > 8) {
          nickFullName.value = nickName.value
          nickName.value = nickName.value.substring(0, 8)
          nickName.value += '...'
          tipsShow.value = true
        }else{
          tipsShow.value = false
        }
      }
      else {
        router.replace('/login')
      }
    }
    onMounted(() => {
      load()
    })

    const tuichu = () => {
      store.dispatch('logout').then(() => {
        router.push('/login')
      })
    }
    const isDark = useDark()
    const toggleDark = useToggle(isDark)

    const errorHandler = () => true
    return {
      admin,
      nickName,
      nickFullName,
      tuichu,
      isDark,
      toggleDark,
      Sunny,
      Moon,
      House,
      errorHandler,
      tipsShow
    }
  }
};
</script>

<style scoped>
.header-bar {
  height: 50px;
  line-height: 50px;
  border-bottom: 1px solid #E5DDD2;
  display: flex;
  align-items: center;
  background-color: #FFFFFF;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-brand {
  font-size: 15px;
  font-weight: 600;
  color: #1A1612 !important;
  letter-spacing: -0.01em;
  padding-left: 10px !important;
}

.header-spacer {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-switch {
  display: flex;
  align-items: center;
}

.header-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-avatar {
  border: 1px solid #E5DDD2;
}

.header-dropdown-link {
  cursor: pointer;
  color: #2D2926;
  display: flex;
  align-items: center;
  font-size: 13px;
  font-weight: 500;
  line-height: 50px;
}
</style>
