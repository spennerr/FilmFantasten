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
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
import java.util.Optional;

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

    private final Color DARK_BG = new Color(45, 45, 45);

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

        setTitle("FilmFantasten Premium - " + (isAdmin ? "Administratörsläge" : "Välkommen, " + customer.getName()));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);

        setupUI();
    }

    private void setupUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        if (isAdmin) setupAdminTabs(tabs);
        else setupCustomerTabs(tabs);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(DARK_BG);
        JButton logoutBtn = new JButton("Logga ut från FilmFantasten");
        logoutBtn.addActionListener(e -> {
            new LoginFrame(customerRepo, movieRepo, rentalRepo, rentalService, movieService, metadataService).setVisible(true);
            this.dispose();
        });
        
        bottomPanel.add(logoutBtn, BorderLayout.EAST);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(tabs, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setupCustomerTabs(JTabbedPane tabs) {
        tabs.addTab("🎥 Hyr Film", createCustomerCatalogPanel());
        tabs.addTab("🍿 Mina Filmer", createMyRentalsPanel());
        tabs.addTab("👤 Min Profil", createProfilePanel());
    }

    private void setupAdminTabs(JTabbedPane tabs) {
        tabs.addTab("🎬 Filmhantering", createAdminMoviePanel());
        tabs.addTab("🎭 Regissörer", createDirectorPanel());
        tabs.addTab("🏷️ Filmgenrer", createGenrePanel());
        tabs.addTab("👥 Medlemsregister", createAdminCustomerPanel());
        tabs.addTab("📊 Statistik", createAdminStatusPanel());
    }

    private JPanel createCustomerCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        movieTableModel = new MovieTableModel(movieService.getAvailableMoviesAsDTO());
        JTable table = new JTable(movieTableModel);
        JButton rentBtn = new JButton("HYR MARKERAD FILM");
        rentBtn.setBackground(new Color(40, 150, 40));
        rentBtn.setForeground(Color.WHITE);
        rentBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                rentalService.rentMovie(loggedInCustomer.getId(), (int) movieTableModel.getValueAt(row, 0));
                movieTableModel.setMovies(movieService.getAvailableMoviesAsDTO());
                JOptionPane.showMessageDialog(this, "Filmen är nu din! Trevlig filmkväll.");
            }
        });
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(rentBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createMyRentalsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        myRentalsModel = new RentalTableModel(rentalService.getActiveRentalsForCustomer(loggedInCustomer.getId()), movieRepo);
        JTable table = new JTable(myRentalsModel);
        
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JButton returnBtn = new JButton("Lämna tillbaka");
        JButton extendBtn = new JButton("Förläng lån (7 dagar)");

        returnBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                rentalService.returnMovie((int) myRentalsModel.getValueAt(row, 0));
                myRentalsModel.setRentals(rentalService.getActiveRentalsForCustomer(loggedInCustomer.getId()));
                movieTableModel.setMovies(movieService.getAvailableMoviesAsDTO());
            }
        });

        extendBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                rentalService.extendRental((int) myRentalsModel.getValueAt(row, 0));
                myRentalsModel.setRentals(rentalService.getActiveRentalsForCustomer(loggedInCustomer.getId()));
            }
        });

        btnPanel.add(extendBtn); btnPanel.add(returnBtn);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(new JLabel("Välkommen till din profil, " + loggedInCustomer.getName()));
        return panel;
    }

    // --- ADMIN PANELER ---
    private JPanel createAdminMoviePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        movieTableModel = new MovieTableModel(movieService.getAllMoviesAsDTO());
        JTable table = new JTable(movieTableModel);
        
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Ny Film");
        JButton delBtn = new JButton("Ta bort ur sortimentet");

        addBtn.addActionListener(e -> showAdvancedAddMovieDialog());
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                movieRepo.delete((int) movieTableModel.getValueAt(row, 0));
                movieTableModel.setMovies(movieService.getAllMoviesAsDTO());
            }
        });

        btns.add(addBtn); btns.add(delBtn);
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

    private void showUpdateMovieDialog(int id) {
        Optional<Movie> opt = movieRepo.findById(id);
        if (opt.isEmpty()) return;
        Movie m = opt.get();
        
        JTextField titleF = new JTextField(m.getTitle());
        JComboBox<Director> directorCB = new JComboBox<>(new DefaultComboBoxModel<>(metadataService.getAllDirectors().toArray(new Director[0])));
        JComboBox<Genre> genreCB = new JComboBox<>(new DefaultComboBoxModel<>(metadataService.getAllGenres().toArray(new Genre[0])));
        JTextField yearF = new JTextField(String.valueOf(m.getReleaseYear()));
        JCheckBox avCB = new JCheckBox("Tillgänglig", m.isAvailable());

        for (int i=0; i<directorCB.getItemCount(); i++) if(directorCB.getItemAt(i).getName().equals(m.getDirector())) directorCB.setSelectedIndex(i);
        for (int i=0; i<genreCB.getItemCount(); i++) if(genreCB.getItemAt(i).getName().equals(m.getGenre())) genreCB.setSelectedIndex(i);

        Object[] msg = {"Titel:", titleF, "Regissör:", directorCB, "Genre:", genreCB, "År:", yearF, "Status:", avCB};
        if (JOptionPane.showConfirmDialog(this, msg, "Uppdatera Film", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            m.setTitle(titleF.getText());
            m.setDirector(((Director)directorCB.getSelectedItem()).getName());
            m.setGenre(((Genre)genreCB.getSelectedItem()).getName());
            m.setReleaseYear(Integer.parseInt(yearF.getText()));
            m.setAvailable(avCB.isSelected());
            movieRepo.save(m);
            movieTableModel.setMovies(movieService.getAllMoviesAsDTO());
        }
    }

    private JPanel createDirectorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        DefaultListModel<Director> model = new DefaultListModel<>();
        metadataService.getAllDirectors().forEach(model::addElement);
        JList<Director> list = new JList<>(model);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addBtn = new JButton("Ny Regissör");
        JButton delBtn = new JButton("Ta bort markerad");
        
        addBtn.addActionListener(e -> {
            String n = JOptionPane.showInputDialog("Namn:");
            if (n != null && !n.trim().isEmpty()) { 
                metadataService.addDirector(new Director(n.trim(), "", "", "")); 
                refreshDirectorList(model);
            }
        });

        delBtn.addActionListener(e -> {
            Director selected = list.getSelectedValue();
            if (selected != null) {
                metadataService.deleteDirector(selected.getId());
                refreshDirectorList(model);
            }
        });

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshDirectorList(DefaultListModel<Director> model) {
        model.clear();
        metadataService.getAllDirectors().forEach(model::addElement);
    }

    private JPanel createGenrePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        DefaultListModel<Genre> model = new DefaultListModel<>();
        metadataService.getAllGenres().forEach(model::addElement);
        JList<Genre> list = new JList<>(model);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addBtn = new JButton("Ny Genre");
        JButton delBtn = new JButton("Ta bort markerad");
        
        addBtn.addActionListener(e -> {
            String n = JOptionPane.showInputDialog("Namn:");
            if (n != null && !n.trim().isEmpty()) { 
                metadataService.addGenre(new Genre(0, n.trim())); 
                refreshGenreList(model);
            }
        });

        delBtn.addActionListener(e -> {
            Genre selected = list.getSelectedValue();
            if (selected != null) {
                metadataService.deleteGenre(selected.getId());
                refreshGenreList(model);
            }
        });

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshGenreList(DefaultListModel<Genre> model) {
        model.clear();
        metadataService.getAllGenres().forEach(model::addElement);
    }

    private JPanel createAdminCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        CustomerTableModel model = new CustomerTableModel(customerRepo.findAll());
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }

    /**
     * NY ADMIN-PANEL: Visar topplistan över mest uthyrda filmer.
     */
    private JPanel createAdminStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Topplista: Mest populära filmer");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        panel.add(title, BorderLayout.NORTH);

        DefaultListModel<MovieStatsDTO> statsModel = new DefaultListModel<>();
        JList<MovieStatsDTO> statsList = new JList<>(statsModel);
        statsList.setFont(new Font("Monospaced", Font.PLAIN, 16));
        
        JButton refreshBtn = new JButton("Uppdatera statistik");
        refreshBtn.addActionListener(e -> {
            statsModel.clear();
            List<MovieStatsDTO> stats = movieService.getMostRentedMovies(rentalRepo);
            stats.forEach(statsModel::addElement);
        });

        // Kör en uppdatering direkt när fliken öppnas
        refreshBtn.doClick();

        panel.add(new JScrollPane(statsList), BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        return panel;
    }
}
