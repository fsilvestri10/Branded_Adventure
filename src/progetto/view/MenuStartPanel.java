package progetto.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JButton;
import javax.swing.JPanel;

public class MenuStartPanel extends JPanel{
	private static final long serialVersionUID = 1L;

	private JButton continueButton = new JButton("Inizia");
	private JButton exitButton = new JButton("Esci");

    private Runnable onExit;
    private Runnable onContinue;

    public MenuStartPanel() {
        
    	this.setBackground(new Color(0,0,0,128));
        // i pulsanti vengono posizionati a mano in paintComponent
        this.setLayout(null);

        styleButton(continueButton);
        continueButton.addActionListener(e -> {
            if (this.onContinue != null) this.onContinue.run();
        });
        this.add(continueButton);
        
        styleButton(exitButton);
        exitButton.addActionListener(e -> {
            if (this.onExit != null) this.onExit.run();
        });
        this.add(exitButton);
    }

    public void setOnContinue(Runnable onContinue) {
        this.onContinue = onContinue;
    }
    public void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        //background
        g2.drawImage(Assets.MENU_BACKGROUND, 0, 0, getWidth(), getHeight(), null);
        //scritta di vittoria
        g2.drawImage(Assets.LOGO, 250, 100, 500, 200, null);
        //bottone per entrare
        continueButton.setBounds(400, 350, 200, 100);
        g2.drawImage(Assets.ANCIENT_SCROLL, 400, 345, 200, 100, null);
        //bottone per uscire
        exitButton.setBounds(400, 450, 200, 100);
        g2.drawImage(Assets.ANCIENT_SCROLL, 400, 445, 200, 100, null);
        
        //crediti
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
