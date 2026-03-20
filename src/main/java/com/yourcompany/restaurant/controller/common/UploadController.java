package com.yourcompany.restaurant.controller.common;

import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.exception.BusinessException;
import com.yourcompany.restaurant.common.result.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class UploadController {

    @PostMapping("/image")
    public Result<?> uploadImage(@RequestParam("file") MultipartFile file,
                                 @RequestParam(value = "dir", required = false) String dir,
                                 HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        Long shopId = StaffContext.getShopId();
        if (shopId == null) {
            throw new BusinessException(401, "未登录");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString() + extension;

        String safeDir = normalizeDir(dir);
        String day = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String relPath = safeDir + "/" + shopId + "/" + day + "/" + filename;
        String uploadBaseDir = "D:/upload/images/";
        File dest = new File(uploadBaseDir + relPath);

        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }

        try {
            file.transferTo(dest);
            String scheme = request.getScheme();
            String serverName = request.getServerName();
            int serverPort = request.getServerPort();
            String contextPath = request.getContextPath();
            String portPart = (serverPort == 80 || serverPort == 443) ? "" : ":" + serverPort;
            String imageUrl = scheme + "://" + serverName + portPart + contextPath + "/images/" + relPath;
            return Result.success(imageUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败");
        }
    }

    private String normalizeDir(String dir) {
        if (dir == null) {
            return "misc";
        }
        String d = dir.trim().toLowerCase();
        if (d.isEmpty()) {
            return "misc";
        }
        if ("dish".equals(d) || "shop".equals(d) || "avatar".equals(d)) {
            return d;
        }
        return "misc";
    }
}
