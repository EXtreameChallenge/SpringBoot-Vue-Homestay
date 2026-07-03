import { createStore } from 'vuex'
import router from '@/router'
export default createStore({
  state: {
    activePath: '/dashboard',
    editableTabsValue: '/dashboard',
    editableTabs: [
      {
        title: '控制台',
        name: '/dashboard'
      }
    ]
  },
  getters: {
    GET_TOKEN: state => {
      return JSON.parse(sessionStorage.getItem("token") || '0');
    },
    GET_MENULIST: state => {
      return JSON.parse(sessionStorage.getItem("menuList") || '0');
    },
    GET_USERINFO: state => {
      return JSON.parse(sessionStorage.getItem("userInfo") || '0');
    },
    GET_FRONTUSER: state => {
      return JSON.parse(sessionStorage.getItem("frontUser") || '0');
    }
  },
  mutations: {
    SET_TOKEN: (state, token) => {
      sessionStorage.setItem("token", JSON.stringify(token));
    },
    SET_ACTIVEPATH: (state, path) => {
      state.activePath = path
    },
    SET_MENULIST: (state, menuList) => {
      sessionStorage.setItem("menuList", JSON.stringify(menuList));
    },
    SET_USERINFO: (state, userInfo) => {
      sessionStorage.setItem("userInfo", JSON.stringify(userInfo));
    },
    SET_FRONTUSER: (state, userInfo) => {
      sessionStorage.setItem("frontUser", JSON.stringify(userInfo));
    },
    ADD_TABS: (state, tab) => {
      if (state.editableTabs.findIndex(e => e.name === tab.menuUrl) === -1) {

        state.editableTabs.push({
          title: tab.menuName,
          name: tab.menuUrl
        })
      }
      state.editableTabsValue = tab.menuUrl
    },
    RESET_TABS: (state) => {
      state.editableTabsValue = '/dashboard';
      state.editableTabs = [
        {
          title: '控制台',
          name: '/dashboard'
        }
      ]
    },
    SET_TABS_VALUE: (state, val) => {
      state.editableTabsValue = val
    },
    SET_TABS: (state, tabs) => {
      state.editableTabs = tabs
    },
  },
  actions: {
    // 安全退出
    logout() {
      window.sessionStorage.clear();
      router.push('/login');
    }
  },
  modules: {
  }
})
