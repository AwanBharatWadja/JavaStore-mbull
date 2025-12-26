package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.User;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final User currentUser;
    private JLabel lblStatusUser;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("E-Commerce Desktop - " + user.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // ===== MENU BAR =====
        JMenuBar menuBar = new JMenuBar();

        JMenu menuFile = new JMenu("File");
        JMenuItem miLogout = new JMenuItem("Logout");
        JMenuItem miExit = new JMenuItem("Keluar");
        menuFile.add(miLogout);
        menuFile.addSeparator();
        menuFile.add(miExit);

        JMenu menuMaster = new JMenu("Master");
        JMenuItem miCategory = new JMenuItem("Kategori Produk");
        JMenuItem miProduct = new JMenuItem("Produk");
        JMenuItem miDiscount = new JMenuItem("Diskon");
        menuMaster.add(miCategory);
        menuMaster.add(miProduct);
        menuMaster.add(miDiscount);

        JMenu menuTransaksi = new JMenu("Transaksi");
        JMenuItem miPenjualan = new JMenuItem("Penjualan (POS)");
        menuTransaksi.add(miPenjualan);

        JMenu menuLaporan = new JMenu("Laporan");
        JMenuItem miLaporanPenjualan = new JMenuItem("Laporan Penjualan");
        menuLaporan.add(miLaporanPenjualan);

        menuBar.add(menuFile);
        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        setJMenuBar(menuBar);

        // ===== DASHBOARD =====
        JPanel panelCenter = new JPanel(new BorderLayout());
        panelCenter.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblWelcome = new JLabel(
                "Selamat datang di Aplikasi E-Commerce Desktop",
                SwingConstants.CENTER
        );
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel lblRole = new JLabel(
                "Role: " + currentUser.getRole(),
                SwingConstants.CENTER
        );
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel panelText = new JPanel(new GridLayout(2, 1, 5, 5));
        panelText.add(lblWelcome);
        panelText.add(lblRole);

        panelCenter.add(panelText, BorderLayout.CENTER);
        add(panelCenter, BorderLayout.CENTER);

        // ===== STATUS BAR =====
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        lblStatusUser = new JLabel(
                "Login sebagai: " + currentUser.getUsername() +
                " (" + currentUser.getRole() + ")"
        );
        statusBar.add(lblStatusUser, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);

        // ===== EVENT =====
        miExit.addActionListener(e -> System.exit(0));
        miLogout.addActionListener(e -> doLogout());
        miCategory.addActionListener(e -> openCategoryManagement());
        miProduct.addActionListener(e -> openProductManagement());
        miDiscount.addActionListener(e -> openDiscountManagement());
        miPenjualan.addActionListener(e -> openSalesFrame());
        miLaporanPenjualan.addActionListener(e -> openReportFrame());

        // ===== AKSES ROLE =====
        if (!currentUser.isAdmin()) {
            menuMaster.setEnabled(false);
        }
    }

    private void doLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin logout?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private void openCategoryManagement() {
        // PERBAIKAN: Pass currentUser sebagai parameter
        new CategoryManagementFrame(this, currentUser).setVisible(true);
    }

    private void openProductManagement() {
        // PERBAIKAN: Pass currentUser sebagai parameter
        new ProductManagementFrame(this, currentUser).setVisible(true);
    }

    private void openDiscountManagement() {
        new DiscountManagementFrame(this).setVisible(true);
    }

    private void openSalesFrame() {
        new SalesFrame(this, currentUser).setVisible(true);
    }

    private void openReportFrame() {
        new ReportFrame(this).setVisible(true);
    }
}