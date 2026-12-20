package progetto.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JButton;
import javax.swing.JPanel;

public class MenuStartPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JButton continueButton = new JButton("Inizia");
    private JButton infoButton = new JButton("Info");
    private JButton exitButton = new JButton("Esci");
    private JButton backButton = new JButton("Indietro");

    private Runnable onExit;
    private Runnable onContinue;

    private boolean showInfo = false;

    public MenuStartPanel() {

        this.setBackground(new Color(0, 0, 0, 128));


        this.setLayout(null);

        // bottone Inizia
        styleButton(continueButton);
        continueButton.addActionListener(e -> {
            if (this.onContinue != null) this.onContinue.run();
        });
        this.add(continueButton);

        // bottone Info
        styleButton(infoButton);
        infoButton.addActionListener(e -> {
            showInfo = true;
            updateButtons();
            repaint();
        });
        this.add(infoButton);

        // bottone Esci
        styleButton(exitButton);
        exitButton.addActionListener(e -> {
            if (this.onExit != null) this.onExit.run();
        });
        this.add(exitButton);

        // bottone Indietro
        styleButton(backButton);
        backButton.setFont(Assets.PIXEL_FONT.deriveFont(30f));
        backButton.addActionListener(e -> {
            showInfo = false;
            updateButtons();
            repaint();
        });
        this.add(backButton);

        updateButtons();
    }

    public void setOnContinue(Runnable onContinue) {
        this.onContinue = onContinue;
    }

    public void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }

    // Mostra i pulsanti corretti in base alla schermata
    private void updateButtons() {
        continueButton.setVisible(!showInfo);
        infoButton.setVisible(!showInfo);
        exitButton.setVisible(!showInfo);
        backButton.setVisible(showInfo);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // background
        g2.drawImage(Assets.MENU_BACKGROUND, 0, 0, getWidth(), getHeight(), null);

        if (showInfo) {

            // titolo informazioni
            g2.setColor(Color.WHITE);
            g2.setFont(Assets.PIXEL_FONT.deriveFont(45f));

            String title = "INFORMAZIONI";
            drawCenteredString(g2, title, 150);

            // descrizione del gioco
            g2.setFont(Assets.PIXEL_FONT.deriveFont(22f));

    	    g2.drawImage(Assets.BIG_WOOD_SIGN, 290, 150, 400, 350, null);
            String description1 = "Benvenuto/a in Branded Adventure!";
            String description2 = "Esplora il mondo e affronta i nemici.";
            String description3 = "Sconfiggi i boss e completa";
            String description4 = "la tua avventura!";

            drawCenteredString(g2, description1, 300);
            drawCenteredString(g2, description2, 330);
            drawCenteredString(g2, description3, 360);
            drawCenteredString(g2, description4, 390);

            // pulsante Indietro
            backButton.setBounds(400, 550, 200, 100);
            g2.drawImage(Assets.ANCIENT_SCROLL, 400, 545, 200, 100, null);

        } else {

            // logo
            g2.drawImage(Assets.LOGO, 250, 100, 500, 200, null);

            // bottone Inizia
            continueButton.setBounds(400, 350, 200, 100);
            g2.drawImage(Assets.ANCIENT_SCROLL, 400, 345, 200, 100, null);

            // bottone Info
            infoButton.setBounds(400, 450, 200, 100);
            g2.drawImage(Assets.ANCIENT_SCROLL, 400, 445, 200, 100, null);

            // bottone Esci
            exitButton.setBounds(400, 550, 200, 100);
            g2.drawImage(Assets.ANCIENT_SCROLL, 400, 545, 200, 100, null);

            // crediti
            String credits1 = "Realizzato da:";
            String credits2 = "Menghi Mattia";
            String credits3 = "Silvestri Francesco";

            g2.setFont(Assets.PIXEL_FONT.deriveFont(20f));

            g2.drawString(credits1,
                    getWidth() - g2.getFontMetrics().stringWidth(credits1), 710);

            g2.drawString(credits2,
                    getWidth() - g2.getFontMetrics().stringWidth(credits2), 730);

            g2.drawString(credits3,
                    getWidth() - g2.getFontMetrics().stringWidth(credits3), 750);
        }
    }

    // centra il testo orizzontalmente
    private void drawCenteredString(Graphics2D g2, String text, int y) {
        int x = (getWidth() - g2.getFontMetrics().stringWidth(text)) / 2;
        g2.drawString(text, x, y);
    }

    private void styleButton(JButton button) {
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFont(Assets.PIXEL_FONT.deriveFont(40f));
    }
}