<!-- 角色权限管理 -->
<template>
    <div style="padding:20px">
        <div class="roleTable">
            <!-- 功能区 -->
            <div style="margin:10px 0">
                <el-button type="primary" size="larg" @click="dialogVisible = true, dialogForm = {}, updateCon = false">
                    新增</el-button>
                <!-- <el-button type="primary">导入</el-button>
      <el-button type="primary">导出</el-button> -->
            </div>
            <el-table :data="tableData" style="width: 100%; margin-bottom: 20px" row-key="menuId" border
                default-expand-all:false v-loading="loading">
                <el-table-column prop="id" label="id" sortable />
                <el-table-column label="状态" width="65" sortable>
                    <template #default="scope">
                        <el-tag v-if="scope.row.status===0" type="success">启用</el-tag>
                        <el-tag v-else type="danger">封禁</el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="name" label="角色名" />
                <el-table-column prop="code" label="角色代码" />

                <el-table-column prop="createTime" label="创建时间" sortable />
                <el-table-column prop="updateTime" label="更新时间" sortable />
                <el-table-column prop="remark" show-overflow-tooltip label="备注" />
                <el-table-column fixed="right" label="操作" width="100" align="center">
                    <template #default="scope">
                        <el-dropdown @command="(cmd: string) => handleCommand(cmd, scope.row)" trigger="click">
                            <el-button type="primary" size="small">
                              操作<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                            </el-button>
                            <template #dropdown>
                              <el-dropdown-menu>
                                <el-dropdown-item command="edit" :icon="Edit">编辑</el-dropdown-item>
                                <el-dropdown-item command="delete" :icon="Delete" divided>删除</el-dropdown-item>
                              </el-dropdown-menu>
                            </template>
                        </el-dropdown>
                    </template>
                </el-table-column>
            </el-table>
        </div>

        <div class="dialog">
            <!--    弹窗提醒：新增or修改角色-->
            <el-dialog v-model="dialogVisible" title="提示" width="30%">
                <el-form :model="dialogForm" label-width="120px">
                    <el-form-item label="状态">
                        <el-radio-group v-model="dialogForm.status">
                            <el-radio :label="0">开启</el-radio>
                            <el-radio :label="1">封禁</el-radio>
                        </el-radio-group>
                    </el-form-item>
                    <el-form-item label="角色名">
                        <el-input v-model="dialogForm.name" style="width: 80%" maxlength="16"></el-input>
                    </el-form-item>

                    <el-form-item label="角色代码">
                        <el-input v-model="dialogForm.code" style="width: 80%" maxlength="50"></el-input>
                    </el-form-item>
                    <el-form-item label="备注">
                        <el-input type="textarea" v-model="dialogForm.remark" style="width: 80%"></el-input>
                    </el-form-item>
                    <el-form-item label="可访问菜单">
                        <el-tree :data="dataTree" :props="defaultProps"  node-key="menuId" :default-checked-keys="dialogForm.roleHasMenuIds" show-checkbox
                            @check="handlechecked" default-expand-all />
                    </el-form-item>
                </el-form>
                <template #footer="target">
                    <span class="dialog-footer">
                        <el-button @click="dialogVisible = false">取消</el-button>
                        <el-button type="primary" @click="dialogVisible = false, menuHandle()">确认</el-button>
                    </span>
                </template>
            </el-dialog>
        </div>
    </div>
</template>


<script lang='ts'>
import { defineComponent, ref, onMounted } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, CircleCheck, CircleClose, Edit, Delete } from '@element-plus/icons-vue';
import type Node from 'element-plus/es/components/tree/src/model/node'
export default defineComponent({
    name: 'SysRoleView',
    components: {

    },
    setup() {
        //加载动画
        const loading = ref(true)
        // 弹窗控制和数据
        const dialogVisible = ref(false)
        const dialogForm = ref()
        const updateCon = ref(false)
        // 数据
        const tableLayout = ref('fixed')
        const tableData = ref([])
        //初始化表格数据
        const initTableData = () => {
            request.get('/sys/role/roleAndMenus', {

            }).then((res: any) => {
                if (res.code === '200') {
                    tableData.value = res.data
                } else {
                    ElMessage.error(res.msg)
                }
                loading.value = false
            })
        }
        onMounted(() => {
            initTableData()
            getRoleList()
            initTree()
        })

        //用于判断弹窗中的操作是新增or修改
        const menuHandle = () => {
            if (updateCon.value == true) { //判断是否是更新操作
                request.put('/sys/role', dialogForm.value).then((res: any) => {
                    if (res.code === '0' || res.code === '200') {
                        ElMessage({
                            message: '更新成功',
                            type: 'success',
                        })
                    } else {
                        ElMessage.error('更新失败')
                    }
                    initTableData()
                }).catch(err => {
                    ElMessage.error('更新失败')
                })
                dialogVisible.value = false
            } else {
                request.post('/sys/role', dialogForm.value).then((res: any) => {
                    if (res.code === '0' || res.code === '200') {
                        ElMessage({
                            message: '添加成功',
                            type: 'success',
                        })
                    } else {
                        ElMessage.error('添加失败')
                    }
                    initTableData()
                }).catch(err => {
                    ElMessage.error('添加失败')
                })
                dialogVisible.value = false
            }

        }

        const handleEdit = (row: any) => {
            //把操作对象放进dialog中
            //跟表中数据隔离开，深拷贝，独立对象，避免点击取消数据丢失
            dialogForm.value = JSON.parse(JSON.stringify(row))
            dialogVisible.value = true

        }

        const handleDelete = (id: number) => {
            request.delete('/sys/role/' + id).then((res: any) => {
                if (res.code === '200') {
                    ElMessage({
                        message: '删除成功',
                        type: 'success',
                    })
                    initTableData()
                } else {
                    ElMessage.error(res.msg)
                }
            }).catch(err => {
                ElMessage.error('删除失败')
            })
        }
        const handleCancel = () => {
            ElMessage.error('取消操作')
        }

        //status状态切换
        const statusHandle = (row: any) => {

            request.put('/sys/role/status', row)
                .then((res: any) => {
                    if (res.code === '200') {
                        initTableData()
                        ElMessage.success('状态切换成功')
                    }
                })
                .catch(() => {
                    ElMessage.error('状态切换失败')
                })
        }
        // ===== 下拉菜单命令路由 =====
        const handleCommand = (command: string, row: any) => {
            if (command === 'edit') {
                handleEdit(row);
                updateCon.value = true;
            } else if (command === 'delete') {
                ElMessageBox.confirm('确定删除吗？', '提示', { type: 'warning' }).then(() => {
                    handleDelete(row.id);
                }).catch(() => {});
            }
        };

        // 获取权限列表
        const roleList: any = ref([])
        const getRoleList = () => {
            request.get('/sys/role', {})
                .then((res: any) => {
                    if (res.code === '200') {
                        roleList.value = res.data

                    } else {
                        ElMessage.error(res.msg)
                    }
                })
        }

        // 菜单选择树
        const dataTree: any = ref([])
        const defaultProps = {
            children: "children",
            label: "menuName",
        }
        
        const initTree = () => {
            request.get('/sys/menu', {

            }).then((res: any) => {
                if (res.code === '200') {
                    dataTree.value = res.data

                } else {
                    ElMessage.error(res.msg)
                }

            })
        }
        const handleCheckChange = (
            data: any,
            checked: boolean,
            indeterminate: boolean
        ) => {
        }
        const handlechecked = (data:any,checkedNodes:any) =>{
            dialogForm.value.roleMenus = checkedNodes.checkedNodes
            
        }
        return {
            loading,
            tableLayout,
            tableData,
            handleEdit,
            handleDelete,
            handleCancel,
            dialogVisible,
            dialogForm,
            updateCon,
            menuHandle,
            statusHandle,
            roleList,
            handleCheckChange,
            dataTree,
            defaultProps,
            handlechecked,
            handleCommand,
            ArrowDown, CircleCheck, CircleClose, Edit, Delete
        }
    }
});

</script>