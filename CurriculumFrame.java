/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package databaseproject;

import javax.swing.DefaultListModel;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class CurriculumFrame extends javax.swing.JFrame {

    private Integer selectedProgramId = null;
    private Integer selectedCurriculumId = null;

    private DefaultListModel<String> programListModel = new DefaultListModel<>();
    private List<Integer> programIds = new ArrayList<>();

    private Integer selectedTermId = null;

    private Integer selectedCurriculumCourseId = null;
    private DefaultListModel<String> courseListModel = new DefaultListModel<>();
    private List<Integer> courseIds = new ArrayList<>();
    private DefaultListModel<String> categoryListModel = new DefaultListModel<>();
    private List<Integer> categoryIds = new ArrayList<>();

    private Integer selectedGradReqId = null;

    public CurriculumFrame() {
        initComponents();

        lstProgram.setModel(programListModel);
        setupProgramListSelection();
        setupCurriculumTableSelection();
        clearCurriculumForm();
        loadProgramsIntoList();

        lstCourse.setModel(courseListModel);
        lstCategory.setModel(categoryListModel);

        setupTermTableSelection();
        setupCourseTableSelection();
        setupGradReqTableSelection();

        loadAllCourses();
        loadAllCategories();

    }

    private void loadAllCourses() {
        courseListModel.clear();
        courseIds.clear();

        String sql = "SELECT course_id, course_name FROM Course ORDER BY course_name";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("course_id");
                String name = rs.getString("course_name");

                courseIds.add(id);
                courseListModel.addElement(name);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Course listesi yüklenirken hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAllCategories() {
        categoryListModel.clear();
        categoryIds.clear();

        String sql = "SELECT course_category_id, category_name FROM CourseCategory ORDER BY category_name";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("course_category_id");
                String name = rs.getString("category_name");

                categoryIds.add(id);
                categoryListModel.addElement(name);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Kategori listesi yüklenirken hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCoursesForSelectedTerm() {
        if (selectedTermId == null) {
            DefaultTableModel model = (DefaultTableModel) tblCurriculumCourse.getModel();
            model.setRowCount(0);
            return;
        }

        String sql = "SELECT cc.curriculum_course_id, c.course_name, cat.category_name, "
                + "cc.ects, cc.credit, cc.is_mandatory "
                + "FROM CurriculumCourse cc "
                + "JOIN Course c ON cc.course_id = c.course_id "
                + "JOIN CourseCategory cat ON cc.course_category_id = cat.course_category_id "
                + "WHERE cc.curriculum_term_id = ?";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedTermId);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) tblCurriculumCourse.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                Object[] row = new Object[]{
                    rs.getInt("curriculum_course_id"),
                    rs.getString("course_name"),
                    rs.getString("category_name"),
                    rs.getInt("ects"),
                    rs.getInt("credit"),
                    rs.getBoolean("is_mandatory")
                };
                model.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Dersler yüklenirken hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadProgramsIntoList() {
        programListModel.clear();
        programIds.clear();

        String sql = "SELECT program_id, program_name FROM Program WHERE status = 1";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("program_id");
                String name = rs.getString("program_name");

                programListModel.addElement(name);
                programIds.add(id);
            }

            if (!programIds.isEmpty()) {
                lstProgram.setSelectedIndex(0);
                selectedProgramId = programIds.get(0);
                loadCurriculumsForProgram();
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Programlar yüklenirken hata oluştu:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupProgramListSelection() {
        lstProgram.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int idx = lstProgram.getSelectedIndex();
            if (idx >= 0 && idx < programIds.size()) {
                selectedProgramId = programIds.get(idx);
                selectedCurriculumId = null;
                clearCurriculumForm();
                loadCurriculumsForProgram();
            }
        });
    }

    private void loadCurriculumsForProgram() {
        if (selectedProgramId == null) {
            return;
        }

        String sql = "SELECT curriculum_id, curriculum_year, curriculum_name, is_active "
                + "FROM ProgramCurriculum WHERE program_id = ?";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedProgramId);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) tblCurriculum.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                Object[] row = new Object[]{
                    rs.getInt("curriculum_id"),
                    rs.getInt("curriculum_year"),
                    rs.getString("curriculum_name"),
                    rs.getBoolean("is_active")
                };
                model.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Curriculum listesi yüklenirken hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupCurriculumTableSelection() {
        tblCurriculum.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = tblCurriculum.getSelectedRow();
            if (row >= 0) {
                selectedCurriculumId = (Integer) tblCurriculum.getValueAt(row, 0);
                txtCurrYear.setText(tblCurriculum.getValueAt(row, 1).toString());
                txtCurrName.setText(tblCurriculum.getValueAt(row, 2).toString());
                Boolean active = (Boolean) tblCurriculum.getValueAt(row, 3);
                chkCurrActive.setSelected(active != null && active);

                selectedTermId = null;
                selectedCurriculumCourseId = null;
                clearTermForm();
                clearCourseForm();

                loadTermsForCurriculum();
                loadGradRequirementsForCurriculum();
            }
        });
    }

    private void loadTermsForCurriculum() {
        if (selectedCurriculumId == null) {
            return;
        }

        String sql = "SELECT curriculum_term_id, term_number, term_name "
                + "FROM CurriculumTerm WHERE curriculum_id = ? "
                + "ORDER BY term_number";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedCurriculumId);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) tblTerm.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                Object[] row = new Object[]{
                    rs.getInt("curriculum_term_id"),
                    rs.getInt("term_number"),
                    rs.getString("term_name")
                };
                model.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Term listesi yüklenirken hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupTermTableSelection() {
        tblTerm.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = tblTerm.getSelectedRow();
            if (row >= 0) {
                selectedTermId = (Integer) tblTerm.getValueAt(row, 0);
                txtTermNo.setText(tblTerm.getValueAt(row, 1).toString());
                txtTermName.setText(tblTerm.getValueAt(row, 2).toString());

                loadCoursesForSelectedTerm();
            }
        });
    }

    private void clearTermForm() {
        txtTermNo.setText("");
        txtTermName.setText("");
        tblTerm.clearSelection();
    }

    private void clearCurriculumForm() {
        txtCurrYear.setText("");
        txtCurrName.setText("");
        chkCurrActive.setSelected(false);
        tblCurriculum.clearSelection();
    }

    private void loadGradRequirementsForCurriculum() {
        if (selectedCurriculumId == null) {
            return;
        }

        String sql = "SELECT requirement_id, min_total_credits, min_total_ects, "
                + "min_mandatory_courses, min_elective_courses "
                + "FROM GraduationRequirement WHERE curriculum_id = ?";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedCurriculumId);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) tblGradReq.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                Object[] row = new Object[]{
                    rs.getInt("requirement_id"),
                    rs.getInt("min_total_credits"),
                    rs.getInt("min_total_ects"),
                    rs.getInt("min_mandatory_courses"),
                    rs.getInt("min_elective_courses")
                };
                model.addRow(row);
            }

            clearGradReqForm();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Graduation requirement yüklenirken hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupGradReqTableSelection() {
        tblGradReq.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = tblGradReq.getSelectedRow();
            if (row >= 0) {
                selectedGradReqId = (Integer) tblGradReq.getValueAt(row, 0);
                txtMinCredits.setText(tblGradReq.getValueAt(row, 1).toString());
                txtMinEcts.setText(tblGradReq.getValueAt(row, 2).toString());
                txtMinMandatory.setText(tblGradReq.getValueAt(row, 3).toString());
                txtMinElective.setText(tblGradReq.getValueAt(row, 4).toString());
            }
        });
    }

    private void clearGradReqForm() {
        selectedGradReqId = null;
        txtMinCredits.setText("");
        txtMinEcts.setText("");
        txtMinMandatory.setText("");
        txtMinElective.setText("");
        tblGradReq.clearSelection();
    }

    private void clearCourseForm() {
        selectedCurriculumCourseId = null;

        lstCourse.clearSelection();
        lstCategory.clearSelection();

        txtEcts.setText("");
        txtCredit.setText("");
        chkMandatory.setSelected(false);

        tblCurriculumCourse.clearSelection();
    }

    private void setupCourseTableSelection() {
        tblCurriculumCourse.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = tblCurriculumCourse.getSelectedRow();
            if (row >= 0) {
                selectedCurriculumCourseId = (Integer) tblCurriculumCourse.getValueAt(row, 0);

                txtEcts.setText(tblCurriculumCourse.getValueAt(row, 3).toString());
                txtCredit.setText(tblCurriculumCourse.getValueAt(row, 4).toString());

                Object mandVal = tblCurriculumCourse.getValueAt(row, 5);
                boolean mand = false;
                if (mandVal instanceof Boolean) {
                    mand = (Boolean) mandVal;
                } else {
                    mand = Boolean.parseBoolean(mandVal.toString());
                }
                chkMandatory.setSelected(mand);

                String courseName = tblCurriculumCourse.getValueAt(row, 1).toString();
                String categoryName = tblCurriculumCourse.getValueAt(row, 2).toString();

                selectCourseInListByName(courseName);
                selectCategoryInListByName(categoryName);
            } else {
                clearCourseForm();
            }
        });
    }

    private void selectCourseInListByName(String courseName) {
        if (courseName == null) {
            lstCourse.clearSelection();
            return;
        }

        for (int i = 0; i < courseListModel.getSize(); i++) {
            String name = courseListModel.getElementAt(i);
            if (courseName.equalsIgnoreCase(name)) {
                lstCourse.setSelectedIndex(i);
                lstCourse.ensureIndexIsVisible(i);
                return;
            }
        }

        lstCourse.clearSelection();
    }

    private void selectCategoryInListByName(String categoryName) {
        if (categoryName == null) {
            lstCategory.clearSelection();
            return;
        }

        for (int i = 0; i < categoryListModel.getSize(); i++) {
            String name = categoryListModel.getElementAt(i);
            if (categoryName.equalsIgnoreCase(name)) {
                lstCategory.setSelectedIndex(i);
                lstCategory.ensureIndexIsVisible(i);
                return;
            }
        }
        lstCategory.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCurriculum = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtCurrYear = new javax.swing.JTextField();
        txtCurrName = new javax.swing.JTextField();
        chkCurrActive = new javax.swing.JCheckBox();
        btnCurrNew = new javax.swing.JButton();
        btnCurrSave = new javax.swing.JButton();
        btnCurrDelete = new javax.swing.JButton();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblTerm = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtTermNo = new javax.swing.JTextField();
        txtTermName = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblCurriculumCourse = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtEcts = new javax.swing.JTextField();
        txtCredit = new javax.swing.JTextField();
        chkMandatory = new javax.swing.JCheckBox();
        btnCourseNew = new javax.swing.JButton();
        btnCourseSave = new javax.swing.JButton();
        btnCourseDelete = new javax.swing.JButton();
        jScrollPane7 = new javax.swing.JScrollPane();
        lstCourse = new javax.swing.JList<>();
        jScrollPane8 = new javax.swing.JScrollPane();
        lstCategory = new javax.swing.JList<>();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblGradReq = new javax.swing.JTable();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        txtMinCredits = new javax.swing.JTextField();
        txtMinEcts = new javax.swing.JTextField();
        txtMinMandatory = new javax.swing.JTextField();
        txtMinElective = new javax.swing.JTextField();
        btnGradReqNew = new javax.swing.JButton();
        btnGradReqSave = new javax.swing.JButton();
        btnGradReqDelete = new javax.swing.JButton();
        jScrollPane6 = new javax.swing.JScrollPane();
        lstProgram = new javax.swing.JList<>();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Program:");

        tblCurriculum.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "YEAR", "NAME", "ACTIVE"
            }
        ));
        jScrollPane1.setViewportView(tblCurriculum);

        jScrollPane2.setViewportView(jScrollPane1);

        jLabel2.setText("Year:");

        jLabel3.setText("Name:");

        txtCurrYear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCurrYearActionPerformed(evt);
            }
        });

        chkCurrActive.setText("Active");

        btnCurrNew.setText("New");
        btnCurrNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCurrNewActionPerformed(evt);
            }
        });

        btnCurrSave.setText("Save");
        btnCurrSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCurrSaveActionPerformed(evt);
            }
        });

        btnCurrDelete.setText("Delete");
        btnCurrDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCurrDeleteActionPerformed(evt);
            }
        });

        tblTerm.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID", "Term no", "Name"
            }
        ));
        jScrollPane3.setViewportView(tblTerm);

        jLabel4.setText("Term no:");

        jLabel5.setText("Name:");

        jButton1.setText("New");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Save");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Delete");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 550, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtTermNo)
                    .addComponent(txtTermName, javax.swing.GroupLayout.DEFAULT_SIZE, 124, Short.MAX_VALUE))
                .addGap(88, 88, 88)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, 84, Short.MAX_VALUE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 84, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtTermNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtTermName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2))
                .addGap(29, 29, 29)
                .addComponent(jButton3)
                .addGap(0, 207, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Terms", jPanel1);

        tblCurriculumCourse.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Course name", "Category", "Ects", "Credit", "Mandatory"
            }
        ));
        jScrollPane4.setViewportView(tblCurriculumCourse);

        jLabel6.setText("Course:");

        jLabel7.setText("Category:");

        jLabel8.setText("ECTS:");

        jLabel9.setText("Credit:");

        chkMandatory.setText("Mandotory:");

        btnCourseNew.setText("New");
        btnCourseNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCourseNewActionPerformed(evt);
            }
        });

        btnCourseSave.setText("Save");
        btnCourseSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCourseSaveActionPerformed(evt);
            }
        });

        btnCourseDelete.setText("Delete");
        btnCourseDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCourseDeleteActionPerformed(evt);
            }
        });

        lstCourse.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane7.setViewportView(lstCourse);

        lstCategory.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane8.setViewportView(lstCategory);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 550, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(chkMandatory, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtCredit, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtEcts, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(67, 67, 67)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnCourseNew, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCourseSave, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCourseDelete, javax.swing.GroupLayout.DEFAULT_SIZE, 104, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(43, 43, 43)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(btnCourseNew)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel7)
                        .addComponent(btnCourseSave))
                    .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtEcts, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCourseDelete))
                .addGap(22, 22, 22)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtCredit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(chkMandatory)
                    .addComponent(jLabel10))
                .addGap(0, 127, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Courses", jPanel2);

        tblGradReq.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Credits", "ECTS", "MANDATORY", "ELECTIVE"
            }
        ));
        jScrollPane5.setViewportView(tblGradReq);

        jLabel11.setText("Min Credits:");

        jLabel12.setText("Min ECTS:");

        jLabel13.setText("Min Mandatory Courses:");

        jLabel14.setText("Min Elective Courses:");

        txtMinMandatory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMinMandatoryActionPerformed(evt);
            }
        });

        btnGradReqNew.setText("New");
        btnGradReqNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGradReqNewActionPerformed(evt);
            }
        });

        btnGradReqSave.setText("Save");
        btnGradReqSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGradReqSaveActionPerformed(evt);
            }
        });

        btnGradReqDelete.setText("Delete");
        btnGradReqDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGradReqDeleteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 550, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, 135, Short.MAX_VALUE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtMinCredits)
                    .addComponent(txtMinEcts)
                    .addComponent(txtMinMandatory)
                    .addComponent(txtMinElective, javax.swing.GroupLayout.DEFAULT_SIZE, 137, Short.MAX_VALUE))
                .addGap(56, 56, 56)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnGradReqNew, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnGradReqSave, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnGradReqDelete, javax.swing.GroupLayout.DEFAULT_SIZE, 102, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtMinCredits, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGradReqNew))
                .addGap(19, 19, 19)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(txtMinEcts, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGradReqSave))
                .addGap(19, 19, 19)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtMinMandatory, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGradReqDelete))
                .addGap(20, 20, 20)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(txtMinElective, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 188, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Graduation Requirement", jPanel3);

        lstProgram.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane6.setViewportView(lstProgram);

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
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 487, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(chkCurrActive, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtCurrYear, javax.swing.GroupLayout.DEFAULT_SIZE, 120, Short.MAX_VALUE)
                                    .addComponent(txtCurrName))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnCurrDelete)
                            .addComponent(btnCurrNew)
                            .addComponent(btnCurrSave))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(165, 165, 165))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 664, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1)
                            .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(64, 64, 64)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtCurrYear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnCurrNew))
                        .addGap(29, 29, 29)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(txtCurrName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnCurrSave))
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(chkCurrActive)
                            .addComponent(btnCurrDelete))))
                .addContainerGap(13, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        if (selectedCurriculumId == null) {
            JOptionPane.showMessageDialog(this,
                    "Önce bir curriculum seçmelisin.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String noText = txtTermNo.getText().trim();
        String name = txtTermName.getText().trim();

        if (noText.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Term no ve name boş olamaz.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int termNo;
        try {
            termNo = Integer.parseInt(noText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Term no sayısal olmalı.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedTermId == null) {
            
            String sql = "INSERT INTO CurriculumTerm "
                    + "(curriculum_id, term_number, term_name, created_at) "
                    + "VALUES (?, ?, ?, GETDATE())";

            try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, selectedCurriculumId);
                ps.setInt(2, termNo);
                ps.setString(3, name);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Term eklendi.");
                loadTermsForCurriculum();
                clearTermForm();
                clearCourseForm();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Term eklenirken hata:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            String sql = "UPDATE CurriculumTerm SET "
                    + "term_number = ?, term_name = ? "
                    + "WHERE curriculum_term_id = ?";

            try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, termNo);
                ps.setString(2, name);
                ps.setInt(3, selectedTermId);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Term güncellendi.");
                loadTermsForCurriculum();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Term güncellenirken hata:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }

    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        if (selectedTermId == null) {
            JOptionPane.showMessageDialog(this,
                    "Silmek için bir term seçmelisin.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bu term'i silmek istiyor musun?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM CurriculumTerm WHERE curriculum_term_id = ?";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedTermId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Term silindi.");
            selectedTermId = null;
            clearTermForm();
            clearCourseForm();
            loadTermsForCurriculum();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Term silinirken hata:\nBu term'e bağlı dersler olabilir.\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_jButton3ActionPerformed

    private void btnCourseNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCourseNewActionPerformed
        selectedCurriculumCourseId = null;
        clearCourseForm();

    }//GEN-LAST:event_btnCourseNewActionPerformed

    private void txtMinMandatoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMinMandatoryActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMinMandatoryActionPerformed

    private void txtCurrYearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCurrYearActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCurrYearActionPerformed

    private void btnCurrNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCurrNewActionPerformed
        selectedCurriculumId = null;
        clearCurriculumForm();
    }//GEN-LAST:event_btnCurrNewActionPerformed

    private void btnCurrSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCurrSaveActionPerformed
        if (selectedProgramId == null) {
            JOptionPane.showMessageDialog(this,
                    "Önce bir program seçmelisin.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String yearText = txtCurrYear.getText().trim();
        String name = txtCurrName.getText().trim();
        boolean active = chkCurrActive.isSelected();

        if (yearText.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Year ve Name boş olamaz.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Year sayısal olmalı.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedCurriculumId == null) {
            String sql = "INSERT INTO ProgramCurriculum "
                    + "(program_id, curriculum_year, curriculum_name, is_active, created_at) "
                    + "VALUES (?, ?, ?, ?, GETDATE())";

            try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, selectedProgramId);
                ps.setInt(2, year);
                ps.setString(3, name);
                ps.setBoolean(4, active);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Curriculum eklendi.");
                loadCurriculumsForProgram();
                clearCurriculumForm();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Curriculum eklenirken hata:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            String sql = "UPDATE ProgramCurriculum SET "
                    + "curriculum_year = ?, curriculum_name = ?, is_active = ? "
                    + "WHERE curriculum_id = ?";

            try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, year);
                ps.setString(2, name);
                ps.setBoolean(3, active);
                ps.setInt(4, selectedCurriculumId);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Curriculum güncellendi.");
                loadCurriculumsForProgram();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Curriculum güncellenirken hata:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnCurrSaveActionPerformed

    private void btnCurrDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCurrDeleteActionPerformed
        if (selectedCurriculumId == null) {
            JOptionPane.showMessageDialog(this,
                    "Silmek için bir curriculum seçmelisin.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bu müfredatı silmek istiyor musun?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM ProgramCurriculum WHERE curriculum_id = ?";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedCurriculumId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Curriculum silindi.");
            selectedCurriculumId = null;
            clearCurriculumForm();
            loadCurriculumsForProgram();

        } catch (SQLException ex) {
            if (ex.getMessage().contains("FK_")) {
                JOptionPane.showMessageDialog(this,
                        "Bu müfredatı silemezsiniz.\n"
                        + "Önce bağlı Term, Course veya Requirement kayıtlarını silin.",
                        "Silme Engellendi",
                        JOptionPane.WARNING_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(this,
                        "Silme hatası:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE
                );
            }
        }


    }//GEN-LAST:event_btnCurrDeleteActionPerformed

    private void btnGradReqNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGradReqNewActionPerformed
        clearGradReqForm();


    }//GEN-LAST:event_btnGradReqNewActionPerformed

    private void btnGradReqSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGradReqSaveActionPerformed
        if (selectedCurriculumId == null) {
            JOptionPane.showMessageDialog(this,
                    "Önce bir curriculum seçmelisin.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String c = txtMinCredits.getText().trim();
        String e = txtMinEcts.getText().trim();
        String m = txtMinMandatory.getText().trim();
        String el = txtMinElective.getText().trim();

        if (c.isEmpty() || e.isEmpty() || m.isEmpty() || el.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tüm alanlar doldurulmalı.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int credits, ects, mandatory, elective;
        try {
            credits = Integer.parseInt(c);
            ects = Integer.parseInt(e);
            mandatory = Integer.parseInt(m);
            elective = Integer.parseInt(el);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Değerler sayısal olmalı.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedGradReqId == null) {
            String sql = "INSERT INTO GraduationRequirement "
                    + "(curriculum_id, min_total_credits, min_total_ects, "
                    + " min_mandatory_courses, min_elective_courses, created_at) "
                    + "VALUES (?, ?, ?, ?, ?, GETDATE())";

            try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, selectedCurriculumId);
                ps.setInt(2, credits);
                ps.setInt(3, ects);
                ps.setInt(4, mandatory);
                ps.setInt(5, elective);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Requirement eklendi.");
                loadGradRequirementsForCurriculum();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Requirement eklenirken hata:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            String sql = "UPDATE GraduationRequirement SET "
                    + "min_total_credits=?, min_total_ects=?, "
                    + "min_mandatory_courses=?, min_elective_courses=? "
                    + "WHERE requirement_id=?";

            try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, credits);
                ps.setInt(2, ects);
                ps.setInt(3, mandatory);
                ps.setInt(4, elective);
                ps.setInt(5, selectedGradReqId);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Requirement güncellendi.");
                loadGradRequirementsForCurriculum();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Requirement güncellenirken hata:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnGradReqSaveActionPerformed

    private void btnGradReqDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGradReqDeleteActionPerformed
        if (selectedGradReqId == null) {
            JOptionPane.showMessageDialog(this,
                    "Silmek için bir requirement seç.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bu requirement'ı silmek istiyor musun?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM GraduationRequirement WHERE requirement_id = ?";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedGradReqId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Requirement silindi.");
            loadGradRequirementsForCurriculum();
            clearGradReqForm();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Requirement silinirken hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }


    }//GEN-LAST:event_btnGradReqDeleteActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        selectedTermId = null;
        clearTermForm();
    clearCourseForm();    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnCourseSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCourseSaveActionPerformed
        if (selectedTermId == null) {
            JOptionPane.showMessageDialog(this,
                    "Önce bir term seçmelisin.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String ectsText = txtEcts.getText().trim();
        String creditText = txtCredit.getText().trim();
        boolean mandatory = chkMandatory.isSelected();

        if (ectsText.isEmpty() || creditText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "ECTS ve Credit boş olamaz.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int ects, credit;
        try {
            ects = Integer.parseInt(ectsText);
            credit = Integer.parseInt(creditText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "ECTS ve Credit sayısal olmalı.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedCurriculumCourseId == null) {
            int courseIdx = lstCourse.getSelectedIndex();
            int catIdx = lstCategory.getSelectedIndex();

            if (courseIdx < 0 || catIdx < 0) {
                JOptionPane.showMessageDialog(this,
                        "Course ve Category seçmelisin.",
                        "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int courseId = courseIds.get(courseIdx);
            int categoryId = categoryIds.get(catIdx);

            String sql = "INSERT INTO CurriculumCourse "
                    + "(curriculum_term_id, course_id, course_category_id, ects, credit, is_mandatory, created_at) "
                    + "VALUES (?, ?, ?, ?, ?, ?, GETDATE())";

            try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, selectedTermId);
                ps.setInt(2, courseId);
                ps.setInt(3, categoryId);
                ps.setInt(4, ects);
                ps.setInt(5, credit);
                ps.setBoolean(6, mandatory);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Ders eklendi.");
                loadCoursesForSelectedTerm();
                clearCourseForm();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Ders eklenirken hata:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            String sql = "UPDATE CurriculumCourse SET ects = ?, credit = ?, is_mandatory = ? "
                    + "WHERE curriculum_course_id = ?";

            try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, ects);
                ps.setInt(2, credit);
                ps.setBoolean(3, mandatory);
                ps.setInt(4, selectedCurriculumCourseId);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Ders güncellendi.");
                loadCoursesForSelectedTerm();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Ders güncellenirken hata:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }

        }
    }//GEN-LAST:event_btnCourseSaveActionPerformed

    private void btnCourseDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCourseDeleteActionPerformed
        if (selectedCurriculumCourseId == null) {
            JOptionPane.showMessageDialog(this,
                    "Silmek için bir ders seçmelisin.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bu dersi silmek istiyor musun?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM CurriculumCourse WHERE curriculum_course_id = ?";

        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedCurriculumCourseId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Ders silindi.");
            selectedCurriculumCourseId = null;
            clearCourseForm();
            loadCoursesForSelectedTerm();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ders silinirken hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btnCourseDeleteActionPerformed

    private void jMenu1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu1MouseClicked
        new mainMenuFrame().setVisible(true);
    this.dispose();    }//GEN-LAST:event_jMenu1MouseClicked

    private void jMenu2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu2MouseClicked
System.exit(0);    }//GEN-LAST:event_jMenu2MouseClicked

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
            java.util.logging.Logger.getLogger(CurriculumFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CurriculumFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CurriculumFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CurriculumFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CurriculumFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCourseDelete;
    private javax.swing.JButton btnCourseNew;
    private javax.swing.JButton btnCourseSave;
    private javax.swing.JButton btnCurrDelete;
    private javax.swing.JButton btnCurrNew;
    private javax.swing.JButton btnCurrSave;
    private javax.swing.JButton btnGradReqDelete;
    private javax.swing.JButton btnGradReqNew;
    private javax.swing.JButton btnGradReqSave;
    private javax.swing.JCheckBox chkCurrActive;
    private javax.swing.JCheckBox chkMandatory;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JList<String> lstCategory;
    private javax.swing.JList<String> lstCourse;
    private javax.swing.JList<String> lstProgram;
    private javax.swing.JTable tblCurriculum;
    private javax.swing.JTable tblCurriculumCourse;
    private javax.swing.JTable tblGradReq;
    private javax.swing.JTable tblTerm;
    private javax.swing.JTextField txtCredit;
    private javax.swing.JTextField txtCurrName;
    private javax.swing.JTextField txtCurrYear;
    private javax.swing.JTextField txtEcts;
    private javax.swing.JTextField txtMinCredits;
    private javax.swing.JTextField txtMinEcts;
    private javax.swing.JTextField txtMinElective;
    private javax.swing.JTextField txtMinMandatory;
    private javax.swing.JTextField txtTermName;
    private javax.swing.JTextField txtTermNo;
    // End of variables declaration//GEN-END:variables
}
