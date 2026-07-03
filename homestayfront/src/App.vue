<template>
  <router-view />
</template>

<script lang="ts" setup>
import store from '@/store'
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

// 路由与导航动态绑定
const route = useRoute();
const router = useRouter();
const whitePath = ['/login', '/dashboard', '/']
watch(route, (to: any, from: any) => {
  if (whitePath.indexOf(to.path) === -1) {
    let obj = {
      menuName: to.name,
      menuUrl: to.path
    }
    store.commit("ADD_TABS", obj)
  }
}, { deep: true, immediate: true })
</script>

<style>
#app {
  font-family: 'Inter', 'Noto Serif SC', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  padding: 0px;
  text-align: left;
  color: #1A1612;
}

body {
  margin: 0px;
}
</style>
