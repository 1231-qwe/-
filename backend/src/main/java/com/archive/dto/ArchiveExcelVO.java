package com.archive.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 档案Excel导入/导出VO
 * 用于 EasyExcel 读取和写入 Excel 文件
 *
 * @author archive-system
 */
@Data
@ColumnWidth(20)
@ContentRowHeight(20)
public class ArchiveExcelVO {

    @ExcelProperty(value = "产品名称", index = 0)
    @ColumnWidth(25)
    private String productName;

    @ExcelProperty(value = "产品型号", index = 1)
    @ColumnWidth(25)
    private String productModel;

    @ExcelProperty(value = "产品分类", index = 2)
    private String categoryName;

    @ExcelProperty(value = "项目名称", index = 3)
    @ColumnWidth(25)
    private String projectName;

    @ExcelProperty(value = "项目编码", index = 4)
    private String projectCode;

    @ExcelProperty(value = "项目负责人", index = 5)
    private String projectLeader;

    @ExcelProperty(value = "标准价格", index = 6)
    private BigDecimal standardPrice;

    @ExcelProperty(value = "备注", index = 7)
    @ColumnWidth(40)
    private String remarks;
}
