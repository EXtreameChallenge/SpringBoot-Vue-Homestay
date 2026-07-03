<template>
  <div style="padding:20px">
    <!-- 功能区 -->
    <div style="margin:10px 0">
      <el-button type="primary" @click="dialogVisible = true, form = {}, updateCon = false, bCheckUserName = false">新增
      </el-button>
      <!-- <el-button type="primary">导入</el-button>
      <el-button type="primary">导出</el-button> -->
    </div>
    <!-- 搜索区 -->
    <div style="margin:10px 0;display:flex;align-items:center;gap:10px;">
      <el-input placeholder="搜索用户名" v-model="search" clearable style="width:200px;" @keyup.enter="load"></el-input>
      <el-select v-model="roleFilter" placeholder="角色筛选" clearable style="width:150px;" @change="load">
        <el-option v-for="item in roleList" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-button type="primary" @click="load">搜索</el-button>
    </div>

    <!-- 列表 -->
    <el-table :data="tableData" border style="width: 100%" v-loading="loading" stripe="true">
      <el-table-column prop="id" label="ID" width="80" sortable />
      <el-table-column label="状态" width="65">
        <template #default="scope">
          <el-tag v-if="scope.row.status===0" type="success">启用</el-tag>
          <el-tag v-else type="danger">封禁</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="username" label="用户名" width="100" />
      <el-table-column prop="realName" label="真实姓名" width="100" />
      <el-table-column prop="idCard" label="身份证" width="100" show-overflow-tooltip/>
      <el-table-column label="角色" width="100">
        <template #default="scope">
          <!-- <span v-if="scope.row.role === 1">管理员</span>
          <span v-if="scope.row.role === 2">普通用户</span> -->
          <span v-for="item in roleList" :key="item.id">
            <span v-if="scope.row.role === item.id" style="color:#2D2926; font-weight:500;">{{ item.name }}</span>
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="gender" label="性别" width="50" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="phonenumber" label="电话" />
      <el-table-column prop="loginDate" label="最后登陆" />
      <el-table-column prop="createTime" label="创建日期" />
      <el-table-column prop="updateTime" label="最后修改日期" />
      <el-table-column prop="address" show-overflow-tooltip label="地址" />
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
    <!-- 分页 -->
    <div style="margin:10px 0">
      <el-pagination v-model:currentPage="currentPage" v-model:page-size="pageSize" :page-sizes="[50, 100, 200, 300]"
        :small="small" :disabled="disabled" :background="background" layout="total, sizes, prev, pager, next, jumper"
        :total="total" @size-change="handleSizeChange" @current-change="handleCurrentChange" />
    </div>

    <!--    弹窗提醒：新增or修改用户-->
    <el-dialog v-model="dialogVisible" title="提示" width="30%">
      <el-form :model="form" label-width="120px">
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">开启</el-radio>
            <el-radio :label="1">封禁</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input @blur="checkUserName" v-model="form.username" style="width: 50%" maxlength="20"></el-input>
          <span v-if="bCheckUserName" style="color:#C45C5C;margin-left:10px">用户名重复!!</span>
        </el-form-item>

        <el-form-item label="权限分类">
          <div style="display: inline-block">
            <el-select v-model="form.role" placeholder="请选择权限">
              <el-option v-for="item in roleList" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </div>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.realName" style="width: 80%" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="身份证号码">
          <el-input v-model="form.idCard" style="width: 80%" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" style="width: 80%" placeholder="不填则默认：123456"></el-input>
        </el-form-item>

        <el-form-item label="性别">
          <el-radio v-model="form.gender" label="男">男</el-radio>
          <el-radio v-model="form.gender" label="女">女</el-radio>
          <el-radio v-model="form.gender" label="未知">未知</el-radio>
        </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model="form.email" style="width: 80%"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phonenumber" style="width: 80%"></el-input>
        </el-form-item>
        <el-form-item label="地址">
          <el-input type="textarea" v-model="form.address" style="width: 80%"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="form.remark" style="width: 80%"></el-input>
        </el-form-item>
      </el-form>
      <template #footer="target">
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="dialogVisible = false, userHandle()">确认</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>
    
<script lang="ts">
import { defineComponent, onMounted, reactive, ref } from 'vue';
import router from "@/router";
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, CircleCheck, CircleClose, Edit, Delete } from '@element-plus/icons-vue';


export default defineComponent({
  name: 'SysUserView',
  components: {

  },
  setup() {
    //加载动画
    const loading = ref(true)

    //表中数据
    const tableData = ref([])
    // 分页
    const currentPage = ref(1)
    const pageSize = ref(50)
    const total = ref(0)
    const small = ref(false)
    const background = ref(false)
    const disabled = ref(false)
    const handleSizeChange = (val: number) => { //改变每页数量
      load()
    }
    const handleCurrentChange = (val: number) => { //改变当前页码位置
      load()
    }
    // 弹窗控制和数据
    const dialogVisible = ref(false)
    const form: any = ref()
    // 角色筛选
    const roleFilter = ref<number | ''>('')
    // 新增用户操作
    const updateCon = ref(false)  //这里我实在解决不了form.id的问题了，只好加了变量控制请求路径，是新增还是更新
    const userHandle = () => {
      if (updateCon.value == true) { //判断是否是更新操作
        request.put('/sys/user', form.value).then((res: any) => {
          if (res.code === '0' || res.code === '200') {
            ElMessage({
              message: '更新成功',
              type: 'success',
            })
          } else {
            ElMessage.error('更新失败')
          }
          load()
        }).catch(err => {
          ElMessage.error('更新失败')
        })
        dialogVisible.value = false
      } else {
        request.post('/sys/user', form.value).then((res: any) => {
          if (res.code === '0' || res.code === '200') {
            ElMessage({
              message: '添加成功',
              type: 'success',
            })
          } else {
            ElMessage.error('添加失败')
          }
          load()
        }).catch(err => {
          ElMessage.error('添加失败')
        })
        dialogVisible.value = false
      }
    }
    // table数据初始化
    const search = ref()
    const load = () => {
      request.get('/sys/user', {
        params: {
          pageNum: currentPage.value,
          pageSize: pageSize.value,
          search: search.value
        }
      }).then((res: any) => {
        let records = res.data.records || []
        // 前端角色筛选
        if (roleFilter.value !== '' && roleFilter.value !== undefined) {
          records = records.filter((u: any) => u.role === roleFilter.value)
        }
        tableData.value = records
        total.value = roleFilter.value !== '' && roleFilter.value !== undefined ? records.length : res.data.total
        loading.value = false
      })
    }

    onMounted(() => {
      // roleHandle()
      load()
      getRoleList()
    })
    // 修改操作
    const handleEdit = (row: any) => {
      //跟表中数据隔离开，深拷贝，独立对象，避免点击取消数据丢失
      form.value = JSON.parse(JSON.stringify(row))
      dialogVisible.value = true
    }
    const handleDelete = (id: number) => {
      request.delete('/sys/user/' + id).then(res => {
        ElMessage({
          message: '删除成功',
          type: 'success',
        })
        load()
      }).catch(err => {
        ElMessage.error('删除失败')
      })
    }
    const handleCancel = () => {
      ElMessage.error('取消操作')
    }
    //status状态切换
    const statusHandle = (row: any) => {

      request.put('/sys/user/status', row)
        .then((res: any) => {
          if (res.code === '200') {
            load()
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
        bCheckUserName.value = false;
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
    // 检查用户名重复
    const bCheckUserName = ref(false)
    const checkUserName = () => {
      if (updateCon.value == true) {
        //更新操作
        bCheckUserName.value = false
      } else {
        //新增操作
        request.get('/sys/user/checkUserName', {
          params: {
            username: form.value.username,
          }
        })
          .then((res: any) => {

            if (res.code === '200') {
              bCheckUserName.value = false
            } else {
              bCheckUserName.value = true
              ElMessage.error(res.msg)
            }
          })
      }


    }
    return {
      loading,
      tableData,
      search,
      roleFilter,
      handleEdit,
      handleDelete,
      currentPage,
      pageSize,
      total,
      small,
      background,
      disabled,
      handleSizeChange,
      handleCurrentChange,
      dialogVisible,
      form,
      updateCon,
      userHandle,
      handleCancel,
      load,
      statusHandle,
      roleList,
      bCheckUserName,
      checkUserName,
      handleCommand,
      ArrowDown, CircleCheck, CircleClose, Edit, Delete
    }
  },
});
</script>

<style scoped>
body {
  margin: 0;
}

.page-wrapper {
  padding: 24px;
}

.page-wrapper .search-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.page-wrapper .action-bar {
  margin-bottom: 16px;
}
</style>
    