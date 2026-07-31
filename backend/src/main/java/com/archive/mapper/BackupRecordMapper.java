package com.archive.mapper;

import com.archive.entity.BackupRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 备份记录 Mapper
 *
 * @author archive-system
 */
@Mapper
public interface BackupRecordMapper extends BaseMapper<BackupRecord> {
}
