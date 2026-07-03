package com.homestay.homestay.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.homestay.homestay.entity.HRoomImg;
import com.homestay.homestay.entity.SysFile;
import com.homestay.homestay.entity.SysUser;
import com.homestay.homestay.mapper.SysFileMapper;
import com.homestay.homestay.service.HRoomImgService;
import com.homestay.homestay.service.SysFileService;
import com.homestay.homestay.service.SysUserService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author zhangxilong
 * @since 2022-11-26 09:34:37
 */
@Service
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements SysFileService {
    @Resource
    private SysUserService userService;
    @Resource
    @Lazy
    private HRoomImgService hRoomImgService;

    /**
     * 解析loginId中的用户ID（支持 front: 和 admin: 前缀）
     */
    private Integer parseLoginId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        String loginIdStr = loginId.toString();
        if (loginIdStr.contains(":")) {
            loginIdStr = loginIdStr.substring(loginIdStr.indexOf(":") + 1);
        }
        try {
            return Convert.toInt(loginIdStr);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void doUploadSuccess(MultipartFile file, String uuid, String filePath) {
        SysFile sysFile = new SysFile();
        if (file.getSize() > 0) {
            sysFile.setUuid(uuid);
            sysFile.setName(uuid + "_" + file.getOriginalFilename());
            sysFile.setType(file.getContentType());
            sysFile.setPath(filePath);
            sysFile.setSize(file.getSize());
            sysFile.setFormatSize(readableFileSize(file.getSize()));
            sysFile.setCreateTime(new Date());
            //设置操作者id（支持 front: 和 admin: 前缀）
            Object loginId = StpUtil.getLoginIdDefaultNull();
            Integer userId = parseLoginId(loginId);
            if (userId != null) {
                sysFile.setUserId(userId);
                SysUser user = userService.getById(userId);
                if (user != null){
                    sysFile.setUsername(user.getUsername());
                }
            } else {
                sysFile.setUsername("未知,未获取到userId");
            }
            this.save(sysFile);
        }
    }

    /**
     * 分页获取文件列表
     *
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Override
    public Page<SysFile> getSysFileList(Integer pageNum, Integer pageSize,String search) {
        LambdaQueryWrapper<SysFile> wrapper = Wrappers.<SysFile>lambdaQuery();
        if (StrUtil.isNotBlank(search)) {
            wrapper.like(SysFile::getUserId, search);
        }
        Page<SysFile> page = this.page(new Page<>(pageNum, pageSize), wrapper.orderByDesc(SysFile::getId));
        return page;
    }

    /**
     * 根据id删除file，并在对应的目录删除
     * 同时删除roomImg表中的记录
     * @param fileId
     * @return
     */
    @Override
    public boolean delByFileId(Long fileId) {
        String filePath = System.getProperty("user.dir") + "/src/main/resources/files/";
        // 先获取文件名
        SysFile sysFile = this.getById(fileId);
        if (sysFile == null) {
            return false;
        }
        String delPath = filePath+sysFile.getName();
        // 先删除数据库中的记录，再删除文件
        boolean b = this.removeById(fileId);
        // 同时删除roomImg表中的记录
        LambdaQueryWrapper<HRoomImg> wrapper = Wrappers.<HRoomImg>lambdaQuery();
        wrapper.eq(HRoomImg::getFileId,fileId);
        hRoomImgService.remove(wrapper);
        if (b){
            FileUtil.del(delPath);
        }
        return b;
    }

    @Override
    public int delByFileIds(List<Long> ids) {
        int res = 0;
        if (ids.isEmpty()){
            return 0;
        }else {
            for (Long id : ids) {
                boolean b = delByFileId(id);
                if (b){
                    res ++;
                }
            }
        }
        return res;
    }


    /**
     * 文件大小智能转换
     * 会将文件大小转换为最大满足单位
     *
     * @param size（文件大小，单位为B）
     * @return
     */
    public static String readableFileSize(long size) {
        if (size <= 0) {
            return "0";
        }
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return new DecimalFormat("#,###.##").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }

    /**
     * 文件大小智能转换
     * 会将文件大小转换为当前单位到最大满足单位（满足GB: 包含B,KB,MB,GB）
     *
     * @param size（文件大小，单位为B）
     * @return
     */
    public static Map<String, BigDecimal> readableFileSizeMap(long size) {
        Map<String, BigDecimal> map = new HashMap<>();
        if (size <= 0) {
            return map;
        }
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        for (int i = 0; i <= digitGroups; i++) {
            map.put(units[i], new BigDecimal(size / Math.pow(1024, i)));
        }
        return map;
    }


}
