package databaseproject;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author dilaraysaka
 */

public class OfferedCourseSectionAssignmentFrame extends javax.swing.JFrame {

    private Connection conn;
    private Integer selectedOfferedCourseId = null;
    private Integer selectedCourseSectionId = null;
    private Integer selectedTeacherAssignmentId = null;
    private DefaultTableModel offeredCourseModel;
    private DefaultTableModel sectionModel;
    private DefaultTableModel teacherLimitModel;
    private DefaultTableModel assignmentModel;
    private static class ComboItem {
        final int id;
        final String text;
        ComboItem(int id, String text) {
            this.id = id;
            this.text = text;
        }
        @Override
        public String toString() {
            return text;
        }
    }
    /**
     * Creates new form OfferedCourseSectionAssignmentFrame
     */
    public OfferedCourseSectionAssignmentFrame() {
        initComponents();
        setLocationRelativeTo(null);

        try {
            conn = DB.getConnection();

            initTables();
            loadTermCombo();
            loadTeacherCombo();
            if (txtRole.getText() == null || txtRole.getText().trim().isEmpty()) {
                txtRole.setText("Instructor");
            }
            if (txtAssignedDate.getText() == null || txtAssignedDate.getText().trim().isEmpty()
                    || "yyyy-mm-dd".equalsIgnoreCase(txtAssignedDate.getText().trim())) {
                txtAssignedDate.setText("2024-09-01");
            }

            wireEvents();
            updateButtonsState();
            if (cmbTerm.getItemCount() > 0) {
                cmbTerm.setSelectedIndex(0);
                Integer termId = getSelectedTermId();
                if (termId != null) {
                    loadOfferedCoursesByTerm(termId);
                }
            }
            if (cmbTeacher.getItemCount() > 0) {
                cmbTeacher.setSelectedIndex(0);
                loadTeacherLimitReport();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    private Integer refreshSelectedAssignmentId(int teacherId, int sectionId) {
    Integer id = null;

    String sql =
        "SELECT TOP 1 teacher_assignment_id " +
        "FROM TeacherAssignment " +
        "WHERE teacher_id = ? AND course_section_id = ? " +
        "ORDER BY teacher_assignment_id DESC";

    try (Connection conn = DB.getConnection()) {
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, teacherId);
        ps.setInt(2, sectionId);

        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            id = rs.getInt(1);
        }
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Assignment ID alınırken hata: " + e.getMessage());
    }

    return id;
}

    private void updateAssignment() throws SQLException {
        if (selectedTeacherAssignmentId == null) {
            JOptionPane.showMessageDialog(this, "Güncellemek için bir atama seçmelisin!");
            return;
        }
        String role = txtRole.getText() == null ? "" : txtRole.getText().trim();
        String dateStr = txtAssignedDate.getText() == null ? "" : txtAssignedDate.getText().trim();
        if (role.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Role boş olamaz!");
            return;
        }
        Date assignedDate;
        try {
            assignedDate = Date.valueOf(dateStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tarih formatı yanlış! Örnek: 2024-09-01");
            return;
        }
        String sql = """
        UPDATE TeacherAssignment
        SET role_in_section = ?, assigned_date = ?
        WHERE teacher_assignment_id = ?
    """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            ps.setDate(2, assignedDate);
            ps.setInt(3, selectedTeacherAssignmentId);
            ps.executeUpdate();
        }
        JOptionPane.showMessageDialog(this, "Atama güncellendi");
    }
    private void removeAssignment() throws SQLException {
        if (selectedTeacherAssignmentId == null) {
            JOptionPane.showMessageDialog(this, "Silmek için bir atama seçmelisin!");
            return;
        }
        String sql = "UPDATE TeacherAssignment SET is_active = 0 WHERE teacher_assignment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedTeacherAssignmentId);
            ps.executeUpdate();
        }
        JOptionPane.showMessageDialog(this, "Atama pasife çekildi (silindi)");
        clearAssignmentForm();
        updateButtonsState();
    }
    private void wireEvents() {
    cmbTerm.addActionListener(e -> {
        try {
            Integer termId = getSelectedTermId();
            if (termId != null) loadOfferedCoursesByTerm(termId);

            assignmentModel.setRowCount(0);
            selectedOfferedCourseId = null;
            selectedCourseSectionId = null;
            selectedTeacherAssignmentId = null;
            updateButtonsState();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    });
    tblOfferedCourse.getSelectionModel().addListSelectionListener(e -> {
        if (e.getValueIsAdjusting()) return;
        int row = tblOfferedCourse.getSelectedRow();
        if (row < 0) return;

        Object idObj = offeredCourseModel.getValueAt(row, 0);
        selectedOfferedCourseId = (idObj == null) ? null : Integer.valueOf(idObj.toString());

        selectedCourseSectionId = null;
        selectedTeacherAssignmentId = null;
        assignmentModel.setRowCount(0);

        try {
            if (selectedOfferedCourseId != null) {
                loadSectionsByOfferedCourse(selectedOfferedCourseId);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        updateButtonsState();
    });
    tblCourseSection.getSelectionModel().addListSelectionListener(e -> {
        if (e.getValueIsAdjusting()) return;
        int row = tblCourseSection.getSelectedRow();
        if (row < 0) return;

        Object idObj = sectionModel.getValueAt(row, 0);
        selectedCourseSectionId = (idObj == null) ? null : Integer.valueOf(idObj.toString());

        selectedTeacherAssignmentId = null;

        try {
            if (selectedCourseSectionId != null) {
                loadAssignmentsBySection(selectedCourseSectionId);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        updateButtonsState();
    });

    tblAssignment.getSelectionModel().addListSelectionListener(e -> {
        if (e.getValueIsAdjusting()) return;
        int row = tblAssignment.getSelectedRow();
        if (row < 0) return;

        Object idObj = assignmentModel.getValueAt(row, 0);
        selectedTeacherAssignmentId = (idObj == null) ? null : Integer.valueOf(idObj.toString());

        txtRole.setText(String.valueOf(assignmentModel.getValueAt(row, 2)));
        txtAssignedDate.setText(String.valueOf(assignmentModel.getValueAt(row, 3)));

        updateButtonsState();
    });
    cmbTeacher.addActionListener(e -> {
        try { loadTeacherLimitReport(); } catch (Exception ex) { ex.printStackTrace(); }
    });

    }
    private void updateButtonsState() {
        boolean sectionSelected = (selectedCourseSectionId != null);
        boolean assignmentSelected = (selectedTeacherAssignmentId != null);

        btnAssign.setEnabled(sectionSelected);
        btnUpdateAssign.setEnabled(assignmentSelected);
        btnRemoveAssign.setEnabled(assignmentSelected);
    }
    private Integer getSelectedTeacherId() {
        Object item = cmbTeacher.getSelectedItem();
        if (item instanceof ComboItem) {
            return ((ComboItem) item).id;
        }
        return null;
    }

    private java.sql.Date parseSqlDateOrNull(String s) {
        if (s == null) {
            return null;
        }
        s = s.trim();
        if (!s.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        try {
            return java.sql.Date.valueOf(s);
        } catch (Exception ex) {
            return null;
        }
    }

    private void clearAssignmentForm() {
        selectedTeacherAssignmentId = null;
        txtRole.setText("");
        txtAssignedDate.setText("");
    }
    private void initTables() {
        offeredCourseModel = new DefaultTableModel(
            new Object[]{"offered_course_id", "course", "program", "compulsory"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    tblOfferedCourse.setModel(offeredCourseModel);
    tblOfferedCourse.removeColumn(tblOfferedCourse.getColumnModel().getColumn(0));

    sectionModel = new DefaultTableModel(
            new Object[]{"course_section_id", "section", "capacity", "language"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    tblCourseSection.setModel(sectionModel);
    tblCourseSection.removeColumn(tblCourseSection.getColumnModel().getColumn(0));

    //Atamalar tablosu (tblAssignment)
    assignmentModel = new DefaultTableModel(
            new Object[]{"teacher_assignment_id", "teacher", "role", "assigned_date"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    tblAssignment.setModel(assignmentModel);
    tblAssignment.removeColumn(tblAssignment.getColumnModel().getColumn(0));

    //Teacher limit
    teacherLimitModel = new DefaultTableModel(
            new Object[]{"Teacher", "Max Courses", "Assigned Courses"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    tblTeacherLimit.setModel(teacherLimitModel);
    }
    private void loadAssignmentsBySection(int courseSectionId) throws SQLException {
    assignmentModel.setRowCount(0);

    String sql = """
        SELECT a.teacher_assignment_id,
               CONCAT(t.first_name,' ',t.last_name) AS teacher_name,
               a.role_in_section,
               a.assigned_date
        FROM TeacherAssignment a
        JOIN Teacher t ON t.teacher_id = a.teacher_id
        WHERE a.course_section_id = ? AND a.is_active = 1
        ORDER BY a.teacher_assignment_id DESC
    """;

    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, courseSectionId);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                assignmentModel.addRow(new Object[]{
                    rs.getInt("teacher_assignment_id"),
                    rs.getString("teacher_name"),
                    rs.getString("role_in_section"),
                    rs.getDate("assigned_date")
                });
            }
        }
    }
}
    private void loadTermCombo() throws SQLException {
        cmbTerm.removeAllItems();
        String sql = "SELECT term_id, term_name FROM Term WHERE is_active = 1 ORDER BY term_id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cmbTerm.addItem(new ComboItem(
                        rs.getInt("term_id"),
                        rs.getString("term_name")
                ));
            }
        }
    }
    private Integer getSelectedTermId() {
        Object item = cmbTerm.getSelectedItem();
        if (item instanceof ComboItem) {
            return ((ComboItem) item).id;
        }
        return null;
    }
    private void loadOfferedCoursesByTerm(int termId) throws SQLException {
        offeredCourseModel.setRowCount(0);
        sectionModel.setRowCount(0);
        selectedOfferedCourseId = null;
        selectedCourseSectionId = null;
        String sql = """
            SELECT oc.offered_course_id, c.course_name, p.program_name, oc.is_compulsory_for_program
            FROM OfferedCourse oc
            JOIN Course c ON oc.course_id = c.course_id
            JOIN Program p ON oc.program_id = p.program_id
            WHERE oc.term_id = ? AND oc.is_active = 1
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, termId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    offeredCourseModel.addRow(new Object[]{
                            rs.getInt("offered_course_id"),
                            rs.getString("course_name"),
                            rs.getString("program_name"),
                            rs.getBoolean("is_compulsory_for_program") ? "Yes" : "No"
                    });
                }
            }
        }
    }
    private void loadSectionsByOfferedCourse(int offeredCourseId) throws SQLException {
        sectionModel.setRowCount(0);
        selectedCourseSectionId = null;
        String sql = """
            SELECT course_section_id, section_code, capacity, language
            FROM CourseSection
            WHERE offered_course_id = ? AND status = 1
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, offeredCourseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sectionModel.addRow(new Object[]{
                            rs.getInt("course_section_id"),
                            rs.getString("section_code"),
                            rs.getInt("capacity"),
                            rs.getString("language")
                    });
                }
            }
        }
    }
   
    private void fillAssignmentFormFromSelection() {
        int row = tblAssignment.getSelectedRow();
        if (row < 0) {
            return;
        }
        Object idObj = assignmentModel.getValueAt(row, 0);
        selectedTeacherAssignmentId = (idObj == null) ? null : Integer.valueOf(idObj.toString());

        Object roleObj = assignmentModel.getValueAt(row, 2);
        Object dateObj = assignmentModel.getValueAt(row, 3);

        txtRole.setText(roleObj == null ? "" : roleObj.toString());
        txtAssignedDate.setText(dateObj == null ? "" : dateObj.toString());

        updateButtonsState();
    }
    private void loadTeacherCombo() throws SQLException {
        cmbTeacher.removeAllItems();
        String sql = "SELECT teacher_id, first_name, last_name FROM Teacher WHERE status = 1 ORDER BY first_name, last_name";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cmbTeacher.addItem(new ComboItem(
                        rs.getInt("teacher_id"),
                        rs.getString("first_name") + " " + rs.getString("last_name")
                ));
            }
        }
    }
    private void assignTeacher() throws SQLException {

    if (selectedCourseSectionId == null) {
        JOptionPane.showMessageDialog(this, "Şube seç!");
        return;
    }

    Integer teacherId = getSelectedTeacherId();
    if (teacherId == null) {
        JOptionPane.showMessageDialog(this, "Öğretmen seç!");
        return;
    }

    String role = txtRole.getText() == null ? "" : txtRole.getText().trim();
    String dateStr = txtAssignedDate.getText() == null ? "" : txtAssignedDate.getText().trim();

    if (role.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Role boş olamaz!");
        return;
    }

    Date assignedDate;
    try {
        assignedDate = Date.valueOf(dateStr); // yyyy-MM-dd
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Tarih formatı yanlış! Örnek: 2024-09-01");
        return;
    }
    String checkSql = """
        SELECT COUNT(*)
        FROM TeacherAssignment
        WHERE teacher_id = ? AND course_section_id = ? AND is_active = 1
    """;

    try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
        ps.setInt(1, teacherId);
        ps.setInt(2, selectedCourseSectionId);

        try (ResultSet rs = ps.executeQuery()) {
            rs.next();
            if (rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, "Bu öğretmen bu şubeye zaten atanmış!");
                return; // ❗ INSERT iptal
            }
        }
    }
    String sql = """
        INSERT INTO TeacherAssignment
        (teacher_id, course_section_id, role_in_section, assigned_date, is_active)
        VALUES (?, ?, ?, ?, 1)
    """;

    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, teacherId);
        ps.setInt(2, selectedCourseSectionId);
        ps.setString(3, role);
        ps.setDate(4, assignedDate);
        ps.executeUpdate();
    }

    JOptionPane.showMessageDialog(this, "Hoca atandı");
    loadTeacherLimitReport();
}
    private void loadTeacherLimitReport() throws SQLException {
        teacherLimitModel.setRowCount(0);
        Object selected = cmbTeacher.getSelectedItem();
        if (!(selected instanceof ComboItem)) return;
        ComboItem teacher = (ComboItem) selected;
        String sql = """
            SELECT t.first_name, t.last_name,
                   l.max_courses,
                   COUNT(a.teacher_assignment_id) AS assigned
            FROM Teacher t
            JOIN TeacherCourseLimit l
                ON t.teacher_id = l.teacher_id
            LEFT JOIN TeacherAssignment a
                ON t.teacher_id = a.teacher_id AND a.is_active = 1
            WHERE t.teacher_id = ?
            GROUP BY t.first_name, t.last_name, l.max_courses
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacher.id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    teacherLimitModel.addRow(new Object[]{
                            rs.getString("first_name") + " " + rs.getString("last_name"),
                            rs.getInt("max_courses"),
                            rs.getInt("assigned")
                    });
                }
            }
        }
    }
 
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFilter = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cmbTerm = new javax.swing.JComboBox();
        btnRefresh = new javax.swing.JButton();
        jSplitPane1 = new javax.swing.JSplitPane();
        pnlOfferedCourses = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        spOfferedCourse = new javax.swing.JScrollPane();
        tblOfferedCourse = new javax.swing.JTable();
        pnlSections = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        spAssignment = new javax.swing.JScrollPane();
        tblAssignment = new javax.swing.JTable();
        jLabel7 = new javax.swing.JLabel();
        spCourseSection = new javax.swing.JScrollPane();
        tblCourseSection = new javax.swing.JTable();
        pnlBottom = new javax.swing.JPanel();
        pnlAssignment = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        cmbTeacher = new javax.swing.JComboBox();
        jLabel5 = new javax.swing.JLabel();
        txtRole = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtAssignedDate = new javax.swing.JTextField();
        btnAssign = new javax.swing.JButton();
        btnUpdateAssign = new javax.swing.JButton();
        btnRemoveAssign = new javax.swing.JButton();
        pnlTeacherLimitReport = new javax.swing.JPanel();
        spTeacherLimit = new javax.swing.JScrollPane();
        tblTeacherLimit = new javax.swing.JTable();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Term");

        cmbTerm.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFilterLayout = new javax.swing.GroupLayout(pnlFilter);
        pnlFilter.setLayout(pnlFilterLayout);
        pnlFilterLayout.setHorizontalGroup(
            pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterLayout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFilterLayout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(26, 26, 26)
                        .addComponent(cmbTerm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(936, Short.MAX_VALUE))
                    .addGroup(pnlFilterLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(btnRefresh)
                        .addGap(58, 985, Short.MAX_VALUE))))
        );
        pnlFilterLayout.setVerticalGroup(
            pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cmbTerm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRefresh)
                .addContainerGap(48, Short.MAX_VALUE))
        );

        getContentPane().add(pnlFilter, java.awt.BorderLayout.NORTH);

        jSplitPane1.setResizeWeight(0.5);
        jSplitPane1.setName("splitMain"); // NOI18N

        pnlOfferedCourses.setLayout(new java.awt.BorderLayout());

        jLabel2.setText("Açılan Dersler");
        pnlOfferedCourses.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        tblOfferedCourse.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        spOfferedCourse.setViewportView(tblOfferedCourse);

        pnlOfferedCourses.add(spOfferedCourse, java.awt.BorderLayout.CENTER);

        jSplitPane1.setLeftComponent(pnlOfferedCourses);

        pnlSections.setLayout(new java.awt.BorderLayout());

        jLabel3.setText("Şubeler");
        pnlSections.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        tblAssignment.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        spAssignment.setViewportView(tblAssignment);

        pnlSections.add(spAssignment, java.awt.BorderLayout.PAGE_END);

        jLabel7.setText("Atamalar");
        pnlSections.add(jLabel7, java.awt.BorderLayout.LINE_END);

        tblCourseSection.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        spCourseSection.setViewportView(tblCourseSection);

        pnlSections.add(spCourseSection, java.awt.BorderLayout.CENTER);

        jSplitPane1.setRightComponent(pnlSections);

        getContentPane().add(jSplitPane1, java.awt.BorderLayout.CENTER);

        jLabel4.setText("Teacher");

        cmbTeacher.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel5.setText("Role");

        jLabel6.setText("Assigned Date");

        txtAssignedDate.setText("yyyy-mm-dd");

        btnAssign.setText("Assign");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });

        btnUpdateAssign.setText("Update");
        btnUpdateAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateAssignActionPerformed(evt);
            }
        });

        btnRemoveAssign.setText("Remove");
        btnRemoveAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveAssignActionPerformed(evt);
            }
        });

        tblTeacherLimit.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        spTeacherLimit.setViewportView(tblTeacherLimit);

        javax.swing.GroupLayout pnlTeacherLimitReportLayout = new javax.swing.GroupLayout(pnlTeacherLimitReport);
        pnlTeacherLimitReport.setLayout(pnlTeacherLimitReportLayout);
        pnlTeacherLimitReportLayout.setHorizontalGroup(
            pnlTeacherLimitReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTeacherLimitReportLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(spTeacherLimit, javax.swing.GroupLayout.DEFAULT_SIZE, 326, Short.MAX_VALUE)
                .addGap(62, 62, 62))
        );
        pnlTeacherLimitReportLayout.setVerticalGroup(
            pnlTeacherLimitReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTeacherLimitReportLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(spTeacherLimit, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout pnlAssignmentLayout = new javax.swing.GroupLayout(pnlAssignment);
        pnlAssignment.setLayout(pnlAssignmentLayout);
        pnlAssignmentLayout.setHorizontalGroup(
            pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAssignmentLayout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlAssignmentLayout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtAssignedDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnRemoveAssign))
                    .addGroup(pnlAssignmentLayout.createSequentialGroup()
                        .addGroup(pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbTeacher, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtRole))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnAssign, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnUpdateAssign, javax.swing.GroupLayout.Alignment.TRAILING))))
                .addGap(144, 144, 144)
                .addComponent(pnlTeacherLimitReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlAssignmentLayout.setVerticalGroup(
            pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAssignmentLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbTeacher, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAssign))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdateAssign))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtAssignedDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRemoveAssign))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(pnlAssignmentLayout.createSequentialGroup()
                .addComponent(pnlTeacherLimitReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 6, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlBottomLayout = new javax.swing.GroupLayout(pnlBottom);
        pnlBottom.setLayout(pnlBottomLayout);
        pnlBottomLayout.setHorizontalGroup(
            pnlBottomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBottomLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlAssignment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(283, Short.MAX_VALUE))
        );
        pnlBottomLayout.setVerticalGroup(
            pnlBottomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBottomLayout.createSequentialGroup()
                .addComponent(pnlAssignment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        getContentPane().add(pnlBottom, java.awt.BorderLayout.PAGE_END);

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

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        try {
        Integer termId = getSelectedTermId();
        if (termId != null) loadOfferedCoursesByTerm(termId);

        if (selectedCourseSectionId != null) {
            loadAssignmentsBySection(selectedCourseSectionId);
        } else {
            assignmentModel.setRowCount(0);
        }

        loadTeacherLimitReport();
        updateButtonsState();
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
    try {
        ComboItem selectedTeacher = (ComboItem) cmbTeacher.getSelectedItem();
        if (selectedTeacher == null) {
            JOptionPane.showMessageDialog(this, "Lütfen öğretmen seçin.");
            return;
        }
        int teacherId = selectedTeacher.id;

        if (selectedCourseSectionId == null) {
            JOptionPane.showMessageDialog(this, "Lütfen bir section seçin.");
            return;
        }
        try (Connection conn = DB.getConnection()) {

            String countSql =
                "SELECT COUNT(*) AS total FROM TeacherAssignment " +
                "WHERE teacher_id = ? AND is_active = 1";

            PreparedStatement psCount = conn.prepareStatement(countSql);
            psCount.setInt(1, teacherId);
            ResultSet rsCount = psCount.executeQuery();
            rsCount.next();

            int total = rsCount.getInt("total");

            if (total >= 3) {
                JOptionPane.showMessageDialog(this,
                    "Bu öğretmene en fazla 3 aktif ders atanabilir!");
                return;
            }
        }
        assignTeacher();
        if (selectedCourseSectionId != null) {
            loadAssignmentsBySection(selectedCourseSectionId);
        }
        loadTeacherLimitReport();
        updateButtonsState();

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }


    }//GEN-LAST:event_btnAssignActionPerformed

    private void btnUpdateAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateAssignActionPerformed
        try {
        updateAssignment();
        if (selectedCourseSectionId != null) {
            loadAssignmentsBySection(selectedCourseSectionId);
        }
        loadTeacherLimitReport();
        updateButtonsState();
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }
    }//GEN-LAST:event_btnUpdateAssignActionPerformed

    private void btnRemoveAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveAssignActionPerformed
       try {
        removeAssignment();
        if (selectedCourseSectionId != null) {
            loadAssignmentsBySection(selectedCourseSectionId);
        }
        loadTeacherLimitReport();
        updateButtonsState();
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }
    }//GEN-LAST:event_btnRemoveAssignActionPerformed

    private void jMenu1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu1MouseClicked
new mainMenuFrame().setVisible(true);
this.dispose();
    }//GEN-LAST:event_jMenu1MouseClicked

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
            java.util.logging.Logger.getLogger(OfferedCourseSectionAssignmentFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(OfferedCourseSectionAssignmentFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(OfferedCourseSectionAssignmentFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(OfferedCourseSectionAssignmentFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new OfferedCourseSectionAssignmentFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRemoveAssign;
    private javax.swing.JButton btnUpdateAssign;
    private javax.swing.JComboBox cmbTeacher;
    private javax.swing.JComboBox cmbTerm;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JPanel pnlAssignment;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlOfferedCourses;
    private javax.swing.JPanel pnlSections;
    private javax.swing.JPanel pnlTeacherLimitReport;
    private javax.swing.JScrollPane spAssignment;
    private javax.swing.JScrollPane spCourseSection;
    private javax.swing.JScrollPane spOfferedCourse;
    private javax.swing.JScrollPane spTeacherLimit;
    private javax.swing.JTable tblAssignment;
    private javax.swing.JTable tblCourseSection;
    private javax.swing.JTable tblOfferedCourse;
    private javax.swing.JTable tblTeacherLimit;
    private javax.swing.JTextField txtAssignedDate;
    private javax.swing.JTextField txtRole;
    // End of variables declaration//GEN-END:variables
}
