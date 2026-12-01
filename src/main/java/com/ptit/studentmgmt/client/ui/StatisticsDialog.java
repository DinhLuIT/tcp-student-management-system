package com.ptit.studentmgmt.client.ui;

import com.ptit.studentmgmt.common.dto.StudentResultDTO;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class StatisticsDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final List<StudentResultDTO> students;

    public StatisticsDialog(Frame owner, List<StudentResultDTO> students) {
        super(owner, "Thống Kê Điểm Số & Biểu Đồ Trực Quan", true);
        this.students = students;
        initUI();
    }

    private void initUI() {
        setSize(960, 580);
        setMinimumSize(new Dimension(840, 500));
        setLocationRelativeTo(getOwner());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // 1. Thẻ tóm tắt số liệu
        int total = students != null ? students.size() : 0;
        double sumAvg = 0, maxAvg = 0, minAvg = total > 0 ? 10.0 : 0.0;
        double sumMath = 0, sumLit = 0, sumEng = 0;

        Map<String, Integer> rankCounts = new LinkedHashMap<>();
        rankCounts.put("Xuất sắc", 0);
        rankCounts.put("Giỏi", 0);
        rankCounts.put("Khá", 0);
        rankCounts.put("Trung bình", 0);
        rankCounts.put("Yếu", 0);

        if (total > 0) {
            for (StudentResultDTO s : students) {
                double avg = s.getAverageScore();
                sumAvg += avg;
                if (avg > maxAvg) maxAvg = avg;
                if (avg < minAvg) minAvg = avg;
                sumMath += s.getMathScore();
                sumLit += s.getLiteratureScore();
                sumEng += s.getEnglishScore();

                String r = s.getAcademicRank();
                rankCounts.put(r, rankCounts.getOrDefault(r, 0) + 1);
            }
        }

        double overallAvg = total > 0 ? sumAvg / total : 0.0;
        double avgMath = total > 0 ? sumMath / total : 0.0;
        double avgLit = total > 0 ? sumLit / total : 0.0;
        double avgEng = total > 0 ? sumEng / total : 0.0;

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        cardsPanel.add(createSummaryCard("Tổng Số Sinh Viên", String.valueOf(total), new Color(0, 123, 255)));
        cardsPanel.add(createSummaryCard("Điểm TB Chung", String.format("%.2f", overallAvg), new Color(40, 167, 69)));
        cardsPanel.add(createSummaryCard("Điểm TB Cao Nhất", String.format("%.2f", maxAvg), new Color(23, 162, 184)));
        cardsPanel.add(createSummaryCard("Điểm TB Thấp Nhất", String.format("%.2f", minAvg), new Color(220, 53, 69)));
        mainPanel.add(cardsPanel, BorderLayout.NORTH);

        // 2. Khu vực 2 biểu đồ
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        chartsPanel.add(new PieChartPanel(rankCounts, total));
        chartsPanel.add(new BarChartPanel(avgMath, avgLit, avgEng));
        mainPanel.add(chartsPanel, BorderLayout.CENTER);

        // 3. Nút đóng
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dispose());
        bottomPanel.add(btnClose);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createSummaryCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 2),
                new EmptyBorder(10, 12, 10, 12)
        ));
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitle.setForeground(Color.GRAY);

        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblValue.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }

    private static class PieChartPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Map<String, Integer> rankCounts;
        private final int total;
        private final Color[] colors = {
                new Color(40, 167, 69),
                new Color(0, 123, 255),
                new Color(23, 162, 184),
                new Color(255, 193, 7),
                new Color(220, 53, 69)
        };

        PieChartPanel(Map<String, Integer> rankCounts, int total) {
            this.rankCounts = rankCounts;
            this.total = total;
            setBorder(BorderFactory.createTitledBorder("Tỷ Lệ Xếp Loại Học Lực"));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (total == 0) {
                g2.drawString("Chưa có dữ liệu để vẽ biểu đồ", getWidth() / 2 - 80, getHeight() / 2);
                return;
            }

            int diameter = Math.min(getWidth() - 225, getHeight() - 80);
            diameter = Math.max(diameter, 120);
            int x = 20;
            int y = (getHeight() - diameter) / 2 + 10;

            int startAngle = 0;
            int idx = 0;
            int legendX = x + diameter + 18;
            int legendY = y + 15;

            for (Map.Entry<String, Integer> entry : rankCounts.entrySet()) {
                int count = entry.getValue();
                Color c = colors[idx % colors.length];
                if (count > 0) {
                    int arcAngle = (int) Math.round((count * 360.0) / total);
                    if (idx == rankCounts.size() - 1) {
                        arcAngle = 360 - startAngle;
                    }
                    g2.setColor(c);
                    g2.fillArc(x, y, diameter, diameter, startAngle, arcAngle);
                    startAngle += arcAngle;
                }

                // Chú thích
                g2.setColor(c);
                g2.fillRect(legendX, legendY - 10, 12, 12);
                g2.setColor(getForeground());
                double pct = (count * 100.0) / total;
                g2.drawString(String.format("%s: %d (%.1f%%)", entry.getKey(), count, pct), legendX + 18, legendY);
                legendY += 24;
                idx++;
            }
        }
    }

    private static class BarChartPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final double avgMath, avgLit, avgEng;

        BarChartPanel(double avgMath, double avgLit, double avgEng) {
            this.avgMath = avgMath;
            this.avgLit = avgLit;
            this.avgEng = avgEng;
            setBorder(BorderFactory.createTitledBorder("Điểm Trung Bình Theo Môn (Thang 10)"));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padLeft = 45, padBottom = 45, padTop = 35, padRight = 25;
            int chartW = getWidth() - padLeft - padRight;
            int chartH = getHeight() - padTop - padBottom;
            if (chartW <= 0 || chartH <= 0) return;

            // Trục tọa độ
            g2.setColor(Color.GRAY);
            g2.drawLine(padLeft, padTop, padLeft, padTop + chartH);
            g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);

            String[] labels = {"Toán", "Văn", "Tiếng Anh"};
            double[] values = {avgMath, avgLit, avgEng};
            Color[] barColors = {new Color(0, 123, 255), new Color(40, 167, 69), new Color(255, 193, 7)};

            int barWidth = Math.min(60, chartW / 5);
            int spacing = (chartW - barWidth * 3) / 4;

            for (int i = 0; i < 3; i++) {
                int bx = padLeft + spacing + i * (barWidth + spacing);
                int bh = (int) Math.round((values[i] / 10.0) * chartH);
                int by = padTop + chartH - bh;

                g2.setColor(barColors[i]);
                g2.fillRect(bx, by, barWidth, bh);

                g2.setColor(getForeground());
                g2.drawString(String.format("%.2f", values[i]), bx + barWidth / 2 - 12, by - 6);
                g2.drawString(labels[i], bx + barWidth / 2 - 15, padTop + chartH + 20);
            }
        }
    }
}
