package progetto.model;

// MODEL: le abilità del gioco. I valori numerici sono in Balance.
public class SkillDatabase {
    // power = % degli HP massimi recuperati
    public static Skill getHeal() {
        return new Skill("Heal", SkillType.HEAL, Balance.HEAL_PERCENT, Balance.HEAL_COOLDOWN);
    }
    // power = % della forza inflitta come danno, ignorando l'armatura
    public static Skill getSlash() {
        return new Skill("Slash", SkillType.DAMAGE, Balance.SLASH_PERCENT, Balance.SLASH_COOLDOWN);
    }
    // power = numero di attacchi per cui dura l'effetto
    public static Skill getBuff() {
    	return new Skill("Buff", SkillType.BUFF, Balance.STATUS_DURATION, Balance.STATUS_COOLDOWN);
    }
    public static Skill getDebuff() {
    	return new Skill("Debuff", SkillType.DEBUFF, Balance.STATUS_DURATION, Balance.STATUS_COOLDOWN);
    }
}
