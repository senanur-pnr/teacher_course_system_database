/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package databaseproject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Types;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author zeynep
 */
public class StudentEnrollmentFrame extends javax.swing.JFrame {


private Integer selectedStudentId = null;   
private Integer selectedProgramId = null;   
private Integer selectedEnrollmentId = null;

private static class TermItem {
    int id; String text;
    TermItem(int id, String text){ this.id=id; this.text=text; }
    public String toString(){ return text; }
}

private static class CourseItem {
    int id; String text; // offered_course_id
    CourseItem(int id, String text){ this.id=id; this.text=text; }
    public String toString(){ return text; }
}

private static class SectionItem {
    int id; String text; // course_section_id
    SectionItem(int id, String text){ this.id=id; this.text=text; }
    public String toString(){ return text; }
}


private static class ProgramItem {
    public final int id;
    public final String text;

    public ProgramItem(int id, String text) {
        this.id = id;
        this.text = text;
    }

    @Override
    public String toString() {
        return text;
    }
}


    public StudentEnrollmentFrame() {
initComponents();

setupProgramSelection();
setupStudentSelection();
setupEnrollmentSelection();

loadPrograms();
loadStudents(null);

loadTerms();                 // önce term
loadCoursesForSelectedTerm(); // sonra ders terme göre
loadSectionsForSelectedCourse();
setupRightSideListeners();   // listener en sona da olur



     
    }
 

    private void loadTerms() {
    DefaultComboBoxModel<TermItem> model = new DefaultComboBoxModel<>();

    String sql = "SELECT term_id, term_name FROM dbo.Term WHERE is_active = 1 ORDER BY start_date DESC";
    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            model.addElement(new TermItem(rs.getInt("term_id"), rs.getString("term_name")));
        }
        cbmTerm.setModel(model);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Term yüklenemedi: " + ex.getMessage());
    }
}
private void setupRightSideListeners() {

     cbmTerm.addActionListener(e -> loadCoursesForSelectedTerm());
    cmbDers.addActionListener(e -> loadSectionsForSelectedCourse());

   
}

private void loadCoursesForSelectedTerm() {
    DefaultComboBoxModel<CourseItem> model = new DefaultComboBoxModel<>();
    cmbDers.setModel(model);
    cmbSube.setModel(new DefaultComboBoxModel<>());

    TermItem term = (TermItem) cbmTerm.getSelectedItem();
    if (term == null) return;

    String sql =
        "SELECT oc.offered_course_id, c.course_code, c.course_name " +
        "FROM dbo.OfferedCourse oc " +
        "JOIN dbo.Course c ON c.course_id = oc.course_id " +
        "WHERE oc.term_id = ? AND oc.is_active = 1 " +
        "ORDER BY c.course_code";

    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, term.id);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("offered_course_id");
                String text = rs.getString("course_code") + " - " + rs.getString("course_name");
                model.addElement(new CourseItem(id, text));
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Dersler yüklenemedi: " + ex.getMessage());
    }
}

private void loadSectionsForSelectedCourse() {
    DefaultComboBoxModel<SectionItem> model = new DefaultComboBoxModel<>();
    cmbSube.setModel(model);

    CourseItem course = (CourseItem) cmbDers.getSelectedItem();
    if (course == null) return;

    String sql =
        "SELECT course_section_id, section_code " +
        "FROM dbo.CourseSection " +
        "WHERE offered_course_id = ? " +
        "ORDER BY section_code";

    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, course.id);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("course_section_id");
                String text = rs.getString("section_code");
                model.addElement(new SectionItem(id, text));
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Şubeler yüklenemedi: " + ex.getMessage());
    }
}
private void loadEnrollmentsForSelectedStudent() {
    DefaultTableModel model = (DefaultTableModel) tblOgrenciDersKayit.getModel();
    model.setRowCount(0);
    selectedEnrollmentId = null;

    if (selectedStudentId == null) return;

    String sql =
        "SELECT se.enrollment_id, t.term_name, c.course_name, cs.section_code, se.status " +
        "FROM dbo.SectionEnrollment se " +
        "JOIN dbo.CourseSection cs ON cs.course_section_id = se.course_section_id " +
        "JOIN dbo.OfferedCourse oc ON oc.offered_course_id = cs.offered_course_id " +
        "JOIN dbo.Term t ON t.term_id = oc.term_id " +
        "JOIN dbo.Course c ON c.course_id = oc.course_id " +
        "WHERE se.student_id = ? " +
        "ORDER BY se.enrollment_id DESC";

    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, selectedStudentId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("enrollment_id"),
                    rs.getString("term_name"),
                    rs.getString("course_name"),
                    rs.getString("section_code"),
                    rs.getString("status")
                });
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Kayıtlar yüklenemedi: " + ex.getMessage());
    }
}

    private void loadPrograms() {
    try {
        javax.swing.DefaultListModel<ProgramItem> model = new javax.swing.DefaultListModel<>();

        String sql = "SELECT program_id, program_name FROM dbo.Program WHERE status = 1 ORDER BY program_name";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("program_id");
                String name = rs.getString("program_name");
                model.addElement(new ProgramItem(id, name));
            }
        }

        listProgram.setModel(model);

        if (model.size() > 0) {
            listProgram.setSelectedIndex(0);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Programlar yüklenemedi: " + ex.getMessage());
    }
}

private void loadStudents(Integer programIdFilter) {
    DefaultTableModel model = (DefaultTableModel) tblOgrenciYonetim.getModel();
    model.setRowCount(0);

    String sql =
        "SELECT student_id, student_number, first_name, last_name, email " +
        "FROM dbo.Student " +
        (programIdFilter != null ? "WHERE program_id = ? " : "") +
        "ORDER BY student_id";

    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        if (programIdFilter != null) ps.setInt(1, programIdFilter);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("student_id"),
                    rs.getString("student_number"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email")
                });
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Öğrenciler yüklenemedi: " + ex.getMessage());
    }
}


private void setupProgramSelection() {
    listProgram.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

    listProgram.addListSelectionListener(e -> {
        if (e.getValueIsAdjusting()) return;

  ProgramItem item = (ProgramItem) listProgram.getSelectedValue();
        if (item != null) {
            selectedProgramId = item.id;
            clearStudentForm();          // form temizlensin
            selectedStudentId = null;
            loadStudents(selectedProgramId); // program filtresiyle öğrenci doldur
        }
    });

}
private void setupStudentSelection() {
    tblOgrenciYonetim.getSelectionModel().addListSelectionListener(e -> {
        if (e.getValueIsAdjusting()) return;

        int row = tblOgrenciYonetim.getSelectedRow();
        if (row == -1) return;

        DefaultTableModel model = (DefaultTableModel) tblOgrenciYonetim.getModel();

        selectedStudentId = (Integer) model.getValueAt(row, 0);
        txtOgrenciNo.setText(String.valueOf(model.getValueAt(row, 1)));
        txtAd.setText(String.valueOf(model.getValueAt(row, 2)));
        txtSoyad.setText(String.valueOf(model.getValueAt(row, 3)));
        txtEmail.setText(String.valueOf(model.getValueAt(row, 4)));

        // seçilen öğrencinin program_idsini db den çekip listte seçme
        selectProgramOfStudent(selectedStudentId);
        loadEnrollmentsForSelectedStudent();

    });
}

private void selectProgramOfStudent(int studentId) {
    String sql = "SELECT program_id FROM dbo.Student WHERE student_id = ?";

    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, studentId);
        loadCoursesForSelectedTerm();


        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int pid = rs.getInt("program_id");
                selectedProgramId = pid;
                selectProgramInList(pid);
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Öğrenci programı okunamadı: " + ex.getMessage());
    }
}

private void selectProgramInList(int programId) {
    javax.swing.ListModel<?> lm = listProgram.getModel();
    for (int i = 0; i < lm.getSize(); i++) {
        Object o = lm.getElementAt(i);
        if (o instanceof ProgramItem p && p.id == programId) {
            listProgram.setSelectedIndex(i);
            listProgram.ensureIndexIsVisible(i);
            break;
        }
    }
}
private void clearStudentForm() {
    txtOgrenciNo.setText("");
    txtAd.setText("");
    txtSoyad.setText("");
    txtEmail.setText("");
    tblOgrenciYonetim.clearSelection();
}
private void setupEnrollmentSelection() {
    tblOgrenciDersKayit.getSelectionModel().addListSelectionListener(e -> {
        if (e.getValueIsAdjusting()) return;
        int row = tblOgrenciDersKayit.getSelectedRow();
        if (row == -1) { selectedEnrollmentId = null; return; }
        selectedEnrollmentId = (Integer) tblOgrenciDersKayit.getValueAt(row, 0);
    });
}



    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblOgrenciYonetim = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        cbmTerm = new javax.swing.JComboBox();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        cmbDers = new javax.swing.JComboBox();
        cmbSube = new javax.swing.JComboBox();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblOgrenciDersKayit = new javax.swing.JTable();
        btnAddEnroll = new javax.swing.JButton();
        btnDeleteEnroll = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtOgrenciNo = new javax.swing.JTextField();
        txtAd = new javax.swing.JTextField();
        txtSoyad = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        btnNew = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        listProgram = new javax.swing.JList();
        jLabel10 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Öğrenci Yönetimi");

        tblOgrenciYonetim.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "No", "Ad", "Soyad", "Email"
            }
        ));
        jScrollPane1.setViewportView(tblOgrenciYonetim);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Öğrenci Ders Kayıtları");

        cbmTerm.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Term:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Ders:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Şube:");

        cmbDers.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbSube.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        tblOgrenciDersKayit.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Term", "Ders", "Şube", "Status"
            }
        ));
        jScrollPane2.setViewportView(tblOgrenciDersKayit);

        btnAddEnroll.setText("Add Enrollment");
        btnAddEnroll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddEnrollActionPerformed(evt);
            }
        });

        btnDeleteEnroll.setText("Delete Enrollment");
        btnDeleteEnroll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteEnrollActionPerformed(evt);
            }
        });

        jLabel6.setText("Öğrenci No:");

        jLabel7.setText("Ad:");

        jLabel8.setText("Soyad:");

        jLabel9.setText("Email:");

        txtEmail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEmailActionPerformed(evt);
            }
        });

        btnNew.setText("New");
        btnNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNewActionPerformed(evt);
            }
        });

        btnSave.setText("Save");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        listProgram.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane3.setViewportView(listProgram);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setText("Program Seç:");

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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnNew)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnSave)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnDelete))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(txtOgrenciNo, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtAd, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtSoyad, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtEmail, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 576, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cbmTerm, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmbDers, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cmbSube, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(161, 161, 161))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnAddEnroll, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnDeleteEnroll, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 541, javax.swing.GroupLayout.PREFERRED_SIZE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel2)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(445, 445, 445)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel6)
                                    .addComponent(txtOgrenciNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel7)
                                    .addComponent(txtAd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel8)
                                    .addComponent(txtSoyad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel9)
                                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(cbmTerm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel3))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(cmbDers, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(jLabel5)
                                            .addComponent(cmbSube, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 498, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addGap(445, 445, 445)
                                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(btnDeleteEnroll, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnAddEnroll, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnNew)
                                    .addComponent(btnSave)
                                    .addComponent(btnDelete))))))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEmailActionPerformed

    private void btnNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewActionPerformed
 selectedStudentId = null;
    clearStudentForm();}
    // Program seçimi listten yapılacak zaten (selectedProgramId)    }//GEN-LAST:event_btnNewActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
    if (selectedProgramId == null) {
        JOptionPane.showMessageDialog(this, "Önce program seç.");
        return;
    }

    String no = txtOgrenciNo.getText().trim();
    String ad = txtAd.getText().trim();
    String soyad = txtSoyad.getText().trim();
    String email = txtEmail.getText().trim();

    if (no.isEmpty() || ad.isEmpty() || soyad.isEmpty() || email.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Tüm alanları doldur.");
        return;
    }

    try (Connection conn = DB.getConnection()) {

        if (selectedStudentId == null) {
            String sql =
                "INSERT INTO dbo.Student (student_number, program_id, first_name, last_name, email, status) " +
                "VALUES (?, ?, ?, ?, ?, 'Active')";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, no);
                ps.setInt(2, selectedProgramId);
                ps.setString(3, ad);
                ps.setString(4, soyad);
                ps.setString(5, email);
                ps.executeUpdate();
            }

        } else {
            String sql =
                "UPDATE dbo.Student SET student_number=?, program_id=?, first_name=?, last_name=?, email=? " +
                "WHERE student_id=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, no);
                ps.setInt(2, selectedProgramId);
                ps.setString(3, ad);
                ps.setString(4, soyad);
                ps.setString(5, email);
                ps.setInt(6, selectedStudentId);
                ps.executeUpdate();
            }
        }

        loadStudents(selectedProgramId);
        clearStudentForm();
        selectedStudentId = null;

        JOptionPane.showMessageDialog(this, "Kaydedildi.");

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Kaydetme hatası: " + ex.getMessage());
    }



    

    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
    if (selectedStudentId == null) {
        JOptionPane.showMessageDialog(this, "Silmek için tablodan öğrenci seç.");
        return;
    }

    int ok = JOptionPane.showConfirmDialog(this, "Seçili öğrenciyi silmek istiyor musun?",
            "Onay", JOptionPane.YES_NO_OPTION);

    if (ok != JOptionPane.YES_OPTION) return;

    String sql = "DELETE FROM dbo.Student WHERE student_id = ?";

    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, selectedStudentId);
        ps.executeUpdate();

        loadStudents(selectedProgramId);
        clearStudentForm();
        selectedStudentId = null;

        JOptionPane.showMessageDialog(this, "Silindi.");

    } catch (SQLException ex) {

    // foreign key hatası olursa
    if (ex.getMessage().contains("FK_SectionEnrollment_Student")) {
        JOptionPane.showMessageDialog(this,
            "Bu öğrencinin ders kaydı bulunduğu için silinemez.\n" +
            "Önce ders kayıtlarını silmelisiniz.",
            "Silme Engellendi",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    JOptionPane.showMessageDialog(this,
        "Silme hatası: " + ex.getMessage(),
        "Hata",
        JOptionPane.ERROR_MESSAGE
    );
}



   
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnAddEnrollActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddEnrollActionPerformed
    if (selectedStudentId == null) {
        JOptionPane.showMessageDialog(this, "Önce soldan öğrenci seç.");
        return;
    }

    SectionItem sec = (SectionItem) cmbSube.getSelectedItem();
    if (sec == null) {
        JOptionPane.showMessageDialog(this, "Şube seç.");
        return;
    }

    // aynı şubeye zaten kayıt var mı
    String check = "SELECT COUNT(*) FROM dbo.SectionEnrollment WHERE student_id=? AND course_section_id=?";
    String ins   = "INSERT INTO dbo.SectionEnrollment (student_id, course_section_id, enrollment_date, status) VALUES (?, ?, GETDATE(), 'Enrolled')";

    try (Connection conn = DB.getConnection()) {

        try (PreparedStatement ps = conn.prepareStatement(check)) {
            ps.setInt(1, selectedStudentId);
            ps.setInt(2, sec.id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, "Bu şubeye zaten kayıtlı.");
                    return;
                }
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(ins)) {
            ps.setInt(1, selectedStudentId);
            ps.setInt(2, sec.id);
            ps.executeUpdate();
        }

        JOptionPane.showMessageDialog(this, "Enrollment eklendi.");
        loadEnrollmentsForSelectedStudent();

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Ekleme hatası: " + ex.getMessage());
    }

    }//GEN-LAST:event_btnAddEnrollActionPerformed

    private void btnDeleteEnrollActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteEnrollActionPerformed
    if (selectedEnrollmentId == null) {
        JOptionPane.showMessageDialog(this, "Silmek için sağ tablodan kayıt seç.");
        return;
    }

    String sql = "DELETE FROM dbo.SectionEnrollment WHERE enrollment_id = ?";

    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, selectedEnrollmentId);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "Enrollment silindi.");
        selectedEnrollmentId = null;
        loadEnrollmentsForSelectedStudent();

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Silme hatası: " + ex.getMessage());
    }

  

    }//GEN-LAST:event_btnDeleteEnrollActionPerformed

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
            java.util.logging.Logger.getLogger(StudentEnrollmentFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(StudentEnrollmentFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(StudentEnrollmentFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(StudentEnrollmentFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new StudentEnrollmentFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddEnroll;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDeleteEnroll;
    private javax.swing.JButton btnNew;
    private javax.swing.JButton btnSave;
    private javax.swing.JComboBox cbmTerm;
    private javax.swing.JComboBox cmbDers;
    private javax.swing.JComboBox cmbSube;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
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
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JList listProgram;
    private javax.swing.JTable tblOgrenciDersKayit;
    private javax.swing.JTable tblOgrenciYonetim;
    private javax.swing.JTextField txtAd;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtOgrenciNo;
    private javax.swing.JTextField txtSoyad;
    // End of variables declaration//GEN-END:variables
}
