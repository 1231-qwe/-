package com.archive.config;

import com.archive.common.RoleCode;
import com.archive.entity.SysRole;
import com.archive.entity.SysUser;
import com.archive.mapper.SysRoleMapper;
import com.archive.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 数据初始化器 - 启动时检查并初始化角色和管理员账号
 */
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initRoles();
        initAdminUser();
    }

    /**
     * 初始化角色数据
     */
    private void initRoles() {
        Long roleCount = sysRoleMapper.selectCount(null);
        if (roleCount > 0) {
            log.info("角色数据已存在，跳过初始化");
            return;
        }

        log.info("开始初始化角色数据...");

        SysRole adminRole = new SysRole();
        adminRole.setRoleName("管理员");
        adminRole.setRoleCode(RoleCode.ADMIN.getCode());
        adminRole.setDescription("账号管理、权限配置、系统设置、数据备份");
        sysRoleMapper.insert(adminRole);

        SysRole marketRole = new SysRole();
        marketRole.setRoleName("市场维护人员");
        marketRole.setRoleCode(RoleCode.MARKET.getCode());
        marketRole.setDescription("新增、编辑、导入、维护所有产品项目档案");
        sysRoleMapper.insert(marketRole);

        SysRole viewerRole = new SysRole();
        viewerRole.setRoleName("普通查询人员");
        viewerRole.setRoleCode(RoleCode.VIEWER.getCode());
        viewerRole.setDescription("仅搜索、查看、导出，不可修改任何数据");
        sysRoleMapper.insert(viewerRole);

        log.info("角色数据初始化完成，共插入3条角色记录");
    }

    /**
     * 初始化管理员账号
     */
    private void initAdminUser() {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, "admin");
        Long userCount = sysUserMapper.selectCount(wrapper);

        if (userCount > 0) {
            log.info("管理员账号已存在，跳过初始化");
            return;
        }

        log.info("开始初始化管理员账号...");

        // 查询ADMIN角色ID
        LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(SysRole::getRoleCode, RoleCode.ADMIN.getCode());
        SysRole adminRole = sysRoleMapper.selectOne(roleWrapper);

        if (adminRole == null) {
            log.error("管理员角色未初始化，跳过管理员账号创建");
            return;
        }

        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPasswordHash(passwordEncoder.encode("123456"));
        admin.setRealName("系统管理员");
        admin.setRoleId(adminRole.getRoleId());
        admin.setEmail("admin@archive.com");
        admin.setPhone("13800000000");
        admin.setStatus(1);
        admin.setCreatedAt(LocalDateTime.now());
        admin.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.insert(admin);

        log.info("管理员账号初始化完成，用户名: admin，密码: 123456");
    }
}
