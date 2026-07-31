package com.archive.mapper;

import com.archive.entity.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 产品 Mapper
 *
 * @author archive-system
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
