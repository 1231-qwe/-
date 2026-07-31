package com.archive.utils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel 工具类
 * 基于 EasyExcel 3.3.2 实现读取、写入、下载模板
 *
 * @author archive-system
 */
@Slf4j
@Component
public class ExcelUtils {

    /**
     * 读取 Excel 文件
     *
     * @param inputStream 输入流
     * @param clazz       数据模型类
     * @param <T>         数据类型
     * @return 数据列表
     */
    public <T> List<T> readExcel(InputStream inputStream, Class<T> clazz) {
        List<T> dataList = new ArrayList<>();
        EasyExcel.read(inputStream, clazz, new AnalysisEventListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                dataList.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                log.info("Excel 读取完成，共 {} 条数据", dataList.size());
            }
        }).sheet().doRead();
        return dataList;
    }

    /**
     * 写入 Excel 文件到输出流
     *
     * @param outputStream 输出流
     * @param clazz        数据模型类
     * @param data         数据列表
     * @param sheetName    工作表名称
     * @param <T>          数据类型
     */
    public <T> void writeExcel(OutputStream outputStream, Class<T> clazz, List<T> data, String sheetName) {
        EasyExcel.write(outputStream, clazz)
                .sheet(sheetName)
                .doWrite(data);
    }

    /**
     * 导出 Excel 文件到 HTTP 响应
     *
     * @param response HTTP 响应
     * @param clazz    数据模型类
     * @param data     数据列表
     * @param fileName 文件名（不含扩展名）
     * @param sheetName 工作表名称
     * @param <T>      数据类型
     * @throws IOException IO 异常
     */
    public <T> void exportExcel(HttpServletResponse response, Class<T> clazz,
                                List<T> data, String fileName, String sheetName) throws IOException {
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), clazz)
                .sheet(sheetName)
                .doWrite(data);
    }

    /**
     * 下载 Excel 模板到 HTTP 响应
     *
     * @param response  HTTP 响应
     * @param clazz     数据模型类
     * @param fileName  文件名（不含扩展名）
     * @param sheetName 工作表名称
     * @param <T>       数据类型
     * @throws IOException IO 异常
     */
    public <T> void downloadTemplate(HttpServletResponse response, Class<T> clazz,
                                     String fileName, String sheetName) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), clazz)
                .sheet(sheetName)
                .doWrite(new ArrayList<>());
    }
}
