package progetto.controller;

import javax.swing.Timer;

import progetto.model.Battle;
import progetto.model.CastleGate;
import progetto.model.Castle;
import progetto.model.Enemy;
import progetto.model.GameWorld;
import progetto.model.Player;
import progetto.model.Shop;
import progetto.view.AudioPlayer;
import progetto.view.CastlePanel;
import progetto.view.FightPanel;
import progetto.view.GameFrame;
import progetto.view.GameOverPanel;
import progetto.view.GameWonPanel;
import progetto.view.MapPanel;
import progetto.view.MenuPanel;
import progetto.view.MenuStartPanel;
import progetto.view.ShopPanel;

/**
 * CONTROLLER: il cuore del gioco.
 * Legge l'input, chiede al model di aggiornarsi e decide quale schermata mostrare alla view.
 */
public class GameController {

    /** Casella di partenza del giocatore (si moltiplica per la dimensione delle caselle). */
    public static final int SPAWN_TILE_X = 24;
    public static final int SPAWN_TILE_Y = 29;

    private static final int TICK_MS = 16; // ciclo di gioco a ~60 FPS

    private final GameFrame frame;
    private final KeyHandler keys;
    private final GameWorld world;
    private final Player player;
    private final MapPanel mapPanel;
    private final AudioPlayer audio = new AudioPlayer();
    private final Castle castle;
    private final CastlePanel castlePanel;
    private final MenuStartPanel menuStartPanel;

    private boolean onMap = false;

    public GameController(GameFrame frame, KeyHandler keys, GameWorld world, Player player, MapPanel mapPanel) {
        this.frame = frame;
        this.keys = keys;
        this.world = world;
        this.player = player;
        this.mapPanel = mapPanel;
        this.castle = new Castle(this.world.getTileSize(), player, 0, 0, null);
        this.castlePanel = new CastlePanel(this.keys, this.castle, this.player);
        this.menuStartPanel = new MenuStartPanel();
    }

    /** Mostra la mappa e fa partire il ciclo di gioco. */
    public void start() {
    	this.frame.showPanel(this.menuStartPanel);
    	this.menuStartPanel.setOnContinue(() -> this.onStartGame());
    	this.menuStartPanel.setOnExit(() -> System.exit(0));
        Timer timer = new Timer(TICK_MS, e -> update());
        timer.start();
    }

    private void update() {
        if (this.onMap) updateMap();
        this.frame.getContentPane().repaint();
    }

    // entro qui solo se sono nella mappa
    private void updateMap() {
        // controllo se è stato premuto un tasto per il movimento e agisco di conseguenza
        int dx = 0;
        int dy = 0;
        Object near;
        if (this.keys.upPressed) dy -= Player.SPEED;
        if (this.keys.downPressed) dy += Player.SPEED;
        if (this.keys.leftPressed) dx -= Player.SPEED;
        if (this.keys.rightPressed) dx += Player.SPEED;
        	
        // facciamo muovere il player
        if(this.frame.getContentPane() instanceof MapPanel) {// se siamo nel mondo
        	this.player.move(dx, dy, this.world);
            this.mapPanel.updateAnimation();
            this.world.update();
            near = this.world.findEnemyInRange(this.player);
        } else { // se siamo nel castello
        	this.player.move(dx, dy, this.castle);
            this.castlePanel.updateAnimation();
            near = this.castle.findEnemyInRange(this.player);
        }
        //onGameWon();
        if(this.frame.getContentPane() instanceof MapPanel && this.world.getGate().isOpen()) {
        	this.mapPanel.setCastleHint(true);
        }
        
        // premere esc per mettere in pausa
        if(this.keys.escPressed && this.frame.getContentPane() instanceof MapPanel) {
        	this.keys.escPressed = false;
        	onMenu();
        }
        
        // se c'è un oggetto a portata, la view mostra il suggerimento e con E si interagisce
        this.mapPanel.setFightHint(near != null);
        if(near == null) return;
        
        if (this.keys.ePressed && near instanceof Enemy) {
            this.keys.ePressed = false;
            startBattle((Enemy)near);
        } else if(this.keys.ePressed && near instanceof Shop) {
        	this.keys.ePressed = false;
            openShop((Shop)near);
        } else if(this.keys.ePressed && near instanceof CastleGate && ((CastleGate)near).isOpen()) {
        	this.keys.ePressed = false;
        	enterCastle((CastleGate)near);
        }
        
    }
    private void enterCastle(CastleGate gate) {
    	this.player.move(-750, 200, this.world);
    	this.frame.showPanel(this.castlePanel);
    }

    private void openShop(Shop shop) {
    	this.onMap = false;
    	ShopPanel shopPanel = new ShopPanel ();
    	new ShopController(shopPanel, this.player, shop, this::onExitShop);
    	
        this.audio.play("Shop");
    	this.frame.showPanel(shopPanel);
    }
    
    private void startBattle(Enemy enemy) {
    	this.onMap = false;
    	 if(enemy.getId() != 4) this.world.removeEnemy(enemy);

    	 Battle battle = new Battle(this.player, enemy);
    	 FightPanel fightPanel = new FightPanel(battle);
    	 new BattleController(battle, fightPanel, this::onBattleWon, this::onBattleLost, this::onGameWon);

    	 this.audio.play("Normal_fight");
    	 this.frame.showPanel(fightPanel);
    }
    private void onStartGame() {
    	this.onMap = true;
   	 	this.frame.showPanel(this.mapPanel);
   	 	
    }
    private void onExitShop() {
    	 this.onMap = true;
    	 this.frame.showPanel(this.mapPanel);
    	 this.audio.stop();
    }

	private void onMenu() {
    	 this.onMap = false;
    	 MenuPanel menuPanel = new MenuPanel();
    	 menuPanel.setOnContinue(() -> this.continueGame());
    	 menuPanel.setOnExit(() -> System.exit(0));
    	 this.frame.showPanel(menuPanel);
    }
    private void continueGame() {
    	 this.onMap = true;
    	 this.frame.showPanel(this.mapPanel);
    }
    private void onGameWon() {
    	this.onMap = false;
    	this.audio.stop();
    	
    	GameWonPanel gameWonPanel = new GameWonPanel();
    	gameWonPanel.setOnExit(() -> System.exit(0));
    	this.frame.showPanel(gameWonPanel);
    }
     // vittoria: ferma la musica e torna alla mappa
    private void onBattleWon() {
    	 this.audio.stop();
    	 this.onMap = true;
    	 
    	 this.frame.showPanel(this.mapPanel);
    }

     // sconfitta: ferma la musica e passa alla schermata di game over
    private void onBattleLost() {
    	this.audio.stop();
    	GameOverPanel gameOverPanel = new GameOverPanel();
    	gameOverPanel.setOnRetry(this::retry);
    	gameOverPanel.setOnExit(() -> System.exit(0));
    	this.frame.showPanel(gameOverPanel);
    }

     // "Riprova": il mondo e il giocatore ripartono da capo
     private void retry() {
    	 this.world.reset();
    	 this.player.respawn(SPAWN_TILE_X * this.world.getTileSize(), SPAWN_TILE_Y * this.world.getTileSize());
    	 this.onMap = true;
    	 this.frame.showPanel(this.mapPanel);
     }
}
