package progetto.model;

/*
	MODEL: lo scontro a turni tra giocatore e nemico.
	contiene turni, stato e ricompense;
	il controller chiama i metodi nell'ordine giusto, la view legge solo stato e messaggio.
*/
public class Battle {

    public enum State {
        PLAYER_TURN,   // il giocatore può scegliere un'azione
        PLAYER_ACTING, // il giocatore ha scelto, l'azione sta per essere applicata
        ENEMY_TURN,    // il nemico sta per attaccare
        WON,
        LOST
    }
    private final Player player;
    private final Enemy enemy;
    private State state = State.PLAYER_TURN;
    // cosa è appena successo: la view lo trasforma nel testo da mostrare
    public enum Message {
        PLAYER_TURN,       // tocca al giocatore
        PLAYER_ATTACKS,    // il giocatore attacca
        PLAYER_USES_SKILL, // il giocatore usa un'abilità
        ENEMY_ATTACKS,     // tocca al nemico
        ENEMY_USED_SKILL   // il nemico ha usato un'abilità
    }
    private Message message = Message.PLAYER_TURN;
    private Skill lastEnemySkill = null;
    private int pendingSkill = -1; // -1 = attacco normale, altrimenti indice dell'abilità

    public Battle(Player player, Enemy enemy) {
        this.player = player;
        this.enemy = enemy;
        // ogni battaglia parte da zero: niente buff/debuff o cooldown rimasti dallo scontro precedente
        this.player.prepareForBattle();
        this.enemy.prepareForBattle();
    }

    // il giocatore sceglie di attaccare, false se non è il suo turno. 
    public boolean playerAttack() {
        if (this.state != State.PLAYER_TURN) return false;
        this.state = State.PLAYER_ACTING;
        this.message = Message.PLAYER_ATTACKS;
        this.pendingSkill = -1;
        return true;
    }

    // il giocatore sceglie di usare un'abilità, false se non è il suo turno o l'abilità non esiste.
    public boolean playerSkill(int index) {
        if (this.state != State.PLAYER_TURN) return false;
        if (index < 0 || index >= this.player.getSkills().size()) return false;
        if (this.player.getSkills().get(index).getCooldown() > 0) return false;
        this.player.getSkills().get(index).resetCooldown();
        this.state = State.PLAYER_ACTING;
        this.message = Message.PLAYER_USES_SKILL;
        this.pendingSkill = index;
        return true;
    }

    // applica l'azione scelta dal giocatore, se il nemico è ancora vivo, tocca a lui
    public void resolvePlayerAction() {
        if (this.state != State.PLAYER_ACTING) return;
        if (this.pendingSkill < 0) this.player.attack(this.enemy);
        else this.player.useSkill(this.pendingSkill, this.enemy);
        
        this.player.decreaseCooldowns();


        if (this.enemy.isDead()) {
            this.state = State.WON;
            return;
        }
        this.message = Message.ENEMY_ATTACKS;
        this.state = State.ENEMY_TURN;
    }

    // il nemico attacca, se il giocatore è ancora vivo torna il suo turno
    public void resolveEnemyAction() {
        if (this.state != State.ENEMY_TURN) return;
        // i nemici normali attaccano, i boss a volte usano le loro abilità
        Skill used = this.enemy.act(this.player);

        if (this.player.isDead()) {
            this.state = State.LOST;
            return;
        }
        this.lastEnemySkill = used;
        this.message = (used != null) ? Message.ENEMY_USED_SKILL : Message.PLAYER_TURN;
        this.state = State.PLAYER_TURN;
    }

    // ricompense per la vittoria, chiamata quando lo stato è WON
    public void applyRewards() {
    	int lvlBonus = Balance.LEVELS_PER_ENEMY;
        if (this.enemy.isBoss() && !this.enemy.getSkills().isEmpty()) {
            // se il nemico sconfitto è un boss, il giocatore riceve la relativa skill
            this.player.learnSkill(this.enemy.getSkills().get(0));
            lvlBonus = Balance.LEVELS_PER_BOSS;
        }
        // il giocatore riceve le ricompense dopo aver vinto
        this.player.giveExp(lvlBonus);
        this.player.giveGold(this.enemy.getGold());
        this.player.heal(this.player.getTotalHP());
    }

    // true se si sta combattendo contro il boss finale (la vittoria conclude il gioco)
    public boolean isFinalBattle() {
        return this.enemy.isFinalBoss();
    }

    public Player getPlayer() {
        return this.player;
    }

    public Enemy getEnemy() {
        return this.enemy;
    }

    public State getState() {
        return this.state;
    }

    public Message getMessage() {
        return this.message;
    }

    // ultima abilità usata dal nemico (null se nell'ultimo turno ha attaccato)
    public Skill getLastEnemySkill() {
        return this.lastEnemySkill;
    }
}
