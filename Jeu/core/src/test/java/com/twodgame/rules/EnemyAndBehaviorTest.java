package com.twodgame.rules;

import com.twodgame.rules.behavior.AlternatingStrike;
import com.twodgame.rules.behavior.BodyContact;
import com.twodgame.rules.behavior.Charge;
import com.twodgame.rules.behavior.Chase;
import com.twodgame.rules.behavior.EnemyFactory;
import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.EnemyType;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.BoundsWorld;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnemyAndBehaviorTest {

    @Test
    void factoryCreatesExpectedTypesLevelsAndStats() {
        Enemy wolf = EnemyFactory.wolf(0f, 0f);
        Enemy boar = EnemyFactory.boar(0f, 0f);
        Enemy wisp = EnemyFactory.wisp(0f, 0f);
        Enemy bear = EnemyFactory.bear(0f, 0f);
        Enemy boss = EnemyFactory.forestMonster(0f, 0f);

        assertEquals(EnemyType.WOLF, wolf.getType());
        assertEquals(1, wolf.getLevel());
        assertEquals(4, wolf.getMaxHp());
        assertTrue(wolf.dropsPotion());

        assertEquals(EnemyType.BOAR, boar.getType());
        assertEquals(2, boar.getLevel());
        assertEquals(6, boar.getMaxHp());

        assertEquals(EnemyType.WISP, wisp.getType());
        assertEquals(1, wisp.getLevel());
        assertEquals(2, wisp.getMaxHp());

        assertEquals(EnemyType.BEAR, bear.getType());
        assertEquals(2, bear.getLevel());
        assertEquals(8, bear.getMaxHp());

        assertEquals(EnemyType.MONSTER, boss.getType());
        assertEquals(3, boss.getLevel());
        assertEquals(10, boss.getMaxHp());
        assertFalse(boss.dropsPotion());
    }

    @Test
    void chaseMovesTowardPlayerAndStopsAtCombatDistance() {
        BoundsWorld world = new BoundsWorld(400f, 400f);
        Player player = new Player(100f, 100f);
        world.setPlayer(player);

        Enemy enemy = new Enemy(20f, 100f, 16f, 16f, 4, EnemyType.WOLF, new Chase(150f, 50f, 18f), (e, w, dt) -> {}, true);
        enemy.setWorld(world);
        enemy.update(0.5f);
        assertTrue(enemy.getX() > 20f);

        // Déjà à distance d'arrêt (< 18 px) : ne se colle pas sur le héros
        enemy.setPosition(90f, 100f);
        enemy.update(0.5f);
        assertEquals(90f, enemy.getX(), 0.001f);
    }

    @Test
    void boarChargeStunsOnWallAndOnlyHurtsWhileCharging() {
        BoundsWorld world = new BoundsWorld(100f, 100f);
        Player player = new Player(80f, 40f);
        world.setPlayer(player);

        Enemy boar = new Enemy(10f, 40f, 18f, 16f, 6, EnemyType.BOAR, new Charge(120f, 100f, 1.5f), new BodyContact(2, true), true);
        boar.setWorld(world);

        // Contact sans charge : aucun dégât
        player.setPosition(10f, 40f);
        new BodyContact(2, true).update(boar, world, 0.016f);
        assertEquals(4, player.getHp());

        // Charge contre le mur droit (x=100) : finit étourdi (isCharging == false)
        player.setPosition(80f, 40f);
        for (int i = 0; i < 20; i++) {
            boar.update(0.1f);
        }
        assertFalse(boar.isCharging());
    }

    @Test
    void bossAlternatingStrikeDealsOneDamageEveryTwoHits() {
        BoundsWorld world = new BoundsWorld(200f, 200f);
        Player player = new Player(50f, 50f);
        world.setPlayer(player);

        Enemy boss = EnemyFactory.forestMonster(55f, 50f);
        boss.setWorld(world);

        // 1er coup : 0 dégât (approche), cooldown 1.1s
        boss.update(0.016f);
        assertEquals(4, player.getHp());

        // Après le cooldown, 2e coup : 1 dégât
        boss.update(1.2f);
        assertEquals(3, player.getHp());

        // Vérification directe du pattern en phase enragée (<= 5 PV)
        AlternatingStrike strike = new AlternatingStrike(0, 1, 30f, 1.1f, 0.75f);
        boss.takeDamage(6); // passe à 4 PV (<= 5)
        strike.update(boss, world, 0.016f); // 1er coup (0)
        player.update(1.1f);
        strike.update(boss, world, 0.8f); // 0.8s > 0.75s enragé -> 2e coup (1)
        assertEquals(2, player.getHp());
    }
}
