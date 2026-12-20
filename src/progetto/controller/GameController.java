package progetto.controller;

import javax.swing.Timer;

import progetto.model.Battle;
import progetto.model.CastleGate;
import progetto.model.Enemy;
import progetto.model.Game;
import progetto.model.Interactable;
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

/*
	CONTROLLER: il gioco principale.
	legge l'input, chiede al model di aggiornarsi e decide quale schermata mostrare alla view.
	lo stato della partita (dove si trova il giocatore, cosa ha vicino) viene sempre letto dal model.
*/
public class GameController {

    private static final int TICK_MS = 16; // ciclo di gioco a ~60 FPS

    private final GameFrame frame;
    private final KeyHandler keys;
    private final Game game;
    private final MapPanel mapPanel;
    private final CastlePanel castlePanel;
    private final AudioPlayer audio = new AudioPlayer();
    private final MenuStartPanel menuStartPanel;

    // true quando il giocatore si muove nel mondo o nel castello (non in menù, negozio o battaglia)
    private boolean exploring = false;

    public GameController(GameFrame frame, KeyHandler keys, Game game, MapPanel mapPanel, CastlePanel castlePanel) {
        this.frame = frame;
        this.keys = keys;
        this.game = game;
        this.mapPanel = mapPanel;
        this.castlePanel = castlePanel;
        this.menuStartPanel = new MenuStartPanel();

        // è il controller a collegare la tastiera alle schermate in cui ci si muove
        this.mapPanel.addKeyListener(this.keys);
        this.castlePanel.addKeyListener(this.keys);
    }

    // mostra il menù iniziale e fa partire il ciclo di gioco.
    public void start() {
    	this.frame.showPanel(this.menuStartPanel);
    	this.menuStartPanel.setOnContinue(() -> this.onStartGame());
    	this.menuStartPanel.setOnExit(() -> System.exit(0));
        Timer timer = new Timer(TICK_MS, e -> update());
        timer.start();
    }

    private void update() {
        if (this.exploring) updateExploring();
        this.frame.getContentPane().repaint();
    }

    // entro qui solo se il giocatore si sta muovendo nel mondo o nel castello
    private void updateExploring() {
        // controllo se è stato premuto un tasto per il movimento e agisco di conseguenza
        int dx = 0;
        int dy = 0;
        if (this.keys.isUpPressed()) dy -= Player.SPEED;
        if (this.keys.isDownPressed()) dy += Player.SPEED;
        if (this.keys.isLeftPressed()) dx -= Player.SPEED;
        if (this.keys.isRightPressed()) dx += Player.SPEED;

        // il model muove giocatore e nemici, la view aggiorna le animazioni
        this.game.update(dx, dy);
        boolean inWorld = this.game.getLocation() == Game.Location.WORLD;
        if (inWorld) this.mapPanel.updateAnimation();
        else this.castlePanel.updateAnimation();

        Interactable near = this.game.findInteractable();
        this.mapPanel.setCastleHint(inWorld && this.game.isGateOpen());
        this.mapPanel.setFightHint(inWorld && near != null);
        this.castlePanel.setFightHint(!inWorld && near != null);

        // premere esc nel mondo per mettere in pausa
        if (this.keys.consumeEsc() && inWorld) {
        	onMenu();
        	return;
        }

        // se c'è un oggetto a portata, con E si interagisce
        if (near == null || !this.keys.isEPressed()) return;

        if (near instanceof Enemy) {
            this.keys.consumeE();
            startBattle((Enemy) near);
        } else if (near instanceof Shop) {
            this.keys.consumeE();
            openShop((Shop) near);
        } else if (near instanceof CastleGate && this.game.enterCastle()) {
            this.keys.consumeE();
            this.frame.showPanel(this.castlePanel);
        }
    }

    private void openShop(Shop shop) {
    	this.exploring = false;
    	ShopPanel shopPanel = new ShopPanel();
    	new ShopController(shopPanel, this.game.getPlayer(), shop, this::onExitShop);

        this.audio.play("Shop");
    	this.frame.showPanel(shopPanel);
    }

    private void startBattle(Enemy enemy) {
    	this.exploring = false;

    	Battle battle = new Battle(this.game.getPlayer(), enemy);
    	FightPanel fightPanel = new FightPanel(battle);
    	new BattleController(battle, fightPanel, this::onBattleWon, this::onBattleLost, this::onGameWon);

    	this.audio.play("Normal_fight");
    	this.frame.showPanel(fightPanel);
    }

    // torna alla schermata del luogo in cui si trova il giocatore (mondo o castello)
    private void showCurrentLocation() {
    	this.exploring = true;
    	// i tasti rilasciati in altre schermate non sono arrivati al KeyHandler: riparto da zero
    	this.keys.reset();
    	if (this.game.getLocation() == Game.Location.WORLD) this.frame.showPanel(this.mapPanel);
    	else this.frame.showPanel(this.castlePanel);
    }

    private void onStartGame() {
    	showCurrentLocation();
    }

    private void onExitShop() {
    	this.audio.stop();
    	showCurrentLocation();
    }

	private void onMenu() {
    	this.exploring = false;
    	MenuPanel menuPanel = new MenuPanel();
    	menuPanel.setOnContinue(() -> this.continueGame());
    	menuPanel.setOnExit(() -> System.exit(0));
    	this.frame.showPanel(menuPanel);
    }

    private void continueGame() {
    	showCurrentLocation();
    }

    private void onGameWon() {
    	this.exploring = false;
    	this.audio.stop();

    	GameWonPanel gameWonPanel = new GameWonPanel();
    	gameWonPanel.setOnExit(() -> System.exit(0));
    	this.frame.showPanel(gameWonPanel);
    }

    // vittoria: ferma la musica, il model rimuove il nemico sconfitto e si torna a esplorare
    private void onBattleWon(Enemy enemy) {
    	this.audio.stop();
    	this.game.enemyDefeated(enemy);
    	showCurrentLocation();
    }

    // sconfitta: ferma la musica e passa alla schermata di game over
    private void onBattleLost() {
    	this.audio.stop();
    	GameOverPanel gameOverPanel = new GameOverPanel();
    	gameOverPanel.setOnRetry(this::retry);
    	gameOverPanel.setOnExit(() -> System.exit(0));
    	this.frame.showPanel(gameOverPanel);
    }

    // "Riprova": il giocatore riparte dal punto iniziale del mondo
    private void retry() {
    	this.game.respawnPlayer();
    	showCurrentLocation();
    }
}
