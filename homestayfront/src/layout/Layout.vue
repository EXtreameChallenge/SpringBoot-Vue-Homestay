<!--  -->
<template>
  <!-- element-plus容器布局 -->
  <div class="common-layout">
    <el-container>
      <el-header class="layout-header">
        <HeaderBar />
      </el-header>
      <el-container>
        <el-aside width="auto" class="layout-aside">
          <Aside />
        </el-aside>
        <el-container>
          <el-main class="layout-main">
            <Tabs />
            <router-view style="flex:1" />
          </el-main>
        </el-container>
      </el-container>
    </el-container>
  </div>

</template>

<script lang='ts'>
import { defineComponent } from 'vue';
import HeaderBar from '@/components/HeaderBar.vue'
import Aside from '@/components/Aside.vue';
import Tabs from '@/components/Tabs.vue';
export default defineComponent({
  name: 'Layout',
  components: {
    HeaderBar,
    Aside,
    Tabs
  }
});
</script>

<style scoped>
.layout-header {
  padding: 0;
  height: 50px !important;
  border-bottom: 1px solid #E5DDD2;
}

.layout-aside {
  background-color: #F5F0E8;
  border-right: 1px solid #DDD5C8;
}

.layout-main {
  padding: 0;
  height: calc(100vh - 50px);
  background-color: #FAF9F5;
}
</style>
