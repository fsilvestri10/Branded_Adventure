package progetto.model;

/*
	MODEL: contiene tutti i numeri del bilanciamento del combattimento.
	per rendere il gioco più facile o più difficile basta cambiare i valori qui.
*/
public final class Balance {

    private Balance() {}

    // player
    public static final int PLAYER_START_LEVEL = 1;
    public static final int PLAYER_HP_BASE = 30;       // HP al livello 1
    public static final int PLAYER_HP_PER_LEVEL = 10;
    public static final int PLAYER_STR_BASE = 5;       // forza al livello 1
    public static final int PLAYER_STR_PER_LEVEL = 2;

    // nemici normali
    public static final int ENEMY_HP_BASE = 12;
    public static final int ENEMY_HP_PER_LEVEL = 6;
    public static final int ENEMY_STR_BASE = 3;
    public static final int ENEMY_STR_PER_LEVEL = 2;
    public static final int ENEMY_GOLD_PER_LEVEL = 100;

    // boss
    // I boss sono pochi e fissi, quindi hanno statistiche scelte a mano (indice = id del boss):
    // 0-3 boss delle zone (Heal, Slash, Buff, Debuff), 4 boss finale (tutte le abilità).
    private static final int[] BOSS_LEVELS = {5, 10, 15, 20};
    public static final int FINAL_BOSS_LEVEL = 25;
    private static final int[] BOSS_HP = {85, 190, 320, 520, 580};
    private static final int[] BOSS_STR = {10, 18, 34, 44, 45};
    public static final int BOSS_SKILL_CHANCE = 35;       // % di usare l'abilità quando è disponibile
    public static final int FINAL_BOSS_SKILL_CHANCE = 45;

    // abilità
    // HEAL: power = % degli HP massimi recuperati
    public static final int HEAL_PERCENT = 35;
    public static final int HEAL_COOLDOWN = 4;
    
    // DAMAGE: power = % della forza, ignora l'armatura del bersaglio
    public static final int SLASH_PERCENT = 200;
    public static final int SLASH_COOLDOWN = 3;
    
    // BUFF / DEBUFF: power = numero di attacchi per cui dura l'effetto
    public static final int STATUS_DURATION = 3;
    public static final int STATUS_COOLDOWN = 5;
    
    // moltiplicatore (in %) del danno inflitto da chi è potenziato / subito da chi è indebolito
    public static final int BUFF_DAMAGE_PERCENT = 150;
    public static final int DEBUFF_DAMAGE_PERCENT = 150;

    // ricompense
    public static final int LEVELS_PER_ENEMY = 1;
    public static final int LEVELS_PER_BOSS = 3;

    // formule di logica
    public static int playerHP(int level) {
        return PLAYER_HP_BASE + PLAYER_HP_PER_LEVEL * (level - 1);
    }

    public static int playerStrength(int level) {
        return PLAYER_STR_BASE + PLAYER_STR_PER_LEVEL * (level - 1);
    }

    public static int enemyHP(int level) {
        return ENEMY_HP_BASE + ENEMY_HP_PER_LEVEL * (level - 1);
    }

    public static int enemyStrength(int level) {
        return ENEMY_STR_BASE + ENEMY_STR_PER_LEVEL * (level - 1);
    }

    // livello dei boss delle zone (0-3)
    public static int bossLevel(int bossId) {
        return BOSS_LEVELS[bossId];
    }

    public static int bossHP(int bossId) {
        return BOSS_HP[bossId];
    }

    public static int bossStrength(int bossId) {
        return BOSS_STR[bossId];
    }

    public static int goldDrop(int level) {
        return ENEMY_GOLD_PER_LEVEL * level;
    }
}
