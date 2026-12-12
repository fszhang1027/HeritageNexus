package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.common.exception.CustomException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorage {
    private final Path root;
    private final String baseUrl;

    public FileStorage(@Value("${file.upload.path:${user.dir}/upload}") String directory,
                       @Value("${fileBaseUrl:}") String baseUrl) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
        this.baseUrl = baseUrl;
    }

    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new CustomException(400, "请选择非空文件");
        String original = file.getOriginalFilename();
        if (original == null || original.lastIndexOf('.') <= 0) {
            throw new CustomException(400, "文件缺少扩展名");
        }
        String suffix = original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        try (var in = file.getInputStream()) {
            if (!matches(suffix, in.readNBytes(16))) {
                throw new CustomException(400, "请选择格式正确的 JPG、PNG、WebP、GIF 图片或 MP4 视频");
            }
        }
        Files.createDirectories(root);
        String name = UUID.randomUUID() + "." + suffix;
        Path target = root.resolve(name);
        try (var in = file.getInputStream()) {
            Files.copy(in, target);
        }
        return baseUrl + "/files/download/" + name;
    }

    private boolean matches(String suffix, byte[] header) {
        if (header.length < 16) return false;
        String hex = HexFormat.of().formatHex(header);
        return switch (suffix) {
            case "jpg", "jpeg" -> hex.startsWith("ffd8ff");
            case "png" -> hex.startsWith("89504e470d0a1a0a0000000d49484452");
            case "gif" -> hex.startsWith("474946383761") || hex.startsWith("474946383961");
            case "webp" -> hex.startsWith("52494646") && hex.startsWith("57454250", 16);
            case "mp4" -> hex.startsWith("66747970", 8);
            default -> false;
        };
    }

    // 支持之前保存的中文文件名，下载时只读取目录中的普通文件。
    public Path find(String name) {
        if (name == null || name.isBlank() || name.contains("..") || name.contains("/")
                || name.contains("\\") || name.contains(":")) return null;
        Path path = root.resolve(name).normalize();
        return root.equals(path.getParent()) && Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) ? path : null;
    }
}
