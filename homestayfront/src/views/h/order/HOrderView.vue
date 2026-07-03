<template>
  <div style="padding:20px">
    <!-- 搜索栏 + 新增按钮 -->
    <div style="margin:10px 0;display:flex;justify-content:space-between;align-items:center">
      <div>
        <el-input placeholder="搜索用户名" v-model="search" clearable style="width:200px;margin-right:10px;" @keyup.enter="load"></el-input>
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
      <el-button type="success" @click="openAddDialog">新增订单</el-button>
    </div>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab">
      <el-tab-pane label="全部" name="all"></el-tab-pane>
      <el-tab-pane label="待入住" name="subscribe"></el-tab-pane>
      <el-tab-pane label="已入住" name="check"></el-tab-pane>
      <el-tab-pane label="已完成" name="done"></el-tab-pane>
      <el-tab-pane label="已取消" name="cancel"></el-tab-pane>
    </el-tabs>

    <!-- 订单表格 -->
    <el-table :data="tableData" border style="width:100%" v-loading="loading" stripe>
      <el-table-column prop="id" label="订单号" width="80" sortable />
      <el-table-column prop="username" label="用户名" width="100" />
      <el-table-column prop="roomCode" label="房间号" width="90" />
      <el-table-column prop="startDate" label="入住日期" width="110" />
      <el-table-column prop="endDate" label="退房日期" width="110" />
      <el-table-column prop="days" label="天数" width="70" />
      <el-table-column prop="amount" label="人数" width="70" />
      <el-table-column prop="total" label="总金额" width="90" />
      <el-table-column prop="state" label="状态" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.state==='预订'" type="warning">预订</el-tag>
          <el-tag v-else-if="scope.row.state==='入住'" type="success">入住</el-tag>
          <el-tag v-else-if="scope.row.state==='完成'" type="info">完成</el-tag>
          <el-tag v-else-if="scope.row.state==='取消'" type="danger">取消</el-tag>
          <el-tag v-else>{{ scope.row.state }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payState" label="支付" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.payState===1" type="success">已付</el-tag>
          <el-tag v-else type="danger">未付</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="电话" width="120" />
      <el-table-column prop="remark" show-overflow-tooltip label="备注" min-width="100" />
      <el-table-column fixed="right" label="操作" width="120" align="center">
        <template #default="scope">
          <el-dropdown @command="(cmd: string) => handleCommand(cmd, scope.row)" trigger="click">
            <el-button type="primary" size="small">
              操作<el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <template v-if="scope.row.state==='预订'">
                  <el-dropdown-item command="checkIn" :icon="CircleCheck">确认入住</el-dropdown-item>
                  <el-dropdown-item command="cancel" :icon="CircleClose">取消预订</el-dropdown-item>
                </template>
                <template v-if="scope.row.state==='入住'">
                  <el-dropdown-item command="checkout" :icon="Back">办理退房</el-dropdown-item>
                  <el-dropdown-item command="extend" :icon="Timer">续住</el-dropdown-item>
                </template>
                <el-dropdown-item v-if="scope.row.payState===0 && scope.row.state!=='完成' && scope.row.state!=='取消'" command="pay" :icon="Money">收款</el-dropdown-item>
                <el-dropdown-item v-if="scope.row.state==='预订'" command="edit" :icon="Edit">编辑</el-dropdown-item>
                <el-dropdown-item v-if="scope.row.state==='取消' || scope.row.state==='完成'" command="delete" :icon="Delete" divided>删除</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div style="margin:10px 0">
      <el-pagination v-model:currentPage="currentPage" v-model:page-size="pageSize"
        :page-sizes="[20,50,100]" layout="total, sizes, prev, pager, next, jumper"
        :total="total" @size-change="load" @current-change="load" />
    </div>

    <!-- 新增订单弹窗 -->
    <el-dialog title="新增订单" v-model="addDialogVisible" width="520px" destroy-on-close>
      <el-form :model="addForm" label-width="90px">
        <el-form-item label="客户姓名">
          <el-input v-model="addForm.username" placeholder="请输入客户姓名" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="addForm.idCard" placeholder="选填" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addForm.phone" placeholder="选填" />
        </el-form-item>
        <el-form-item label="入住房间">
          <el-select v-model="addForm.roomId" placeholder="仅显示空闲房间" style="width:100%"
            @change="onRoomChange" filterable>
            <el-option v-for="r in freeRooms" :key="r.id" :label="r.name + ' (' + r.code + ') - ¥' + r.price"
              :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入住日期">
          <el-date-picker v-model="addForm.startDate" type="date" placeholder="选择入住日期"
            style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="退房日期">
          <el-date-picker v-model="addForm.endDate" type="date" placeholder="选择退房日期"
            style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="入住天数">
          <el-tag v-if="computedDays > 0">{{ computedDays }} 天</el-tag>
          <span v-else style="color:#9B9485">自动计算</span>
        </el-form-item>
        <el-form-item label="入住人数">
          <el-input-number v-model="addForm.amount" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="预估总价">
          <el-tag v-if="computedTotal > 0" type="success" size="large">¥{{ computedTotal }}</el-tag>
          <span v-else style="color:#9B9485">选房间和日期后自动计算</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="addForm.remark" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑订单弹窗 -->
    <el-dialog title="编辑订单" v-model="editDialogVisible" width="480px" destroy-on-close>
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="房间">
          <el-tag size="large">{{ editForm.roomCode }}</el-tag>
        </el-form-item>
        <el-form-item label="客户">
          <el-input :model-value="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="入住日期">
          <el-date-picker v-model="editForm.startDate" type="date" placeholder="入住日期"
            style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="退房日期">
          <el-date-picker v-model="editForm.endDate" type="date" placeholder="退房日期"
            style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="入住人数">
          <el-input-number v-model="editForm.amount" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.remark" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>

    <!-- 续住弹窗 -->
    <el-dialog title="续住" v-model="extendDialogVisible" width="380px">
      <el-form label-width="100px">
        <el-form-item label="续住天数">
          <el-input-number v-model="extendDays" :min="1" :max="30" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="extendDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExtend" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { defineComponent, onMounted, ref, computed, watch } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowDown, CircleCheck, CircleClose, Back, Timer, Money, Edit, Delete } from '@element-plus/icons-vue';

export default defineComponent({
  name: 'HOrderView',
  setup() {
    const loading = ref(true);
    const submitting = ref(false);
    const tableData = ref<any[]>([]);
    const search = ref('');
    const currentPage = ref(1);
    const pageSize = ref(20);
    const total = ref(0);
    const activeTab = ref('all');

    watch(activeTab, () => {
      currentPage.value = 1;
      load();
    });

    // ===== 新增相关 =====
    const addDialogVisible = ref(false);
    const freeRooms = ref<any[]>([]);
    const addForm = ref<any>({
      username: '', idCard: '', phone: '',
      roomId: null, startDate: '', endDate: '',
      amount: 1, remark: ''
    });

    // ===== 编辑相关 =====
    const editDialogVisible = ref(false);
    const editForm = ref<any>({});

    // ===== 续住相关 =====
    const extendDialogVisible = ref(false);
    const extendOrderId = ref<number | null>(null);
    const extendDays = ref(1);

    // 计算入住天数
    const computedDays = computed(() => {
      if (addForm.value.startDate && addForm.value.endDate) {
        const s = new Date(addForm.value.startDate);
        const e = new Date(addForm.value.endDate);
        const diff = Math.ceil((e.getTime() - s.getTime()) / (1000 * 60 * 60 * 24));
        return diff > 0 ? diff : 0;
      }
      return 0;
    });

    // 计算预估总价
    const computedTotal = computed(() => {
      const room = freeRooms.value.find((r: any) => r.id === addForm.value.roomId);
      if (room && room.price && computedDays.value > 0) {
        return (room.price * computedDays.value).toFixed(2);
      }
      return 0;
    });

    // 房间变化时自动填充 roomCode
    const onRoomChange = (roomId: number) => {
      const room = freeRooms.value.find((r: any) => r.id === roomId);
      if (room) {
        addForm.value.roomCode = room.code;
      }
    };

    // ===== 数据加载 =====
    const load = () => {
      loading.value = true;
      let url = '/h/order';
      const params: any = {
        pageNum: currentPage.value,
        pageSize: pageSize.value,
        search: search.value,
        searchType: '',
        state: ''
      };
      if (activeTab.value === 'subscribe') url = '/h/order/getSubscribePage';
      else if (activeTab.value === 'check') url = '/h/order/getCheckPage';
      else if (activeTab.value === 'done') params.state = '完成';
      else if (activeTab.value === 'cancel') params.state = '取消';

      request.get(url, { params }).then((res: any) => {
        if (res.code === '200' && res.data) {
          tableData.value = res.data.records || [];
          total.value = res.data.total || 0;
        } else {
          tableData.value = [];
          total.value = 0;
        }
      }).catch(() => {
        tableData.value = [];
        total.value = 0;
      }).finally(() => {
        loading.value = false;
      });
    };

    // ===== 新增订单 =====
    const openAddDialog = () => {
      // 默认入住今天、退房明天
      const today = new Date();
      const tomorrow = new Date(today);
      tomorrow.setDate(tomorrow.getDate() + 1);
      const fmt = (d: Date) => d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
      addForm.value = {
        username: '', idCard: '', phone: '',
        roomId: null, roomCode: '', startDate: fmt(today), endDate: fmt(tomorrow),
        amount: 1, remark: ''
      };
      // 加载空闲房间
      request.get('/h/room/getFreeRoom', {
        params: { pageNum: 1, pageSize: 200, search: '', searchType: '' }
      }).then((res: any) => {
        if (res.code === '200' && res.data) {
          freeRooms.value = res.data.records || [];
        }
      });
      addDialogVisible.value = true;
    };

    const submitAdd = () => {
      const f = addForm.value;
      if (!f.username || !f.roomId || !f.startDate || !f.endDate) {
        ElMessage.warning('请填写完整信息（姓名、房间、日期为必填）');
        return;
      }
      if (computedDays.value <= 0) {
        ElMessage.warning('退房日期必须晚于入住日期');
        return;
      }
      submitting.value = true;
      request.post('/h/order', {
        username: f.username,
        idCard: f.idCard || '',
        phone: f.phone || '',
        roomId: f.roomId,
        roomCode: f.roomCode || '',
        startDate: f.startDate,
        endDate: f.endDate,
        days: computedDays.value,
        amount: f.amount,
        remark: f.remark || ''
      }).then((res: any) => {
        if (res.code === '200') {
          ElMessage.success('订单创建成功');
          addDialogVisible.value = false;
          load();
        } else {
          ElMessage.error(res.msg || '创建失败，请检查房间是否空闲');
        }
      }).catch(() => {
        ElMessage.error('请求失败');
      }).finally(() => {
        submitting.value = false;
      });
    };

    // ===== 编辑订单 =====
    const openEditDialog = (row: any) => {
      editForm.value = {
        id: row.id,
        roomId: row.roomId,
        roomCode: row.roomCode,
        username: row.username,
        startDate: row.startDate,
        endDate: row.endDate,
        amount: row.amount,
        remark: row.remark || ''
      };
      editDialogVisible.value = true;
    };

    const submitEdit = () => {
      submitting.value = true;
      request.put('/h/order', editForm.value).then((res: any) => {
        if (res.code === '200') {
          ElMessage.success('更新成功');
          editDialogVisible.value = false;
          load();
        } else {
          ElMessage.error(res.msg || '更新失败');
        }
      }).finally(() => { submitting.value = false; });
    };

    // ===== 操作按钮 =====
    const handleCheckIn = (row: any) => {
      ElMessageBox.confirm('确认办理入住？', '提示', { type: 'info' }).then(() => {
        request.put('/h/order', { id: row.id, roomId: row.roomId, state: '入住' }).then((res: any) => {
          res.code === '200' ? ElMessage.success('入住成功') : ElMessage.error(res.msg || '操作失败');
          load();
        });
      }).catch(() => {});
    };

    const handleCancel = (row: any) => {
      ElMessageBox.confirm('确认取消该预订？', '取消预订', { type: 'warning' }).then(() => {
        request.delete('/h/order/' + row.id).then((res: any) => {
          if (res.code === '200') {
            ElMessage.success('已取消预订');
            load();
          } else {
            ElMessage.error(res.msg || '取消失败');
          }
        }).catch(() => ElMessage.error('取消失败'));
      }).catch(() => {});
    };

    const handlePay = (row: any) => {
      ElMessageBox.confirm('确认该订单已收款？', '确认收款', { type: 'info' }).then(() => {
        request.post('/h/order/pay', null, { params: { orderId: row.id } }).then((res: any) => {
          res.code === '200' ? ElMessage.success('收款成功') : ElMessage.error(res.msg || '收款失败');
          load();
        });
      }).catch(() => {});
    };

    const handleCheckout = (row: any) => {
      ElMessageBox.confirm('确认办理退房？退房后房间将释放。', '退房确认', { type: 'warning' }).then(() => {
        request.post('/h/order/checkout', { id: row.id }).then((res: any) => {
          if (res.code === '200') {
            ElMessage.success('退房成功');
            load();
          } else {
            ElMessage.error(res.msg || '退房失败（请确认订单已支付）');
          }
        });
      }).catch(() => {});
    };

    // 续住
    const handleExtend = (row: any) => {
      extendOrderId.value = row.id;
      extendDays.value = 1;
      extendDialogVisible.value = true;
    };

    const submitExtend = () => {
      if (!extendOrderId.value || extendDays.value <= 0) return;
      submitting.value = true;
      request.post('/h/order/plus', null, {
        params: { orderId: extendOrderId.value, days: extendDays.value }
      }).then((res: any) => {
        if (res.code === '200') {
          ElMessage.success('续住成功');
          extendDialogVisible.value = false;
          load();
        } else {
          ElMessage.error(res.msg || '续住失败');
        }
      }).finally(() => { submitting.value = false; });
    };

    // 删除订单（软删除）
    const handleDelete = (row: any) => {
      ElMessageBox.confirm('确定删除该订单吗？', '提示', { type: 'warning' }).then(() => {
        request.delete('/h/order/del/' + row.id).then((res: any) => {
          if (res.code === '200') {
            ElMessage.success('删除成功');
            load();
          } else {
            ElMessage.error(res.msg || '删除失败');
          }
        }).catch(() => ElMessage.error('删除失败'));
      }).catch(() => {});
    };

    // ===== 下拉菜单命令路由 =====
    const handleCommand = (command: string, row: any) => {
      switch (command) {
        case 'checkIn': handleCheckIn(row); break;
        case 'cancel': handleCancel(row); break;
        case 'pay': handlePay(row); break;
        case 'checkout': handleCheckout(row); break;
        case 'extend': handleExtend(row); break;
        case 'edit': openEditDialog(row); break;
        case 'delete': handleDelete(row); break;
      }
    };

    onMounted(() => { load(); });

    return {
      loading, submitting, tableData, search, currentPage, pageSize, total, activeTab,
      addDialogVisible, freeRooms, addForm, computedDays, computedTotal, onRoomChange,
      editDialogVisible, editForm,
      extendDialogVisible, extendDays,
      load,
      openAddDialog, submitAdd, openEditDialog, submitEdit,
      handleCheckIn, handleCancel, handlePay, handleCheckout,
      handleExtend, submitExtend, handleDelete,
      handleCommand,
      ArrowDown, CircleCheck, CircleClose, Back, Timer, Money, Edit, Delete
    };
  }
});
</script>
