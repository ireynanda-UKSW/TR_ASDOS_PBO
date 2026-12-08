/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

import Controller.AuthController;
import Model.Admin;
import Model.Pelanggan;
import Model.User;
import javax.swing.JOptionPane;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 *
 * @author pc
 */
public class LoginFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LoginFrame.class.getName());
    private final AuthController authController = new AuthController();
    private final StringBuilder realPassword = new StringBuilder();
    private boolean updatingPasswordDisplay = false;

    /**
     * Creates new form Login
     */
    public LoginFrame() {
        initComponents();
        initLogic();
    }

    private void initLogic() {
        setTitle("Login - Marketplace");
        setLocationRelativeTo(null);
        setupPasswordMasking();
        BtnLogin.addActionListener(evt -> prosesLogin());
    }

    private void setupPasswordMasking() {
        ((AbstractDocument) txtPassword.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                if (updatingPasswordDisplay) {
                    super.insertString(fb, offset, string, attr);
                    return;
                }
                String text = string == null ? "" : string;
                int safeOffset = Math.min(offset, realPassword.length());
                realPassword.insert(safeOffset, text);
                String displayed = ChkTampilPassword.isSelected() ? text : maskString(text.length());
                super.insertString(fb, offset, displayed, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (updatingPasswordDisplay) {
                    super.replace(fb, offset, length, text, attrs);
                    return;
                }
                String replacement = text == null ? "" : text;
                int start = Math.min(offset, realPassword.length());
                int end = Math.min(offset + length, realPassword.length());
                realPassword.replace(start, end, replacement);
                String displayed = ChkTampilPassword.isSelected() ? replacement : maskString(replacement.length());
                super.replace(fb, offset, length, displayed, attrs);
            }

            @Override
            public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
                if (updatingPasswordDisplay) {
                    super.remove(fb, offset, length);
                    return;
                }
                int start = Math.min(offset, realPassword.length());
                int end = Math.min(offset + length, realPassword.length());
                if (start < end) {
                    realPassword.delete(start, end);
                }
                super.remove(fb, offset, length);
            }
        });
    }

    private String maskString(int length) {
        return "*".repeat(Math.max(0, length));
    }

    private void refreshPasswordDisplay() {
        updatingPasswordDisplay = true;
        try {
            txtPassword.setText(ChkTampilPassword.isSelected()
                    ? realPassword.toString()
                    : maskString(realPassword.length()));
        } finally {
            updatingPasswordDisplay = false;
        }
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = realPassword.toString();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username dan password tidak boleh kosong.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = authController.login(username, password);
        if (user instanceof Admin) {
            Admin admin = (Admin) user;
            JOptionPane.showMessageDialog(this,
                    "Login berhasil! Selamat datang, " + admin.getNama() + ".",
                    "Login Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
            new DashboardAdmin(admin).setVisible(true);
            dispose();
        } else if (user instanceof Pelanggan) {
            Pelanggan pelanggan = (Pelanggan) user;
            JOptionPane.showMessageDialog(this,
                    "Login berhasil! Selamat datang, " + pelanggan.getNama() + ".",
                    "Login Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
            new DashboardPelanggan(pelanggan).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    authController.getLastError(),
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE);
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

        jLabel2 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        txtPassword = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        ChkTampilPassword = new javax.swing.JCheckBox();
        BtnLogin = new javax.swing.JButton();
        BtnReset = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("LOGIN");

        txtUsername.addActionListener(this::txtUsernameActionPerformed);

        jLabel1.setText("Username");

        txtPassword.addActionListener(this::txtPasswordActionPerformed);

        jLabel3.setText("Password");

        ChkTampilPassword.setText("Tampilkan Password");
        ChkTampilPassword.addActionListener(this::ChkTampilPasswordActionPerformed);

        BtnLogin.setText("Login");

        BtnReset.setText("Reset");
        BtnReset.addActionListener(this::BtnResetActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(83, 83, 83)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(ChkTampilPassword)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(BtnLogin)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(BtnReset))
                                .addComponent(txtUsername, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtPassword, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(83, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(18, 18, 18)
                .addComponent(ChkTampilPassword)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnLogin)
                    .addComponent(BtnReset))
                .addGap(38, 38, 38))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsernameActionPerformed
        txtPassword.requestFocusInWindow();
    }//GEN-LAST:event_txtUsernameActionPerformed

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed
        prosesLogin();
    }//GEN-LAST:event_txtPasswordActionPerformed

    private void ChkTampilPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkTampilPasswordActionPerformed
        refreshPasswordDisplay();
    }//GEN-LAST:event_ChkTampilPasswordActionPerformed

    private void BtnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnResetActionPerformed
        txtUsername.setText("");
        realPassword.setLength(0);
        ChkTampilPassword.setSelected(false);
        refreshPasswordDisplay();
        txtUsername.requestFocusInWindow();
    }//GEN-LAST:event_BtnResetActionPerformed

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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnLogin;
    private javax.swing.JButton BtnReset;
    private javax.swing.JCheckBox ChkTampilPassword;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JTextField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
