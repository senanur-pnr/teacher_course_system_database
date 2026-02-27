package databaseproject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author dilaraysaka
 */
public class ElectivePoolFrame extends javax.swing.JFrame {
    private Connection conn;

    private DefaultTableModel poolModel;        //ElectivePool tablosu
    private DefaultTableModel poolCourseModel;  //ElectivePoolCourse + Course tablosu

    private int selectedPoolId = -1;
    /**
     * Creates new form ElectivePoolManagement
     */
    public ElectivePoolFrame() {
        initComponents();
        setLocationRelativeTo(null);
try {
    conn = DB.getConnection();
} catch (SQLException ex) {
    JOptionPane.showMessageDialog(this,
        "Veritabanı bağlantısı kurulamadı:\n" + ex.getMessage(),
        "DB Hatası",
        JOptionPane.ERROR_MESSAGE
    );
    ex.printStackTrace();
}
        setupTables();       
        loadPools();
        addListeners();
    }
    private static class ComboItem {
        private int id;
        private String text;

        public ComboItem(int id, String text) {
            this.id = id;
            this.text = text;
        }
        public int getId() {
            return id;
        }
        @Override
        public String toString() {
            return text;
        }
    }
    private void setupTables() {
        poolModel = new DefaultTableModel(
                new Object[]{"ID", "Havuz Kodu", "Havuz Adı", "Açıklama"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblElectivePools.setModel(poolModel);
        tblElectivePools.getColumnModel().getColumn(0).setMinWidth(0);
        tblElectivePools.getColumnModel().getColumn(0).setMaxWidth(0);
        tblElectivePools.getColumnModel().getColumn(0).setWidth(0);
        poolCourseModel = new DefaultTableModel(
                new Object[]{"EPC_ID", "CourseID", "Ders Kodu", "Ders Adı", "Kredi", "ECTS"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPoolCourses.setModel(poolCourseModel);
        tblPoolCourses.getColumnModel().getColumn(0).setMinWidth(0);
        tblPoolCourses.getColumnModel().getColumn(0).setMaxWidth(0);
        tblPoolCourses.getColumnModel().getColumn(0).setWidth(0);

        tblPoolCourses.getColumnModel().getColumn(1).setMinWidth(0);
        tblPoolCourses.getColumnModel().getColumn(1).setMaxWidth(0);
        tblPoolCourses.getColumnModel().getColumn(1).setWidth(0);
    }
    private void loadPools() {
        poolModel.setRowCount(0);
        selectedPoolId = -1;
        poolCourseModel.setRowCount(0);

        String sql = "SELECT elective_pool_id, pool_code, pool_name, description "
                + "FROM ElectivePool ORDER BY pool_name";

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("elective_pool_id"),
                    rs.getString("pool_code"),
                    rs.getString("pool_name"),
                    rs.getString("description")
                };
                poolModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Havuzlar yüklenirken hata: " + ex.getMessage());
        }
    }
    private void loadPoolCourses(int poolId) {
        poolCourseModel.setRowCount(0);

        String sql
                = "SELECT epc.epc_id, c.course_id, c.course_code, c.course_name, c.credit, c.ects "
                + "FROM ElectivePoolCourse epc "
                + "JOIN Course c ON epc.course_id = c.course_id "
                + "WHERE epc.elective_pool_id = ? "
                + "ORDER BY c.course_code";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, poolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                        rs.getInt("epc_id"),
                        rs.getInt("course_id"),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        rs.getObject("credit"),
                        rs.getObject("ects")
                    };
                    poolCourseModel.addRow(row);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Havuz dersleri yüklenirken hata: " + ex.getMessage());
        }
    }
    private void addListeners() {
        // Sol tablodan havuz seçilince sağ tabloyu doldur
        tblElectivePools.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblElectivePools.getSelectedRow();
                if (row >= 0) {
                    int modelRow = tblElectivePools.convertRowIndexToModel(row);
                    selectedPoolId = (int) poolModel.getValueAt(modelRow, 0);
                    loadPoolCourses(selectedPoolId);
                }
            }
        });
        btnNewPool.addActionListener(e -> onNewPool());
        btnUpdatePool.addActionListener(e -> onUpdatePool());
        btnDeletePool.addActionListener(e -> onDeletePool());
        btnAddCourseToPool.addActionListener(e -> onAddCourseToPool());
        btnRemoveCourseFromPool.addActionListener(e -> onRemoveCourseFromPool());
    }
    private void onNewPool() {
        String code = JOptionPane.showInputDialog(this, "Havuz Kodu (örn: TE1, UE):");
        if (code == null || code.trim().isEmpty()) {
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Havuz Adı (örn: Technical Elective I):");
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        String desc = JOptionPane.showInputDialog(this, "Açıklama (opsiyonel):");
        if (desc != null && desc.trim().isEmpty()) {
            desc = null;
        }

        String sql = "INSERT INTO ElectivePool (pool_code, pool_name, description) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            ps.setString(2, name.trim());
            if (desc == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, desc.trim());
            }

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Havuz eklendi.");
            loadPools();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Havuz eklenirken hata: " + ex.getMessage());
        }
    }
    private void onUpdatePool() {
        int row = tblElectivePools.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Güncellenecek havuzu seçin.");
            return;
        }
        int modelRow = tblElectivePools.convertRowIndexToModel(row);
        int poolId = (int) poolModel.getValueAt(modelRow, 0);

        String currentCode = (String) poolModel.getValueAt(modelRow, 1);
        String currentName = (String) poolModel.getValueAt(modelRow, 2);
        String currentDesc = (String) poolModel.getValueAt(modelRow, 3);

        String code = JOptionPane.showInputDialog(this, "Havuz Kodu:", currentCode);
        if (code == null || code.trim().isEmpty()) {
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Havuz Adı:", currentName);
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        String desc = JOptionPane.showInputDialog(this, "Açıklama:", currentDesc);
        if (desc != null && desc.trim().isEmpty()) {
            desc = null;
        }

        String sql = "UPDATE ElectivePool "
                + "SET pool_code = ?, pool_name = ?, description = ? "
                + "WHERE elective_pool_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            ps.setString(2, name.trim());
            if (desc == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, desc.trim());
            }
            ps.setInt(4, poolId);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Havuz güncellendi.");
            loadPools();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Havuz güncellenirken hata: " + ex.getMessage());
        }
    }
    private void onDeletePool() {
        int row = tblElectivePools.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silinecek havuzu seçin.");
            return;
        }
        int modelRow = tblElectivePools.convertRowIndexToModel(row);
        int poolId = (int) poolModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bu havuzu ve içindeki ders eşleştirmelerini silmek istiyor musunuz?",
                "Onay",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(
                    "DELETE FROM ElectivePoolCourse WHERE elective_pool_id = ?")) {
                ps1.setInt(1, poolId);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(
                    "DELETE FROM ElectivePool WHERE elective_pool_id = ?")) {
                ps2.setInt(1, poolId);
                ps2.executeUpdate();
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Havuz silindi.");
            loadPools();
        } catch (SQLException ex) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, "Havuz silinirken hata: " + ex.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }
private Integer selectCourseFromDialog() {
        DefaultComboBoxModel model = new DefaultComboBoxModel();
        JComboBox combo = new JComboBox(model);

        String sql = "SELECT course_id, "
                + "CAST(course_code AS VARCHAR(50)) + ' - ' + course_name AS display_name "
                + "FROM Course ORDER BY course_code";

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("course_id");
                String text = rs.getString("display_name");
                model.addElement(new ComboItem(id, text));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Ders listesi alınırken hata: " + ex.getMessage());
            return null;
        }

        int result = JOptionPane.showConfirmDialog(
                this, combo, "Ders Seç", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            Object selected = combo.getSelectedItem();
            if (selected instanceof ComboItem) {
                return ((ComboItem) selected).getId();
            }
        }
        return null;
    }
    private void onAddCourseToPool() {
        if (selectedPoolId <= 0) {
            JOptionPane.showMessageDialog(this, "Önce bir havuz seçin.");
            return;
        }
        Integer courseId = selectCourseFromDialog();
        if (courseId == null) {
            // kullanıcı vazgeçti
            return;
        }
        String checkSql = "SELECT COUNT(*) FROM ElectivePoolCourse "
                + "WHERE elective_pool_id = ? AND course_id = ?";

        try (PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setInt(1, selectedPoolId);
            check.setInt(2, courseId);

            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, "Bu ders zaten seçili havuzda var.");
                    return;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Kontrol sırasında hata: " + ex.getMessage());
            return;
        }
        String insertSql = "INSERT INTO ElectivePoolCourse (elective_pool_id, course_id) "
                + "VALUES (?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setInt(1, selectedPoolId);
            ps.setInt(2, courseId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Ders havuza eklendi.");
            loadPoolCourses(selectedPoolId);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Ders eklenirken hata: " + ex.getMessage());
        }
    }
    private void onRemoveCourseFromPool() {
        int row = tblPoolCourses.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Havuzdan çıkarılacak dersi seçin.");
            return;
        }
        int modelRow = tblPoolCourses.convertRowIndexToModel(row);
        int epcId = (int) poolCourseModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Seçili dersi bu havuzdan kaldırmak istiyor musunuz?",
                "Onay",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM ElectivePoolCourse WHERE epc_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, epcId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Ders havuzdan çıkarıldı.");
            if (selectedPoolId > 0) {
                loadPoolCourses(selectedPoolId);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Ders kaldırılırken hata: " + ex.getMessage());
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

        jPanelTop = new javax.swing.JPanel();
        mainCenterPanel = new javax.swing.JPanel();
        panelLeft = new javax.swing.JPanel();
        lblPools = new javax.swing.JLabel();
        scrollPools = new javax.swing.JScrollPane();
        tblElectivePools = new javax.swing.JTable();
        panelPoolButtons = new javax.swing.JPanel();
        btnNewPool = new javax.swing.JButton();
        btnUpdatePool = new javax.swing.JButton();
        btnDeletePool = new javax.swing.JButton();
        panelRight = new javax.swing.JPanel();
        lblPoolCourses = new javax.swing.JLabel();
        scrollPoolCourses = new javax.swing.JScrollPane();
        tblPoolCourses = new javax.swing.JTable();
        panelCourseButtons = new javax.swing.JPanel();
        btnAddCourseToPool = new javax.swing.JButton();
        btnRemoveCourseFromPool = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout jPanelTopLayout = new javax.swing.GroupLayout(jPanelTop);
        jPanelTop.setLayout(jPanelTopLayout);
        jPanelTopLayout.setHorizontalGroup(
            jPanelTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1548, Short.MAX_VALUE)
        );
        jPanelTopLayout.setVerticalGroup(
            jPanelTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 106, Short.MAX_VALUE)
        );

        getContentPane().add(jPanelTop, java.awt.BorderLayout.PAGE_START);

        mainCenterPanel.setLayout(new java.awt.GridLayout(1, 2));

        panelLeft.setLayout(new java.awt.BorderLayout());

        lblPools.setText("Seçmeli Havuzlar");
        panelLeft.add(lblPools, java.awt.BorderLayout.NORTH);

        tblElectivePools.setModel(new javax.swing.table.DefaultTableModel(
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
        scrollPools.setViewportView(tblElectivePools);

        panelLeft.add(scrollPools, java.awt.BorderLayout.CENTER);

        btnNewPool.setText("Yeni Havuz");

        btnUpdatePool.setText("Havuzu Güncelle");

        btnDeletePool.setText("Havuzu Sil");

        javax.swing.GroupLayout panelPoolButtonsLayout = new javax.swing.GroupLayout(panelPoolButtons);
        panelPoolButtons.setLayout(panelPoolButtonsLayout);
        panelPoolButtonsLayout.setHorizontalGroup(
            panelPoolButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPoolButtonsLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnNewPool)
                .addGap(125, 125, 125)
                .addComponent(btnUpdatePool)
                .addGap(135, 135, 135)
                .addComponent(btnDeletePool)
                .addGap(194, 194, 194))
        );
        panelPoolButtonsLayout.setVerticalGroup(
            panelPoolButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPoolButtonsLayout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(panelPoolButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNewPool)
                    .addComponent(btnUpdatePool)
                    .addComponent(btnDeletePool))
                .addContainerGap(41, Short.MAX_VALUE))
        );

        panelLeft.add(panelPoolButtons, java.awt.BorderLayout.PAGE_END);

        mainCenterPanel.add(panelLeft);

        panelRight.setLayout(new java.awt.BorderLayout());

        lblPoolCourses.setText("Seçilen Havuzdaki Dersler");
        panelRight.add(lblPoolCourses, java.awt.BorderLayout.NORTH);

        tblPoolCourses.setModel(new javax.swing.table.DefaultTableModel(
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
        scrollPoolCourses.setViewportView(tblPoolCourses);

        panelRight.add(scrollPoolCourses, java.awt.BorderLayout.CENTER);

        btnAddCourseToPool.setText("Havuza Ders Ekle");

        btnRemoveCourseFromPool.setText("Havuzdan Ders Çıkar");

        javax.swing.GroupLayout panelCourseButtonsLayout = new javax.swing.GroupLayout(panelCourseButtons);
        panelCourseButtons.setLayout(panelCourseButtonsLayout);
        panelCourseButtonsLayout.setHorizontalGroup(
            panelCourseButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCourseButtonsLayout.createSequentialGroup()
                .addGap(215, 215, 215)
                .addComponent(btnAddCourseToPool)
                .addGap(94, 94, 94)
                .addComponent(btnRemoveCourseFromPool)
                .addContainerGap(179, Short.MAX_VALUE))
        );
        panelCourseButtonsLayout.setVerticalGroup(
            panelCourseButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCourseButtonsLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(panelCourseButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddCourseToPool)
                    .addComponent(btnRemoveCourseFromPool))
                .addContainerGap(39, Short.MAX_VALUE))
        );

        panelRight.add(panelCourseButtons, java.awt.BorderLayout.SOUTH);

        mainCenterPanel.add(panelRight);

        getContentPane().add(mainCenterPanel, java.awt.BorderLayout.CENTER);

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
            java.util.logging.Logger.getLogger(ElectivePoolFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ElectivePoolFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ElectivePoolFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ElectivePoolFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ElectivePoolFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddCourseToPool;
    private javax.swing.JButton btnDeletePool;
    private javax.swing.JButton btnNewPool;
    private javax.swing.JButton btnRemoveCourseFromPool;
    private javax.swing.JButton btnUpdatePool;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanelTop;
    private javax.swing.JLabel lblPoolCourses;
    private javax.swing.JLabel lblPools;
    private javax.swing.JPanel mainCenterPanel;
    private javax.swing.JPanel panelCourseButtons;
    private javax.swing.JPanel panelLeft;
    private javax.swing.JPanel panelPoolButtons;
    private javax.swing.JPanel panelRight;
    private javax.swing.JScrollPane scrollPoolCourses;
    private javax.swing.JScrollPane scrollPools;
    private javax.swing.JTable tblElectivePools;
    private javax.swing.JTable tblPoolCourses;
    // End of variables declaration//GEN-END:variables
}
