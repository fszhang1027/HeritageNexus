package com.sheng.heritagenexus;

import com.sheng.heritagenexus.common.exception.CustomException;
import com.sheng.heritagenexus.controller.FileController;
import com.sheng.heritagenexus.service.FileStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class UploadTests {
    @Test
    void bothUploadRoutesUseGeneratedNamesAndCheckContent(@TempDir Path dir) throws Exception {
        FileStorage storage = new FileStorage(dir.resolve("uploads").toString(), "");
        FileController controller = new FileController(storage);
        var invalid = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[120]);
        assertThrows(CustomException.class, () -> controller.upload(invalid));
        assertEquals(1, controller.wangEditorUpload(invalid).get("errno"));

        byte[] image = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+aH8sAAAAASUVORK5CYII=");
        var file = new MockMultipartFile("file", "图片.PNG", "image/png", image);
        assertEquals(0, controller.wangEditorUpload(file).get("errno"));
        String url = controller.upload(file).getData();
        assertTrue(url.matches("/files/download/[0-9a-f-]{36}[.]png"));
        String name = url.substring(url.lastIndexOf('/') + 1);
        assertArrayEquals(image, Files.readAllBytes(storage.find(name)));
        assertEquals(200, controller.download(name).getStatusCodeValue());
        assertNull(storage.find("../" + name));
        assertThrows(CustomException.class, () -> storage.save(
                new MockMultipartFile("file", "test.mp4", "video/mp4", image)));
    }
}
