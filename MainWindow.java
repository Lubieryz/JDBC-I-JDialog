package serwis;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;


public class MainWindow extends JFrame {

    private final ZgloszeniaTableModel modelTabeli;
    private final JTable tabela;
    private final JLabel etykietaLicznik;

    public MainWindow() {
        super("System Rejestracji Usterek w Serwisie");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 400));


        modelTabeli = new ZgloszeniaTableModel();
        tabela = new JTable(modelTabeli);
        tabela.setRowHeight(26);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabela.setShowGrid(true);
        tabela.setGridColor(new Color(220, 220, 220));
        tabela.setSelectionBackground(new Color(173, 216, 230));


        setKolumnaSzerokosc(0, 50,  50,  60);
        setKolumnaSzerokosc(1, 180, 300, 400);
        setKolumnaSzerokosc(2, 150, 170, 200);


        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);


        DefaultTableCellRenderer kosztRenderer = new DefaultTableCellRenderer() {
            private final DecimalFormat fmt = new DecimalFormat(
                    "#,##0.00 zł", new DecimalFormatSymbols(new Locale("pl", "PL")));
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Double d ? fmt.format(d) : "");
            }
        };
        kosztRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tabela.getColumnModel().getColumn(2).setCellRenderer(kosztRenderer);


        JLabel tytul = new JLabel("Zgłoszenia usterek");
        tytul.setFont(new Font("SansSerif", Font.BOLD, 18));
        tytul.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 0));

        etykietaLicznik = new JLabel();
        etykietaLicznik.setFont(new Font("SansSerif", Font.PLAIN, 12));
        etykietaLicznik.setForeground(new Color(100, 100, 100));
        etykietaLicznik.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 0));


        JButton btnDodaj = new JButton("+ Dodaj nowe zgłoszenie");
        btnDodaj.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnDodaj.setFocusPainted(false);
        btnDodaj.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDodaj.setPreferredSize(new Dimension(220, 36));
        btnDodaj.addActionListener(e -> otworzDialog());

        JPanel panelDolny = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        panelDolny.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));
        panelDolny.add(btnDodaj);


        JPanel panelGorny = new JPanel();
        panelGorny.setLayout(new BoxLayout(panelGorny, BoxLayout.Y_AXIS));
        panelGorny.add(tytul);
        panelGorny.add(etykietaLicznik);

        setLayout(new BorderLayout());
        add(panelGorny, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(panelDolny, BorderLayout.SOUTH);


        odswiez();

        pack();
        setSize(680, 460);
        setLocationRelativeTo(null);
    }

    private void otworzDialog() {
        RepairDialog dialog = new RepairDialog(this);
        dialog.setVisible(true);

        if (dialog.czyZatwierdzone()) {
            odswiez();
        }
    }


    private void odswiez() {
        modelTabeli.odswiez();
        int n = modelTabeli.getRowCount();
        etykietaLicznik.setText("Łącznie zgłoszeń: " + n);
    }

    private void setKolumnaSzerokosc(int idx, int min, int pref, int max) {
        TableColumn col = tabela.getColumnModel().getColumn(idx);
        col.setMinWidth(min);
        col.setPreferredWidth(pref);
        col.setMaxWidth(max);
    }


    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseManager.inicjalizuj();
                new MainWindow().setVisible(true);
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(null,
                        "Nie można uruchomić aplikacji:\n" + e.getMessage(),
                        "Błąd krytyczny", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
