package progetto.model;

/*
	MODEL: lo stato complessivo della partita.
	contiene giocatore, mondo e castello e sa dove si trova il giocatore,
	così il controller non deve dedurlo dalla schermata mostrata.
*/
public class Game {

    // dove si trova il giocatore
    public enum Location {
        WORLD,
        CASTLE
    }

    // casella di partenza del giocatore nel mondo
    public static final int SPAWN_TILE_X = 24;
    public static final int SPAWN_TILE_Y = 29;

    private final Player player;
    private final GameWorld world;
    private final Castle castle;
    private Location location = Location.WORLD;

    public Game(int tileSize) {
        this.player = new Player("ez", Balance.PLAYER_START_LEVEL, SPAWN_TILE_X * tileSize, SPAWN_TILE_Y * tileSize, tileSize, tileSize);
        this.world = new GameWorld(tileSize, this.player);
        this.castle = new Castle(tileSize, this.player);
    }

    // mappa in cui si trova il giocatore
    public Map getCurrentMap() {
        return this.location == Location.WORLD ? this.world : this.castle;
    }

    // un aggiornamento del gioco: il giocatore si muove e, nel mondo, si muovono anche i nemici
    public void update(int dx, int dy) {
        this.player.move(dx, dy, this.getCurrentMap());
        if (this.location == Location.WORLD) this.world.update();
    }

    // oggetto con cui il giocatore può interagire in questo momento, oppure null
    public Interactable findInteractable() {
        return this.getCurrentMap().findInteractable(this.player);
    }

    // entra nel castello se il cancello è aperto; ritorna true se è entrato
    public boolean enterCastle() {
        if (this.location != Location.WORLD || !this.world.getGate().isOpen()) return false;
        this.player.placeAt(this.castle.getEntranceX(), this.castle.getEntranceY());
        this.location = Location.CASTLE;
        return true;
    }

    // un nemico del mondo è stato sconfitto: viene rimosso e i nemici normali vengono ricreati
    public void enemyDefeated(Enemy enemy) {
        if (!this.world.getObjects().contains(enemy)) return;
        this.world.removeEnemy(enemy);
        this.world.respawnEnemies();
    }

    // dopo un game over il giocatore riparte dal punto iniziale del mondo
    public void respawnPlayer() {
        int tileSize = this.world.getTileSize();
        this.player.respawn(SPAWN_TILE_X * tileSize, SPAWN_TILE_Y * tileSize);
        this.location = Location.WORLD;
    }

    public Location getLocation() {
        return this.location;
    }

    public boolean isGateOpen() {
        return this.world.getGate().isOpen();
    }

    public Player getPlayer() {
        return this.player;
    }

    public GameWorld getWorld() {
        return this.world;
    }

    public Castle getCastle() {
        return this.castle;
    }
}
