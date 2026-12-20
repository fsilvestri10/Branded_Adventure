package progetto.model;

public class Player extends Character {

    // velocità in pixel per ogni aggiornamento (il controller la usa per calcolare dx e dy)
    public static final int SPEED = 10;

    private int gold;

    public Player(String name, int level, int tileWorldX, int tileWorldY, int width, int height) {
        super(name, Balance.playerHP(level), Balance.playerStrength(level), level, tileWorldX, tileWorldY, width, height, Direction.DOWN);
    }

    // sposta il giocatore di (dx, dy) se non ci sono ostacoli.
    public void move(int dx, int dy, Map map) {
        this.moving = (dx != 0 || dy != 0);

        // la direzione serve alla view per scegliere lo sprite
        if (dy < 0) this.direction = Direction.UP;
        if (dy > 0) this.direction = Direction.DOWN;
        if (dx < 0) this.direction = Direction.LEFT;
        if (dx > 0) this.direction = Direction.RIGHT;

        // controllo movimento asse x, se non ci sono ostacoli mi muovo
        Box nextX = new Box(this.tileWorldX + dx, this.tileWorldY, this.width, this.height);
        if(map instanceof GameWorld) ((GameWorld)map).trampleBushes(nextX);
        if (!map.isBlocked(nextX, this)) this.tileWorldX += dx;

        // controllo movimento asse y, se non ci sono ostacoli mi muovo
        Box nextY = new Box(this.tileWorldX, this.tileWorldY + dy, this.width, this.height);
        if(map instanceof GameWorld) ((GameWorld)map).trampleBushes(nextY);
        if (!map.isBlocked(nextY, this)) this.tileWorldY += dy;
    }
    
    // usa l'abilità in posizione index (la validità dell'indice è controllata da Battle)
    public void useSkill(int index, Enemy enemy) {
        this.applySkill(this.getSkills().get(index), enemy);
    }

    // impara una copia dell'abilità, se non la conosce già
    public void learnSkill(Skill skill) {
        for (Skill known : this.getSkills()) {
            if (known.getType() == skill.getType()) return;
        }
        this.setSkill(skill.copy());
    }

    // sale di lvlBonus livelli
    public void giveExp(int lvlBonus) {
    	for(int i = 0; i < lvlBonus; i++) this.levelUp(Balance.PLAYER_HP_PER_LEVEL, Balance.PLAYER_STR_PER_LEVEL);
    }

    public void giveGold(int goldBonus) {
        this.gold += goldBonus;
    }

    // sposta il giocatore direttamente in (x, y), per esempio entrando nel castello
    public void placeAt(int x, int y) {
        this.tileWorldX = x;
        this.tileWorldY = y;
        this.moving = false;
    }

    // dopo un game over il giocatore riparte da (x, y) con la vita al massimo
    public void respawn(int x, int y) {
        this.tileWorldX = x;
        this.tileWorldY = y;
        this.moving = false;
        this.direction = Direction.DOWN;
        this.heal(this.getTotalHP());
    }

    public int getGold() {
        return this.gold;
    }
    
}
