package ui;

import dto.MovieDTO;
import dto.MovieStatsDTO;
import model.*;
import repository.CustomerRepository;
import repository.MovieRepository;
import repository.RentalRepository;
import service.MetadataService;
import service.MovieService;
import service.RentalService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MainFrame extends JFrame {
    private final CustomerRepository customerRepo;
    private final MovieRepository movieRepo;
    private final RentalRepository rentalRepo;
    private final RentalService rentalService;
    private final MovieService movieService;
    private final MetadataService metadataService;
    
    private final Customer loggedInCustomer; 
    private final boolean isAdmin;

    private MovieTableModel movieTableModel;
    private RentalTableModel myRentalsModel;
    private CustomerTableModel customerTableModel;


    private final Color THEME_DARK = new Color(33, 33, 33);
    private final Color THEME_ACCENT = new Color(229, 9, 20); 
    private final Color THEME_LIGHT = new Color(245, 245, 245);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);

    public MainFrame(CustomerRepository customerRepo, MovieRepository movieRepo,
                     RentalRepository rentalRepo, RentalService rentalService,
                     MovieService movieService, MetadataService metadataService,
                     Customer customer, boolean isAdmin) {
        this.customerRepo = customerRepo;
        this.movieRepo = movieRepo;
        this.rentalRepo = rentalRepo;
        this.rentalService = rentalService;
        this.movieService = movieService;
        this.metadataService = metadataService;
        this.loggedInCustomer = customer;
        this.isAdmin = isAdmin;

        setTitle("FilmFantasten");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 850);
        setLocationRelativeTo(null);
        getContentPane().setBackground(THEME_LIGHT);

        setupUI();
    }

    private void setupUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setFocusable(false);

        if (isAdmin) setupAdminTabs(tabs);
        else setupCustomerTabs(tabs);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(THEME_DARK);
        headerPanel.setPreferredSize(new Dimension(0, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        JLabel logoLabel = new JLabel("FILMFANTASTEN");
        logoLabel.setForeground(THEME_ACCENT);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        
        JButton logoutBtn = createStyledButton("Logga ut", THEME_ACCENT, Color.BLACK);
        logoutBtn.addActionListener(e -> {
            new LoginFrame(customerRepo, movieRepo, rentalRepo, rentalService, movieService, metadataService).setVisible(true);
            this.dispose();
        });

        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private void setupCustomerTabs(JTabbedPane tabs) {
        tabs.addTab("  🎥  Hyr Film  ", createCustomerCatalogPanel());
        tabs.addTab("  🍿  Mina Filmer  ", createMyRentalsPanel());
        tabs.addTab("  👤  Min Profil  ", createProfilePanel());
    }

    private void setupAdminTabs(JTabbedPane tabs) {
        tabs.addTab("  🎬  Filmhantering  ", createAdminMoviePanel());
        tabs.addTab("  🎭  Regissörer  ", createDirectorPanel());
        tabs.addTab("  🏷️  Genrer  ", createGenrePanel());
        tabs.addTab("  👥  Medlemmar  ", createAdminCustomerPanel());
        tabs.addTab("  📊  Statistik  ", createAdminStatusPanel());
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Color.DARK_GRAY, 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createCustomerCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(THEME_LIGHT);

        JPanel filterArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterArea.setOpaque(false);
        filterArea.setBorder(BorderFactory.createTitledBorder(new LineBorder(Color.GRAY), "Hitta din nästa film", TitledBorder.LEFT, TitledBorder.TOP, MAIN_FONT));

        JTextField searchField = new JTextField(18);
        searchField.setFont(MAIN_FONT);
        searchField.setForeground(Color.BLACK);

        JComboBox<String> genreFilter = new JComboBox<>();
        genreFilter.setFont(MAIN_FONT);
        genreFilter.setForeground(Color.BLACK);
        genreFilter.addItem("Alla Kategorier");
        metadataService.getAllGenres().forEach(g -> genreFilter.addItem(g.getName()));

        JButton filterBtn = createStyledButton("Sök", new Color(200, 200, 200), Color.BLACK);
        JButton clearBtn = createStyledButton("Rensa", Color.WHITE, Color.BLACK);

        filterArea.add(new JLabel("Sök titel/regissör:"));
        filterArea.add(searchField);
        filterArea.add(new JLabel("Genre:"));
        filterArea.add(genreFilter);
        filterArea.add(filterBtn);
        filterArea.add(clearBtn);

        movieTableModel = new MovieTableModel(movieService.getAvailableMoviesAsDTO());
        JTable table = createStyledTable(movieTableModel);
        
        filterBtn.addActionListener(e -> {
            String q = searchField.getText().toLowerCase();
            String g = (String) genreFilter.getSelectedItem();
            List<MovieDTO> filtered = movieService.getAvailableMoviesAsDTO().stream()
                .filter(m -> m.getDisplayTitle().toLowerCase().contains(q) || m.getDirector().toLowerCase().contains(q))
                .filter(m -> g.equals("Alla Kategorier") || m.getGenre().equals(g))
                .collect(Collectors.toList());
            movieTableModel.setMovies(filtered);
        });

        clearBtn.addActionListener(e -> {
            searchField.setText(""); genreFilter.setSelectedIndex(0);
            movieTableModel.setMovies(movieService.getAvailableMoviesAsDTO());
        });

        JButton rentBtn = createStyledButton("HÄMTA VALD FILM & BÖRJA TITTA", new Color(144, 238, 144), Color.BLACK);
        rentBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        rentBtn.setPreferredSize(new Dimension(0, 65));

        rentBtn.addActionListener(e -> {
            if (!loggedInCustomer.isActive()) {
                JOptionPane.showMessageDialog(this, "Konto spärrat. Kontakta support.", "System", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int row = table.getSelectedRow();
            if (row != -1) {
                int movieId = (int) movieTableModel.getValueAt(row, 0);
                rentalService.rentMovie(loggedInCustomer.getId(), movieId);
                
                // HÄR ÄR FIXEN: Vi anropar refreshMyRentals för att uppdatera båda flikarna direkt!
                refreshMyRentals();
                
                JOptionPane.showMessageDialog(this, "Filmen är nu tillagd i dina hyrda filmer!", "Lyckat!", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Vänligen markera en film du vill hyra.");
            }
        });

        panel.add(filterArea, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(rentBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JTable createStyledTable(TableModel model) {
        JTable table = new JTable(model);
        table.setFont(MAIN_FONT);
        table.setForeground(Color.BLACK);
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(230, 242, 255));
        table.setSelectionForeground(Color.BLACK);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(THEME_DARK);
        header.setForeground(Color.WHITE);
        
        table.setGridColor(Color.LIGHT_GRAY);
        table.setShowVerticalLines(false);
        return table;
    }

    private JPanel createMyRentalsPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(THEME_LIGHT);

        myRentalsModel = new RentalTableModel(rentalService.getActiveRentalsForCustomer(loggedInCustomer.getId()), movieRepo);
        JTable table = createStyledTable(myRentalsModel);
        
        // Överst: Rubrik och en snabbknapp för uppdatering
        JPanel topActionPanel = new JPanel(new BorderLayout());
        topActionPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("🍿 DINA AKTIVA FILMER");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(Color.BLACK);
        
        JButton quickRefreshBtn = createStyledButton("🔄 Uppdatera lista", Color.WHITE, Color.BLACK);
        quickRefreshBtn.addActionListener(e -> refreshMyRentals());
        
        topActionPanel.add(titleLabel, BorderLayout.WEST);
        topActionPanel.add(quickRefreshBtn, BorderLayout.EAST);

        // Nederst: Hanteringsknappar
        JPanel bottomBtnPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        bottomBtnPanel.setOpaque(false);
        JButton retBtn = createStyledButton("Lämna tillbaka", new Color(200, 200, 200), Color.BLACK);
        JButton extBtn = createStyledButton("Förläng hyra (+7 dagar)", Color.WHITE, Color.BLACK);

        retBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                rentalService.returnMovie((int) myRentalsModel.getValueAt(row, 0));
                refreshMyRentals();
            }
        });

        extBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                rentalService.extendRental((int) myRentalsModel.getValueAt(row, 0));
                refreshMyRentals();
            }
        });

        bottomBtnPanel.add(extBtn); bottomBtnPanel.add(retBtn);
        
        panel.add(topActionPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomBtnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshMyRentals() {
        if (myRentalsModel != null) {
            myRentalsModel.setRentals(rentalService.getActiveRentalsForCustomer(loggedInCustomer.getId()));
        }
        if (movieTableModel != null) {
            movieTableModel.setMovies(movieService.getAvailableMoviesAsDTO());
        }
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(THEME_DARK);
        
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(THEME_ACCENT, 3), 
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        JLabel title = new JLabel("MEDLEMSKORT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.BLACK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel name = new JLabel(loggedInCustomer.getName().toUpperCase());
        name.setFont(new Font("Segoe UI", Font.BOLD, 26));
        name.setForeground(Color.BLACK);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        String statusText = loggedInCustomer.isActive() ? "Status: AKTIV" : "STATUS: SPÄRRAD";
        JLabel status = new JLabel(statusText);
        status.setForeground(loggedInCustomer.isActive() ? new Color(46, 125, 50) : THEME_ACCENT);
        status.setFont(new Font("Segoe UI", Font.BOLD, 16));
        status.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton edit = createStyledButton("Ändra kontaktinfo", Color.LIGHT_GRAY, Color.BLACK);
        edit.setAlignmentX(Component.CENTER_ALIGNMENT);
        edit.addActionListener(e -> {
            JTextField em = new JTextField(loggedInCustomer.getEmail());
            JTextField ph = new JTextField(loggedInCustomer.getPhone());
            if (JOptionPane.showConfirmDialog(this, new Object[]{"E-post:", em, "Telefon:", ph}, "Uppdatera", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                loggedInCustomer.setEmail(em.getText()); loggedInCustomer.setPhone(ph.getText());
                customerRepo.save(loggedInCustomer);
                JOptionPane.showMessageDialog(this, "Klart!");
            }
        });

        card.add(title); card.add(Box.createVerticalStrut(10));
        card.add(new JSeparator()); card.add(Box.createVerticalStrut(20));
        card.add(name); card.add(Box.createVerticalStrut(10));
        
        JLabel emailLabel = new JLabel("E-post: " + loggedInCustomer.getEmail());
        emailLabel.setForeground(Color.BLACK);
        JLabel telLabel = new JLabel("Tel: " + loggedInCustomer.getPhone());
        telLabel.setForeground(Color.BLACK);
        
        card.add(emailLabel);
        card.add(telLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(status); card.add(Box.createVerticalStrut(30));
        card.add(edit);

        panel.add(card);
        return panel;
    }

    private JPanel createAdminMoviePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        movieTableModel = new MovieTableModel(movieService.getAllMoviesAsDTO());
        JTable table = createStyledTable(movieTableModel);
        
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = createStyledButton("Lägg till film", Color.WHITE, Color.BLACK);
        JButton del = createStyledButton("Radera film", THEME_ACCENT, Color.BLACK);
        
        add.addActionListener(e -> showAdvancedAddMovieDialog());
        del.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r != -1) { movieRepo.delete((int) movieTableModel.getValueAt(r, 0)); movieTableModel.setMovies(movieService.getAllMoviesAsDTO()); }
        });

        btns.add(add); btns.add(del);
        JLabel titleLabel = new JLabel("FILMHANTERING");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(Color.BLACK);
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private void showAdvancedAddMovieDialog() {
        JTextField titleF = new JTextField();
        JComboBox<Director> directorCB = new JComboBox<>(new DefaultComboBoxModel<>(metadataService.getAllDirectors().toArray(new Director[0])));
        JComboBox<Genre> genreCB = new JComboBox<>(new DefaultComboBoxModel<>(metadataService.getAllGenres().toArray(new Genre[0])));
        JTextField yearF = new JTextField();
        Object[] msg = {"Titel:", titleF, "Regissör:", directorCB, "Genre:", genreCB, "År:", yearF};
        if (JOptionPane.showConfirmDialog(this, msg, "Ny Film", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            movieRepo.save(new Movie(titleF.getText(), ((Director)directorCB.getSelectedItem()).getName(), Integer.parseInt(yearF.getText()), ((Genre)genreCB.getSelectedItem()).getName(), true));
            movieTableModel.setMovies(movieService.getAllMoviesAsDTO());
        }
    }

    private JPanel createDirectorPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        DefaultListModel<Director> model = new DefaultListModel<>();
        metadataService.getAllDirectors().forEach(model::addElement);
        JList<Director> list = new JList<>(model);
        list.setFont(MAIN_FONT);
        list.setForeground(Color.BLACK);

        JButton add = createStyledButton("Registrera ny regissör", Color.WHITE, Color.BLACK);
        add.addActionListener(e -> {
            String n = JOptionPane.showInputDialog("Namn:");
            if (n != null && !n.isEmpty()) { metadataService.addDirector(new Director(n, "", "", "")); refreshDirectorList(model); }
        });

        JLabel titleLabel = new JLabel("🎭 REGISSÖRER");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(Color.BLACK);
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(add, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshDirectorList(DefaultListModel<Director> m) { m.clear(); metadataService.getAllDirectors().forEach(m::addElement); }

    private JPanel createGenrePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        DefaultListModel<Genre> model = new DefaultListModel<>();
        metadataService.getAllGenres().forEach(model::addElement);
        JList<Genre> list = new JList<>(model);
        list.setFont(MAIN_FONT);
        list.setForeground(Color.BLACK);

        JButton add = createStyledButton("Lägg till ny genre", Color.WHITE, Color.BLACK);
        add.addActionListener(e -> {
            String n = JOptionPane.showInputDialog("Namn:");
            if (n != null) { metadataService.addGenre(new Genre(0, n)); refreshGenreList(model); }
        });

        JLabel titleLabel = new JLabel("🏷️ FILMGENRER");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(Color.BLACK);
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(add, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshGenreList(DefaultListModel<Genre> m) { m.clear(); metadataService.getAllGenres().forEach(m::addElement); }

    private JPanel createAdminCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        customerTableModel = new CustomerTableModel(customerRepo.findAll());
        JTable table = createStyledTable(customerTableModel);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        JButton add = createStyledButton("Ny Medlem", Color.WHITE, Color.BLACK);
        JButton toggle = createStyledButton("Spärra/Aktivera konto", THEME_ACCENT, Color.BLACK);

        toggle.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r != -1) {
                Customer c = customerRepo.findById((int)customerTableModel.getValueAt(r,0)).get();
                c.setActive(!c.isActive()); customerRepo.save(c);
                customerTableModel.setCustomers(customerRepo.findAll());
            }
        });

        btns.add(add); btns.add(toggle);
        JLabel titleLabel = new JLabel("👥 MEDLEMSREGISTER");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(Color.BLACK);
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createAdminStatusPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 30, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(THEME_DARK);

        JPanel left = new JPanel(new BorderLayout(10, 10));
        left.setOpaque(false);
        JLabel lTitle = new JLabel("TOPPLISTA", JLabel.CENTER);
        lTitle.setForeground(THEME_ACCENT); lTitle.setFont(HEADER_FONT);
        DefaultListModel<MovieStatsDTO> m = new DefaultListModel<>();
        movieService.getMostRentedMovies(rentalRepo).forEach(m::addElement);
        JList<MovieStatsDTO> list = new JList<>(m);
        list.setFont(new Font("Consolas", Font.PLAIN, 15));
        list.setForeground(Color.BLACK);
        left.add(lTitle, BorderLayout.NORTH); left.add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(10, 10));
        right.setOpaque(false);
        JLabel rTitle = new JLabel("FÖRFALLNA LÅN", JLabel.CENTER);
        rTitle.setForeground(Color.ORANGE); rTitle.setFont(HEADER_FONT);
        JTextArea area = new JTextArea();
        area.setFont(new Font("Consolas", Font.PLAIN, 13)); area.setEditable(false);
        area.setForeground(Color.BLACK);
        rentalService.getOverdueRentals().forEach(r -> area.append("KUND ID: " + r.getCustomerId() + " - LÅN ID: " + r.getId() + "\n"));
        right.add(rTitle, BorderLayout.NORTH); right.add(new JScrollPane(area), BorderLayout.CENTER);

        panel.add(left); panel.add(right);
        return panel;
    }
}
