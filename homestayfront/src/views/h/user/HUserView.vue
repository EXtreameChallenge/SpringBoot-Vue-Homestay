<template>
  <div style="padding:20px">
    <div style="margin:10px 0">
      <el-button type="primary" @click="dialogVisible=true, form={}, updateCon=false">新增</el-button>
    </div>
    <div style="margin:10px 0">
      <el-input placeholder="搜索用户名" v-model="search" clearable style="width:200px;margin-right:10px;" @keyup.enter="load"></el-input>
      <el-button type="primary" @click="load">搜索</el-button>
    </div>

    <el-table :data="tableData" border style="width:100%" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" sortable />
      <el-table-column label="状态" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.status===0" type="success">正常</el-tag>
          <el-tag v-else type="danger">封禁</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="realName" label="真实姓名" width="120" />
      <el-table-column prop="idCard" label="身份证" width="180" show-overflow-tooltip />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="gender" label="性别" width="60" />
      <el-table-column prop="total" label="消费总额" width="100" />
      <el-table-column prop="loginTime" label="最后登录" width="160" />
      <el-table-column prop="createTime" label="注册时间" width="160" />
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

    <div style="margin:10px 0">
      <el-pagination v-model:currentPage="currentPage" v-model:page-size="pageSize"
        :page-sizes="[50,100,200]" layout="total, sizes, prev, pager, next, jumper"
        :total="total" @size-change="load" @current-change="load" />
    </div>

    <el-dialog v-model="dialogVisible" title="用户信息" width="30%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">正常</el-radio>
            <el-radio :label="1">封禁</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" style="width:80%" placeholder="不填则不修改"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.realName" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="form.idCard" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio v-model="form.gender" label="男">男</el-radio>
          <el-radio v-model="form.gender" label="女">女</el-radio>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="form.remark" style="width:80%"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="dialogVisible=false, save()">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { defineComponent, onMounted, ref } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowDown, Edit, Delete, CircleCheck, CircleClose } from '@element-plus/icons-vue';

export default defineComponent({
  name: 'HUserView',
  setup() {
    const loading = ref(true);
    const tableData = ref([]);
    const search = ref('');
    const currentPage = ref(1);
    const pageSize = ref(50);
    const total = ref(0);
    const dialogVisible = ref(false);
    const form = ref<any>({});
    const updateCon = ref(false);

    const load = () => {
      request.get('/h/user', {
        params: { pageNum: currentPage.value, pageSize: pageSize.value, search: search.value }
      }).then((res: any) => {
        tableData.value = res.data.records;
        total.value = res.data.total;
        loading.value = false;
      });
    };

    const handleEdit = (row: any) => {
      form.value = JSON.parse(JSON.stringify(row));
      dialogVisible.value = true;
    };

    const save = () => {
      if (updateCon.value) {
        request.put('/h/user', form.value).then((res: any) => {
          res.code === '200' ? ElMessage.success('更新成功') : ElMessage.error(res.msg || '更新失败');
          load();
        });
      } else {
        request.post('/h/user', form.value).then((res: any) => {
          res.code === '200' ? ElMessage.success('添加成功') : ElMessage.error(res.msg || '添加失败');
          load();
        });
      }
    };

    const handleDelete = (id: number) => {
      request.delete('/h/user/' + id).then(() => {
        ElMessage.success('删除成功');
        load();
      }).catch(() => ElMessage.error('删除失败'));
    };

    const statusHandle = (row: any) => {
      request.put('/h/user/status', row).then((res: any) => {
        if (res.code === '200') { load(); ElMessage.success('状态切换成功'); }
      }).catch(() => ElMessage.error('状态切换失败'));
    };

    const handleCommand = (command: string, row: any) => {
      if (command === 'edit') {
        form.value = JSON.parse(JSON.stringify(row));
        updateCon.value = true;
        dialogVisible.value = true;
      } else if (command === 'delete') {
        ElMessageBox.confirm('确定删除吗？', '提示', { type: 'warning' }).then(() => {
          request.delete('/h/user/' + row.id).then(() => {
            ElMessage.success('删除成功');
            load();
          }).catch(() => ElMessage.error('删除失败'));
        }).catch(() => {});
      }
    };

    onMounted(() => { load(); });

    return { loading, tableData, search, currentPage, pageSize, total, dialogVisible, form, updateCon, load, handleEdit, save, handleDelete, statusHandle, handleCommand, ArrowDown, Edit, Delete, CircleCheck, CircleClose };
  }
});
</script>
