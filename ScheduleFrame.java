package databaseproject;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ScheduleFrame extends javax.swing.JFrame {

    private Connection conn;

    private Integer selectedClassroomId = null;
    private Integer selectedTimeSlotId = null;
    private Integer selectedScheduleId = null;

    private static class ComboItem {

        public final int id;
        public final String text;

        public ComboItem(int id, String text) {
            this.id = id;
            this.text = text;
        }

        @Override
        public String toString() {
            return text;
        }
    }

    public ScheduleFrame() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Frame 7 - Classroom / TimeSlot / SectionSchedule");

        connect();

        loadClassroomTable();
        loadTimeSlotTable();
        loadScheduleCombos();
        loadScheduleTable();
    }

    private void connect() {
        try {
            conn = DB.getConnection();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "DB bağlantı hatası: " + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ensureConn() throws SQLException {
        if (conn == null || conn.isClosed()) {
            connect();
        }
        if (conn == null || conn.isClosed()) {
            throw new SQLException("Bağlantı yok.");
        }
    }

    private Integer parseIntOrNull(String s) {
        if (s == null) {
            return null;
        }
        s = s.trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Time parseSqlTime(String input) throws IllegalArgumentException {
        String s = (input == null) ? "" : input.trim();
        if (s.isEmpty()) {
            throw new IllegalArgumentException("Saat alanı boş olamaz. Örn: 09:30");
        }

        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("H:mm");
            LocalTime lt = LocalTime.parse(s, fmt);
            return Time.valueOf(lt);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Saat formatı hatalı. HH:mm gir. Örn: 09:30");
        }
    }

    private int dayToTinyint(String day) {
        if (day == null) {
            return 1;
        }
        switch (day.toUpperCase()) {
            case "MONDAY":
                return 1;
            case "TUESDAY":
                return 2;
            case "WEDNESDAY":
                return 3;
            case "THURSDAY":
                return 4;
            case "FRIDAY":
                return 5;
            case "SATURDAY":
                return 6;
            case "SUNDAY":
                return 7;
            default:
                return 1;
        }
    }

    private String tinyintToDay(int d) {
        switch (d) {
            case 1:
                return "MONDAY";
            case 2:
                return "TUESDAY";
            case 3:
                return "WEDNESDAY";
            case 4:
                return "THURSDAY";
            case 5:
                return "FRIDAY";
            case 6:
                return "SATURDAY";
            case 7:
                return "SUNDAY";
            default:
                return "MONDAY";
        }
    }

    private ComboItem getSelectedComboItem(JComboBox<?> cb) {
        Object o = cb.getSelectedItem();
        if (o instanceof ComboItem) {
            return (ComboItem) o;
        }
        return null;
    }

    private void loadClassroomTable() {
        DefaultTableModel model = (DefaultTableModel) tblClassroom.getModel();
        model.setRowCount(0);

        String sql = "SELECT classroom_id, classroom_code, building_name, capacity, is_lab, status "
                + "FROM Classroom ORDER BY classroom_id DESC";

        try {
            ensureConn();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("classroom_id"),
                        rs.getString("classroom_code"),
                        rs.getString("building_name"),
                        rs.getObject("capacity"),
                        rs.getBoolean("is_lab"),
                        rs.getBoolean("status")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Classroom listelenirken hata: " + ex.getMessage());
        }
    }

    private void clearClassroomForm() {
        selectedClassroomId = null;
        txtClassCode.setText("");
        txtBuilding.setText("");
        txtCapacity.setText("");
        chkIsLab.setSelected(false);
        chkClassActive.setSelected(true);
        tblClassroom.clearSelection();
    }

    private void loadTimeSlotTable() {
        DefaultTableModel model = (DefaultTableModel) tblTimeSlot.getModel();
        model.setRowCount(0);

        String sql = "SELECT timeslot_id, day_of_week, start_time, end_time, description "
                + "FROM TimeSlot ORDER BY timeslot_id DESC";

        try {
            ensureConn();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("timeslot_id"),
                        tinyintToDay(rs.getInt("day_of_week")),
                        rs.getTime("start_time"),
                        rs.getTime("end_time"),
                        rs.getString("description")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "TimeSlot listelenirken hata: " + ex.getMessage());
        }
    }

    private void clearTimeSlotForm() {
        selectedTimeSlotId = null;
        cmbDayOfWeek.setSelectedIndex(0);
        txtStartTime.setText("");
        txtEndTime.setText("");
        txtTimeDesc.setText("");
        tblTimeSlot.clearSelection();
    }

    private void loadScheduleCombos() {
        loadSectionCombo();
        loadTimeSlotCombo();
        loadClassroomCombo();
    }

    private void loadSectionCombo() {
        DefaultComboBoxModel<ComboItem> model = new DefaultComboBoxModel<>();
        String sql
                = "SELECT cs.course_section_id, "
                + "       c.course_code, c.course_name, cs.section_code "
                + "FROM CourseSection cs "
                + "JOIN OfferedCourse oc ON oc.offered_course_id = cs.offered_course_id "
                + "JOIN Course c ON c.course_id = oc.course_id "
                + "WHERE cs.status = 1 "
                + "ORDER BY cs.course_section_id DESC";

        try {
            ensureConn();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("course_section_id");
                    String text = rs.getString("course_code") + " - "
                            + rs.getString("course_name") + " (" + rs.getString("section_code") + ")";
                    model.addElement(new ComboItem(id, text));
                }
            }
            cmbSection.setModel(model);
        } catch (SQLException ex) {
            ex.printStackTrace();
            cmbSection.setModel(model);
        }
    }

    private void loadTimeSlotCombo() {
        DefaultComboBoxModel<ComboItem> model = new DefaultComboBoxModel<>();
        String sql = "SELECT timeslot_id, day_of_week, start_time, end_time FROM TimeSlot ORDER BY timeslot_id DESC";

        try {
            ensureConn();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("timeslot_id");
                    Time st = rs.getTime("start_time");
                    Time en = rs.getTime("end_time");
                    String dayText = tinyintToDay(rs.getInt("day_of_week"));
                    String text = dayText + " "
                            + st.toString().substring(0, 5) + "-" + en.toString().substring(0, 5);
                    model.addElement(new ComboItem(id, text));
                }
            }
            cmbTimeSlot.setModel(model);
        } catch (SQLException ex) {
            ex.printStackTrace();
            cmbTimeSlot.setModel(model);
        }
    }

    private void loadClassroomCombo() {
        DefaultComboBoxModel<ComboItem> model = new DefaultComboBoxModel<>();
        String sql = "SELECT classroom_id, classroom_code FROM Classroom WHERE status=1 ORDER BY classroom_id DESC";

        try {
            ensureConn();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("classroom_id");
                    String text = rs.getString("classroom_code");
                    model.addElement(new ComboItem(id, text));
                }
            }
            cmbClassroom.setModel(model);
        } catch (SQLException ex) {
            ex.printStackTrace();
            cmbClassroom.setModel(model);
        }
    }

    private void loadScheduleTable() {
        DefaultTableModel model = (DefaultTableModel) tblSchedule.getModel();
        model.setRowCount(0);

        String sql
                = "SELECT ss.section_schedule_id, "
                + "       c.course_code, c.course_name, cs.section_code, "
                + "       ts.day_of_week, ts.start_time, ts.end_time, "
                + "       cr.classroom_code, ss.week_type "
                + "FROM SectionSchedule ss "
                + "JOIN CourseSection cs ON cs.course_section_id = ss.course_section_id "
                + "JOIN OfferedCourse oc ON oc.offered_course_id = cs.offered_course_id "
                + "JOIN Course c ON c.course_id = oc.course_id "
                + "JOIN TimeSlot ts ON ts.timeslot_id = ss.timeslot_id "
                + "JOIN Classroom cr ON cr.classroom_id = ss.classroom_id "
                + "ORDER BY ss.section_schedule_id DESC";

        try {
            ensureConn();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String sectionText = rs.getString("course_code") + " (" + rs.getString("section_code") + ")";

                    model.addRow(new Object[]{
                        rs.getInt("section_schedule_id"),
                        sectionText,
                        rs.getString("day_of_week"),
                        rs.getTime("start_time").toString().substring(0, 5),
                        rs.getTime("end_time").toString().substring(0, 5),
                        rs.getString("classroom_code"),
                        rs.getString("week_type")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Schedule listelenirken hata: " + ex.getMessage());
        }
    }

    private void clearScheduleForm() {
        selectedScheduleId = null;
        if (cmbSection.getItemCount() > 0) {
            cmbSection.setSelectedIndex(0);
        }
        if (cmbTimeSlot.getItemCount() > 0) {
            cmbTimeSlot.setSelectedIndex(0);
        }
        if (cmbClassroom.getItemCount() > 0) {
            cmbClassroom.setSelectedIndex(0);
        }
        txtWeekType.setText("");
        tblSchedule.clearSelection();
    }

    private void selectComboById(JComboBox<?> cb, int id) {
        ComboBoxModel<?> m = cb.getModel();
        for (int i = 0; i < m.getSize(); i++) {
            Object o = m.getElementAt(i);
            if (o instanceof ComboItem) {
                if (((ComboItem) o).id == id) {
                    cb.setSelectedIndex(i);
                    return;
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabMain = new javax.swing.JTabbedPane();
        panelClassroom = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtClassCode = new javax.swing.JTextField();
        lblBuilding = new javax.swing.JLabel();
        txtBuilding = new javax.swing.JTextField();
        lblCapacity = new javax.swing.JLabel();
        txtCapacity = new javax.swing.JTextField();
        lblIsLab = new javax.swing.JLabel();
        chkIsLab = new javax.swing.JCheckBox();
        lblClassActive = new javax.swing.JLabel();
        chkClassActive = new javax.swing.JCheckBox();
        btnClassAdd = new javax.swing.JButton();
        btnClassUpdate = new javax.swing.JButton();
        btnClassDelete = new javax.swing.JButton();
        btnClassClear = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClassroom = new javax.swing.JTable();
        panelTimeSlot = new javax.swing.JPanel();
        lblDayOfWeek = new javax.swing.JLabel();
        cmbDayOfWeek = new javax.swing.JComboBox();
        lblStartTime = new javax.swing.JLabel();
        txtStartTime = new javax.swing.JTextField();
        lblEndTime = new javax.swing.JLabel();
        txtEndTime = new javax.swing.JTextField();
        lblTimeDesc = new javax.swing.JLabel();
        txtTimeDesc = new javax.swing.JTextField();
        btnTimeAdd = new javax.swing.JButton();
        btnTimeUpdate = new javax.swing.JButton();
        btnTimeDelete = new javax.swing.JButton();
        btnTimeClear = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblTimeSlot = new javax.swing.JTable();
        panelSchedule = new javax.swing.JPanel();
        lblSection = new javax.swing.JLabel();
        cmbSection = new javax.swing.JComboBox();
        lblScheduleTimeSlot = new javax.swing.JLabel();
        cmbTimeSlot = new javax.swing.JComboBox();
        lblScheduleClassroom = new javax.swing.JLabel();
        cmbClassroom = new javax.swing.JComboBox();
        lblWeekType = new javax.swing.JLabel();
        txtWeekType = new javax.swing.JTextField();
        btnScheduleAdd = new javax.swing.JButton();
        btnScheduleUpdate = new javax.swing.JButton();
        btnScheduleDelete = new javax.swing.JButton();
        btnScheduleClear = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblSchedule = new javax.swing.JTable();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Classroom Code :");

        txtClassCode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtClassCodeActionPerformed(evt);
            }
        });

        lblBuilding.setText("Building Name :");

        lblCapacity.setText("Capacity :");

        lblIsLab.setText("Is Lab :");

        chkIsLab.setText("Lab Room");

        lblClassActive.setText("Active :");

        chkClassActive.setText("Active");

        btnClassAdd.setText("ADD");
        btnClassAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClassAddActionPerformed(evt);
            }
        });

        btnClassUpdate.setText("UPDATE");
        btnClassUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClassUpdateActionPerformed(evt);
            }
        });

        btnClassDelete.setText("DELETE");
        btnClassDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClassDeleteActionPerformed(evt);
            }
        });

        btnClassClear.setText("CLEAR");
        btnClassClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClassClearActionPerformed(evt);
            }
        });

        tblClassroom.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "CODE", "BUİLDİNG", "CAPACİTY", "LAB", "STATUS"
            }
        ));
        tblClassroom.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClassroomMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblClassroom);

        javax.swing.GroupLayout panelClassroomLayout = new javax.swing.GroupLayout(panelClassroom);
        panelClassroom.setLayout(panelClassroomLayout);
        panelClassroomLayout.setHorizontalGroup(
            panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelClassroomLayout.createSequentialGroup()
                .addGap(53, 53, 53)
                .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBuilding, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCapacity, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblIsLab, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelClassroomLayout.createSequentialGroup()
                        .addComponent(chkIsLab)
                        .addGap(92, 92, 92)
                        .addComponent(lblClassActive)
                        .addGap(31, 31, 31)
                        .addComponent(chkClassActive))
                    .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(txtClassCode)
                        .addComponent(txtBuilding)
                        .addComponent(txtCapacity, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelClassroomLayout.createSequentialGroup()
                .addContainerGap(123, Short.MAX_VALUE)
                .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelClassroomLayout.createSequentialGroup()
                        .addComponent(btnClassAdd)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnClassUpdate)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnClassDelete)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnClassClear)
                        .addGap(159, 159, 159))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelClassroomLayout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 814, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(122, 122, 122))))
        );
        panelClassroomLayout.setVerticalGroup(
            panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelClassroomLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtClassCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuilding)
                    .addComponent(txtBuilding, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblCapacity, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCapacity))
                .addGap(18, 18, 18)
                .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblIsLab)
                    .addComponent(chkIsLab)
                    .addComponent(lblClassActive)
                    .addComponent(chkClassActive))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelClassroomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnClassAdd)
                    .addComponent(btnClassUpdate)
                    .addComponent(btnClassDelete)
                    .addComponent(btnClassClear))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 74, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        tabMain.addTab("CLASSROOM", panelClassroom);

        lblDayOfWeek.setText("Day of Week :");

        cmbDayOfWeek.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY" }));
        cmbDayOfWeek.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDayOfWeekActionPerformed(evt);
            }
        });

        lblStartTime.setText("Start Time :");

        lblEndTime.setText("End Time :");

        lblTimeDesc.setText("Description :");

        btnTimeAdd.setText("ADD");
        btnTimeAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimeAddActionPerformed(evt);
            }
        });

        btnTimeUpdate.setText("UPDATE");
        btnTimeUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimeUpdateActionPerformed(evt);
            }
        });

        btnTimeDelete.setText("DELETE");
        btnTimeDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimeDeleteActionPerformed(evt);
            }
        });

        btnTimeClear.setText("CLEAR");
        btnTimeClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimeClearActionPerformed(evt);
            }
        });

        tblTimeSlot.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "DAY", "START", "END", "DESCRİPTİON"
            }
        ));
        tblTimeSlot.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblTimeSlotMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblTimeSlot);

        javax.swing.GroupLayout panelTimeSlotLayout = new javax.swing.GroupLayout(panelTimeSlot);
        panelTimeSlot.setLayout(panelTimeSlotLayout);
        panelTimeSlotLayout.setHorizontalGroup(
            panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTimeSlotLayout.createSequentialGroup()
                .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelTimeSlotLayout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(lblEndTime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblStartTime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblDayOfWeek, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE))
                            .addComponent(lblTimeDesc))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbDayOfWeek, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtStartTime)
                            .addComponent(txtEndTime)
                            .addComponent(txtTimeDesc, javax.swing.GroupLayout.PREFERRED_SIZE, 329, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panelTimeSlotLayout.createSequentialGroup()
                        .addGap(478, 478, 478)
                        .addComponent(btnTimeAdd)
                        .addGap(18, 18, 18)
                        .addComponent(btnTimeUpdate)
                        .addGap(18, 18, 18)
                        .addComponent(btnTimeDelete)
                        .addGap(18, 18, 18)
                        .addComponent(btnTimeClear)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelTimeSlotLayout.createSequentialGroup()
                .addGap(0, 145, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 821, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(93, 93, 93))
        );
        panelTimeSlotLayout.setVerticalGroup(
            panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTimeSlotLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDayOfWeek)
                    .addComponent(cmbDayOfWeek, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStartTime)
                    .addComponent(txtStartTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblEndTime)
                    .addComponent(txtEndTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTimeDesc)
                    .addComponent(txtTimeDesc, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(panelTimeSlotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTimeAdd)
                    .addComponent(btnTimeUpdate)
                    .addComponent(btnTimeDelete)
                    .addComponent(btnTimeClear))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 67, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        tabMain.addTab("TİME SLOT", panelTimeSlot);

        lblSection.setText("Course Section :");

        lblScheduleTimeSlot.setText("TimeSlot :");

        lblScheduleClassroom.setText("Classroom :");

        lblWeekType.setText("Week Type :");

        btnScheduleAdd.setText("ADD");
        btnScheduleAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnScheduleAddActionPerformed(evt);
            }
        });

        btnScheduleUpdate.setText("UPDATE");
        btnScheduleUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnScheduleUpdateActionPerformed(evt);
            }
        });

        btnScheduleDelete.setText("DELETE");
        btnScheduleDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnScheduleDeleteActionPerformed(evt);
            }
        });

        btnScheduleClear.setText("CLEAR");
        btnScheduleClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnScheduleClearActionPerformed(evt);
            }
        });

        tblSchedule.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ScheduleID", "CourseSection", "Day", "Start", "End", "Classroom", "WeekType"
            }
        ));
        tblSchedule.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblScheduleMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblSchedule);

        javax.swing.GroupLayout panelScheduleLayout = new javax.swing.GroupLayout(panelSchedule);
        panelSchedule.setLayout(panelScheduleLayout);
        panelScheduleLayout.setHorizontalGroup(
            panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelScheduleLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelScheduleLayout.createSequentialGroup()
                        .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblScheduleClassroom, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblSection, javax.swing.GroupLayout.DEFAULT_SIZE, 132, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbSection, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbClassroom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(54, 54, 54)
                        .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblScheduleTimeSlot, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblWeekType))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbTimeSlot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtWeekType, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelScheduleLayout.createSequentialGroup()
                        .addGap(0, 111, Short.MAX_VALUE)
                        .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelScheduleLayout.createSequentialGroup()
                                .addComponent(btnScheduleAdd)
                                .addGap(18, 18, 18)
                                .addComponent(btnScheduleUpdate)
                                .addGap(18, 18, 18)
                                .addComponent(btnScheduleDelete)
                                .addGap(18, 18, 18)
                                .addComponent(btnScheduleClear)
                                .addGap(150, 150, 150))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelScheduleLayout.createSequentialGroup()
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 836, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(106, 106, 106))))))
        );
        panelScheduleLayout.setVerticalGroup(
            panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelScheduleLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSection)
                    .addComponent(cmbSection, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblScheduleTimeSlot, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTimeSlot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblScheduleClassroom, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbClassroom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblWeekType)
                    .addComponent(txtWeekType, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(41, 41, 41)
                .addGroup(panelScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnScheduleAdd)
                    .addComponent(btnScheduleUpdate)
                    .addComponent(btnScheduleDelete)
                    .addComponent(btnScheduleClear))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 106, Short.MAX_VALUE)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        tabMain.addTab("SECTİON SCHEDULE", panelSchedule);

        jMenu1.setText("Main Menu");
        jMenu1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu1MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu1);

        jMenu2.setText("Exit");
        jMenu2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu2MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabMain)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabMain)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtClassCodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtClassCodeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtClassCodeActionPerformed

    private void cmbDayOfWeekActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDayOfWeekActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbDayOfWeekActionPerformed

    private void btnTimeUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimeUpdateActionPerformed
        if (selectedTimeSlotId == null) {
            JOptionPane.showMessageDialog(this, "Güncellemek için tablodan bir timeslot seç.");
            return;
        }

        try {
            ensureConn();

            int day = dayToTinyint(String.valueOf(cmbDayOfWeek.getSelectedItem()));
            Time start = parseSqlTime(txtStartTime.getText());
            Time end = parseSqlTime(txtEndTime.getText());
            String desc = txtTimeDesc.getText().trim();

            if (end.before(start) || end.equals(start)) {
                JOptionPane.showMessageDialog(this, "End Time, Start Time'dan büyük olmalı.");
                return;
            }

            String sql = "UPDATE TimeSlot SET day_of_week=?, start_time=?, end_time=?, description=? WHERE timeslot_id=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, day);
                ps.setTime(2, start);
                ps.setTime(3, end);
                ps.setString(4, desc.isEmpty() ? null : desc);
                ps.setInt(5, selectedTimeSlotId);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "TimeSlot güncellendi.");
            loadTimeSlotTable();
            loadScheduleCombos();
            clearTimeSlotForm();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Güncelleme hatası: " + ex.getMessage());
        }

    }//GEN-LAST:event_btnTimeUpdateActionPerformed

    private void btnClassAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClassAddActionPerformed
        try {
            ensureConn();

            String code = txtClassCode.getText().trim();
            String building = txtBuilding.getText().trim();
            Integer cap = parseIntOrNull(txtCapacity.getText());
            boolean isLab = chkIsLab.isSelected();
            boolean status = chkClassActive.isSelected();

            if (code.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Classroom Code boş olamaz.");
                return;
            }

            String sql = "INSERT INTO Classroom (classroom_code, building_name, capacity, is_lab, status) "
                    + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, code);
                ps.setString(2, building.isEmpty() ? null : building);

                if (cap == null) {
                    ps.setNull(3, Types.INTEGER);
                } else {
                    ps.setInt(3, cap);
                }

                ps.setBoolean(4, isLab);
                ps.setBoolean(5, status);

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Classroom eklendi.");
            loadClassroomTable();
            loadScheduleCombos();
            clearClassroomForm();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ekleme hatası: " + ex.getMessage());
        }


    }//GEN-LAST:event_btnClassAddActionPerformed

    private void btnClassClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClassClearActionPerformed
        clearClassroomForm();
    }//GEN-LAST:event_btnClassClearActionPerformed

    private void btnClassUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClassUpdateActionPerformed
        if (selectedClassroomId == null) {
            JOptionPane.showMessageDialog(this, "Güncellemek için tablodan bir classroom seç.");
            return;
        }

        try {
            ensureConn();

            String code = txtClassCode.getText().trim();
            String building = txtBuilding.getText().trim();
            Integer cap = parseIntOrNull(txtCapacity.getText());
            boolean isLab = chkIsLab.isSelected();
            boolean status = chkClassActive.isSelected();

            if (code.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Classroom Code boş olamaz.");
                return;
            }

            String sql = "UPDATE Classroom SET classroom_code=?, building_name=?, capacity=?, is_lab=?, status=? "
                    + "WHERE classroom_id=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, code);
                ps.setString(2, building.isEmpty() ? null : building);

                if (cap == null) {
                    ps.setNull(3, Types.INTEGER);
                } else {
                    ps.setInt(3, cap);
                }

                ps.setBoolean(4, isLab);
                ps.setBoolean(5, status);
                ps.setInt(6, selectedClassroomId);

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Classroom güncellendi.");
            loadClassroomTable();
            loadScheduleCombos();
            clearClassroomForm();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Güncelleme hatası: " + ex.getMessage());
        }


    }//GEN-LAST:event_btnClassUpdateActionPerformed

    private void btnClassDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClassDeleteActionPerformed
        if (selectedClassroomId == null) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan bir classroom seç.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Seçili classroom silinsin mi?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ensureConn();

            String sql = "DELETE FROM Classroom WHERE classroom_id=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, selectedClassroomId);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Classroom silindi.");
            loadClassroomTable();
            loadScheduleCombos();
            clearClassroomForm();

        } catch (SQLException ex) {

            if (ex.getMessage().contains("FK_SectionSchedule_Classroom")) {
                JOptionPane.showMessageDialog(this,
                        "Bu sınıf bir ders programında kullanıldığı için silinemez.\n"
                        + "Önce bu sınıfa bağlı schedule kayıtlarını silmelisiniz.",
                        "Silme Engellendi",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

    }//GEN-LAST:event_btnClassDeleteActionPerformed

    private void tblClassroomMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClassroomMouseClicked
        int row = tblClassroom.getSelectedRow();
        if (row < 0) {
            return;
        }

        selectedClassroomId = (Integer) tblClassroom.getValueAt(row, 0);
        txtClassCode.setText(String.valueOf(tblClassroom.getValueAt(row, 1)));
        Object b = tblClassroom.getValueAt(row, 2);
        txtBuilding.setText(b == null ? "" : String.valueOf(b));
        Object c = tblClassroom.getValueAt(row, 3);
        txtCapacity.setText(c == null ? "" : String.valueOf(c));

        Object lab = tblClassroom.getValueAt(row, 4);
        chkIsLab.setSelected(lab != null && (Boolean) lab);

        Object st = tblClassroom.getValueAt(row, 5);
        chkClassActive.setSelected(st != null && (Boolean) st);

    }//GEN-LAST:event_tblClassroomMouseClicked

    private void btnTimeAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimeAddActionPerformed
        try {
            ensureConn();

            int day = dayToTinyint(String.valueOf(cmbDayOfWeek.getSelectedItem()));
            Time start = parseSqlTime(txtStartTime.getText());
            Time end = parseSqlTime(txtEndTime.getText());
            String desc = txtTimeDesc.getText().trim();

            if (end.before(start) || end.equals(start)) {
                JOptionPane.showMessageDialog(this, "End Time, Start Time'dan büyük olmalı.");
                return;
            }

            String sql = "INSERT INTO TimeSlot (day_of_week, start_time, end_time, description) VALUES (?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, day);
                ps.setTime(2, start);
                ps.setTime(3, end);
                ps.setString(4, desc.isEmpty() ? null : desc);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "TimeSlot eklendi.");
            loadTimeSlotTable();
            loadScheduleCombos();
            clearTimeSlotForm();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ekleme hatası: " + ex.getMessage());
        }


    }//GEN-LAST:event_btnTimeAddActionPerformed

    private void btnTimeDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimeDeleteActionPerformed
        if (selectedTimeSlotId == null) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan bir timeslot seç.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Seçili TimeSlot silinsin mi?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ensureConn();

            String sql = "DELETE FROM TimeSlot WHERE timeslot_id=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, selectedTimeSlotId);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "TimeSlot silindi.");
            loadTimeSlotTable();
            loadScheduleCombos();
            clearTimeSlotForm();

        } catch (SQLException ex) {

            String msg = ex.getMessage();

            if (msg != null && msg.contains("FK_SectionSchedule_TimeSlot")) {
                JOptionPane.showMessageDialog(this,
                        "Bu TimeSlot bir ders programında kullanıldığı için silinemez.\n"
                        + "Önce bu TimeSlot'a bağlı schedule kayıtlarını silmelisiniz.",
                        "Silme Engellendi",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Silme hatası: " + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }


    }//GEN-LAST:event_btnTimeDeleteActionPerformed

    private void btnTimeClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimeClearActionPerformed
        clearTimeSlotForm();
    }//GEN-LAST:event_btnTimeClearActionPerformed

    private void tblTimeSlotMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblTimeSlotMouseClicked
        int row = tblTimeSlot.getSelectedRow();
        if (row < 0) {
            return;
        }

        selectedTimeSlotId = (Integer) tblTimeSlot.getValueAt(row, 0);
        String day = String.valueOf(tblTimeSlot.getValueAt(row, 1));
        cmbDayOfWeek.setSelectedItem(day);

        Object st = tblTimeSlot.getValueAt(row, 2);
        Object en = tblTimeSlot.getValueAt(row, 3);

        txtStartTime.setText(st == null ? "" : st.toString().substring(0, 5)); // HH:mm
        txtEndTime.setText(en == null ? "" : en.toString().substring(0, 5));
        Object d = tblTimeSlot.getValueAt(row, 4);
        txtTimeDesc.setText(d == null ? "" : String.valueOf(d));

    }//GEN-LAST:event_tblTimeSlotMouseClicked

    private void btnScheduleAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnScheduleAddActionPerformed
        try {
            ensureConn();

            ComboItem sec = getSelectedComboItem(cmbSection);
            ComboItem ts = getSelectedComboItem(cmbTimeSlot);
            ComboItem cr = getSelectedComboItem(cmbClassroom);

            if (sec == null || ts == null || cr == null) {
                JOptionPane.showMessageDialog(this, "Section/TimeSlot/Classroom seçimi zorunlu.");
                return;
            }

            String weekType = txtWeekType.getText().trim();

            String sql = "INSERT INTO SectionSchedule (course_section_id, timeslot_id, classroom_id, week_type) "
                    + "VALUES (?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, sec.id);
                ps.setInt(2, ts.id);
                ps.setInt(3, cr.id);
                ps.setString(4, weekType.isEmpty() ? null : weekType);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Schedule eklendi.");
            loadScheduleTable();
            clearScheduleForm();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ekleme hatası: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnScheduleAddActionPerformed

    private void btnScheduleUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnScheduleUpdateActionPerformed
        if (selectedScheduleId == null) {
            JOptionPane.showMessageDialog(this, "Güncellemek için tablodan bir schedule seç.");
            return;
        }

        try {
            ensureConn();

            ComboItem sec = getSelectedComboItem(cmbSection);
            ComboItem ts = getSelectedComboItem(cmbTimeSlot);
            ComboItem cr = getSelectedComboItem(cmbClassroom);

            if (sec == null || ts == null || cr == null) {
                JOptionPane.showMessageDialog(this, "Section/TimeSlot/Classroom seçimi zorunlu.");
                return;
            }

            String weekType = txtWeekType.getText().trim();

            String sql = "UPDATE SectionSchedule SET course_section_id=?, timeslot_id=?, classroom_id=?, week_type=? "
                    + "WHERE section_schedule_id=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, sec.id);
                ps.setInt(2, ts.id);
                ps.setInt(3, cr.id);
                ps.setString(4, weekType.isEmpty() ? null : weekType);
                ps.setInt(5, selectedScheduleId);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Schedule güncellendi.");
            loadScheduleTable();
            clearScheduleForm();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Güncelleme hatası: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnScheduleUpdateActionPerformed

    private void btnScheduleDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnScheduleDeleteActionPerformed
        if (selectedScheduleId == null) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan bir schedule seç.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Seçili schedule silinsin mi?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ensureConn();

            String sql = "DELETE FROM SectionSchedule WHERE section_schedule_id=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, selectedScheduleId);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Schedule silindi.");
            loadScheduleTable();
            clearScheduleForm();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Silme hatası: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnScheduleDeleteActionPerformed

    private void btnScheduleClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnScheduleClearActionPerformed
        clearScheduleForm();
    }//GEN-LAST:event_btnScheduleClearActionPerformed

    private void tblScheduleMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblScheduleMouseClicked
        int row = tblSchedule.getSelectedRow();
        if (row < 0) {
            return;
        }

        selectedScheduleId = (Integer) tblSchedule.getValueAt(row, 0);

        try {
            ensureConn();

            String sql = "SELECT course_section_id, timeslot_id, classroom_id, week_type "
                    + "FROM SectionSchedule WHERE section_schedule_id=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, selectedScheduleId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int secId = rs.getInt("course_section_id");
                        int tsId = rs.getInt("timeslot_id");
                        int crId = rs.getInt("classroom_id");
                        txtWeekType.setText(rs.getString("week_type") == null ? "" : rs.getString("week_type"));

                        selectComboById(cmbSection, secId);
                        selectComboById(cmbTimeSlot, tsId);
                        selectComboById(cmbClassroom, crId);
                    }
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

    }//GEN-LAST:event_tblScheduleMouseClicked

    private void jMenu1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu1MouseClicked
        new mainMenuFrame().setVisible(true);
    this.dispose();    }//GEN-LAST:event_jMenu1MouseClicked

    private void jMenu2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu2MouseClicked
        System.exit(0);
    }//GEN-LAST:event_jMenu2MouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ScheduleFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ScheduleFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ScheduleFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ScheduleFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ScheduleFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClassAdd;
    private javax.swing.JButton btnClassClear;
    private javax.swing.JButton btnClassDelete;
    private javax.swing.JButton btnClassUpdate;
    private javax.swing.JButton btnScheduleAdd;
    private javax.swing.JButton btnScheduleClear;
    private javax.swing.JButton btnScheduleDelete;
    private javax.swing.JButton btnScheduleUpdate;
    private javax.swing.JButton btnTimeAdd;
    private javax.swing.JButton btnTimeClear;
    private javax.swing.JButton btnTimeDelete;
    private javax.swing.JButton btnTimeUpdate;
    private javax.swing.JCheckBox chkClassActive;
    private javax.swing.JCheckBox chkIsLab;
    private javax.swing.JComboBox cmbClassroom;
    private javax.swing.JComboBox cmbDayOfWeek;
    private javax.swing.JComboBox cmbSection;
    private javax.swing.JComboBox cmbTimeSlot;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblBuilding;
    private javax.swing.JLabel lblCapacity;
    private javax.swing.JLabel lblClassActive;
    private javax.swing.JLabel lblDayOfWeek;
    private javax.swing.JLabel lblEndTime;
    private javax.swing.JLabel lblIsLab;
    private javax.swing.JLabel lblScheduleClassroom;
    private javax.swing.JLabel lblScheduleTimeSlot;
    private javax.swing.JLabel lblSection;
    private javax.swing.JLabel lblStartTime;
    private javax.swing.JLabel lblTimeDesc;
    private javax.swing.JLabel lblWeekType;
    private javax.swing.JPanel panelClassroom;
    private javax.swing.JPanel panelSchedule;
    private javax.swing.JPanel panelTimeSlot;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblClassroom;
    private javax.swing.JTable tblSchedule;
    private javax.swing.JTable tblTimeSlot;
    private javax.swing.JTextField txtBuilding;
    private javax.swing.JTextField txtCapacity;
    private javax.swing.JTextField txtClassCode;
    private javax.swing.JTextField txtEndTime;
    private javax.swing.JTextField txtStartTime;
    private javax.swing.JTextField txtTimeDesc;
    private javax.swing.JTextField txtWeekType;
    // End of variables declaration//GEN-END:variables
}
