package progetto.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

import progetto.model.Castle;
import progetto.model.CastleGate;
import progetto.model.Player;
import progetto.model.Wall;
import progetto.model.WorldObject;

public class CastlePanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private Player player;
	private Castle castle;
	private final Sprite playerSprite = new Sprite(Assets.PLAYER_SHEET);
	private boolean fightHint = false;
	
	public CastlePanel(Castle castle, Player player) {
        // permette al pannello di ricevere l'input da tastiera (il listener lo collega il controller)
        this.setFocusable(true);
        this.castle = castle;
        this.player = player;
    }
	
	// mostra o nasconde la scritta "E per interagire"
	public void setFightHint(boolean fightHint) {
		this.fightHint = fightHint;
	}

	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        drawTiles(g2);
        int cx = this.player.getX();
        int cy = this.player.getY();
        
        g2.drawImage(Assets.THRONE, this.castle.getFinalBoss().getX()-25, this.castle.getFinalBoss().getY()-25, this.castle.getFinalBoss().getWidth()+50, this.castle.getFinalBoss().getHeight()+50, null);
        // disegno gli oggetti
        for (WorldObject object : this.castle.getObjects()) {
            drawObject(g2, object);
        }
        drawPlayer(g2, cx, cy);
        drawHud(g2, cx, cy);
        drawBoss(g2);
	}
	
	private void drawBoss(Graphics2D g2) {
		g2.drawImage(Assets.FINAL_BOSS.getSubimage(96, 0, 96, 96), this.castle.getFinalBoss().getX(), this.castle.getFinalBoss().getY(), this.castle.getFinalBoss().getWidth(), this.castle.getFinalBoss().getHeight(), null);
	}
	// disegno della mappa
    private void drawTiles(Graphics2D g2) {
        int tileSize = this.castle.getTileSize();
        for (int x = 0; x < this.castle.getColumns(); x++) {
            for (int y = 0; y < this.castle.getRows(); y++) {
                //if (this.world.isGrassTile(x, y)) g2.drawImage(Assets.GRASS_TILE, screenX, screenY, tileSize, tileSize, null);
            	g2.drawImage(Assets.CASTLE_FLOOR, x * tileSize, y * tileSize, tileSize, tileSize, null);
            }
        }
    }
    private void drawPlayer(Graphics2D g2, int cx, int cy) {
    	// disegno il player
        BufferedImage frame = this.playerSprite.getCurrentSprite(this.player.getDirection());
        if (frame != null) g2.drawImage(frame, cx, cy, this.player.getWidth(), this.player.getHeight(), null);

        if (this.fightHint) {
            Color previous = g2.getColor();
            g2.setColor(Color.WHITE); // il pavimento del castello è scuro
            g2.setFont(new Font("Britannic Bold", Font.BOLD, 15));
            g2.drawString("E per interagire", cx - 25, cy + 60);
            g2.setColor(previous);
        }

        g2.setFont(new Font("Britannic Bold", Font.BOLD, 15));
        g2.drawString("[ LV. " + this.player.getLevel() + " ]", cx - 3, cy - 7);
    }
	private void drawObject(Graphics2D g2, WorldObject o) {
        
        // disegno gli oggetti nella mappa
        if (o instanceof Wall) {
        	if (o.getX() == 0 || o.getX() == 50 * 49)
        		g2.drawImage(Assets.CASTLE_INSIDE_WALL,  o.getX(), o.getY(), o.getWidth(), o.getHeight(), null);
        	else if (o.getY() == 50 * 49)
        		g2.drawImage(Assets.CASTLE_INSIDE_WALL,  o.getX(), o.getY(), o.getWidth() + 40, o.getHeight(), null);
        	else
        		g2.drawImage(Assets.CASTLE_INSIDE_WALL,  o.getX(), o.getY(), o.getWidth(), o.getHeight(), null);
    		
        } else if(o instanceof CastleGate) {
        	g2.drawImage(Assets.CASTLE_GATE_SHADOW,  o.getX(), o.getY(), o.getWidth(), o.getHeight() + 12, null);
        }
    }
	// aggiorna animazione di movimento del player
    public void updateAnimation() {
        this.playerSprite.update(this.player.isMoving());
    }
    // disegna hud del player
    private void drawHud(Graphics2D g2, int cx, int cy) {
        g2.setColor(new Color(0, 0, 0, 128));
        g2.fillRect(0, 600, 200, 200);
        g2.setColor(Color.YELLOW);
        g2.setFont(Assets.PIXEL_FONT.deriveFont(48f));
        g2.drawImage(Assets.GOLD, 0, 730, 30, 30, null);
        g2.drawString("Gold: " + this.player.getGold(), 30, 755);
        g2.drawString("Equipment: ", 0, 640);
        
        // ARMA
        g2.drawImage(Assets.itemImage(this.player.getEquipment(0)), 0, 655, 30, 30, null);
        g2.drawString(this.player.getEquipment(0).getName(), 30, 680);
        
        // ARMATURA
        g2.drawImage(Assets.itemImage(this.player.getEquipment(1)), 0, 695, 30, 30, null);        g2.drawString(this.player.getEquipment(1).getName(), 30, 720);
    }
}
