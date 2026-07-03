<template>
    <el-tabs v-model="editableTabsValue" type="card" class="vercel-tabs" closable @tab-remove="removeTab"
        @tab-click="clickTab">
        <el-tab-pane v-for="item in editableTabs" :key="item.name" :label="item.title" :name="item.name">
        </el-tab-pane>
    </el-tabs>
</template>
    
<script lang="ts">
import store from '@/store';
import { ref, defineComponent, watch, computed } from 'vue';
import router from "@/router";


export default defineComponent({
    name: 'Tabs',
    components: {
    },
    setup() {
        const editableTabsValue = computed({
            get: () => store.state.editableTabsValue,
            set: (val: string) => store.commit('SET_TABS_VALUE', val)
        })
        const editableTabs = computed({
            get: () => store.state.editableTabs,
            set: (val: any[]) => store.commit('SET_TABS', val)
        })

        const removeTab = (targetName: string) => {
            const tabs = [...editableTabs.value]
            let activeName = editableTabsValue.value

            if (activeName === '/dashboard') {
                return
            }

            if (activeName === targetName) {
                tabs.forEach((tab, index) => {
                    if (tab.name === targetName) {
                        const nextTab = tabs[index + 1] || tabs[index - 1]
                        if (nextTab) {
                            activeName = nextTab.name
                        }
                    }
                })
            }

            editableTabsValue.value = activeName
            editableTabs.value = tabs.filter((tab) => tab.name !== targetName)

            router.push({ path: activeName })
        }

        const clickTab = (target: any) => {
            router.push(target.props.name)
        }

        return {
            editableTabsValue,
            editableTabs,
            removeTab,
            clickTab,
        }
    }

});
</script>
<style scoped>
.vercel-tabs {
    margin-bottom: 0;
}
</style>
