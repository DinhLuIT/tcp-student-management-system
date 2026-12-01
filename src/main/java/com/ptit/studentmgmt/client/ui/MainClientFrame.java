package com.ptit.studentmgmt.client.ui;

import com.ptit.studentmgmt.client.network.ClientSocketManager;
import com.ptit.studentmgmt.common.dto.BatchStudentDTO;
import com.ptit.studentmgmt.common.dto.ServerResponseDTO;
import com.ptit.studentmgmt.common.dto.StudentDTO;
import com.ptit.studentmgmt.common.dto.StudentResultDTO;
import com.ptit.studentmgmt.common.protocol.CommandCode;
import com.ptit.studentmgmt.common.protocol.ProtocolPacket;
import com.ptit.studentmgmt.common.util.FileExportUtil;
import com.ptit.studentmgmt.common.util.FileParserUtil;
import com.ptit.studentmgmt.common.util.JsonUtil;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

public class MainClientFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final StudentTableModel tableModel;

    // Header badge
    private JLabel lblDbStatus;

    // Form nhập từng sinh viên
    private JTextField txtStudentId;
    private JTextField txtFullName;
    private JTextField txtMathScore;
    private JTextField txtLiteratureScore;
    private JTextField txtEnglishScore;
    private JButton btnSendStudent;

    // Form đính kèm file
    private JTextField txtFilePath;
    private JButton btnUploadFile;
    private File selectedFile;

    // Thao tác bảng kết quả
    private JTable tblResults;
    private TableRowSorter<StudentTableModel> tableSorter;
    private JTextField txtSearch;
    private JComboBox<String> cbFilterRank;
    private JButton btnRefreshResults;
    private JButton btnDeleteSelected;
    private JButton btnExportCsv;
    private JLabel lblStatusMessage;

    // Cơ chế tự động đồng bộ thời gian thực giữa các Client
    private javax.swing.Timer autoSyncTimer;
    private boolean isSyncing = false;

    public MainClientFrame() {
        this.tableModel = new StudentTableModel();
        initUI();
    }

    private void initUI() {
        setTitle("Hệ Thống Quản Lý Sinh Viên TCP Client - Đồ Án Lập Trình Mạng PTIT");
        setSize(1000, 720);
        setMinimumSize(new Dimension(880, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        // 1. Top Panel: Trạng thái kết nối Server & CSDL
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        JLabel lblServerStatus = new JLabel("● Server: Đã kết nối (" + ClientSocketManager.getInstance().getServerHost() + ":" + ClientSocketManager.getInstance().getServerPort() + ")");
        lblServerStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblServerStatus.setForeground(new Color(40, 167, 69));

        lblDbStatus = new JLabel("● CSDL SQL Server: Chưa kết nối");
        lblDbStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblDbStatus.setForeground(Color.RED);

        statusPanel.add(lblServerStatus);
        statusPanel.add(lblDbStatus);
        topPanel.add(statusPanel, BorderLayout.WEST);

        JButton btnConfigureDb = new JButton("Cấu hình CSDL SQL...");
        btnConfigureDb.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnConfigureDb.setBackground(new Color(0, 123, 255));
        btnConfigureDb.setForeground(Color.WHITE);
        btnConfigureDb.setFocusPainted(false);
        btnConfigureDb.addActionListener(e -> openDBConfigDialog());
        topPanel.add(btnConfigureDb, BorderLayout.EAST);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 2. Center Panel: SplitPane (Trái là Nhập liệu + File, Phải là Bảng Kết Quả)
        JPanel inputWrapper = new JPanel(new GridLayout(2, 1, 0, 10));

        // 2.1 Panel Nhập từng dòng sinh viên
        JPanel singleInputPanel = new JPanel(new GridBagLayout());
        singleInputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "1. Nhập Dữ Liệu Từng Sinh Viên",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), new Color(0, 102, 204)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Hàng 0: MSSV
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        singleInputPanel.add(new JLabel("Mã Sinh Viên:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7;
        txtStudentId = new JTextField();
        singleInputPanel.add(txtStudentId, gbc);

        // Hàng 1: Họ tên
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        singleInputPanel.add(new JLabel("Họ và Tên:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        txtFullName = new JTextField();
        singleInputPanel.add(txtFullName, gbc);

        // Hàng 2: Điểm Toán
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        singleInputPanel.add(new JLabel("Điểm Toán (0-10):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.7;
        txtMathScore = new JTextField();
        singleInputPanel.add(txtMathScore, gbc);

        // Hàng 3: Điểm Văn
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        singleInputPanel.add(new JLabel("Điểm Văn (0-10):"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.7;
        txtLiteratureScore = new JTextField();
        singleInputPanel.add(txtLiteratureScore, gbc);

        // Hàng 4: Điểm Tiếng Anh
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3;
        singleInputPanel.add(new JLabel("Điểm Tiếng Anh (0-10):"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 0.7;
        txtEnglishScore = new JTextField();
        singleInputPanel.add(txtEnglishScore, gbc);

        // Hàng 5: Nút Gửi
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        btnSendStudent = new JButton("Gửi Sinh Viên Lên Server");
        btnSendStudent.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSendStudent.setBackground(new Color(40, 167, 69));
        btnSendStudent.setForeground(Color.WHITE);
        btnSendStudent.setFocusPainted(false);
        btnSendStudent.setEnabled(false); // Chỉ bật khi CSDL kết nối thành công!
        btnSendStudent.addActionListener(e -> sendSingleStudent());
        singleInputPanel.add(btnSendStudent, gbc);

        inputWrapper.add(singleInputPanel);

        // 2.2 Panel Đính kèm file mẫu
        JPanel fileInputPanel = new JPanel(new BorderLayout(5, 10));
        fileInputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "2. Đính Kèm File Dữ Liệu Theo Mẫu (.csv / .txt)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), new Color(0, 102, 204)));

        JPanel fileChoosePanel = new JPanel(new BorderLayout(6, 6));
        txtFilePath = new JTextField();
        txtFilePath.setEditable(false);
        JButton btnBrowseFile = new JButton("Chọn File...");
        btnBrowseFile.addActionListener(e -> chooseFile());
        fileChoosePanel.add(txtFilePath, BorderLayout.CENTER);
        fileChoosePanel.add(btnBrowseFile, BorderLayout.EAST);
        fileInputPanel.add(fileChoosePanel, BorderLayout.NORTH);

        JPanel fileActionPanel = new JPanel(new GridLayout(2, 1, 5, 8));
        btnUploadFile = new JButton("Gửi File Lên Server (Xử lý hàng loạt)");
        btnUploadFile.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnUploadFile.setBackground(new Color(23, 162, 184));
        btnUploadFile.setForeground(Color.WHITE);
        btnUploadFile.setFocusPainted(false);
        btnUploadFile.setEnabled(false); // Chỉ bật khi CSDL kết nối thành công!
        btnUploadFile.addActionListener(e -> uploadBatchFile());

        JButton btnDownloadTemplate = new JButton("Tải File Mẫu Chuẩn (sample_students.csv)");
        btnDownloadTemplate.addActionListener(e -> downloadSampleTemplate());

        fileActionPanel.add(btnUploadFile);
        fileActionPanel.add(btnDownloadTemplate);
        fileInputPanel.add(fileActionPanel, BorderLayout.CENTER);

        inputWrapper.add(fileInputPanel);

        // 2.3 Panel Bảng hiển thị kết quả từ Server
        JPanel tableResultPanel = new JPanel(new BorderLayout(5, 8));
        tableResultPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "3. Bảng Kết Quả Tính Điểm Từ Server (Mã SV, Họ Tên, Điểm TB)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), new Color(40, 167, 69)));

        // Thanh tìm kiếm và lọc xếp loại
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterPanel.add(new JLabel("Tìm kiếm (MSSV / Họ tên):"));
        txtSearch = new JTextField(18);
        filterPanel.add(txtSearch);

        filterPanel.add(new JLabel("Xếp loại:"));
        cbFilterRank = new JComboBox<>(new String[]{"Tất cả", "Xuất sắc", "Giỏi", "Khá", "Trung bình", "Yếu"});
        filterPanel.add(cbFilterRank);
        tableResultPanel.add(filterPanel, BorderLayout.NORTH);

        tblResults = new JTable(tableModel);
        tableSorter = new TableRowSorter<>(tableModel);
        tblResults.setRowSorter(tableSorter);
        tblResults.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tblResults.setRowHeight(25);
        tblResults.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblResults.getTableHeader().setBackground(new Color(240, 240, 240));

        // Cột nút "Sửa" cho từng hàng (cột 8)
        tblResults.getColumnModel().getColumn(8).setPreferredWidth(65);
        tblResults.getColumnModel().getColumn(8).setMaxWidth(80);
        tblResults.getColumnModel().getColumn(8).setCellRenderer(new EditButtonRenderer());
        tblResults.getColumnModel().getColumn(8).setCellEditor(new EditButtonEditor(new JCheckBox()));

        // Context menu chuột phải trên bảng
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem miDelete = new JMenuItem("Xóa sinh viên đã chọn");
        miDelete.addActionListener(e -> deleteSelectedStudents());
        popupMenu.add(miDelete);
        tblResults.setComponentPopupMenu(popupMenu);

        tableResultPanel.add(new JScrollPane(tblResults), BorderLayout.CENTER);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { applyTableFilter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { applyTableFilter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { applyTableFilter(); }
        });
        cbFilterRank.addActionListener(e -> applyTableFilter());

        JPanel tableBottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btnDeleteSelected = new JButton("Xóa Đã Chọn");
        btnDeleteSelected.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnDeleteSelected.setBackground(new Color(220, 53, 69));
        btnDeleteSelected.setForeground(Color.WHITE);
        btnDeleteSelected.setFocusPainted(false);
        btnDeleteSelected.setEnabled(false);
        btnDeleteSelected.addActionListener(e -> deleteSelectedStudents());
        tableBottomBar.add(btnDeleteSelected);

        btnRefreshResults = new JButton("Làm Mới Bảng Điểm Từ Server");
        btnRefreshResults.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnRefreshResults.setFocusPainted(false);
        btnRefreshResults.setEnabled(false);
        btnRefreshResults.addActionListener(e -> requestCalculateResults());
        tableBottomBar.add(btnRefreshResults);

        btnExportCsv = new JButton("Xuất Báo Cáo (.csv)");
        btnExportCsv.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnExportCsv.setBackground(new Color(40, 167, 69));
        btnExportCsv.setForeground(Color.WHITE);
        btnExportCsv.setFocusPainted(false);
        btnExportCsv.addActionListener(e -> exportTableToCsv());
        tableBottomBar.add(btnExportCsv);

        JButton btnStatistics = new JButton("Thống Kê & Biểu Đồ");
        btnStatistics.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnStatistics.setBackground(new Color(23, 162, 184));
        btnStatistics.setForeground(Color.WHITE);
        btnStatistics.setFocusPainted(false);
        btnStatistics.addActionListener(e -> openStatisticsDialog());
        tableBottomBar.add(btnStatistics);

        tableResultPanel.add(tableBottomBar, BorderLayout.SOUTH);

        JSplitPane horizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, inputWrapper, tableResultPanel);
        horizontalSplit.setResizeWeight(0.38);
        mainPanel.add(horizontalSplit, BorderLayout.CENTER);

        // 3. Status Bar ở dưới cùng
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        lblStatusMessage = new JLabel("Chào mừng! Vui lòng cấu hình kết nối CSDL SQL Server để mở khóa tính năng nhập liệu.");
        lblStatusMessage.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusBar.add(lblStatusMessage);
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);
    }

    public void openDBConfigDialog() {
        ConnectDatabaseDialog dialog = new ConnectDatabaseDialog(this);
        dialog.setVisible(true);
        if (dialog.isDbConnected()) {
            setDatabaseConnected(true);
            requestCalculateResults(); // Đọc dữ liệu hiện có từ Server
        }
    }

    public void setDatabaseConnected(boolean connected) {
        if (connected) {
            lblDbStatus.setText("● CSDL SQL Server: Đã kết nối");
            lblDbStatus.setForeground(new Color(40, 167, 69));
            btnSendStudent.setEnabled(true);
            btnUploadFile.setEnabled(true);
            btnRefreshResults.setEnabled(true);
            btnDeleteSelected.setEnabled(true);
            lblStatusMessage.setText("Kết nối CSDL thành công! Bạn có thể nhập sinh viên hoặc đính kèm file mẫu.");
            startAutoSync();
        } else {
            lblDbStatus.setText("● CSDL SQL Server: Chưa kết nối");
            lblDbStatus.setForeground(Color.RED);
            btnSendStudent.setEnabled(false);
            btnUploadFile.setEnabled(false);
            btnRefreshResults.setEnabled(false);
            btnDeleteSelected.setEnabled(false);
            stopAutoSync();
        }
    }

    private void startAutoSync() {
        stopAutoSync();
        autoSyncTimer = new javax.swing.Timer(3500, e -> {
            if (btnRefreshResults.isEnabled() && btnSendStudent.isEnabled() && btnUploadFile.isEnabled() && !isSyncing) {
                isSyncing = true;
                new SwingWorker<List<StudentResultDTO>, Void>() {
                    @Override
                    protected List<StudentResultDTO> doInBackground() {
                        try {
                            synchronized (ClientSocketManager.getInstance()) {
                                ClientSocketManager.getInstance().sendPacket(CommandCode.CMD_CALC_RESULTS_REQ, "{}");
                                ProtocolPacket packet = ClientSocketManager.getInstance().readPacket();
                                if (packet.getCommandCode() == CommandCode.CMD_CALC_RESULTS_RESP) {
                                    return JsonUtil.parseStudentResults(packet.getPayload());
                                }
                            }
                        } catch (Exception ignored) {}
                        return null;
                    }

                    @Override
                    protected void done() {
                        try {
                            List<StudentResultDTO> results = get();
                            if (results != null) {
                                boolean changed = (results.size() != tableModel.getRowCount());
                                if (!changed) {
                                    for (int i = 0; i < results.size(); i++) {
                                        StudentResultDTO cur = tableModel.getStudentAt(i);
                                        StudentResultDTO neu = results.get(i);
                                        if (cur == null || !cur.getStudentId().equals(neu.getStudentId())
                                                || cur.getAverageScore() != neu.getAverageScore()) {
                                            changed = true;
                                            break;
                                        }
                                    }
                                }
                                if (changed) {
                                    tableModel.setStudents(results);
                                    lblStatusMessage.setText("Đồng bộ thời gian thực: Cập nhật " + results.size() + " sinh viên từ Server.");
                                }
                            }
                        } catch (Exception ignored) {
                        } finally {
                            isSyncing = false;
                        }
                    }
                }.execute();
            }
        });
        autoSyncTimer.start();
    }

    private void stopAutoSync() {
        if (autoSyncTimer != null) {
            autoSyncTimer.stop();
            autoSyncTimer = null;
        }
    }

    private void sendSingleStudent() {
        String id = txtStudentId.getText().trim();
        String name = txtFullName.getText().trim();
        String mathStr = txtMathScore.getText().trim();
        String litStr = txtLiteratureScore.getText().trim();
        String engStr = txtEnglishScore.getText().trim();

        if (id.isEmpty() || name.isEmpty() || mathStr.isEmpty() || litStr.isEmpty() || engStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các trường thông tin!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double math, lit, eng;
        try {
            math = Double.parseDouble(mathStr);
            lit = Double.parseDouble(litStr);
            eng = Double.parseDouble(engStr);
            if (math < 0 || math > 10 || lit < 0 || lit > 10 || eng < 0 || eng > 10) {
                JOptionPane.showMessageDialog(this, "Điểm thi phải nằm trong thang điểm từ 0 đến 10!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Điểm thi phải là giá trị số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StudentDTO student = new StudentDTO(id, name, math, lit, eng);
        String jsonPayload = JsonUtil.toJson(student);

        btnSendStudent.setEnabled(false);
        lblStatusMessage.setText("Đang gửi sinh viên [" + id + "] lên Server...");

        new SwingWorker<Void, Void>() {
            private String errorMsg = null;

            @Override
            protected Void doInBackground() throws Exception {
                try {
                    synchronized (ClientSocketManager.getInstance()) {
                        ClientSocketManager.getInstance().sendPacket(CommandCode.CMD_ADD_STUDENT_REQ, jsonPayload);
                        // Đọc gói tin phản hồi lưu sinh viên (bỏ qua gói broadcast nếu có sẵn trong buffer)
                        ProtocolPacket respPacket = ClientSocketManager.getInstance().readPacket();
                        if (respPacket.getCommandCode() == CommandCode.CMD_CALC_RESULTS_RESP) {
                            List<StudentResultDTO> preResults = JsonUtil.parseStudentResults(respPacket.getPayload());
                            SwingUtilities.invokeLater(() -> tableModel.setStudents(preResults));
                            respPacket = ClientSocketManager.getInstance().readPacket();
                        }

                        if (respPacket.getCommandCode() == CommandCode.CMD_ERROR) {
                            ServerResponseDTO err = JsonUtil.parseServerResponse(respPacket.getPayload());
                            errorMsg = (err.getMessage() != null && !err.getMessage().isEmpty()) ? err.getMessage() : "Lỗi không xác định từ Server";
                            return null;
                        }

                        if (respPacket.getCommandCode() == CommandCode.CMD_ADD_STUDENT_RESP) {
                            ServerResponseDTO resp = JsonUtil.parseServerResponse(respPacket.getPayload());
                            if (!resp.isSuccess()) {
                                errorMsg = resp.getMessage();
                                return null;
                            }
                        }

                        // Đọc tiếp gói tin danh sách kết quả tính ĐTB mới nhất
                        ProtocolPacket resultsPacket = ClientSocketManager.getInstance().readPacket();
                        if (resultsPacket.getCommandCode() == CommandCode.CMD_CALC_RESULTS_RESP) {
                            List<StudentResultDTO> results = JsonUtil.parseStudentResults(resultsPacket.getPayload());
                            SwingUtilities.invokeLater(() -> tableModel.setStudents(results));
                        }
                    }
                } catch (Exception e) {
                    errorMsg = e.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                btnSendStudent.setEnabled(true);
                if (errorMsg != null) {
                    JOptionPane.showMessageDialog(MainClientFrame.this, "Lỗi khi gửi sinh viên: " + errorMsg, "Lỗi", JOptionPane.ERROR_MESSAGE);
                    lblStatusMessage.setText("Gửi sinh viên thất bại: " + errorMsg);
                } else {
                    lblStatusMessage.setText("Đã lưu sinh viên [" + id + "] thành công vào SQL Server (Mã hóa DES)!");
                    // Xóa form nhập
                    txtStudentId.setText("");
                    txtFullName.setText("");
                    txtMathScore.setText("");
                    txtLiteratureScore.setText("");
                    txtEnglishScore.setText("");
                    txtStudentId.requestFocus();
                }
            }
        }.execute();
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Chọn File Mẫu Danh Sách Sinh Viên (.csv, .txt)");
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            txtFilePath.setText(selectedFile.getAbsolutePath());
        }
    }

    private void uploadBatchFile() {
        if (selectedFile == null || !selectedFile.exists()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một file dữ liệu hợp lệ!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnUploadFile.setEnabled(false);
        lblStatusMessage.setText("Đang đọc và phân tích file: " + selectedFile.getName() + "...");

        new SwingWorker<String, Void>() {
            private String errorMsg = null;

            @Override
            protected String doInBackground() throws Exception {
                try {
                    List<StudentDTO> students = FileParserUtil.parseStudentFile(selectedFile);
                    if (students.isEmpty()) {
                        throw new Exception("File không chứa dòng dữ liệu sinh viên hợp lệ nào!");
                    }

                    BatchStudentDTO batch = new BatchStudentDTO(selectedFile.getName(), students);
                    String jsonPayload = JsonUtil.toJson(batch);

                    synchronized (ClientSocketManager.getInstance()) {
                        ClientSocketManager.getInstance().sendPacket(CommandCode.CMD_UPLOAD_FILE_REQ, jsonPayload);

                        // Đọc phản hồi nhập batch
                        ProtocolPacket respPacket = ClientSocketManager.getInstance().readPacket();
                        ServerResponseDTO resp = JsonUtil.parseServerResponse(respPacket.getPayload());
                        if (!resp.isSuccess()) {
                            errorMsg = resp.getMessage();
                            return null;
                        }

                        // Đọc tiếp kết quả danh sách sinh viên đã tính ĐTB
                        ProtocolPacket resultsPacket = ClientSocketManager.getInstance().readPacket();
                        if (resultsPacket.getCommandCode() == CommandCode.CMD_CALC_RESULTS_RESP) {
                            List<StudentResultDTO> results = JsonUtil.parseStudentResults(resultsPacket.getPayload());
                            SwingUtilities.invokeLater(() -> tableModel.setStudents(results));
                        }
                        return resp.getMessage();
                    }
                } catch (Exception e) {
                    errorMsg = e.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                btnUploadFile.setEnabled(true);
                if (errorMsg != null) {
                    JOptionPane.showMessageDialog(MainClientFrame.this, "Lỗi upload file: " + errorMsg, "Lỗi", JOptionPane.ERROR_MESSAGE);
                    lblStatusMessage.setText("Lỗi xử lý file: " + errorMsg);
                } else {
                    JOptionPane.showMessageDialog(MainClientFrame.this, "Gửi file và lưu dữ liệu thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    lblStatusMessage.setText("Đã xử lý file thành công!");
                }
            }
        }.execute();
    }

    private void requestCalculateResults() {
        btnRefreshResults.setEnabled(false);
        lblStatusMessage.setText("Đang yêu cầu Server giải mã DES và tính Điểm Trung Bình...");

        new SwingWorker<List<StudentResultDTO>, Void>() {
            private String errorMsg = null;

            @Override
            protected List<StudentResultDTO> doInBackground() throws Exception {
                try {
                    synchronized (ClientSocketManager.getInstance()) {
                        ClientSocketManager.getInstance().sendPacket(CommandCode.CMD_CALC_RESULTS_REQ, "{}");
                        ProtocolPacket packet = ClientSocketManager.getInstance().readPacket();
                        if (packet.getCommandCode() == CommandCode.CMD_CALC_RESULTS_RESP) {
                            return JsonUtil.parseStudentResults(packet.getPayload());
                        } else if (packet.getCommandCode() == CommandCode.CMD_ERROR) {
                            ServerResponseDTO err = JsonUtil.parseServerResponse(packet.getPayload());
                            errorMsg = err.getMessage();
                        }
                    }
                } catch (Exception e) {
                    errorMsg = e.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                btnRefreshResults.setEnabled(true);
                if (errorMsg != null) {
                    lblStatusMessage.setText("Không thể lấy kết quả: " + errorMsg);
                } else {
                    try {
                        List<StudentResultDTO> results = get();
                        if (results != null) {
                            tableModel.setStudents(results);
                            lblStatusMessage.setText("Đã nhận kết quả bảng điểm của " + results.size() + " sinh viên từ Server.");
                        }
                    } catch (Exception ignored) {}
                }
            }
        }.execute();
    }

    private void loadStudentToForm(int modelRow) {
        StudentResultDTO s = tableModel.getStudentAt(modelRow);
        if (s == null) return;
        txtStudentId.setText(s.getStudentId());
        txtFullName.setText(s.getFullName());
        txtMathScore.setText(String.valueOf(s.getMathScore()));
        txtLiteratureScore.setText(String.valueOf(s.getLiteratureScore()));
        txtEnglishScore.setText(String.valueOf(s.getEnglishScore()));
        txtFullName.requestFocus();
        lblStatusMessage.setText("Đang chỉnh sửa [" + s.getStudentId() + "] — Sửa thông tin bên trái rồi bấm 'Gửi Sinh Viên Lên Server' để lưu.");
    }

    private static class EditButtonRenderer extends JButton implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        EditButtonRenderer() {
            setOpaque(true);
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setBackground(new Color(255, 193, 7));
            setForeground(Color.BLACK);
            setFocusPainted(false);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value != null ? value.toString() : "Sửa");
            return this;
        }
    }

    private class EditButtonEditor extends DefaultCellEditor {
        private static final long serialVersionUID = 1L;
        private final JButton button;
        private int editingModelRow = -1;

        EditButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Sửa");
            button.setOpaque(true);
            button.setFont(new Font("SansSerif", Font.BOLD, 11));
            button.setBackground(new Color(255, 193, 7));
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);
            button.addActionListener(e -> {
                int row = editingModelRow;
                fireEditingStopped();
                if (row >= 0) {
                    loadStudentToForm(row);
                }
            });
        }

        @Override
        public java.awt.Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            editingModelRow = table.convertRowIndexToModel(row);
            button.setText(value != null ? value.toString() : "Sửa");
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Sửa";
        }
    }

    private void openStatisticsDialog() {
        List<StudentResultDTO> currentList = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            StudentResultDTO s = tableModel.getStudentAt(i);
            if (s != null) currentList.add(s);
        }
        StatisticsDialog dialog = new StatisticsDialog(this, currentList);
        dialog.setVisible(true);
    }

    private void exportTableToCsv() {
        int visibleCount = tblResults.getRowCount();
        if (visibleCount == 0) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu trên bảng để xuất báo cáo!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<StudentResultDTO> exportList = new ArrayList<>(visibleCount);
        for (int viewRow = 0; viewRow < visibleCount; viewRow++) {
            int modelRow = tblResults.convertRowIndexToModel(viewRow);
            StudentResultDTO s = tableModel.getStudentAt(modelRow);
            if (s != null) {
                exportList.add(s);
            }
        }

        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setSelectedFile(new File("bao_cao_diem_sinh_vien.csv"));
        chooser.setDialogTitle("Xuất Báo Cáo Điểm Sinh Viên (.csv)");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File target = chooser.getSelectedFile();
        btnExportCsv.setEnabled(false);
        lblStatusMessage.setText("Đang xuất báo cáo ra file " + target.getName() + "...");

        new SwingWorker<Void, Void>() {
            private String errorMsg = null;

            @Override
            protected Void doInBackground() {
                try {
                    FileExportUtil.exportStudentsToCsv(target, exportList);
                } catch (Exception e) {
                    errorMsg = e.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                btnExportCsv.setEnabled(true);
                if (errorMsg != null) {
                    JOptionPane.showMessageDialog(MainClientFrame.this, "Lỗi xuất file: " + errorMsg, "Lỗi", JOptionPane.ERROR_MESSAGE);
                    lblStatusMessage.setText("Xuất file thất bại: " + errorMsg);
                } else {
                    JOptionPane.showMessageDialog(MainClientFrame.this,
                            "Đã xuất thành công " + exportList.size() + " sinh viên ra:\n" + target.getAbsolutePath(),
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    lblStatusMessage.setText("Đã xuất báo cáo CSV thành công (" + exportList.size() + " sinh viên).");
                }
            }
        }.execute();
    }

    private void deleteSelectedStudents() {
        int[] viewRows = tblResults.getSelectedRows();
        if (viewRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất một sinh viên trên bảng để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> idsToDelete = new ArrayList<>();
        for (int viewRow : viewRows) {
            int modelRow = tblResults.convertRowIndexToModel(viewRow);
            StudentResultDTO s = tableModel.getStudentAt(modelRow);
            if (s != null) {
                idsToDelete.add(s.getStudentId());
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa " + idsToDelete.size() + " sinh viên đã chọn khỏi CSDL?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        btnDeleteSelected.setEnabled(false);
        lblStatusMessage.setText("Đang gửi yêu cầu xóa " + idsToDelete.size() + " sinh viên lên Server...");

        new SwingWorker<String, Void>() {
            private String errorMsg = null;

            @Override
            protected String doInBackground() {
                try {
                    String json = JsonUtil.toDeleteIdsJson(idsToDelete);
                    synchronized (ClientSocketManager.getInstance()) {
                        ClientSocketManager.getInstance().sendPacket(CommandCode.CMD_DELETE_STUDENT_REQ, json);
                        ProtocolPacket respPacket = ClientSocketManager.getInstance().readPacket();
                        if (respPacket.getCommandCode() == CommandCode.CMD_DELETE_STUDENT_RESP) {
                            ServerResponseDTO resp = JsonUtil.parseServerResponse(respPacket.getPayload());
                            if (!resp.isSuccess()) {
                                errorMsg = resp.getMessage();
                                return null;
                            }
                            ProtocolPacket updatePacket = ClientSocketManager.getInstance().readPacket();
                            if (updatePacket.getCommandCode() == CommandCode.CMD_CALC_RESULTS_RESP) {
                                List<StudentResultDTO> updatedList = JsonUtil.parseStudentResults(updatePacket.getPayload());
                                SwingUtilities.invokeLater(() -> tableModel.setStudents(updatedList));
                            }
                            return resp.getMessage();
                        } else if (respPacket.getCommandCode() == CommandCode.CMD_ERROR) {
                            errorMsg = JsonUtil.parseServerResponse(respPacket.getPayload()).getMessage();
                        }
                    }
                } catch (Exception e) {
                    errorMsg = e.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                btnDeleteSelected.setEnabled(true);
                if (errorMsg != null) {
                    JOptionPane.showMessageDialog(MainClientFrame.this, "Lỗi xóa sinh viên: " + errorMsg, "Lỗi", JOptionPane.ERROR_MESSAGE);
                    lblStatusMessage.setText("Xóa thất bại: " + errorMsg);
                } else {
                    try {
                        String msg = get();
                        lblStatusMessage.setText(msg != null ? msg : "Đã xóa thành công!");
                    } catch (Exception ignored) {}
                }
            }
        }.execute();
    }

    private void applyTableFilter() {
        if (tableSorter == null) return;
        List<RowFilter<StudentTableModel, Integer>> filters = new ArrayList<>();

        String keyword = txtSearch.getText().trim();
        if (!keyword.isEmpty()) {
            // Tìm không phân biệt hoa thường trên cột 1 (Mã SV) và cột 2 (Họ và Tên)
            filters.add(RowFilter.regexFilter("(?iu)" + Pattern.quote(keyword), 1, 2));
        }

        String selectedRank = (String) cbFilterRank.getSelectedItem();
        if (selectedRank != null && !"Tất cả".equals(selectedRank)) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedRank) + "$", 7));
        }

        if (filters.isEmpty()) {
            tableSorter.setRowFilter(null);
        } else {
            tableSorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    private void downloadSampleTemplate() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setSelectedFile(new File("sample_students.csv"));
        chooser.setDialogTitle("Lưu File Mẫu CSV");
        int res = chooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            try (FileWriter writer = new FileWriter(target)) {
                writer.write("MSSV,HoTen,DiemToan,DiemVan,DiemAnh\n");
                writer.write("N24DTCN022,Lu Nhựt Đình,9.0,8.5,9.5\n");
                writer.write("N24DTCN048,Phan Trung Kiên,8.5,8.0,8.5\n");
                writer.write("N24DTCN074,Trần Võ Hữu Tài,8.0,7.5,8.5\n");
                writer.write("N24DTCN086,Đào Trọng Trí,7.5,8.0,7.5\n");
                writer.write("N24DTCN039,Lâm Gia Huy,8.0,8.5,8.0\n");
                writer.write("N24DTCN049,Huỳnh La Tiến Lộc,9.0,8.0,9.0\n");
                JOptionPane.showMessageDialog(this, "Đã lưu file mẫu tại:\n" + target.getAbsolutePath(), "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi lưu file mẫu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
