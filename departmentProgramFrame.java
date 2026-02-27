package databaseproject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author zeynep
 */
public class departmentProgramFrame extends javax.swing.JFrame {

    private int selectedDeptId = -1;
    private int selectedProgId = -1;

    public departmentProgramFrame() {

        initComponents();
        loadDepartments();
    }

    private void loadDepartments() {
        DefaultTableModel model = (DefaultTableModel) tblDepartments.getModel();
        model.setRowCount(0);

        String sql = "SELECT department_id, department_code, department_name, faculty_name, status "
                + "FROM Department";

        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("department_id");
                String code = rs.getString("department_code");
                String name = rs.getString("department_name");
                String faculty = rs.getString("faculty_name");
                int status = rs.getInt("status");

                model.addRow(new Object[]{id, code, name, faculty, status});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Departments yüklenirken hata: " + e.getMessage());
        }
    }

    private void loadProgramsByDepartment(int deptId) {
        DefaultTableModel model = (DefaultTableModel) tblPrograms.getModel();
        model.setRowCount(0);   // tabloyu temizle

        String sql = "SELECT program_id, program_code, program_name, degree_level, duration_years, status "
                + "FROM Program WHERE department_id = ?";

        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, deptId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("program_id");
                    String code = rs.getString("program_code");
                    String name = rs.getString("program_name");
                    String degree = rs.getString("degree_level");
                    int years = rs.getInt("duration_years");
                    int status = rs.getInt("status");

                    model.addRow(new Object[]{id, code, name, degree, years, status});
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Programs yüklenirken hata: " + e.getMessage());
        }
    }

    private void clearProgramForm() {
        txtProgCode.setText("");
        txtProgName.setText("");
        txtProgDegree.setText("");
        txtProgYears.setText("");
        chkProgStatus.setSelected(true);
        tblPrograms.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDepartments = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblPrograms = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        lblSelectedDepartment = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtProgCode = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtProgName = new javax.swing.JTextField();
        txtProgDegree = new javax.swing.JTextField();
        txtProgYears = new javax.swing.JTextField();
        chkProgStatus = new javax.swing.JCheckBox();
        btnProgNew = new javax.swing.JButton();
        btnProgSave = new javax.swing.JButton();
        btnProgDelete = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        txtDeptCode = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        txtDeptName = new javax.swing.JTextField();
        txtDeptFaculty = new javax.swing.JTextField();
        chkDeptStatus = new javax.swing.JCheckBox();
        btnDeptNew = new javax.swing.JButton();
        btnDeptSave = new javax.swing.JButton();
        btnDeptDelete = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        tblDepartments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "CODE", "NAME", "FACULTY", "STATUS"
            }
        ));
        tblDepartments.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDepartmentsMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblDepartments);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Departments");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 592, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 407, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 410, Short.MAX_VALUE)
        );

        tblPrograms.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "CODE", "NAME", "DEGREE", "YEARS", "STATUS"
            }
        ));
        tblPrograms.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProgramsMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblPrograms);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Programs of Selected Departments");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(335, 335, 335))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 408, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(46, 46, 46))
        );

        jLabel6.setText("Department:");

        lblSelectedDepartment.setText(".");

        jLabel8.setText("code:");

        jLabel9.setText("name:");

        jLabel10.setText("degree:");

        jLabel11.setText("years:");

        txtProgName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtProgNameActionPerformed(evt);
            }
        });

        chkProgStatus.setText("status");

        btnProgNew.setText("new");
        btnProgNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProgNewActionPerformed(evt);
            }
        });

        btnProgSave.setText("save");
        btnProgSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProgSaveActionPerformed(evt);
            }
        });

        btnProgDelete.setText("delete");
        btnProgDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProgDeleteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSelectedDepartment, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(33, 33, 33)
                                        .addComponent(txtProgCode, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtProgName)
                                            .addComponent(txtProgDegree)
                                            .addComponent(txtProgYears))))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 178, Short.MAX_VALUE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(chkProgStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(78, 78, 78)))
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnProgDelete)
                            .addComponent(btnProgNew)
                            .addComponent(btnProgSave))
                        .addGap(42, 42, 42))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(lblSelectedDepartment))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtProgCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnProgNew))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtProgName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnProgSave))
                .addGap(19, 19, 19)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtProgDegree, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnProgDelete))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtProgYears, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkProgStatus))
                .addGap(48, 48, 48))
        );

        jLabel26.setText("code:");

        jLabel27.setText("name:");

        jLabel28.setText("faculty:");

        txtDeptFaculty.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDeptFacultyActionPerformed(evt);
            }
        });

        chkDeptStatus.setText("status");

        btnDeptNew.setText("new");
        btnDeptNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeptNewActionPerformed(evt);
            }
        });

        btnDeptSave.setText("save");
        btnDeptSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeptSaveActionPerformed(evt);
            }
        });

        btnDeptDelete.setText("delete");
        btnDeptDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeptDeleteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtDeptCode, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 42, Short.MAX_VALUE)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtDeptFaculty, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtDeptName, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(chkDeptStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnDeptSave))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 177, Short.MAX_VALUE)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnDeptNew, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnDeptDelete, javax.swing.GroupLayout.Alignment.TRAILING))))
                .addGap(42, 42, 42))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(52, 52, 52)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel26)
                            .addComponent(txtDeptCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtDeptName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel27))
                        .addGap(19, 19, 19)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel28)
                            .addComponent(txtDeptFaculty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(chkDeptStatus)))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel5Layout.createSequentialGroup()
                        .addComponent(btnDeptNew)
                        .addGap(18, 18, 18)
                        .addComponent(btnDeptSave)
                        .addGap(18, 18, 18)
                        .addComponent(btnDeptDelete)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jMenu1.setText("MainMenu");
        jMenu1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu1MouseClicked(evt);
            }
        });
        jMenu1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu1ActionPerformed(evt);
            }
        });
        jMenuBar1.add(jMenu1);

        jMenu2.setText("Exit");
        jMenu2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu2MouseClicked(evt);
            }
        });
        jMenu2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu2ActionPerformed(evt);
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
                        .addGap(6, 6, 6)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(81, 81, 81)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(8, 8, 8)
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 450, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDeptSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeptSaveActionPerformed
        String code = txtDeptCode.getText().trim();
        String name = txtDeptName.getText().trim();
        String faculty = txtDeptFaculty.getText().trim();
        int status = chkDeptStatus.isSelected() ? 1 : 0;

        if (code.isEmpty() || name.isEmpty() || faculty.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Code, Name ve Faculty boş olamaz.");
            return;
        }

        if (selectedDeptId == -1) {
            // ekleme yapıyorum
            String sql = "INSERT INTO Department (department_code, department_name, faculty_name, status, created_at) "
                    + "VALUES (?, ?, ?, ?, GETDATE())";

            try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, code);
                ps.setString(2, name);
                ps.setString(3, faculty);
                ps.setInt(4, status);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Department kaydedildi.");
                loadDepartments();
                btnDeptNewActionPerformed(null);

            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Kaydetme hatası: " + e.getMessage());
            }

        } else {
            // güncelleme için
            String sql = "UPDATE Department "
                    + "SET department_code = ?, department_name = ?, faculty_name = ?, status = ? "
                    + "WHERE department_id = ?";

            try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, code);
                ps.setString(2, name);
                ps.setString(3, faculty);
                ps.setInt(4, status);
                ps.setInt(5, selectedDeptId);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Department güncellendi.");
                loadDepartments();

            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Güncelleme hatası: " + e.getMessage());
            }
        }    }//GEN-LAST:event_btnDeptSaveActionPerformed

    private void txtDeptFacultyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDeptFacultyActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeptFacultyActionPerformed

    private void txtProgNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtProgNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtProgNameActionPerformed

    private void tblDepartmentsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDepartmentsMouseClicked
        int row = tblDepartments.getSelectedRow();
        if (row == -1) {
            return;
        }

        DefaultTableModel model = (DefaultTableModel) tblDepartments.getModel();

        selectedDeptId = (int) model.getValueAt(row, 0);  // id
        String code = model.getValueAt(row, 1).toString();
        String name = model.getValueAt(row, 2).toString();
        String faculty = model.getValueAt(row, 3).toString();
        int status = Integer.parseInt(model.getValueAt(row, 4).toString());

        txtDeptCode.setText(code);
        txtDeptName.setText(name);
        txtDeptFaculty.setText(faculty);
        chkDeptStatus.setSelected(status == 1);

        lblSelectedDepartment.setText(code + " - " + name);

        loadProgramsByDepartment(selectedDeptId);

        // program formunu resetlemek
        selectedProgId = -1;
    clearProgramForm();    }//GEN-LAST:event_tblDepartmentsMouseClicked

    private void btnDeptNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeptNewActionPerformed
        selectedDeptId = -1;
        txtDeptCode.setText("");
        txtDeptName.setText("");
        txtDeptFaculty.setText("");
        chkDeptStatus.setSelected(true);
        tblDepartments.clearSelection();    }//GEN-LAST:event_btnDeptNewActionPerformed

    private void btnDeptDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeptDeleteActionPerformed
        if (selectedDeptId == -1) {
            JOptionPane.showMessageDialog(this, "Silmek için tabloda bir department seç.");
            return;
        }

        //  bu departmana bağlı program var mı kontrol
        String checkSql = "SELECT COUNT(*) AS cnt FROM Program WHERE department_id = ?";

        try (Connection conn = DB.getConnection(); PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, selectedDeptId);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt("cnt");
                    if (count > 0) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Bu departmana bağlı " + count + " tane program var.\n"
                                + "Önce Program tablosundan bu programları silmeden departmanı silemezsin.",
                                "Silme Engellendi",
                                JOptionPane.WARNING_MESSAGE
                        );
                        return; // Burada duruyoruz, DELETE yok
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Program kontrolünde hata: " + e.getMessage());
            return;
        }

        int cevap = JOptionPane.showConfirmDialog(
                this,
                "Bu departmanı silmek istediğine emin misin?",
                "Silme Onayı",
                JOptionPane.YES_NO_OPTION
        );

        if (cevap != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM Department WHERE department_id = ?";

        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selectedDeptId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Department silindi.");
            selectedDeptId = -1;
            btnDeptNewActionPerformed(null);  
            loadDepartments();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Silme hatası: " + e.getMessage());
    }    }//GEN-LAST:event_btnDeptDeleteActionPerformed

    private void tblProgramsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProgramsMouseClicked
        int row = tblPrograms.getSelectedRow();
        if (row == -1) {
            return;
        }

        DefaultTableModel model = (DefaultTableModel) tblPrograms.getModel();

        selectedProgId = (int) model.getValueAt(row, 0);  // program_id
        String code = model.getValueAt(row, 1).toString();
        String name = model.getValueAt(row, 2).toString();
        String degree = model.getValueAt(row, 3).toString();
        int years = Integer.parseInt(model.getValueAt(row, 4).toString());
        int status = Integer.parseInt(model.getValueAt(row, 5).toString());

        txtProgCode.setText(code);
        txtProgName.setText(name);
        txtProgDegree.setText(degree);
        txtProgYears.setText(String.valueOf(years));
    chkProgStatus.setSelected(status == 1);    }//GEN-LAST:event_tblProgramsMouseClicked

    private void btnProgNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProgNewActionPerformed
        selectedProgId = -1;
    clearProgramForm();    }//GEN-LAST:event_btnProgNewActionPerformed

    private void btnProgSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProgSaveActionPerformed

        if (selectedDeptId == -1) {
            JOptionPane.showMessageDialog(this,
                    "Program eklemek/güncellemek için önce soldan bir Department seç.");
            return;
        }

        String code = txtProgCode.getText().trim();
        String name = txtProgName.getText().trim();
        String degree = txtProgDegree.getText().trim();
        String yearsText = txtProgYears.getText().trim();
        int status = chkProgStatus.isSelected() ? 1 : 0;

        if (code.isEmpty() || name.isEmpty() || degree.isEmpty() || yearsText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Code, Name, Degree ve Years boş olamaz.");
            return;
        }

        int years;
        try {
            years = Integer.parseInt(yearsText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Years alanı sayı olmalı.");
            return;
        }

        if (selectedProgId == -1) {
            String sql = "INSERT INTO Program (department_id, program_code, program_name, "
                    + "degree_level, duration_years, status, created_at) "
                    + "VALUES (?, ?, ?, ?, ?, ?, GETDATE())";

            try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, selectedDeptId);
                ps.setString(2, code);
                ps.setString(3, name);
                ps.setString(4, degree);
                ps.setInt(5, years);
                ps.setInt(6, status);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Program eklendi.");
                loadProgramsByDepartment(selectedDeptId);
                clearProgramForm();

            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Program eklerken hata: " + e.getMessage());
            }

        } else {
           
            String sql = "UPDATE Program SET program_code = ?, program_name = ?, "
                    + "degree_level = ?, duration_years = ?, status = ? "
                    + "WHERE program_id = ?";

            try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, code);
                ps.setString(2, name);
                ps.setString(3, degree);
                ps.setInt(4, years);
                ps.setInt(5, status);
                ps.setInt(6, selectedProgId);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Program güncellendi.");
                loadProgramsByDepartment(selectedDeptId);

            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Program güncellerken hata: " + e.getMessage());
            }
        }

    }//GEN-LAST:event_btnProgSaveActionPerformed

    private void btnProgDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProgDeleteActionPerformed
        if (selectedProgId == -1) {
            JOptionPane.showMessageDialog(this, "Silmek için sağdaki listeden bir program seç.");
            return;
        }

        int cevap = JOptionPane.showConfirmDialog(
                this,
                "Bu programı silmek istediğine emin misin?",
                "Program Sil",
                JOptionPane.YES_NO_OPTION
        );

        if (cevap != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM Program WHERE program_id = ?";

        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selectedProgId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Program silindi.");
            selectedProgId = -1;
            clearProgramForm();
            if (selectedDeptId != -1) {
                loadProgramsByDepartment(selectedDeptId);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Program silerken hata: " + e.getMessage());
        }

    }//GEN-LAST:event_btnProgDeleteActionPerformed

    private void jMenu1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu1ActionPerformed
        new mainMenuFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenu1ActionPerformed

    private void jMenu2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu2ActionPerformed
        System.exit(0);
    }//GEN-LAST:event_jMenu2ActionPerformed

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
            java.util.logging.Logger.getLogger(departmentProgramFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(departmentProgramFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(departmentProgramFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(departmentProgramFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new departmentProgramFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDeptDelete;
    private javax.swing.JButton btnDeptNew;
    private javax.swing.JButton btnDeptSave;
    private javax.swing.JButton btnProgDelete;
    private javax.swing.JButton btnProgNew;
    private javax.swing.JButton btnProgSave;
    private javax.swing.JCheckBox chkDeptStatus;
    private javax.swing.JCheckBox chkProgStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblSelectedDepartment;
    private javax.swing.JTable tblDepartments;
    private javax.swing.JTable tblPrograms;
    private javax.swing.JTextField txtDeptCode;
    private javax.swing.JTextField txtDeptFaculty;
    private javax.swing.JTextField txtDeptName;
    private javax.swing.JTextField txtProgCode;
    private javax.swing.JTextField txtProgDegree;
    private javax.swing.JTextField txtProgName;
    private javax.swing.JTextField txtProgYears;
    // End of variables declaration//GEN-END:variables
}
