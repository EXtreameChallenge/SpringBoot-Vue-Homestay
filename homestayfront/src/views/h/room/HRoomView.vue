<template>
  <div style="padding:20px">
    <div style="margin:10px 0">
      <el-button type="primary" @click="dialogVisible=true, form={}, updateCon=false">新增</el-button>
    </div>
    <div style="margin:10px 0">
      <el-input placeholder="搜索房间名称" v-model="search" clearable style="width:200px;margin-right:10px;" @keyup.enter="load"></el-input>
      <el-select v-model="searchType" placeholder="搜索类型" clearable style="width:150px;margin-right:10px;">
        <el-option label="按名称" value="name" />
        <el-option label="按城市" value="city" />
        <el-option label="按分类" value="category" />
      </el-select>
      <el-button type="primary" @click="load">搜索</el-button>
    </div>

    <el-table :data="tableData" border style="width:100%" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" sortable />
      <el-table-column label="状态" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.status===0" type="success">启用</el-tag>
          <el-tag v-else type="danger">封禁</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="房间名称" width="140" />
      <el-table-column prop="city" label="城市" width="100" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column prop="seat" label="床位数" width="80" />
      <el-table-column prop="state" label="房间状态" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.state==='空闲'" type="success">空闲</el-tag>
          <el-tag v-else-if="scope.row.state==='预订'" type="warning">预订</el-tag>
          <el-tag v-else-if="scope.row.state==='入住'" type="danger">入住</el-tag>
          <el-tag v-else>{{ scope.row.state }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址" show-overflow-tooltip />
      <el-table-column prop="device" label="设施" show-overflow-tooltip />
      <el-table-column prop="describe" label="描述" show-overflow-tooltip />
      <el-table-column prop="createTime" label="创建时间" width="160" />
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

    <el-dialog v-model="dialogVisible" title="房间信息" width="40%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">启用</el-radio>
            <el-radio :label="1">封禁</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="房间名称">
          <el-input v-model="form.name" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="form.city" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="form.category" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width:80%"></el-input-number>
        </el-form-item>
        <el-form-item label="床位数">
          <el-input-number v-model="form.seat" :min="1" style="width:80%"></el-input-number>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="设施">
          <el-input v-model="form.device" style="width:80%"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="form.describe" style="width:80%"></el-input>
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
  name: 'HRoomView',
  setup() {
    const loading = ref(true);
    const tableData = ref([]);
    const search = ref('');
    const searchType = ref('');
    const currentPage = ref(1);
    const pageSize = ref(50);
    const total = ref(0);
    const dialogVisible = ref(false);
    const form = ref<any>({});
    const updateCon = ref(false);

    const load = () => {
      request.get('/h/room', {
        params: { pageNum: currentPage.value, pageSize: pageSize.value, search: search.value, searchType: searchType.value }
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
        request.put('/h/room', form.value).then((res: any) => {
          res.code === '200' ? ElMessage.success('更新成功') : ElMessage.error(res.msg || '更新失败');
          load();
        });
      } else {
        request.post('/h/room', form.value).then((res: any) => {
          res.code === '200' ? ElMessage.success('添加成功') : ElMessage.error(res.msg || '添加失败');
          load();
        });
      }
    };

    const handleDelete = (id: number) => {
      request.delete('/h/room/' + id).then(() => {
        ElMessage.success('删除成功');
        load();
      }).catch(() => ElMessage.error('删除失败'));
    };

    const statusHandle = (row: any) => {
      request.put('/h/room/status', row).then((res: any) => {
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
          request.delete('/h/room/' + row.id).then(() => {
            ElMessage.success('删除成功');
            load();
          }).catch(() => ElMessage.error('删除失败'));
        }).catch(() => {});
      }
    };

    onMounted(() => { load(); });

    return { loading, tableData, search, searchType, currentPage, pageSize, total, dialogVisible, form, updateCon, load, handleEdit, save, handleDelete, statusHandle, handleCommand, ArrowDown, Edit, Delete, CircleCheck, CircleClose };
  }
});
</script>
