package dpanhan.desktop.ui;

import dpanhan.desktop.config.MdbPathSettings;
import dpanhan.desktop.loan.LoanRepository;
import dpanhan.desktop.persistence.DatabaseValidationException;
import dpanhan.desktop.persistence.MdbDatabaseValidator;
import dpanhan.desktop.report.JdbcLoanReportRepository;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.concurrent.ExecutionException;
import java.util.prefs.BackingStoreException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class MainWindow extends JFrame {
    private final MdbPathSettings pathSettings;
    private final MdbDatabaseValidator databaseValidator;
    private final JLabel databaseStatus = new JLabel("Nenhum banco MDB configurado.", SwingConstants.CENTER);
    private final JButton selectDatabaseButton = new JButton("Selecionar banco MDB…");
    private final JMenuItem createLoanItem = new JMenuItem("Cadastrar empréstimo");
    private final JMenuItem manageLoansItem = new JMenuItem("Consultar e alterar empréstimos");
    private final JMenuItem statisticsItem = new JMenuItem("Estatísticas por aparelho");
    private final JMenuItem prepareReportItem = new JMenuItem("Preparar relatório");
    private Path databasePath;
    private boolean validationRunning;

    public MainWindow(MdbPathSettings pathSettings, MdbDatabaseValidator databaseValidator) {
        super("Controle de Empréstimos");
        this.pathSettings = pathSettings;
        this.databaseValidator = databaseValidator;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 280));
        setSize(640, 340);
        setLocationRelativeTo(null);
        setJMenuBar(createNavigation());

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        content.add(databaseStatus, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(selectDatabaseButton);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);

        selectDatabaseButton.addActionListener(event -> chooseDatabase());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent event) {
                loadSavedDatabase();
            }
        });
    }

    public void start() {
        setVisible(true);
    }

    private JMenuBar createNavigation() {
        JMenuBar menuBar = new JMenuBar();

        JMenu loansMenu = new JMenu("Empréstimos");
        createLoanItem.setEnabled(false);
        createLoanItem.addActionListener(event -> openCreateLoan());
        manageLoansItem.setEnabled(false);
        manageLoansItem.addActionListener(event -> openManageLoans());
        loansMenu.add(createLoanItem);
        loansMenu.add(manageLoansItem);

        JMenu reportsMenu = new JMenu("Relatórios");
        statisticsItem.setEnabled(false);
        statisticsItem.addActionListener(event -> openStatistics());
        reportsMenu.add(statisticsItem);
        prepareReportItem.setEnabled(false);
        prepareReportItem.addActionListener(event -> openReportSelection());
        reportsMenu.add(prepareReportItem);

        JMenu databaseMenu = new JMenu("Banco de dados");
        JMenuItem selectDatabase = new JMenuItem("Selecionar banco MDB…");
        selectDatabase.addActionListener(event -> chooseDatabase());
        databaseMenu.add(selectDatabase);

        menuBar.add(loansMenu);
        menuBar.add(reportsMenu);
        menuBar.add(databaseMenu);
        return menuBar;
    }

    private void openCreateLoan() {
        if (databasePath != null) {
            new LoanCreateDialog(this, new LoanRepository(databasePath)).setVisible(true);
        }
    }

    private void openManageLoans() {
        if (databasePath != null) {
            new LoanManageDialog(this, new LoanRepository(databasePath)).setVisible(true);
        }
    }

    private void openStatistics() {
        if (databasePath != null) {
            new LoanStatisticsDialog(this, new LoanRepository(databasePath)).setVisible(true);
        }
    }

    private void loadSavedDatabase() {
        try {
            pathSettings.load().ifPresentOrElse(
                    this::validateDatabase,
                    () -> SwingUtilities.invokeLater(this::chooseDatabase));
        } catch (RuntimeException exception) {
            showDatabaseError("Não foi possível ler a configuração do banco deste usuário. "
                    + "Selecione novamente o arquivo MDB.");
        }
    }

    private void chooseDatabase() {
        if (validationRunning) {
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Selecionar o banco MDB existente");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Banco Microsoft Access (*.mdb)", "mdb"));
        pathSettings.load().ifPresent(path -> {
            Path parent = path.getParent();
            if (parent != null && Files.isDirectory(parent)) {
                chooser.setCurrentDirectory(parent.toFile());
            }
        });

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            validateDatabase(chooser.getSelectedFile().toPath());
        } else if (pathSettings.load().isEmpty()) {
            databaseStatus.setText("Selecione um MDB existente para continuar.");
        }
    }

    private void validateDatabase(Path candidate) {
        validationRunning = true;
        databasePath = null;
        setLoanNavigationEnabled(false);
        selectDatabaseButton.setEnabled(false);
        databaseStatus.setText("Validando a estrutura do banco MDB…");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws DatabaseValidationException {
                databaseValidator.validate(candidate);
                return null;
            }

            @Override
            protected void done() {
                validationRunning = false;
                selectDatabaseButton.setEnabled(true);
                try {
                    get();
                    pathSettings.save(candidate);
                    databasePath = candidate.toAbsolutePath().normalize();
                    setLoanNavigationEnabled(true);
                    databaseStatus.setText("MDB validado: " + candidate.getFileName());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showDatabaseError("A validação do banco foi interrompida.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    showDatabaseError(cause instanceof DatabaseValidationException
                            ? cause.getMessage()
                            : "Não foi possível validar o banco MDB selecionado.");
                } catch (BackingStoreException | RuntimeException exception) {
                    showDatabaseError("O MDB foi validado, mas não foi possível salvar o caminho para este usuário.");
                }
            }
        }.execute();
    }

    private void showDatabaseError(String message) {
        databaseStatus.setText("O banco MDB precisa ser selecionado e validado.");
        JOptionPane.showMessageDialog(this, message, "Banco MDB inválido", JOptionPane.ERROR_MESSAGE);
    }

    private void openReportSelection() {
        if (databasePath == null) {
            return;
        }
        Path database = databasePath;
        JdbcLoanReportRepository repository = new JdbcLoanReportRepository(
                () -> DriverManager.getConnection("jdbc:ucanaccess://" + database));
        new ReportSelectionDialog(this, repository).setVisible(true);
    }

    private void setLoanNavigationEnabled(boolean enabled) {
        createLoanItem.setEnabled(enabled);
        manageLoansItem.setEnabled(enabled);
        statisticsItem.setEnabled(enabled);
        prepareReportItem.setEnabled(enabled);
    }
}
