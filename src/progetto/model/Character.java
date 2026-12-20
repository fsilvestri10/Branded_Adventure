package progetto.model;

import java.util.ArrayList;

// MODEL: dati e regole comuni a giocatore e nemici
public abstract class Character extends WorldObject {
    private String name;
    private int level;
    private int totalHP;
    private int currentHP;
    private int strength;
    private ArrayList<Item> equipment;
    private ArrayList<Skill> skills;
    private int status;      // 1 = potenziato, 0 = normale, -1 = indebolito
    private int statusTimer; // attacchi rimanenti prima che lo stato scada
    protected Direction direction;
    protected boolean moving = false;

    // le statistiche (HP e forza) vengono calcolate dalle sottoclassi con le formule di Balance
    public Character(String name, int totalHP, int strength, int level, int tileWorldX, int tileWorldY, int width, int height, Direction direction) {
        super(tileWorldX, tileWorldY, width, height);
        this.name = name;
        this.level = level;
        this.totalHP = Math.max(1, totalHP);
        this.currentHP = this.totalHP;
        this.strength = Math.max(1, strength);
        this.equipment = new ArrayList<>();
        this.skills = new ArrayList<>();
        this.status = 0;
        this.statusTimer = 0;
        this.equipment.add(0, ItemDatabase.getSword());
        this.equipment.add(1, ItemDatabase.getArmor());
        this.direction = direction;
    }

    // danno di un attacco normale prima dell'armatura del bersaglio: forza + arma, eventualmente potenziato
    private int attackPower(int base) {
        int damage = base + this.getEquipment(0).getValue();
        if (this.status == 1) damage = damage * Balance.BUFF_DAMAGE_PERCENT / 100;
        return damage;
    }

    public void attack(Character target) {
        // l'armatura del bersaglio è considerata dentro takeDamage()
        target.takeDamage(this.attackPower(this.getStrength()), false);
        this.consumeStatus();
    }

    // l'abilità di danno colpisce più forte e ignora l'armatura
    public void slash(Skill skill, Character target) {
        target.takeDamage(this.attackPower(this.getStrength() * skill.getPower() / 100), true);
    }

    // applica il danno considerando armatura (se non ignorata) e indebolimento
    public void takeDamage(int rawDamage, boolean ignoreArmor) {
        int damage = rawDamage;
        if (!ignoreArmor) damage -= this.getEquipment(1).getValue();
        if (this.status == -1) damage = damage * Balance.DEBUFF_DAMAGE_PERCENT / 100;
        damage = Math.max(1, damage);
        this.currentHP = Math.max(0, this.currentHP - damage);
    }

    // applica l'effetto di un'abilità: usato sia dal giocatore che dai nemici
    public void applySkill(Skill skill, Character target) {
        switch (skill.getType()) {
            case HEAL:
                this.heal(this.totalHP * skill.getPower() / 100);
                break;
            case DAMAGE:
                this.slash(skill, target);
                break;
            case BUFF:
                this.buff(skill.getPower());
                break;
            case DEBUFF:
                target.debuff(skill.getPower());
                break;
            default:
                break;
        }
    }

    // recupera HP, senza superare il massimo.
    public void heal(int amount) {
        this.currentHP = Math.min(this.totalHP, this.currentHP + amount);
    }

    // mi potenzio (se ero indebolito torno normale)
    public void buff(int duration) {
        if (this.status < 1) this.status++;
        this.statusTimer = (this.status == 0) ? 0 : duration;
    }

    // vengo indebolito (se ero potenziato torno normale)
    public void debuff(int duration) {
        if (this.status > -1) this.status--;
        this.statusTimer = (this.status == 0) ? 0 : duration;
    }

    // ogni attacco normale consuma un turno
    private void consumeStatus() {
        if (this.status == 0) return;
        this.statusTimer--;
        if (this.statusTimer <= 0) {
            this.status = 0;
            this.statusTimer = 0;
        }
    }

    // a inizio battaglia stato e cooldown ripartono da zero
    public void prepareForBattle() {
        this.status = 0;
        this.statusTimer = 0;
        for (Skill skill : this.skills) skill.clearCooldown();
    }

    // a fine turno i cooldown delle abilità scendono di 1
    public void decreaseCooldowns() {
        for (Skill skill : this.skills) {
            if (skill.getCooldown() > 0) skill.decreaseCooldown();
        }
    }

    public int getStatusTimer() {
        return this.statusTimer;
    }

    public int getStatus() {
        return this.status;
    }

    public boolean isDead() {
        return this.currentHP <= 0;
    }

    public String getName() {
        return this.name;
    }

    public int getTotalHP() {
        return this.totalHP;
    }

    public int getCurrentHP() {
        return this.currentHP;
    }

    public int getLevel() {
        return this.level;
    }

    public int getStrength() {
        return this.strength;
    }

    public ArrayList<Skill> getSkills() {
        return this.skills;
    }

    public Item getEquipment(int i) {
        return this.equipment.get(i);
    }

    public int getEquipmentSize() {
        return this.equipment.size();
    }

    protected void setSkill(Skill skill) {
        this.skills.add(skill);
    }

    // sale di livello aumentando HP massimi e forza; gli HP guadagnati vengono anche recuperati
    protected void levelUp(int hpGain, int strengthGain) {
        this.level++;
        this.strength += strengthGain;
        this.totalHP += hpGain;
        this.currentHP += hpGain;
    }

    public void changeEquipment(int i, Item item) {
        this.equipment.set(i, item);
    }

    public Direction getDirection() {
        return this.direction;
    }

    public boolean isMoving() {
        return this.moving;
    }

    public void setMoving(boolean moving) {
        this.moving = moving;
    }
}
