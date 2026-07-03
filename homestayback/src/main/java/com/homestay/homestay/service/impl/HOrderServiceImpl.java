package com.homestay.homestay.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.homestay.homestay.entity.HOrder;
import com.homestay.homestay.entity.HRoom;
import com.homestay.homestay.entity.HUser;
import com.homestay.homestay.mapper.HOrderMapper;
import com.homestay.homestay.service.HOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.homestay.homestay.service.HRoomService;
import com.homestay.homestay.service.HUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author zhangxilong
 * @since 2022-12-06 16:32:19
 */
@Service
public class HOrderServiceImpl extends ServiceImpl<HOrderMapper, HOrder> implements HOrderService {
    @Resource
    private HRoomService hRoomService;
    @Resource
    private HUserService hUserService;

    // 条件查询构造器
    public LambdaQueryWrapper<HOrder> typeSearch(String search, String searchType) {
        LambdaQueryWrapper<HOrder> wrapper = Wrappers.<HOrder>lambdaQuery();
        if (StrUtil.isNotBlank(search)) {
            if (StrUtil.isNotBlank(searchType)) {
                if (searchType.equals("username")) {
                    wrapper.like(HOrder::getUsername, search);
                } else if (searchType.equals("idCard")) {
                    wrapper.like(HOrder::getIdCard, search);
                } else if (searchType.equals("phone")) {
                    wrapper.like(HOrder::getPhone, search);
                } else if (searchType.equals("roomId")) {
                    wrapper.eq(HOrder::getRoomId, Convert.toInt(search));
                } else if (searchType.equals("roomCode")) {
                    wrapper.like(HOrder::getRoomCode, search);
                } else {
                    wrapper.like(HOrder::getUsername, search);
                }
            } else {
                wrapper.like(HOrder::getUsername, search);
            }
        }
        return wrapper;
    }

    /**
     * 分页倒序获取订单列表，可指定搜索类型
     *
     * @param pageNum
     * @param pageSize
     * @param search
     * @param searchType
     * @return
     */
    @Override
    public Page<HOrder> getOrderPage(Integer pageNum, Integer pageSize, String search, String searchType) {
        return getOrderPage(pageNum, pageSize, search, searchType, null);
    }

    public Page<HOrder> getOrderPage(Integer pageNum, Integer pageSize, String search, String searchType, String state) {
        LambdaQueryWrapper<HOrder> wrapper = typeSearch(search, searchType);
        if (state != null && !state.isEmpty()) {
            wrapper.eq(HOrder::getState, state);
        }
        Page<HOrder> page = this.page(new Page<>(pageNum, pageSize), wrapper.orderByDesc(HOrder::getId));
        return page;
    }

    /**
     * 新增一个订单
     *
     * @param hOrder
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addOne(HOrder hOrder) {
        hOrder.setCreateTime(new Date());
        Object userId = StpUtil.getLoginIdDefaultNull();
        if (userId != null) {
            String userIdStr = userId.toString();
            if (userIdStr.startsWith("front:")) {
                userIdStr = userIdStr.replace("front:", "");
            }
            hOrder.setUserId(Convert.toInt(userIdStr));
        } else {
            hOrder.setUserId(0);
        }

        HRoom hRoom = hRoomService.getById(hOrder.getRoomId());
        if (hRoom == null) {
            return false;
        }
        // 校验房间是否空闲
        if (!"空闲".equals(hRoom.getState())) {
            return false;
        }
        // 默认设为预订状态
        hOrder.setState("预订");
        // 自动计算总价 = 房价 × 天数
        if (hRoom.getPrice() != null && hOrder.getDays() != null && hOrder.getDays() > 0) {
            hOrder.setTotal(hRoom.getPrice().multiply(BigDecimal.valueOf(hOrder.getDays())));
        }
        // 更新房间状态为预订
        hRoom.setState("预订");
        hRoom.setEndTime(hOrder.getEndDate());
        hRoomService.updateById(hRoom);
        boolean save = this.save(hOrder);
        return save;
    }

    /**
     * 取消预订的操作
     *
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean CancelOrder(Long id) {
        HOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        // 只有预订状态的订单才能取消
        if (!"预订".equals(order.getState())) {
            return false;
        }
        order.setStatus(2); //关闭订单，并非删除
        order.setState("取消");
        boolean b = this.updateById(order);
        updateRoomEndTime(order.getRoomId());
        return b;
    }

    /**
     * 订单取消预订时，查看该订单中房间room是否有其他预约订单，有则把房间最终服务时间改为其余订单的截止时间
     */
    public boolean updateRoomEndTime(Integer roomId) {
        LambdaQueryWrapper<HOrder> wrapper = Wrappers.<HOrder>lambdaQuery();
        wrapper.eq(HOrder::getRoomId, roomId);
        wrapper.eq(HOrder::getState, "预订");
        List<HOrder> orders = this.list(wrapper.orderByDesc(HOrder::getId));
        HRoom room = hRoomService.getById(roomId);
        if (room == null) {
            return false;
        }
        if (!orders.isEmpty()) {
            room.setState("预订");
            room.setEndTime(orders.stream().findFirst().get().getEndDate());
        } else {
            room.setState("空闲");
            room.setEndTime(null);
        }
        boolean b = hRoomService.updateById(room);
        return b;
    }

    /**
     * @param pageNum
     * @param pageSize
     * @param search
     * @param searchType
     * @return 获取预约中的page
     */
    @Override
    public Page<HOrder> getSubscribePage(Integer pageNum, Integer pageSize, String search, String searchType) {
        LambdaQueryWrapper<HOrder> wrapper = typeSearch(search, searchType);
        wrapper.eq(HOrder::getState, "预订");
        Page<HOrder> page = this.page(new Page<>(pageNum, pageSize), wrapper.orderByDesc(HOrder::getId));
        return page;
    }

    /**
     * 修改预订、办理入住
     *
     * @param hOrder
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrder(HOrder hOrder) {
        // 先从数据库查原始订单
        HOrder dbOrder = this.getById(hOrder.getId());
        if (dbOrder == null) {
            return false;
        }
        HRoom room = hRoomService.getById(dbOrder.getRoomId());
        if (room == null) {
            return false;
        }
        if ("入住".equals(hOrder.getState())) {
            // 办理入住：只有预订状态的订单才能入住
            if (!"预订".equals(dbOrder.getState())) {
                return false;
            }
            room.setState("入住");
            hRoomService.updateById(room);
            dbOrder.setState("入住");
        } else {
            // 编辑操作：只允许编辑预订中的订单
            if (!"预订".equals(dbOrder.getState())) {
                return false;
            }
            dbOrder.setUpdateTime(new Date());
            if (hOrder.getStartDate() != null) dbOrder.setStartDate(hOrder.getStartDate());
            if (hOrder.getEndDate() != null) {
                dbOrder.setEndDate(hOrder.getEndDate());
                room.setEndTime(hOrder.getEndDate());
                hRoomService.updateById(room);
            }
            if (hOrder.getAmount() != null) dbOrder.setAmount(hOrder.getAmount());
            if (hOrder.getRemark() != null) dbOrder.setRemark(hOrder.getRemark());
        }
        boolean b = this.updateById(dbOrder);
        return b;
    }

    /**
     * 支付订单
     *
     * @param orderId
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payHandle(Long orderId) {
        HOrder byId = this.getById(orderId);
        if (byId == null) {
            return false;
        }
        // 已取消/已删除/已完成的订单不能收款
        if ("取消".equals(byId.getState()) || "删除".equals(byId.getState()) || "完成".equals(byId.getState())) {
            return false;
        }
        // 已支付的订单不能重复支付
        if (byId.getPayState() != null && byId.getPayState() == 1) {
            return false;
        }
        byId.setPayState(1);
        boolean b = this.updateById(byId);
        return b;
    }

    /**
     * @param pageNum
     * @param pageSize
     * @param search
     * @param searchType
     * @return 获取入住中的page
     */
    @Override
    public Page<HOrder> getCheckPage(Integer pageNum, Integer pageSize, String search, String searchType) {
        LambdaQueryWrapper<HOrder> wrapper = typeSearch(search, searchType);
        wrapper.eq(HOrder::getState, "入住").eq(HOrder::getStatus, 0);
        Page<HOrder> page = this.page(new Page<>(pageNum, pageSize), wrapper.orderByDesc(HOrder::getId));
        return page;
    }

    /**
     * @param pageNum
     * @param pageSize
     * @param search
     * @param searchType
     * @return 获取需要退房的订单（入住中且endDate已过或为今天）
     */
    @Override
    public Page<HOrder> getCheckOutPage(Integer pageNum, Integer pageSize, String search, String searchType) {
        LambdaQueryWrapper<HOrder> wrapper = typeSearch(search, searchType);
        wrapper.eq(HOrder::getState, "入住").eq(HOrder::getStatus, 0);
        wrapper.le(HOrder::getEndDate, new java.sql.Date(System.currentTimeMillis()));
        Page<HOrder> page = this.page(new Page<>(pageNum, pageSize), wrapper.orderByAsc(HOrder::getEndDate));
        return page;
    }

    /**
     * 续住操作
     *
     * @param orderId
     * @param days
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean orderPlus(Long orderId, Integer days) {
        if (days == null || days <= 0) {
            return false;
        }
        HOrder order = this.getById(orderId);
        if (order == null) {
            return false;
        }
        // 只有入住中的订单才能续住
        if (!"入住".equals(order.getState())) {
            return false;
        }
        HRoom room = hRoomService.getById(order.getRoomId());
        if (room == null) {
            return false;
        }
        order.setDays(order.getDays() + days);
        order.setPayState(0);
        BigDecimal oldTotal = order.getTotal() == null ? BigDecimal.ZERO : order.getTotal();
        BigDecimal price = room.getPrice() == null ? BigDecimal.ZERO : room.getPrice();
        order.setTotal(oldTotal.add(price.multiply(BigDecimal.valueOf(days))));
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(order.getEndDate());
        calendar.add(Calendar.DATE, days);
        order.setEndDate(calendar.getTime());
        room.setEndTime(order.getEndDate());
        hRoomService.updateById(room);
        boolean b = this.updateById(order);
        return b;
    }

    /**
     * 退房操作
     *
     * @param hOrder
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkout(HOrder hOrder) {
        if (hOrder == null || hOrder.getId() == null) {
            return false;
        }
        // 先从数据库查原始订单，避免前端传入数据不完整
        HOrder order = this.getById(hOrder.getId());
        if (order == null) {
            return false;
        }
        // 只有入住中的订单才能办理退房
        if (!"入住".equals(order.getState())) {
            return false;
        }
        // 校验支付状态
        if (order.getPayState() == null || order.getPayState() != 1) {
            return false;
        }
        order.setState("完成");
        order.setStatus(1);
        //更改房间服务截止日期
        updateRoomEndTime(order.getRoomId());
        boolean b = this.updateById(order);
        // 更新该订单用户总消费
        if (order.getUserId() != null && order.getTotal() != null) {
            hUserService.updateTotal(order.getUserId(), order.getTotal());
        }
        return b;
    }

    /**
     * 获取财务统计数据
     */
    @Override
    public Map<String, Object> getMoneyData() {
        Map<String, Object> result = new HashMap<>();
        // 总收入：所有已完成订单的SUM(total)
        LambdaQueryWrapper<HOrder> allWrapper = Wrappers.<HOrder>lambdaQuery();
        allWrapper.eq(HOrder::getStatus, 1);
        allWrapper.select(HOrder::getTotal);
        List<HOrder> allOrders = this.list(allWrapper);
        BigDecimal totalIncome = allOrders.stream()
                .map(HOrder::getTotal).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalIncome", totalIncome);

        // 本月收入（使用Date类型匹配实体字段）
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date monthStart = cal.getTime();
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date monthEnd = cal.getTime();
        LambdaQueryWrapper<HOrder> monthWrapper = Wrappers.<HOrder>lambdaQuery();
        monthWrapper.eq(HOrder::getStatus, 1);
        monthWrapper.ge(HOrder::getCreateTime, monthStart);
        monthWrapper.le(HOrder::getCreateTime, monthEnd);
        List<HOrder> monthOrders = this.list(monthWrapper);
        BigDecimal monthIncome = monthOrders.stream()
                .map(HOrder::getTotal).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("monthIncome", monthIncome);

        // 本周收入（使用新的Calendar避免与monthStart/End的cal冲突）
        Calendar weekCal = Calendar.getInstance();
        int dayOfWeek = weekCal.get(Calendar.DAY_OF_WEEK);
        int offset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - 2);
        weekCal.add(Calendar.DATE, -offset);
        weekCal.set(Calendar.HOUR_OF_DAY, 0);
        weekCal.set(Calendar.MINUTE, 0);
        weekCal.set(Calendar.SECOND, 0);
        weekCal.set(Calendar.MILLISECOND, 0);
        Date weekStart = weekCal.getTime();
        weekCal.add(Calendar.DATE, 6);
        weekCal.set(Calendar.HOUR_OF_DAY, 23);
        weekCal.set(Calendar.MINUTE, 59);
        weekCal.set(Calendar.SECOND, 59);
        weekCal.set(Calendar.MILLISECOND, 999);
        Date weekEnd = weekCal.getTime();
        LambdaQueryWrapper<HOrder> weekWrapper = Wrappers.<HOrder>lambdaQuery();
        weekWrapper.eq(HOrder::getStatus, 1);
        weekWrapper.ge(HOrder::getCreateTime, weekStart);
        weekWrapper.le(HOrder::getCreateTime, weekEnd);
        List<HOrder> weekOrders = this.list(weekWrapper);
        BigDecimal weekIncome = weekOrders.stream()
                .map(HOrder::getTotal).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("weekIncome", weekIncome);

        return result;
    }

    /**
     * 获取今日运营数据
     */
    @Override
    public Map<String, Object> getTodayData() {
        Map<String, Object> result = new HashMap<>();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());

        // 今日预入住：state=预订 且 startDate是今天
        LambdaQueryWrapper<HOrder> checkInWrapper = Wrappers.<HOrder>lambdaQuery();
        checkInWrapper.eq(HOrder::getState, "预订");
        checkInWrapper.apply("DATE_FORMAT(start_date, '%Y-%m-%d') = {0}", today);
        long todayCheckIn = this.count(checkInWrapper);
        result.put("todayCheckIn", todayCheckIn);

        // 今日预退房：state=入住 且 endDate是今天
        LambdaQueryWrapper<HOrder> checkOutWrapper = Wrappers.<HOrder>lambdaQuery();
        checkOutWrapper.eq(HOrder::getState, "入住");
        checkOutWrapper.apply("DATE_FORMAT(end_date, '%Y-%m-%d') = {0}", today);
        long todayCheckOut = this.count(checkOutWrapper);
        result.put("todayCheckOut", todayCheckOut);

        return result;
    }

    /**
     * 图表月视图，当前年中每月数据
     */
    @Override
    public Map<String, Object> getMonthData() {
        Map<String, Object> map = new HashMap<>();
        List<String> xAxis = new ArrayList<>();
        List<BigDecimal> seriesData = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        int currentMonth = cal.get(Calendar.MONTH) + 1; // 0-indexed
        int currentYear = cal.get(Calendar.YEAR);
        for (int i = currentMonth - 1; i >= 0; i--) {
            // 构建该月起止时间
            Calendar startCal = (Calendar) cal.clone();
            startCal.set(Calendar.MONTH, i);
            startCal.set(Calendar.DAY_OF_MONTH, 1);
            startCal.set(Calendar.HOUR_OF_DAY, 0);
            startCal.set(Calendar.MINUTE, 0);
            startCal.set(Calendar.SECOND, 0);
            startCal.set(Calendar.MILLISECOND, 0);
            Date monthStart = startCal.getTime();
            Calendar endCal = (Calendar) startCal.clone();
            endCal.set(Calendar.DAY_OF_MONTH, endCal.getActualMaximum(Calendar.DAY_OF_MONTH));
            endCal.set(Calendar.HOUR_OF_DAY, 23);
            endCal.set(Calendar.MINUTE, 59);
            endCal.set(Calendar.SECOND, 59);
            Date monthEnd = endCal.getTime();
            LambdaQueryWrapper<HOrder> wrapper = Wrappers.<HOrder>lambdaQuery();
            wrapper.ge(HOrder::getCreateTime, monthStart);
            wrapper.le(HOrder::getCreateTime, monthEnd);
            wrapper.eq(HOrder::getStatus, 1);
            List<HOrder> orders = this.list(wrapper);
            xAxis.add((i + 1) + "月");
            BigDecimal total = orders.stream()
                    .map(HOrder::getTotal).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            seriesData.add(total);
        }
        map.put("months", xAxis);
        map.put("amounts", seriesData);
        return map;
    }

    /**
     * 图表周视图，近一个月4周数据
     */
    @Override
    public Map<String, Object> getWeekData() {
        Map<String, Object> map = new HashMap<>();
        List<String> xAxis = new ArrayList<>();
        List<BigDecimal> seriesData = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        for (int i = 3; i >= 0; i--) {
            Calendar weekCal = (Calendar) cal.clone();
            weekCal.add(Calendar.DATE, -7 * i);
            int dayOfWeek = weekCal.get(Calendar.DAY_OF_WEEK);
            int offset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - 2);
            weekCal.add(Calendar.DATE, -offset);
            weekCal.set(Calendar.HOUR_OF_DAY, 0);
            weekCal.set(Calendar.MINUTE, 0);
            weekCal.set(Calendar.SECOND, 0);
            weekCal.set(Calendar.MILLISECOND, 0);
            Date weekStart = weekCal.getTime();
            weekCal.add(Calendar.DATE, 6);
            weekCal.set(Calendar.HOUR_OF_DAY, 23);
            weekCal.set(Calendar.MINUTE, 59);
            weekCal.set(Calendar.SECOND, 59);
            Date weekEnd = weekCal.getTime();
            LambdaQueryWrapper<HOrder> wrapper = Wrappers.<HOrder>lambdaQuery();
            wrapper.ge(HOrder::getCreateTime, weekStart);
            wrapper.le(HOrder::getCreateTime, weekEnd);
            wrapper.eq(HOrder::getStatus, 1);
            List<HOrder> orders = this.list(wrapper);
            // 简单用第几周标记
            Calendar tmpCal = (Calendar) cal.clone();
            tmpCal.add(Calendar.DATE, -7 * i);
            xAxis.add("第" + tmpCal.get(Calendar.WEEK_OF_YEAR) + "周");
            BigDecimal total = orders.stream()
                    .map(HOrder::getTotal).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            seriesData.add(total);
        }
        map.put("weeks", xAxis);
        map.put("amounts", seriesData);
        return map;
    }

    /**
     * 获取订单状态分布数据
     */
    @Override
    public Map<String, Object> getStateData() {
        Map<String, Object> result = new HashMap<>();
        // 查询所有未删除的订单，按状态分组统计
        LambdaQueryWrapper<HOrder> wrapper = Wrappers.<HOrder>lambdaQuery();
        wrapper.ne(HOrder::getState, "删除");
        wrapper.select(HOrder::getState);
        List<Map<String, Object>> maps = this.listMaps(wrapper);
        // 手动统计各状态数量
        Map<String, Integer> stateCount = new HashMap<>();
        stateCount.put("预订", 0);
        stateCount.put("入住", 0);
        stateCount.put("完成", 0);
        stateCount.put("取消", 0);
        for (Map<String, Object> m : maps) {
            String state = (String) m.get("state");
            if (state != null && stateCount.containsKey(state)) {
                stateCount.put(state, stateCount.get(state) + 1);
            }
        }
        result.putAll(stateCount);
        return result;
    }

    /**
     * 删除订单（仅设置状态，并非真实删除）
     *
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteHOrder(Long id) {
        HOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        // 入住中的订单不能直接刪除，需先辦理退房
        if ("入住".equals(order.getState())) {
            return false;
        }
        String oldState = order.getState();
        order.setState("删除");
        order.setRate(0);
        order.setStatus(3);
        boolean b = this.updateById(order);
        // 只有预订状态的订单删除时才需要恢复房间（完成/取消的订单已释放房间）
        if ("预订".equals(oldState)) {
            updateRoomEndTime(order.getRoomId());
        }
        return b;
    }

    /**
     * 获取当前登录用户所有订单
     *
     * @return
     */
    @Override
    public Page<HOrder> getUserOrders(Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<HOrder> wrapper = Wrappers.<HOrder>lambdaQuery();
        // 根据token取出当前用户id
        Object getLoginId = StpUtil.getLoginIdDefaultNull();
        if (getLoginId != null) {
            String loginIdStr = getLoginId.toString();
            if (loginIdStr.startsWith("front:")) {
                loginIdStr = loginIdStr.replace("front:", "");
            }
            Integer loginId = Convert.toInt(loginIdStr);
            wrapper.eq(HOrder::getUserId, loginId);
            Page<HOrder> page = this.page(new Page<>(pageNum, pageSize), wrapper.orderByDesc(HOrder::getId));
            return page;
        } else {
            return new Page<>(pageNum, pageSize);
        }
    }

    /**
     * 评价订单
     *
     * @param id
     * @param rate
     * @param comment
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean commentHandle(Long id, Integer rate, String comment) {
        HOrder order = this.getById(id);
        if (order == null){
            return false;
        }
        // 只有已完成的订单才能评价
        if (!"完成".equals(order.getState())) {
            return false;
        }
        // 防止重复评价（加权会累加）
        if (order.getRate() != null && order.getRate() > 0) {
            return false;
        }
        order.setRate(rate);
        order.setComment(comment);
        boolean b = this.updateById(order);
        // 对相应的room进行加权
        hRoomService.plusWeight(order.getRoomId(), rate);
        return b;
    }

    /**
     * 根据roomId获取有效评价
     *
     * @param pageNum
     * @param pageSize
     * @param roomId
     * @return
     */
    @Override
    public Page<HOrder> getComment(Integer pageNum, Integer pageSize, Integer roomId) {
        LambdaQueryWrapper<HOrder> wrapper = Wrappers.<HOrder>lambdaQuery();
        wrapper.eq(HOrder::getRoomId,roomId);
        wrapper.gt(HOrder::getRate,0); //分数大于0才算有效评价，以过滤未评价订单
        // 只返回想要的字段
        wrapper.select(HOrder::getId,HOrder::getUsername,HOrder::getRate,HOrder::getComment);
        Page<HOrder> page = this.page(new Page<>(pageNum, pageSize), wrapper);

        if (!page.getRecords().isEmpty()){
            List<HOrder> newRecords = page.getRecords();
            for (HOrder order : newRecords) {
               // 脱敏
                order.setUsername(DesensitizedUtil.chineseName(order.getUsername()));
            }
            page.setRecords(newRecords);
        }

        return page;
    }
}
