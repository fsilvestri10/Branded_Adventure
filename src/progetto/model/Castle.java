package progetto.model;

import java.util.ArrayList;

// modello del castello dove si trova il boss finale
public class Castle extends Map{
	private static final int COLUMNS = 20;
    private static final int ROWS = 16;

    public Castle(int tileSize, Player player, int mapX, int mapY, ArrayList<WorldObject> objectHitbox) {
    	super(tileSize, player, COLUMNS, ROWS);
    	this.generateMap();
    }
    
    protected void generateMap() {
    	for (int i = 0; i < COLUMNS; i++) {
            for (int j = 0; j < ROWS; j++) {
                if ((j == 0) || (j == ROWS-1) || (i == 0) || (i == COLUMNS-1)) {
                    map[i][j] = 1;
                    this.objectHitbox.add(new Wall(i * this.tileSize, j * this.tileSize, this.tileSize, this.tileSize));
                } else {
                    map[i][j] = 0;
                }
            }
        }
    	this.putObject(5, new Enemy(4, "King Boss", 100, 5, 9 * this.tileSize, 4*this.tileSize, this.tileSize*2, this.tileSize*2));
    }
    public Enemy getFinalBoss() {
    	for(WorldObject o : this.objectHitbox) if(o instanceof Enemy ) return (Enemy)o;
    	return null;
    }
}
