package com.archive.mapper;

import com.archive.dto.UserVO;
import com.archive.entity.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 系统用户 Mapper
 *
 * @author archive-system
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 分页查询用户列表（关联角色信息）
     *
     * @param page     分页参数
     * @param keyword  搜索关键字（用户名/真实姓名）
     * @param roleCode 角色编码（可选）
     * @param status   状态（可选）
     * @return 用户视图对象分页结果
     */
    IPage<UserVO> selectUserPage(Page page, @Param("keyword") String keyword, @Param("roleCode") String roleCode, @Param("status") Integer status);
}
