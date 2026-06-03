package serwis;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;


public class RepairDialog extends JDialog {

    private final JTextField poleSprzet;
    private final JTextField poleKoszt;
    private boolean zatwierdzone = false;

    public RepairDialog(Frame owner) {
        super(owner, "Nowe zgłoszenie usterki", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);


        poleSprzet = new JTextField(24);
        poleKoszt  = new JTextField(24);

        JLabel etykietaSprzet = new JLabel("Nazwa sprzętu:");
        JLabel etykietaKoszt  = new JLabel("Szacowany koszt naprawy (zł):");


        JButton btnZatwierdz = new JButton("Zatwierdź");
        JButton btnAnuluj    = new JButton("Anuluj");


        btnZatwierdz.setFocusPainted(false);
        btnZatwierdz.setFont(btnZatwierdz.getFont().deriveFont(Font.BOLD));

        btnAnuluj.setFocusPainted(false);


        btnZatwierdz.addActionListener(this::onZatwierdz);
        btnAnuluj.addActionListener(e -> dispose());

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );


        JPanel formularz = new JPanel(new GridBagLayout());
        formularz.setBorder(BorderFactory.createEmptyBorder(18, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formularz.add(etykietaSprzet, gbc);
        gbc.gridx = 1;
        formularz.add(poleSprzet, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formularz.add(etykietaKoszt, gbc);
        gbc.gridx = 1;
        formularz.add(poleKoszt, gbc);

        JPanel panelPrzyciskow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        panelPrzyciskow.add(btnAnuluj);
        panelPrzyciskow.add(btnZatwierdz);


        JSeparator sep = new JSeparator();

        setLayout(new BorderLayout());
        add(formularz, BorderLayout.CENTER);
        add(sep, BorderLayout.SOUTH);
        add(panelPrzyciskow, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
        poleSprzet.requestFocusInWindow();
    }


    private void onZatwierdz(ActionEvent e) {
        String sprzet = poleSprzet.getText().trim();
        String kosztTekst = poleKoszt.getText().trim().replace(',', '.');


        if (sprzet.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pole „Nazwa sprzętu nie może być puste.",
                    "Błąd walidacji", JOptionPane.WARNING_MESSAGE);
            poleSprzet.requestFocusInWindow();
            return;
        }


        double koszt;
        try {
            koszt = Double.parseDouble(kosztTekst);
            if (koszt < 0) throw new NumberFormatException("Ujemny koszt");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Pole Koszt naprawy musi zawierać nieujemną liczbę.\nPrzykład: 149.90",
                    "Błąd walidacji", JOptionPane.WARNING_MESSAGE);
            poleKoszt.requestFocusInWindow();
            poleKoszt.selectAll();
            return;
        }


        try {
            DatabaseManager.dodaj(sprzet, koszt);
            zatwierdzone = true;
            dispose();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Nie udało się zapisać zgłoszenia:\n" + ex.getMessage(),
                    "Błąd bazy danych", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean czyZatwierdzone() {
        return zatwierdzone;
    }
}
