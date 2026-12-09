package com.twodgame.rules;

import com.twodgame.rules.behavior.EnemyFactory;
import com.twodgame.rules.combat.Attack;
import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.input.PlayerInput;
import com.twodgame.rules.items.Sword;
import com.twodgame.rules.world.BoundsWorld;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerCombatTest {

    private static final class StubInput implements PlayerInput {
        float mx;
        float my;
        boolean attack;

        @Override
        public float moveX() {
            return mx;
        }

        @Override
        public float moveY() {
            return my;
        }

        @Override
        public boolean wantsAttack() {
            return attack;
        }

        @Override
        public boolean wantsInteract() {
            return false;
        }

        @Override
        public boolean wantsPause() {
            return false;
        }

        @Override
        public boolean wantsConfirm() {
            return false;
        }
    }

    @Test
    void playerTakesDamageRespectsInvincibilityAndHealsCappedAtMax() {
        Player player = new Player(10f, 10f);
        assertEquals(4, player.getHp());
        assertEquals(4, player.getMaxHp());

        player.takeDamage(2);
        assertEquals(2, player.getHp());
        assertTrue(player.isInvincible());

        // Pendant la seconde d'invincibilité, un 2e coup est ignoré
        player.takeDamage(1);
        assertEquals(2, player.getHp());

        // Après 1 seconde, l'invincibilité expire
        player.update(1.05f);
        assertFalse(player.isInvincible());

        // Le soin est plafonné à maxHp (4)
        player.heal(10);
        assertEquals(4, player.getHp());

        // Mort et résurrection
        player.takeDamage(4);
        assertTrue(player.isDead());
        assertFalse(player.isActive());

        player.reviveFull();
        assertFalse(player.isDead());
        assertTrue(player.isActive());
        assertEquals(4, player.getHp());
    }

    @Test
    void playerMovesAndRespectsWorldBounds() {
        BoundsWorld world = new BoundsWorld(100f, 100f);
        StubInput input = new StubInput();
        Player player = new Player(10f, 10f);
        player.setWorld(world);
        player.setInput(input);

        input.mx = 1f;
        player.update(0.5f);
        assertTrue(player.getX() > 10f);
        assertEquals(10f, player.getY(), 0.001f);

        // Collision contre le bord droit (100 - 16 = 84)
        player.setPosition(84f, 10f);
        player.update(0.5f);
        assertEquals(84f, player.getX(), 0.001f);
    }

    @Test
    void playerCannotAttackWithoutSwordAndHitsEnemyWithSword() {
        StubInput input = new StubInput();
        Player player = new Player(20f, 20f);
        player.setInput(input);
        input.attack = true;

        player.update(0.1f);
        assertEquals(0, player.attackDamage());
        assertNull(player.pollAttack());

        player.equipSword(new Sword());
        assertTrue(player.hasSword());
        assertEquals(Sword.DAMAGE, player.attackDamage());

        player.update(0.1f);
        Attack attack = player.pollAttack();
        assertNotNull(attack);

        // Cooldown de 0.4s : impossible de refrapper immédiatement
        player.update(0.1f);
        assertNull(player.pollAttack());

        // L'attaque devant le héros (vers la droite) touche un loup placé devant lui
        Enemy wolf = EnemyFactory.wolf(34f, 20f);
        attack.applyTo(wolf);
        assertEquals(2, wolf.getHp());
    }
}
