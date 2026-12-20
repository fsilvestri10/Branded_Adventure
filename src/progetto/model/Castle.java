package progetto.model;

// modello del castello dove si trova il boss finale
public class Castle extends Map{
	private static final int COLUMNS = 20;
    private static final int ROWS = 16;
    
    // casella in cui compare il giocatore quando entra nel castello (in basso, al centro)
    private static final int ENTRANCE_TILE_X = 9;
    private static final int ENTRANCE_TILE_Y = 14;

    public Castle(int tileSize, Player player) {
    	super(tileSize, player, COLUMNS, ROWS);
    	this.generateMap();
    }
    
    protected void generateMap() {
    	for (int i = 0; i < COLUMNS; i++) {
            for (int j = 0; j < ROWS; j++) {
                if ((j == 0) || (j == ROWS-1) || (i == 0) || (i == COLUMNS-1)) {
                    map[i][j] = TILE_WALL;
                    this.objectHitbox.add(new Wall(i * this.tileSize, j * this.tileSize, this.tileSize, this.tileSize));
                } else {
                    map[i][j] = TILE_GRASS;
                }
            }
        }
    	this.putObject(TILE_BOSS, new Enemy(Enemy.FINAL_BOSS_ID, "King Boss", Balance.FINAL_BOSS_LEVEL, 9 * this.tileSize, 4*this.tileSize, this.tileSize*2, this.tileSize*2));
    }
    public Enemy getFinalBoss() {
    	for(WorldObject o : this.objectHitbox) if(o instanceof Enemy ) return (Enemy)o;
    	return null;
    }
    public int getEntranceX() {
    	return ENTRANCE_TILE_X * this.tileSize;
    }
    public int getEntranceY() {
    	return ENTRANCE_TILE_Y * this.tileSize;
    }
}
