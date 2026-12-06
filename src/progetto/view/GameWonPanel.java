package progetto.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JButton;
import javax.swing.JPanel;

public class GameWonPanel extends JPanel{
	private static final long serialVersionUID = 1L;

    private JButton exitButton = new JButton("Esci");

    private Runnable onExit;

    public GameWonPanel() {
        
        // i pulsanti vengono posizionati a mano in paintComponent
        this.setLayout(null);

        styleButton(exitButton);
        exitButton.addActionListener(e -> {
            if (this.onExit != null) this.onExit.run();
        });
        this.add(exitButton);
    }

    public void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.drawImage(Assets.GAME_WON_BACKGROUND, 0, 0, getWidth(), getHeight(), null);
        exitButton.setBounds(400, 350, 200, 100);

        g2.drawImage(Assets.ANCIENT_SCROLL, 400, 345, 200, 100, null);
        //Font font = new Font("Impact", Font.BOLD, 60);
        g2.setFont(Assets.PIXEL_FONT.deriveFont(60f));
        String victoryMessage = "Hai vinto!";
        g2.setColor(Color.WHITE);
        g2.drawString(victoryMessage, (getWidth() - g2.getFontMetrics().stringWidth(victoryMessage)) / 2, getHeight() / 3 + getHeight() / 10);
        String credits1 = "Realizzato da:";
        String credits2 = "Menghi Mattia";
        String credits3 = "Silvestri Francesco";
        g2.setFont(Assets.PIXEL_FONT.deriveFont(20f));
        g2.drawString(credits1, (getWidth() - g2.getFontMetrics().stringWidth(credits1)), 710);
        g2.drawString(credits2, (getWidth() - g2.getFontMetrics().stringWidth(credits2)), 730);
        g2.drawString(credits3, (getWidth() - g2.getFontMetrics().stringWidth(credits3)), 750);
    }

    private void styleButton(JButton button) {
        //button.setBackground(Color.GRAY);
    	button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFont(Assets.PIXEL_FONT.deriveFont(40f));
    }
}
