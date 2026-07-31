package com.archive.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 档案表
 *
 * @author archive-system
 */
@Data
@TableName("archive")
public class Archive {

    /**
     * 档案ID
     */
    @TableId(type = IdType.AUTO)
    private Long archiveId;

    /**
     * 产品ID
     */
    private Long productId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 标准价格
     */
    private BigDecimal standardPrice;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新人ID
     */
    private Long updatedBy;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
