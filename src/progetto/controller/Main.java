package progetto.controller;

import java.awt.EventQueue;

import progetto.model.Game;
import progetto.view.CastlePanel;
import progetto.view.GameFrame;
import progetto.view.MapPanel;

// Punto di avvio: crea model, view e controller e li collega.
public class Main {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                int tileSize = 50;

                // MODEL
                Game game = new Game(tileSize);

                // VIEW
                GameFrame frame = new GameFrame();
                MapPanel mapPanel = new MapPanel(game.getWorld(), game.getPlayer());
                CastlePanel castlePanel = new CastlePanel(game.getCastle(), game.getPlayer());

                // CONTROLLER (anche l'input da tastiera)
                KeyHandler keys = new KeyHandler();
                GameController controller = new GameController(frame, keys, game, mapPanel, castlePanel);

                frame.setResizable(false);
                frame.setVisible(true);
                controller.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
