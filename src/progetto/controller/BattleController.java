package progetto.controller;

import java.util.function.Consumer;

import progetto.model.Battle;
import progetto.model.Enemy;
import progetto.view.FightPanel;

/*
	CONTROLLER: collega i pulsanti di FightPanel alla Battle (model) e scandisce i turni.
	le regole (danni, vittoria, sconfitta) stanno in Battle: qui si decide solo quando applicarle.
*/
public class BattleController {

    private static final int ATTACK_TIME = 370; // millisecondi tra un'azione e l'altra

    private final Battle battle;
    private final FightPanel panel;
    private final Consumer<Enemy> onWon;
    private final Runnable onLost;
    private final Runnable onGameWon;

    public BattleController(Battle battle, FightPanel panel, Consumer<Enemy> onBattleWon, Runnable onBattleLost, Runnable onGameWon) {
        this.battle = battle;
        this.panel = panel;
        this.onWon = onBattleWon;
        this.onLost = onBattleLost;
        this.onGameWon = onGameWon;

        // se viene premuto attacco o un'abilità, il giocatore agisce (se è il suo turno)
        panel.setOnAttack(() -> {
            if (this.battle.playerAttack()) {
                this.panel.refresh();
                this.panel.playAttackAnimation(true, ATTACK_TIME, this::playerActs);
            }
        });
        panel.setOnSkill(index -> {
            if (this.battle.playerSkill(index)) {
                this.panel.refresh();
                this.panel.playAttackAnimation(true, ATTACK_TIME, this::playerActs);
            }
        });
    }

    private void playerActs() {
        this.battle.resolvePlayerAction();
        this.panel.refresh();
        // se ho vinto finisce la battaglia e lo comunico alla view
        if (this.battle.getState() == Battle.State.WON) {
        	if(this.battle.isFinalBattle()) this.onGameWon.run();
        	else {
        		this.battle.applyRewards();
                this.onWon.accept(this.battle.getEnemy());
        	}
            
        } else {
            // se dopo aver agito il nemico è ancora vivo, allora agisce a sua volta
            this.panel.playAttackAnimation(false, ATTACK_TIME, this::enemyActs);
        }
    }
    // se è il turno del nemico agisce e se perdo lo comunico alla view
    private void enemyActs() {
        this.battle.resolveEnemyAction();
        this.panel.refresh();
        if (this.battle.getState() == Battle.State.LOST) this.onLost.run();
    }
}