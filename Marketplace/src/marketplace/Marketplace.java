package marketplace;

import javax.swing.SwingUtilities;
import marketplace.repository.ProdukRepository;
import marketplace.repository.TransaksiRepository;
import marketplace.repository.UserRepository;
import marketplace.repository.memory.InMemoryProdukRepository;
import marketplace.repository.memory.InMemoryTransaksiRepository;
import marketplace.repository.memory.InMemoryUserRepository;
import marketplace.service.MarketplaceService;
import marketplace.ui.frame.LoginFrame;
import marketplace.ui.frame.MainFrame;
import marketplace.ui.theme.OmaTheme;

/**
 * Titik masuk utama aplikasi desktop Marketplace OmaMarketplace.
 * Saat tim Database (Arsen & Raya) menyelesaikan implementasi JDBC MySQL,
 * cukup ganti ketiga InMemory*Repository di bawah ini dengan implementasi Jdbc*Repository.
 */
public class Marketplace {

    public static void main(String[] args) {
        OmaTheme.terapkanDefaultsSwing();

        // Kontrak abstraksi repository: saat ini memakai implementasi memori lokal untuk tahap UI/UX.
        UserRepository userRepository = new InMemoryUserRepository();
        ProdukRepository produkRepository = new InMemoryProdukRepository();
        TransaksiRepository transaksiRepository = new InMemoryTransaksiRepository();

        MarketplaceService service = new MarketplaceService(
                userRepository,
                produkRepository,
                transaksiRepository
        );

        SwingUtilities.invokeLater(() -> tampilkanLogin(service));
    }

    private static void tampilkanLogin(MarketplaceService service) {
        LoginFrame loginFrame = new LoginFrame(service, user -> {
            MainFrame mainFrame = new MainFrame(service, () -> tampilkanLogin(service));
            mainFrame.setVisible(true);
        });
        loginFrame.setVisible(true);
    }
}
