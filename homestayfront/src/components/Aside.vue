<!--  -->
<template>
  <div class="sidebar-wrapper">
    <!-- 展开、收缩 -->
    <div class="sidebar-toggle">
      <el-radio-group v-model="isCollapse" size="small">
        <el-radio-button :label="false">展开</el-radio-button>
        <el-radio-button :label="true">收起</el-radio-button>
      </el-radio-group>
    </div>
    <el-row class="tac">
      <el-col :span="12">
        <el-menu
          :default-active="activeIndex"
          router
          class="sidebar-menu"
          :collapse="isCollapse"
          @open="handleOpen"
          @close="handleClose"
        >
          <!-- 动态遍历菜单（含控制台），不再硬编码 -->
          <template v-for="v in menuList" :key="v.menuId">
            <!-- 一级菜单没有url的绑定ID，防止和其他有url的一级菜单重名 -->
            <el-sub-menu v-if="v.children && v.children.length > 0" :index="v.menuId">
              <template #title>
                <el-icon> <component :is="v.menuIcon"></component> </el-icon
                ><span>{{ v.menuName }}</span>
              </template>
              <el-menu-item
                v-for="vitem in v.children"
                :key="vitem.menuId"
                :index="vitem.menuUrl"
                @click="openTab(vitem)"
              >
                <template #title>
                  <el-icon>
                    <component :is="vitem.menuIcon"></component> </el-icon
                  >{{ vitem.menuName }}
                </template>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="v.menuUrl" @click="openTab(v)">
              <el-icon>
                <component :is="v.menuIcon"></component>
              </el-icon>
              <template #title>
                <span>{{ v.menuName }}</span>
              </template>
            </el-menu-item>
          </template>
        </el-menu>
      </el-col>
    </el-row>
  </div>
</template>

<script lang="ts">
import {
  defineComponent,
  onBeforeMount,
  onMounted,
  reactive,
  ref,
  shallowRef,
  watch,
} from 'vue'
import {
  Menu as IconMenu,
  Avatar,
  Document,
  Notebook,
  Picture,
  Promotion,
  Postcard,
  Tools,
  Operation,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import router from '@/router'
import request from '@/utils/request'
import store from '@/store'

const handleOpen = (key: string, keyPath: string[]) => {
}
const handleClose = (key: string, keyPath: string[]) => {
}

export default defineComponent({
  name: 'Aside',
  components: {
    Document,
    Notebook,
    Picture,
  },
  setup() {
    // 获取路由地址，控制高亮区域
    const activePath = router.currentRoute.value.fullPath
    const activeIndex = ref('/index')
    watch(
      store.state,
      () => {
        activeIndex.value = store.state.editableTabsValue
      },
      { deep: true, immediate: true }
    )

    onMounted(() => {
      // load()
    })

    // 折叠面板
    const isCollapse = ref(false)
    const handleOpen = (key: string, keyPath: string[]) => {
    }
    const handleClose = (key: string, keyPath: string[]) => {
    }

    // 动态标签页
    const openTab = (item: any) => {
      // menuType为'L'表示外部链接（如Thymeleaf页面），在新标签页打开
      if (item.menuType === 'L') {
        window.open('http://localhost:8091' + item.menuUrl, '_blank')
        return
      }
      store.commit('ADD_TABS', item)
    }

    const menuList = shallowRef(store.getters.GET_MENULIST)
    return {
      activePath,
      isCollapse,
      handleOpen,
      handleClose,
      openTab,
      menuList,
      activeIndex,
    }
  },
})
</script>

<style scoped>
.sidebar-wrapper {
  background-color: #F5F0E8;
  border-right: 1px solid #DDD5C8;
  padding-top: 12px;
}

.sidebar-toggle {
  margin: 0 12px 8px;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 200px;
  min-height: calc(100vh - 110px);
}
</style>
