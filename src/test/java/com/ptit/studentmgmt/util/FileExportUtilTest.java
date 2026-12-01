package com.ptit.studentmgmt.util;

import com.ptit.studentmgmt.common.dto.StudentResultDTO;
import com.ptit.studentmgmt.common.util.FileExportUtil;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

public class FileExportUtilTest {
    public static void main(String[] args) throws Exception {
        File tempFile = File.createTempFile("test_export_", ".csv");
        tempFile.deleteOnExit();

        List<StudentResultDTO> list = Arrays.asList(
                new StudentResultDTO("N24DTCN022", "Lu Nhựt Đình", 9.0, 8.5, 9.5, 9.0, "Xuất sắc"),
                new StudentResultDTO("N24DTCN048", "Phan Trung Kiên", 8.5, 8.0, 8.5, 8.33, "Giỏi")
        );

        FileExportUtil.exportStudentsToCsv(tempFile, list);

        byte[] bytes = Files.readAllBytes(tempFile.toPath());
        assert bytes.length >= 3 : "File xuất không được rỗng!";
        assert bytes[0] == (byte) 0xEF && bytes[1] == (byte) 0xBB && bytes[2] == (byte) 0xBF : "Thiếu UTF-8 BOM ở đầu file!";

        String content = new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8);
        String[] lines = content.trim().split("\\R");
        assert lines.length == 3 : "Phải có 1 dòng tiêu đề + 2 dòng dữ liệu!";
        assert lines[1].contains("N24DTCN022") && lines[1].contains("Lu Nhựt Đình") : "Dữ liệu dòng 1 không khớp!";

        System.out.println(">>> [PASS] Test FileExportUtilTest thành công! Xuất CSV chuẩn UTF-8 BOM.");
    }
}
