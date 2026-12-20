package progetto.model;

import java.util.ArrayList;

// classe astratta in comune per la mappa del mondo e il castello
public abstract class Map {

    // tipi di casella salvati nella matrice map
    public static final int TILE_GRASS = 0;
    public static final int TILE_WALL = 1;
    public static final int TILE_TREE = 2;
    public static final int TILE_ENEMY = 3;
    public static final int TILE_BUSH = 4;
    public static final int TILE_BOSS = 5;
    public static final int TILE_SHOP = 6;
    public static final int TILE_PATH = 7;        // anche la casella del cancello del castello
    public static final int TILE_FENCE = 8;       // anche la casella del cancello aperto
    public static final int TILE_SHOP_AREA = 9;

	protected int tileSize;
    protected int[][] map;
    protected Player player;
    protected ArrayList<WorldObject> objectHitbox;
    private int columns, rows;
    
    public Map(int tileSize, Player player, int mapX, int mapY) {
    	this.tileSize = tileSize;
    	this.player = player;
    	this.map = new int[mapX][mapY];
    	this.objectHitbox = new ArrayList<>();
    	this.columns = mapX;
    	this.rows = mapY;
    }
	
	protected abstract void generateMap();
	
	// funzione usata per mettere tutti gli oggetti
    protected boolean putObject(int objectNum, WorldObject object) {
        if (this.map[object.getX() / this.tileSize][object.getY() / this.tileSize] == TILE_GRASS || object instanceof Shop) {
            this.map[object.getX() / this.tileSize][object.getY() / this.tileSize] = objectNum;
            this.objectHitbox.add(object);
            return true;
        } else {
            return false;
        }
    }
    // true se nel rettangolo c'è un ostacolo
    public boolean isBlocked(Box area, Character self) {
        for (WorldObject object : this.objectHitbox) {
            if (object == self) continue;
            if ((object instanceof Enemy || object instanceof Tree || object instanceof Wall || object instanceof Shop || object instanceof Fence) && area.intersects(object.getHitbox())) return true;
        }
        return false;
    }

    // ritorna l'oggetto (nemico, negozio o cancello) con cui il giocatore può interagire, oppure null
    public Interactable findInteractable(Player player) {
        Interactable found = null;
        for (WorldObject object : this.objectHitbox) {
            if (object instanceof Interactable && ((Interactable) object).getInteractRange().intersects(player.getHitbox())) {
                found = (Interactable) object;
            }
        }
        return found;
    }
    public ArrayList<WorldObject> getObjects() {
        return this.objectHitbox;
    }

    public int getTileSize() {
        return this.tileSize;
    }

    public int getColumns() {
        return this.columns;
    }

    public int getRows() {
        return this.rows;
    }
}
