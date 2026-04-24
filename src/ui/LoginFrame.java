package ui;

import model.Customer;
import repository.CustomerRepository;
import repository.MovieRepository;
import repository.RentalRepository;
import service.MetadataService;
import service.MovieService;
import service.RentalService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class LoginFrame extends JFrame {
    private final CustomerRepository customerRepo;
    private final MovieRepository movieRepo;
    private final RentalRepository rentalRepo;
    private final RentalService rentalService;
    private final MovieService movieService;
    private final MetadataService metadataService;

    public LoginFrame(CustomerRepository customerRepo, MovieRepository movieRepo,
                      RentalRepository rentalRepo, RentalService rentalService,
                      MovieService movieService, MetadataService metadataService) {
        this.customerRepo = customerRepo;
        this.movieRepo = movieRepo;
        this.rentalRepo = rentalRepo;
        this.rentalService = rentalService;
        this.movieService = movieService;
        this.metadataService = metadataService;

        setTitle("FilmFantasten - Logga in");
        setSize(450, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton customerLoginBtn = new JButton("Logga in som Kund (Sök på namn)");
        JButton adminLoginBtn = new JButton("Personal");

        customerLoginBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        customerLoginBtn.addActionListener(e -> handleNameLogin());
        adminLoginBtn.addActionListener(e -> handleAdminLogin());

        mainPanel.add(customerLoginBtn);
        mainPanel.add(adminLoginBtn);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void handleNameLogin() {
        String name = JOptionPane.showInputDialog(this, "Ange ditt namn:");
        if (name == null || name.trim().isEmpty()) return;
        List<Customer> matches = customerRepo.findByName(name);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hittade ingen kund.");
        } else if (matches.size() == 1) {
            startMainFrame(matches.get(0), false);
        } else {
            Customer selected = (Customer) JOptionPane.showInputDialog(this, "Välj profil:", "Välj", JOptionPane.QUESTION_MESSAGE, null, matches.toArray(), matches.get(0));
            if (selected != null) startMainFrame(selected, false);
        }
    }

    private void handleAdminLogin() {
        if ("admin".equals(JOptionPane.showInputDialog(this, "Ange lösenord:"))) {
            startMainFrame(null, true);
        }
    }

    private void startMainFrame(Customer c, boolean isAdmin) {
        new MainFrame(customerRepo, movieRepo, rentalRepo, rentalService, movieService, metadataService, c, isAdmin).setVisible(true);
        this.dispose();
    }
}
