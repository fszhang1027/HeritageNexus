package com.sheng.heritagenexus.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import com.sheng.heritagenexus.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/files")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Value("${file.upload.path:${user.dir}/upload}")
    private String fileUploadPath;

    @Value("${fileBaseUrl:}")
    private String fileBaseUrl;

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择有效文件，不能上传空文件");
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.trim().isEmpty()) {
            return Result.error("文件名不能为空");
        }
        try {
            File uploadDir = new File(fileUploadPath);
            if (!uploadDir.exists()) {
                boolean mkdirSuccess = uploadDir.mkdirs();
                if (!mkdirSuccess) {
                    log.error("创建文件存储目录失败：{}", fileUploadPath);
                    return Result.error("创建文件存储目录失败");
                }
            }
            String newFileName = System.currentTimeMillis() + "-" + fileName;
            String realFilePath = Paths.get(fileUploadPath, newFileName).toString();
            FileUtil.writeBytes(file.getBytes(), realFilePath);
            log.info("文件上传成功：{}，存储路径：{}", newFileName, realFilePath);
            String url = fileBaseUrl + "/files/download/" + newFileName;
            return Result.success(url);
        } catch (IOException e) {
            log.error("文件上传失败：{}", fileName, e);
            return Result.error("文件上传失败，请稍后重试");
        }
    }

    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) {
        if (StrUtil.isEmpty(fileName)) {
            log.warn("文件下载失败：文件名不能为空");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try (OutputStream os = response.getOutputStream()) {
            String filePath = Paths.get(fileUploadPath, fileName).toString();
            File file = new File(filePath);

            if (!file.exists()) {
                log.warn("文件下载失败：文件不存在，路径：{}", filePath);
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            if (!file.isFile()) {
                log.warn("文件下载失败：路径不是文件，路径：{}", filePath);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            response.setCharacterEncoding("UTF-8");
            response.addHeader("Content-Disposition",
                    "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8").replace("+", "%20"));
            response.setContentType("application/octet-stream");

            byte[] bytes = FileUtil.readBytes(file);
            os.write(bytes);
            os.flush();
            log.info("文件下载成功：{}，路径：{}", fileName, filePath);
        } catch (Exception e) {
            log.error("文件下载失败：{}", fileName, e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/wang/upload")
    public Map<String, Object> wangEditorUpload(MultipartFile file) {
        Map<String, Object> resMap = new HashMap<>();
        resMap.put("errno", 0);

        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.trim().isEmpty() || file.isEmpty()) {
            log.warn("wangEditor文件上传失败：文件或文件名为空");
            resMap.put("errno", 1);
            resMap.put("data", CollUtil.newArrayList());
            return resMap;
        }

        String flag = System.currentTimeMillis() + "";
        try {
            String newFileName = flag + "-" + fileName;
            String realFilePath = Paths.get(fileUploadPath, newFileName).toString();
            FileUtil.writeBytes(file.getBytes(), realFilePath);
            log.info("wangEditor文件上传成功：{}，存储路径：{}", newFileName, realFilePath);

            String url = fileBaseUrl + "/files/download/" + newFileName;
            resMap.put("data", CollUtil.newArrayList(Dict.create().set("url", url)));
        } catch (Exception e) {
            log.error("wangEditor文件上传失败：{}", fileName, e);
            resMap.put("errno", 1);
            resMap.put("data", CollUtil.newArrayList());
        }
        return resMap;
    }
}
