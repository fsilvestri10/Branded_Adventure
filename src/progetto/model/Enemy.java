package progetto.model;

import java.util.Random;

public class Enemy extends Character implements Interactable {

    private int goldDrop;
    private Box interactRange;
    private int id;

    // movimento
    private static final Random RND = new Random();
    private static final int SPEED = 2;            // pixel per aggiornamento
    private static final int WANDER_RANGE = 150;   // quanto può allontanarsi dal punto di nascita
    private final int spawnX, spawnY;
    
    private int waitTicks = RND.nextInt(60, 180);
    private int walkTicks = 0;           
    private int stepX, stepY;    
    
    // id 0-3: boss delle zone, id 4: boss finale, id >= 5: nemici normali
    public static final int FINAL_BOSS_ID = 4;

    public Enemy(int id, String name, int level, int tileWorldX, int tileWorldY, int width, int height) {
        super(name, hpFor(id, level), strengthFor(id, level), level, tileWorldX, tileWorldY, width, height, Direction.DOWN);
        this.spawnX = tileWorldX;
        this.spawnY = tileWorldY;
        this.interactRange = new Box(this.tileWorldX - 10, this.tileWorldY - 10, this.width + 20, this.height + 20);
        this.id = id;
        // le ricompense variano a seconda del livello
        this.goldDrop = Balance.goldDrop(this.getLevel());
        // i boss hanno un'abilità, il boss finale le ha tutte
        switch (this.getId()) {
            case 0:
                this.setSkill(SkillDatabase.getHeal());
                break;
            case 1:
            	this.setSkill(SkillDatabase.getSlash());
                break;
            case 2:
            	this.setSkill(SkillDatabase.getBuff());
                break;
            case 3:
            	this.setSkill(SkillDatabase.getDebuff());
                break;
            case FINAL_BOSS_ID:
            	this.setSkill(SkillDatabase.getHeal());
            	this.setSkill(SkillDatabase.getSlash());
            	this.setSkill(SkillDatabase.getBuff());
            	this.setSkill(SkillDatabase.getDebuff());
                break;
            default:
                break;
        }
    }

    // i boss (id 0-4) hanno statistiche fisse, i nemici normali dipendono dal livello
    private static int hpFor(int id, int level) {
        if (id >= 0 && id <= FINAL_BOSS_ID) return Balance.bossHP(id);
        return Balance.enemyHP(level);
    }

    private static int strengthFor(int id, int level) {
        if (id >= 0 && id <= FINAL_BOSS_ID) return Balance.bossStrength(id);
        return Balance.enemyStrength(level);
    }

    // a inizio battaglia il nemico è a vita piena (anche se aveva già combattuto e vinto)
    @Override
    public void prepareForBattle() {
        super.prepareForBattle();
        this.heal(this.getTotalHP());
    }

    // turno del nemico in battaglia: i boss a volte usano un'abilità, gli altri attaccano.
    // ritorna l'abilità usata, oppure null se ha attaccato normalmente
    public Skill act(Character target) {
        Skill skill = this.chooseSkill(target);
        if (skill != null) {
            skill.resetCooldown();
            this.applySkill(skill, target);
        } else {
            this.attack(target);
        }
        this.decreaseCooldowns();
        return skill;
    }

    // sceglie l'abilità da usare in questo turno, oppure null per un attacco normale
    private Skill chooseSkill(Character target) {
        if (this.getSkills().isEmpty()) return null;
        int chance = this.isFinalBoss() ? Balance.FINAL_BOSS_SKILL_CHANCE : Balance.BOSS_SKILL_CHANCE;
        if (RND.nextInt(100) >= chance) return null;

        if (!this.isFinalBoss()) {
            Skill skill = this.getSkills().get(0);
            if (skill.getCooldown() > 0 || !this.isUseful(skill, target)) return null;
            return skill;
        }
        // il boss finale sceglie l'abilità più utile tra quelle disponibili
        Skill heal = this.availableSkill(SkillType.HEAL);
        if (heal != null && this.getCurrentHP() * 2 < this.getTotalHP()) return heal;
        Skill buff = this.availableSkill(SkillType.BUFF);
        if (buff != null && this.getStatus() <= 0) return buff;
        Skill debuff = this.availableSkill(SkillType.DEBUFF);
        if (debuff != null && target.getStatus() >= 0) return debuff;
        return this.availableSkill(SkillType.DAMAGE);
    }

    private Skill availableSkill(SkillType type) {
        for (Skill skill : this.getSkills()) {
            if (skill.getType() == type && skill.getCooldown() == 0) return skill;
        }
        return null;
    }

    // evita mosse inutili: curarsi a vita piena, potenziarsi se già potenziato, ecc.
    private boolean isUseful(Skill skill, Character target) {
        switch (skill.getType()) {
            case HEAL:
                return this.getCurrentHP() < this.getTotalHP() * 3 / 4;
            case BUFF:
                return this.getStatus() <= 0;
            case DEBUFF:
                return target.getStatus() >= 0;
            default:
                return true;
        }
    }

    // metodi nella mappa
    public boolean move(int dx, int dy, GameWorld world, Player player) {
    	boolean moved = false;
    	
    	// la direzione serve alla view per scegliere lo sprite
        if (dy < 0) this.direction = Direction.UP;
        if (dy > 0) this.direction = Direction.DOWN;
        if (dx < 0) this.direction = Direction.LEFT;
        if (dx > 0) this.direction = Direction.RIGHT;

        // controllo movimento asse x, se non ci sono ostacoli mi muovo
        Box nextX = new Box(this.tileWorldX + dx, this.tileWorldY, this.width, this.height);
        world.trampleBushes(nextX);
        if (this.canGo(nextX, world, player)) {
        	this.tileWorldX += dx;
        	moved = moved || dx != 0;        
        }

        // controllo movimento asse y, se non ci sono ostacoli mi muovo
        Box nextY = new Box(this.tileWorldX, this.tileWorldY + dy, this.width, this.height);
        world.trampleBushes(nextY);
        if (this.canGo(nextY, world, player)) {
        	this.tileWorldY += dy;
        	moved = moved || dy != 0;
        }
        this.interactRange = new Box(this.tileWorldX - 10, this.tileWorldY - 10, this.width + 20, this.height + 20);
        return moved;
    }
    // metodo per controllare se il nemico puo spostarsi in una certa direzione
    private boolean canGo(Box next, GameWorld world, Player player) {
    	if (Math.abs(next.getX() - this.spawnX) > WANDER_RANGE || Math.abs(next.getY() - this.spawnY) > WANDER_RANGE) return false;
        return !world.isBlocked(next, this) && !next.intersects(player.getHitbox());    
    }

    public void update(GameWorld world, Player player) {
    	// se il player è vicino il nemico si ferma
        if (this.interactRange.intersects(player.getHitbox())) {
            this.moving = false;
            return;
        }
        if (this.walkTicks > 0) {
            this.walkTicks--;
            this.moving = this.move(this.stepX * SPEED, this.stepY * SPEED, world, player);
            if (!this.moving) this.walkTicks = 0;   // c'è un ostacolo
        } else {
            this.moving = false;
            this.waitTicks--;
            if (this.waitTicks <= 0) this.startWalking();
        }
    }
    // sceglie una direzione a caso e per quanto tempo camminare
    private void startWalking() {
        Direction d = Direction.values()[RND.nextInt(Direction.values().length)];
        this.stepX = (d == Direction.LEFT) ? -1 : (d == Direction.RIGHT) ? 1 : 0;
        this.stepY = (d == Direction.UP) ? -1 : (d == Direction.DOWN) ? 1 : 0;
        this.walkTicks = RND.nextInt(25, 50);
        this.waitTicks = RND.nextInt(60, 180);
    }
    
    // i boss delle zone hanno id da 0 a 3, il boss finale 4, i nemici normali partono da 5
    public boolean isBoss() {
        return this.id < FINAL_BOSS_ID;
    }

    public boolean isFinalBoss() {
        return this.id == FINAL_BOSS_ID;
    }

    // tipo del nemico ricavato dall'id (0-3 boss delle zone, 4 boss finale, gli altri normali)
    public EnemyType getType() {
        switch (this.id) {
            case 0: return EnemyType.BOSS_1;
            case 1: return EnemyType.BOSS_2;
            case 2: return EnemyType.BOSS_3;
            case 3: return EnemyType.BOSS_4;
            case FINAL_BOSS_ID: return EnemyType.FINAL_BOSS;
            default: return EnemyType.SKELETON;
        }
    }

    public Box getInteractRange() {
        return this.interactRange;
    }

    public int getId() {
        return this.id;
    }

    public int getGold() {
        return this.goldDrop;
    }
    public int getSpawnX() {
        return this.spawnX;
    }

    public int getSpawnY() {
        return this.spawnY;
    }
}
