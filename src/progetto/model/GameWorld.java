package progetto.model;

import java.util.Random;

 // il mondo di gioco (mappa, ostacoli, nemici)
public class GameWorld extends Map {

    private static final int COLUMNS = 50;
    private static final int ROWS = 50;

    private Random rnd = new Random();
    private int enemyId = 5;
    private static final int ENEMIES_PER_ZONE = 5;
    private static final int MAX_SPAWN_ATTEMPTS = 2000;
    // nemici massimi per zona
    private int enemyCountZone[]  = new int[4];
    
    private CastleGate gate = new CastleGate(24 * this.tileSize, 8 * this.tileSize, this.tileSize * 2, this.tileSize * 2);
    private int aliveBosses = 4;

    public GameWorld(int tileSize, Player player ) {
    	super(tileSize, player, COLUMNS, ROWS);
        for(int i = 0; i < 4; i++) this.enemyCountZone[i] = 0;
    	this.generateMap();
    }

    //se un nemico è stato sconfitto ne compare uno nuovo e muove i nemici
    public void update() {
    	for (WorldObject object : this.objectHitbox) {
            if (object instanceof Enemy && !((Enemy) object).isBoss()) {
            	((Enemy) object).update(this, this.player);
            }
        }
    	for(int i = 0; i < 4; i++) this.checkEnemy(i);
    }

    // riporta il mondo allo stato iniziale (usato dopo un game over)
    public void reset() {
        this.objectHitbox.clear();
        for(int i = 0; i < 4; i++) this.enemyCountZone[i] = 0;
        this.enemyId = 5;
        this.aliveBosses = 4;
        this.generateMap();
    }

    // genero la mappa
    protected void generateMap() {
        for (int i = 0; i < COLUMNS; i++) {
            for (int j = 0; j < ROWS; j++) {
                if (j == 49 || j == 9 || (i == 0 || i == 49) && j > 7) {
                	// muri
                    map[i][j] = TILE_WALL;
                    this.objectHitbox.add(new Wall(i * this.tileSize, j * this.tileSize, this.tileSize, this.tileSize));
                } else if  ((j > 9 && j < 50) && (i > 23 && i < 26) ||
                			j == 29 || j == 30 || (i == 12 || i == 13) && (j == 28 || j == 31) ||
                			(i == 37 || i == 38) && (j == 28 || j == 31)) {
                	// sentieri
                	map[i][j] = TILE_PATH;
            	} else  if ((j == 28 || j == 31) && (i != 12 && i != 13 && i != 37 && i != 38)) {
            		// staccionate
            		map[i][j] = TILE_FENCE;
            		this.objectHitbox.add(new Fence(i * this.tileSize, j * this.tileSize, this.tileSize, this.tileSize));
            	} else if(j > 19 && j < 24 && i > 19 && i < 23) {
            		map[i][j] = TILE_SHOP_AREA;
            	}else {
            		// erba
                    map[i][j] = TILE_GRASS;
                }
            }
        }

        // posiziono nemici, shop, gate,  alberi, cespugli
        this.putObject(TILE_BOSS, new Enemy(0, "Skeleton Boss", Balance.bossLevel(0), 12 * this.tileSize, 19 * this.tileSize, this.tileSize, this.tileSize));
        this.putObject(TILE_BOSS, new Enemy(1, "Knight Boss", Balance.bossLevel(1), 38 * this.tileSize, 19 * this.tileSize, this.tileSize, this.tileSize));
        this.putObject(TILE_BOSS, new Enemy(2, "Skeleton Boss", Balance.bossLevel(2), 38 * this.tileSize, 40 * this.tileSize, this.tileSize, this.tileSize));
        this.putObject(TILE_BOSS, new Enemy(3, "Skeleton Boss", Balance.bossLevel(3), 12 * this.tileSize, 40 * this.tileSize, this.tileSize, this.tileSize));
        
        this.putObject(TILE_SHOP, new Shop(20 * this.tileSize, 20 * this.tileSize, this.tileSize * 3, this.tileSize * 4));
        this.putObject(TILE_PATH, this.gate);
        
        for (int i = 0; i < 10; i++)
            if (!this.putObject(TILE_TREE, new Tree(this.rnd.nextInt(2, 48) * this.tileSize, this.rnd.nextInt(11, 48) * this.tileSize, this.tileSize, this.tileSize))) i--;
        for (int i = 0; i < 30; i++)
            if (!this.putObject(TILE_BUSH, new Bush(this.rnd.nextInt(2, 48) * this.tileSize + 10, this.rnd.nextInt(11, 48) * this.tileSize + 10, this.tileSize - 20, this.tileSize - 20))) i--;
        // controllo se ci sono abbastanza nemici
        for(int i = 0; i < 4; i++) this.checkEnemy(i);
    }
    
    public void respawnEnemies() {
        for (WorldObject o : this.objectHitbox) {
            if (o instanceof Enemy && !((Enemy) o).isBoss()) this.freeSpawnTile((Enemy) o);
        }
        this.objectHitbox.removeIf(o -> o instanceof Enemy && !((Enemy) o).isBoss());
        for (int i = 0; i < 4; i++) this.enemyCountZone[i] = 0;
        // al prossimo update() i nemici mancanti vengono ricreati da checkEnemy
    }
    // controllo quanti nemici ci sono nella zona i, se ne mancano ne aggiungo di nuovi
    private void checkEnemy(int i) {
        int attempts = 0;
        // il limite di tentativi evita un ciclo infinito se la zona non ha più caselle libere
        while (this.enemyCountZone[i] < ENEMIES_PER_ZONE && attempts < MAX_SPAWN_ATTEMPTS) {
            attempts++;
            if (this.trySpawnEnemy(i)) {
                this.enemyCountZone[i]++;
                this.enemyId++;
            }
        }
    }

    // prova a creare un nemico normale in una casella casuale della zona; false se la casella non va bene
    private boolean trySpawnEnemy(int zone) {
        int tileX = (zone >= 2 ? 30 : 0) + this.rnd.nextInt(0, 20);
        int tileY = (zone % 2 == 0 ? 10 : 30) + this.rnd.nextInt(0, 20);
        Enemy enemy = new Enemy(this.enemyId, "Skeleton", this.randomEnemyLevel(), tileX * this.tileSize, tileY * this.tileSize, this.tileSize, this.tileSize);
        // non faccio comparire il nemico addosso al giocatore (né troppo vicino)
        int margin = this.tileSize;
        Box safeArea = new Box(this.player.getX() - margin, this.player.getY() - margin,
                this.player.getWidth() + 2 * margin, this.player.getHeight() + 2 * margin);
        if (enemy.getHitbox().intersects(safeArea)) return false;
        return this.putObject(TILE_ENEMY, enemy);
    }

    // la casella di nascita di un nemico rimosso torna libera (altrimenti le zone si riempiono)
    private void freeSpawnTile(Enemy enemy) {
        int x = enemy.getSpawnX() / this.tileSize;
        int y = enemy.getSpawnY() / this.tileSize;
        if (this.map[x][y] == TILE_ENEMY) this.map[x][y] = TILE_GRASS;
    }

    // i nemici normali hanno un livello vicino a quello del giocatore (da -1 a +1)
    private int randomEnemyLevel() {
        return Math.max(1, this.player.getLevel() + this.rnd.nextInt(-1, 2));
    }

    // calpesta i cespugli che si trovano nel rettangolo
    public void trampleBushes(Box area) {
        for (WorldObject object : this.objectHitbox) {
            if (object instanceof Bush && area.intersects(object.getHitbox())) ((Bush) object).trample();
        }
    }

    public void removeEnemy(Enemy enemy) {
        this.objectHitbox.remove(enemy);
        // i boss non vengono contati tra i nemici da rimpiazzare
        if (!enemy.isBoss()) {
        	this.freeSpawnTile(enemy);
        	removeEnemyCount(enemy);
        } else {
        	this.aliveBosses--;
        	if(this.aliveBosses == 0) {
        		this.gate.openGate();
        		this.putObject(TILE_FENCE, this.gate);
        	}
        }
    }
    
    private void removeEnemyCount(Enemy enemy) {
        Box spawn = new Box(enemy.getSpawnX(), enemy.getSpawnY(), 1, 1);
        if(spawn.intersects(new Box(0, 500, 1000, 1000))) this.enemyCountZone[0]--;
        else if(spawn.intersects(new Box(0, 1500, 1000, 1000))) this.enemyCountZone[1]--;
        else if(spawn.intersects(new Box(1500, 500, 1000, 1000))) this.enemyCountZone[2]--;
        else if(spawn.intersects(new Box(1500, 1500, 1000, 1000))) this.enemyCountZone[3]--;
    }

    // true se la casella (x, y) è coperta d'erba
    public boolean isGrassTile(int x, int y) {
        return this.map[x][y] != TILE_WALL;
    }
    // true se la casella (x, y) è path
    public boolean isPathTile(int x, int y) {
        return this.map[x][y] == TILE_PATH;
    }
    public boolean isShopTile(int x, int y) {
        return (this.map[x][y] == TILE_SHOP_AREA || this.map[x][y] == TILE_SHOP);
    }
    public CastleGate getGate() {
    	return this.gate;
    }
}
