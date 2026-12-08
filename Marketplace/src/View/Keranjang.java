/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

import Controller.AuthController;
import Controller.KeranjangController;
import Controller.TransaksiController;
import Model.Pelanggan;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author pc
 */
public class Keranjang extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Keranjang.class.getName());

    private final KeranjangController keranjangController = new KeranjangController();
    private final TransaksiController transaksiController = new TransaksiController();

    private Pelanggan currentPelanggan;
    private List<Model.Keranjang> displayedItems = new ArrayList<>();
    private Model.Keranjang selectedItem;
    private int currentGrandTotal = 0;

    /**
     * Creates new form Keranjang
     */
    public Keranjang() {
        this(AuthController.getCurrentPelanggan());
    }

    public Keranjang(Pelanggan pelanggan) {
        this.currentPelanggan = pelanggan;
        initComponents();
        initLogic();
    }

    private void initLogic() {
        setTitle("Keranjang Belanja - Marketplace");
        setLocationRelativeTo(null);

        NamaPelangganKeranjang.setEditable(false);
        NamaPelangganKeranjang.setText(currentPelanggan != null ? currentPelanggan.getNama() : "Pelanggan");

        jTable1.setModel(new DefaultTableModel(new Object[][]{}, new String[]{"Nama", "Total", "Harga", "Deskripsi"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        BtnKembali.addActionListener(evt -> {
            new DashboardPelanggan(currentPelanggan).setVisible(true);
            dispose();
        });

        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = jTable1.getSelectedRow();
                if (row >= 0 && row < displayedItems.size()) {
                    selectedItem = displayedItems.get(row);
                    txtNamaBarang.setText(selectedItem.getNamaBarang());
                    txtTotalBarang.setText(String.valueOf(selectedItem.getJumlah()));
                    updatePreviewTotalHarga();
                }
            }
        });

        txtTotalBarang.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePreviewTotalHarga();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePreviewTotalHarga();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePreviewTotalHarga();
            }
        });

        loadDataKeranjang();
    }

    private void loadDataKeranjang() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        displayedItems = new ArrayList<>();
        selectedItem = null;
        txtNamaBarang.setText("");
        txtTotalBarang.setText("");

        if (currentPelanggan == null) {
            currentGrandTotal = 0;
            txtTotalHarga.setText(formatRupiah(0));
            return;
        }

        displayedItems = keranjangController.getKeranjangByPelanggan(currentPelanggan.getIdPelanggan());
        for (Model.Keranjang item : displayedItems) {
            model.addRow(new Object[]{
                item.getNamaBarang(),
                item.getJumlah(),
                formatRupiah(item.getSubtotal()),
                item.getDeskripsiBarang()
            });
        }
        updateTotalHarga();
    }

    private void updateTotalHarga() {
        currentGrandTotal = currentPelanggan != null
                ? keranjangController.hitungTotalHargaKeranjang(currentPelanggan.getIdPelanggan())
                : 0;
        txtTotalHarga.setText(formatRupiah(currentGrandTotal));
    }

    private void updatePreviewTotalHarga() {
        if (selectedItem == null) {
            txtTotalHarga.setText(formatRupiah(currentGrandTotal));
            return;
        }
        String text = txtTotalBarang.getText().trim();
        if (text.isEmpty()) {
            txtTotalHarga.setText(formatRupiah(currentGrandTotal));
            return;
        }
        try {
            int jumlahBaru = Integer.parseInt(text);
            if (jumlahBaru > 0) {
                int previewTotal = currentGrandTotal - selectedItem.getSubtotal()
                        + (selectedItem.getHargaBarang() * jumlahBaru);
                txtTotalHarga.setText(formatRupiah(previewTotal));
            } else {
                txtTotalHarga.setText(formatRupiah(currentGrandTotal));
            }
        } catch (NumberFormatException ex) {
            txtTotalHarga.setText(formatRupiah(currentGrandTotal));
        }
    }

    private String formatRupiah(int amount) {
        return "Rp " + String.format("%,d", amount).replace(',', '.');
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        BtnKembali = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        BtnBayarKeranjang = new javax.swing.JButton();
        BtnEditKeranjang = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        txtNamaBarang = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtTotalBarang = new javax.swing.JTextField();
        NamaPelangganKeranjang = new javax.swing.JTextField();
        BtnHapusKeranjang = new javax.swing.JButton();
        txtTotalHarga = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Keranjang");

        BtnKembali.setText("Kembali");

        jLabel2.setText("Pelanggan:");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Nama", "Total", "Harga", "Deskripsi"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        BtnBayarKeranjang.setText("Bayar");
        BtnBayarKeranjang.addActionListener(this::BtnBayarKeranjangActionPerformed);

        BtnEditKeranjang.setText("Edit");
        BtnEditKeranjang.addActionListener(this::BtnEditKeranjangActionPerformed);

        jLabel4.setText("Nama Barang");

        txtNamaBarang.setEditable(false);
        txtNamaBarang.addActionListener(this::txtNamaBarangActionPerformed);

        jLabel5.setText("Total Barang");

        txtTotalBarang.addActionListener(this::txtTotalBarangActionPerformed);
        txtTotalBarang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalBarangKeyTyped(evt);
            }
        });

        BtnHapusKeranjang.setText("Hapus");
        BtnHapusKeranjang.addActionListener(this::BtnHapusKeranjangActionPerformed);

        txtTotalHarga.setEditable(false);
        txtTotalHarga.addActionListener(this::txtTotalHargaActionPerformed);
        txtTotalHarga.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalHargaKeyTyped(evt);
            }
        });

        jLabel6.setText("Total Harga");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(NamaPelangganKeranjang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35)
                        .addComponent(BtnKembali))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNamaBarang)
                            .addComponent(txtTotalBarang)
                            .addComponent(txtTotalHarga)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(BtnBayarKeranjang)
                                        .addGroup(layout.createSequentialGroup()
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(jLabel4)
                                                .addComponent(jLabel5))
                                            .addGap(93, 93, 93)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(BtnEditKeranjang)
                                        .addGap(21, 21, 21)
                                        .addComponent(BtnHapusKeranjang)))
                                .addGap(0, 13, Short.MAX_VALUE)))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 507, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(43, 43, 43))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(BtnKembali)
                    .addComponent(jLabel2)
                    .addComponent(NamaPelangganKeranjang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 407, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(10, 10, 10)
                        .addComponent(txtNamaBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel5)
                        .addGap(10, 10, 10)
                        .addComponent(txtTotalBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6)
                        .addGap(10, 10, 10)
                        .addComponent(txtTotalHarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BtnEditKeranjang)
                            .addComponent(BtnHapusKeranjang))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(BtnBayarKeranjang)))
                .addContainerGap(27, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnBayarKeranjangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBayarKeranjangActionPerformed
        if (currentPelanggan == null) {
            JOptionPane.showMessageDialog(this, "Silakan login sebagai pelanggan terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (displayedItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int totalBayar = keranjangController.hitungTotalHargaKeranjang(currentPelanggan.getIdPelanggan());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Jumlah item: " + displayedItems.size()
                + "\nTotal pembayaran: " + formatRupiah(totalBayar)
                + "\n\nLanjutkan pembayaran?",
                "Konfirmasi Pembayaran",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (transaksiController.checkout(currentPelanggan.getIdPelanggan())) {
            JOptionPane.showMessageDialog(this,
                    "Pembayaran berhasil!\nTotal dibayar: " + formatRupiah(totalBayar),
                    "Pembayaran Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            loadDataKeranjang();
        } else {
            JOptionPane.showMessageDialog(this,
                    transaksiController.getLastError(),
                    "Pembayaran Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_BtnBayarKeranjangActionPerformed

    private void BtnEditKeranjangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditKeranjangActionPerformed
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(this, "Pilih item dari tabel keranjang terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String totalStr = txtTotalBarang.getText().trim();
        if (totalStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan jumlah barang yang diinginkan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jumlahBaru;
        try {
            jumlahBaru = Integer.parseInt(totalStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Total barang harus berupa angka bulat.", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (keranjangController.updateJumlah(selectedItem.getIdKeranjang(), jumlahBaru)) {
            JOptionPane.showMessageDialog(this, "Jumlah item keranjang berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataKeranjang();
        } else {
            JOptionPane.showMessageDialog(this, keranjangController.getLastError(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_BtnEditKeranjangActionPerformed

    private void txtNamaBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaBarangActionPerformed
        // read-only field
    }//GEN-LAST:event_txtNamaBarangActionPerformed

    private void txtTotalBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalBarangActionPerformed
        BtnEditKeranjangActionPerformed(evt);
    }//GEN-LAST:event_txtTotalBarangActionPerformed

    private void txtTotalBarangKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalBarangKeyTyped
        char c = evt.getKeyChar();
        if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
            evt.consume();
        }
    }//GEN-LAST:event_txtTotalBarangKeyTyped

    private void BtnHapusKeranjangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusKeranjangActionPerformed
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(this, "Pilih item dari tabel keranjang terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus '" + selectedItem.getNamaBarang() + "' dari keranjang?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (keranjangController.hapusItemKeranjang(selectedItem.getIdKeranjang())) {
            JOptionPane.showMessageDialog(this, "Item berhasil dihapus dari keranjang.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataKeranjang();
        } else {
            JOptionPane.showMessageDialog(this, keranjangController.getLastError(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_BtnHapusKeranjangActionPerformed

    private void txtTotalHargaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalHargaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalHargaActionPerformed

    private void txtTotalHargaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalHargaKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalHargaKeyTyped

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
        java.awt.EventQueue.invokeLater(() -> new Keranjang().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnBayarKeranjang;
    private javax.swing.JButton BtnEditKeranjang;
    private javax.swing.JButton BtnHapusKeranjang;
    private javax.swing.JButton BtnKembali;
    private javax.swing.JTextField NamaPelangganKeranjang;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField txtNamaBarang;
    private javax.swing.JTextField txtTotalBarang;
    private javax.swing.JTextField txtTotalHarga;
    // End of variables declaration//GEN-END:variables
}
