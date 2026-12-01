package com.ptit.studentmgmt.common.util;

import com.ptit.studentmgmt.common.dto.StudentResultDTO;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class FileExportUtil {
    private FileExportUtil() {}

    /**
     * Xuất danh sách kết quả sinh viên ra file CSV chuẩn UTF-8 kèm BOM để mở trực tiếp bằng Excel.
     */
    public static void exportStudentsToCsv(File targetFile, List<StudentResultDTO> students) throws Exception {
        if (targetFile == null) {
            throw new IllegalArgumentException("Đường dẫn file xuất không hợp lệ.");
        }
        try (FileOutputStream fos = new FileOutputStream(targetFile);
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(fos, StandardCharsets.UTF_8))) {
            // Ghi UTF-8 BOM (0xEF, 0xBB, 0xBF) để Excel trên Windows không lỗi font tiếng Việt
            fos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

            writer.write("STT,MSSV,HoTen,DiemToan,DiemVan,DiemAnh,DiemTrungBinh,XepLoai");
            writer.newLine();

            if (students != null) {
                int stt = 1;
                for (StudentResultDTO s : students) {
                    String line = String.format("%d,%s,%s,%.2f,%.2f,%.2f,%.2f,%s",
                            stt++,
                            escapeCsv(s.getStudentId()),
                            escapeCsv(s.getFullName()),
                            s.getMathScore(),
                            s.getLiteratureScore(),
                            s.getEnglishScore(),
                            s.getAverageScore(),
                            escapeCsv(s.getAcademicRank()));
                    writer.write(line);
                    writer.newLine();
                }
            }
            writer.flush();
        }
    }

    private static String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
