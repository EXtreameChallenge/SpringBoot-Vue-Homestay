<template>
    <div class="dashboard-page">
        <!-- Row 1: 6 stat cards -->
        <div class="stat-cards">
            <div class="stat-card">
                <div class="stat-label">今日预入住</div>
                <div class="stat-value">{{ todayData.todayCheckIn ?? '-' }}</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">今日预退房</div>
                <div class="stat-value">{{ todayData.todayCheckOut ?? '-' }}</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">可用房间</div>
                <div class="stat-value">{{ roomData['空闲'] ?? '-' }}</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">本周收入</div>
                <div class="stat-value">&yen;{{ weekIncome }}</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">本月收入</div>
                <div class="stat-value">&yen;{{ monthIncome }}</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">总客户数</div>
                <div class="stat-value">{{ totalCustomers }}</div>
            </div>
        </div>

        <!-- Row 2: 2 charts side by side -->
        <div class="chart-row">
            <div class="chart-card">
                <div class="chart-header">
                    <h3 class="chart-title">房间状态分布</h3>
                    <span class="chart-date">{{ currentDate }}</span>
                </div>
                <div id="RoomEchart" :style="{ width: '100%', height: '340px' }" ref="RoomEchart"></div>
            </div>
            <div class="chart-card">
                <div class="chart-header">
                    <h3 class="chart-title">本月营收趋势</h3>
                    <span class="chart-date">按月统计</span>
                </div>
                <div id="MonthEchart" :style="{ width: '100%', height: '340px' }" ref="MonthEchart"></div>
            </div>
        </div>

        <!-- Row 3: 2 charts side by side -->
        <div class="chart-row">
            <div class="chart-card">
                <div class="chart-header">
                    <h3 class="chart-title">近4周营收</h3>
                    <span class="chart-date">按周统计</span>
                </div>
                <div id="WeekEchart" :style="{ width: '100%', height: '340px' }" ref="WeekEchart"></div>
            </div>
            <div class="chart-card">
                <div class="chart-header">
                    <h3 class="chart-title">订单状态分布</h3>
                    <span class="chart-date">不含已删除</span>
                </div>
                <div id="StateEchart" :style="{ width: '100%', height: '340px' }" ref="StateEchart"></div>
            </div>
        </div>

        <!-- Row 4: Recent orders table -->
        <div class="table-card">
            <div class="chart-header">
                <h3 class="chart-title">最近订单</h3>
                <span class="chart-date">最新8条</span>
            </div>
            <table class="order-table">
                <thead>
                    <tr>
                        <th>订单号</th>
                        <th>客户</th>
                        <th>房间号</th>
                        <th>入住日期</th>
                        <th>退房日期</th>
                        <th>金额</th>
                        <th>状态</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="order in recentOrders" :key="order.id">
                        <td>{{ order.id }}</td>
                        <td>{{ order.username }}</td>
                        <td>{{ order.roomCode }}</td>
                        <td>{{ formatDate(order.startDate) }}</td>
                        <td>{{ formatDate(order.endDate) }}</td>
                        <td>&yen;{{ order.total }}</td>
                        <td>
                            <span :class="['state-tag', 'tag-' + order.state]">{{ order.state }}</span>
                        </td>
                    </tr>
                    <tr v-if="recentOrders.length === 0">
                        <td colspan="7" class="empty-row">暂无订单数据</td>
                    </tr>
                </tbody>
            </table>
        </div>
    </div>
</template>

<script lang="ts">
import { defineComponent, onMounted, onUnmounted, ref } from 'vue';
import * as echarts from 'echarts';
import request from '@/utils/request';

export default defineComponent({
    name: 'DashboardView',
    setup() {
        const todayData = ref<any>({});
        const roomData = ref<any>({});
        const weekIncome = ref<string>('0');
        const monthIncome = ref<string>('0');
        const totalCustomers = ref<number>(0);
        const recentOrders = ref<any[]>([]);

        const RoomEchart = ref<HTMLElement | null>(null);
        const MonthEchart = ref<HTMLElement | null>(null);
        const WeekEchart = ref<HTMLElement | null>(null);
        const StateEchart = ref<HTMLElement | null>(null);

        let roomChart: echarts.ECharts | null = null;
        let monthChart: echarts.ECharts | null = null;
        let weekChart: echarts.ECharts | null = null;
        let stateChart: echarts.ECharts | null = null;

        const resizeHandler = () => {
            roomChart?.resize();
            monthChart?.resize();
            weekChart?.resize();
            stateChart?.resize();
        };

        const currentDate = ref(new Date().toLocaleDateString('zh-CN', {
            year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
        }));

        const formatDate = (date: any) => {
            if (!date) return '-';
            const d = new Date(date);
            const y = d.getFullYear();
            const m = String(d.getMonth() + 1).padStart(2, '0');
            const day = String(d.getDate()).padStart(2, '0');
            return `${y}-${m}-${day}`;
        };

        const loadData = () => {
            // 今日运营数据
            request.get('/h/order/todayData').then((res: any) => {
                if (res.code === '200') todayData.value = res.data;
            }).catch(() => { todayData.value = {}; });

            // 房间状态数据
            request.get('/h/room/roomData').then((res: any) => {
                if (res.code === '200') {
                    roomData.value = res.data;
                    initRoomChart(res.data);
                }
            }).catch(() => { roomData.value = {}; });

            // 收入概览
            request.get('/h/order/getMoneyData').then((res: any) => {
                if (res.code === '200' && res.data) {
                    weekIncome.value = res.data.weekIncome || '0';
                    monthIncome.value = res.data.monthIncome || '0';
                }
            }).catch(() => {});

            // 月度营收数据
            request.get('/h/order/getMonthData').then((res: any) => {
                if (res.code === '200' && res.data) {
                    initMonthChart(res.data);
                }
            }).catch(() => {});

            // 周度营收数据
            request.get('/h/order/getWeekData').then((res: any) => {
                if (res.code === '200' && res.data) {
                    initWeekChart(res.data);
                }
            }).catch(() => {});

            // 订单状态分布
            request.get('/h/order/stateData').then((res: any) => {
                if (res.code === '200' && res.data) {
                    initStateChart(res.data);
                }
            }).catch(() => {});

            // 总客户数
            request.get('/h/user', { params: { pageNum: 1, pageSize: 1 } }).then((res: any) => {
                if (res.code === '200' && res.data) {
                    totalCustomers.value = res.data.total || 0;
                }
            }).catch(() => { totalCustomers.value = 0; });

            // 最近订单
            request.get('/h/order', { params: { pageNum: 1, pageSize: 8 } }).then((res: any) => {
                if (res.code === '200' && res.data) {
                    recentOrders.value = res.data.records || [];
                }
            }).catch(() => { recentOrders.value = []; });
        };

        const tooltipStyle = {
            backgroundColor: '#FFFFFF',
            borderColor: '#E5DDD2',
            borderWidth: 1,
            textStyle: { color: '#2D2926', fontSize: 13 }
        };

        const initRoomChart = (data: any) => {
            if (!RoomEchart.value) return;
            if (roomChart) { roomChart.dispose(); }
            roomChart = echarts.init(RoomEchart.value);
            roomChart.setOption({
                tooltip: { trigger: 'item', ...tooltipStyle },
                legend: {
                    orient: 'vertical', left: 'left',
                    textStyle: { color: '#7C7468', fontSize: 13 }
                },
                series: [{
                    name: '房间状态',
                    type: 'pie',
                    radius: ['45%', '70%'],
                    center: ['55%', '50%'],
                    itemStyle: { borderRadius: 6, borderColor: '#FFFFFF', borderWidth: 2 },
                    label: { show: true, fontSize: 13, color: '#2D2926' },
                    data: [
                        { value: data['空闲'] || 0, name: '空闲', itemStyle: { color: '#5B8C5A' } },
                        { value: data['预订'] || 0, name: '预订', itemStyle: { color: '#D4A057' } },
                        { value: data['入住'] || 0, name: '入住', itemStyle: { color: '#B8865C' } },
                    ],
                    emphasis: {
                        itemStyle: { shadowBlur: 0 },
                        label: { fontSize: 14, fontWeight: '600' }
                    }
                }]
            });
        };

        const initMonthChart = (data: any) => {
            if (!MonthEchart.value) return;
            if (monthChart) { monthChart.dispose(); }
            monthChart = echarts.init(MonthEchart.value);
            monthChart.setOption({
                tooltip: { trigger: 'axis', ...tooltipStyle,
                    formatter: (params: any) => {
                        const p = params[0];
                        return `${p.name}<br/>营收: ¥${p.value}`;
                    }
                },
                grid: { left: 50, right: 20, top: 20, bottom: 30 },
                xAxis: {
                    type: 'category',
                    data: data.months || [],
                    axisLine: { lineStyle: { color: '#E5DDD2' } },
                    axisLabel: { color: '#7C7468', fontSize: 12 },
                    axisTick: { show: false }
                },
                yAxis: {
                    type: 'value',
                    axisLine: { show: false },
                    axisLabel: { color: '#7C7468', fontSize: 12 },
                    splitLine: { lineStyle: { color: '#EDE8DF' } }
                },
                series: [{
                    name: '月营收',
                    type: 'bar',
                    data: data.amounts || [],
                    barWidth: '40%',
                    itemStyle: { color: '#B8865C', borderRadius: [4, 4, 0, 0] }
                }]
            });
        };

        const initWeekChart = (data: any) => {
            if (!WeekEchart.value) return;
            if (weekChart) { weekChart.dispose(); }
            weekChart = echarts.init(WeekEchart.value);
            weekChart.setOption({
                tooltip: { trigger: 'axis', ...tooltipStyle,
                    formatter: (params: any) => {
                        const p = params[0];
                        return `${p.name}<br/>营收: ¥${p.value}`;
                    }
                },
                grid: { left: 50, right: 20, top: 20, bottom: 30 },
                xAxis: {
                    type: 'category',
                    data: data.weeks || [],
                    axisLine: { lineStyle: { color: '#E5DDD2' } },
                    axisLabel: { color: '#7C7468', fontSize: 12 },
                    axisTick: { show: false }
                },
                yAxis: {
                    type: 'value',
                    axisLine: { show: false },
                    axisLabel: { color: '#7C7468', fontSize: 12 },
                    splitLine: { lineStyle: { color: '#EDE8DF' } }
                },
                series: [{
                    name: '周营收',
                    type: 'bar',
                    data: data.amounts || [],
                    barWidth: '40%',
                    itemStyle: { color: '#5B8C5A', borderRadius: [4, 4, 0, 0] }
                }]
            });
        };

        const initStateChart = (data: any) => {
            if (!StateEchart.value) return;
            if (stateChart) { stateChart.dispose(); }
            stateChart = echarts.init(StateEchart.value);
            stateChart.setOption({
                tooltip: { trigger: 'item', ...tooltipStyle },
                legend: {
                    orient: 'vertical', left: 'left',
                    textStyle: { color: '#7C7468', fontSize: 13 }
                },
                series: [{
                    name: '订单状态',
                    type: 'pie',
                    radius: ['45%', '70%'],
                    center: ['55%', '50%'],
                    itemStyle: { borderRadius: 6, borderColor: '#FFFFFF', borderWidth: 2 },
                    label: { show: true, fontSize: 13, color: '#2D2926' },
                    data: [
                        { value: data['预订'] || 0, name: '预订', itemStyle: { color: '#D4A057' } },
                        { value: data['入住'] || 0, name: '入住', itemStyle: { color: '#B8865C' } },
                        { value: data['完成'] || 0, name: '完成', itemStyle: { color: '#5B8C5A' } },
                        { value: data['取消'] || 0, name: '取消', itemStyle: { color: '#9B9485' } },
                    ],
                    emphasis: {
                        itemStyle: { shadowBlur: 0 },
                        label: { fontSize: 14, fontWeight: '600' }
                    }
                }]
            });
        };

        onMounted(() => {
            loadData();
            window.addEventListener('resize', resizeHandler);
        });

        onUnmounted(() => {
            window.removeEventListener('resize', resizeHandler);
            if (roomChart) { roomChart.dispose(); roomChart = null; }
            if (monthChart) { monthChart.dispose(); monthChart = null; }
            if (weekChart) { weekChart.dispose(); weekChart = null; }
            if (stateChart) { stateChart.dispose(); stateChart = null; }
        });

        return {
            RoomEchart, MonthEchart, WeekEchart, StateEchart,
            todayData, roomData, weekIncome, monthIncome,
            totalCustomers, recentOrders, currentDate, formatDate
        };
    }
});
</script>

<style scoped>
.dashboard-page {
    padding: 24px;
    font-family: 'Inter', 'Noto Serif SC', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

/* Stat cards row */
.stat-cards {
    display: flex;
    gap: 16px;
    margin-bottom: 24px;
    flex-wrap: wrap;
}
.stat-card {
    flex: 1;
    min-width: 140px;
    padding: 20px 24px;
    background: #FFFFFF;
    border: 1px solid #E5DDD2;
    border-radius: 10px;
    box-shadow: 0 1px 3px 0 rgba(120, 100, 80, 0.06);
}
.stat-label {
    font-size: 13px;
    color: #7C7468;
    font-weight: 500;
    margin-bottom: 8px;
    letter-spacing: 0.03em;
}
.stat-value {
    font-size: 28px;
    font-weight: 700;
    color: #1A1612;
    letter-spacing: -0.02em;
}

/* Chart rows */
.chart-row {
    display: flex;
    gap: 16px;
    margin-bottom: 24px;
}
.chart-card {
    flex: 1;
    min-width: 0;
    background: #FFFFFF;
    border: 1px solid #E5DDD2;
    border-radius: 10px;
    padding: 20px;
    box-shadow: 0 1px 3px 0 rgba(120, 100, 80, 0.06);
}
.chart-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
}
.chart-title {
    font-size: 16px;
    font-weight: 600;
    color: #1A1612;
    margin: 0;
}
.chart-date {
    font-size: 13px;
    color: #7C7468;
}

/* Table card */
.table-card {
    background: #FFFFFF;
    border: 1px solid #E5DDD2;
    border-radius: 10px;
    padding: 20px;
    box-shadow: 0 1px 3px 0 rgba(120, 100, 80, 0.06);
}
.order-table {
    width: 100%;
    border-collapse: collapse;
}
.order-table th {
    text-align: left;
    font-size: 13px;
    font-weight: 500;
    color: #7C7468;
    padding: 10px 12px;
    border-bottom: 1px solid #E5DDD2;
    white-space: nowrap;
}
.order-table td {
    font-size: 14px;
    color: #2D2926;
    padding: 12px 12px;
    border-bottom: 1px solid #EDE8DF;
}
.order-table tbody tr:last-child td {
    border-bottom: none;
}
.empty-row {
    text-align: center;
    color: #7C7468;
    padding: 24px 12px !important;
}

/* State tags - Claude warm palette */
.state-tag {
    display: inline-block;
    padding: 2px 10px;
    border-radius: 6px;
    font-size: 12px;
    font-weight: 500;
    line-height: 20px;
}
.tag-预订 {
    background: #FBF4E8;
    color: #B8863E;
}
.tag-入住 {
    background: #F5F0E8;
    color: #A6763F;
}
.tag-完成 {
    background: #EBF3EA;
    color: #4A7349;
}
.tag-取消 {
    background: #F5F2EF;
    color: #6E635A;
}

/* Responsive */
@media (max-width: 1200px) {
    .chart-row {
        flex-direction: column;
    }
}
@media (max-width: 768px) {
    .stat-cards {
        flex-wrap: wrap;
    }
    .stat-card {
        flex: 1 1 calc(50% - 8px);
        min-width: calc(50% - 8px);
    }
}
</style>
