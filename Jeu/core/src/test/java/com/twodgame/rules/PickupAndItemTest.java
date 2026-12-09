package com.twodgame.rules;

import com.twodgame.rules.entities.Player;
import com.twodgame.rules.items.BerryPotion;
import com.twodgame.rules.items.Pickup;
import com.twodgame.rules.items.Sword;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PickupAndItemTest {

    @Test
    void swordEquipsPlayerAndSignalsOnce() {
        Player player = new Player(10f, 10f);
        Pickup swordPickup = Pickup.sword(10f, 10f);
        assertTrue(swordPickup.isSword());
        assertFalse(swordPickup.hasLifetime());

        swordPickup.tryCollect(player);
        assertFalse(swordPickup.isActive());
        assertTrue(player.hasSword());
        assertTrue(player.pollSwordEquipped());
        assertFalse(player.pollSwordEquipped());
    }

    @Test
    void berryPotionHealsOnlyWhenWounded() {
        Player player = new Player(10f, 10f);
        BerryPotion potion = new BerryPotion();

        // Pleine vie : la potion n'est pas consommée
        assertFalse(potion.tryGive(player));
        assertEquals(4, player.getHp());

        // Blessé : +1 PV
        player.takeDamage(2);
        assertTrue(potion.tryGive(player));
        assertEquals(3, player.getHp());
    }

    @Test
    void droppedPotionWaitsForGracePeriodAndExpiresAfterLifetime() {
        Player player = new Player(10f, 10f);
        player.takeDamage(1);

        Pickup drop = Pickup.potionDroppedByEnemy(10f, 10f);
        assertTrue(drop.isPotion());
        assertTrue(drop.hasLifetime());

        // Juste après l'apparition, le délai de 0.45s empêche le ramassage invisible
        drop.tryCollect(player);
        assertTrue(drop.isActive());
        assertEquals(3, player.getHp());

        // Après le délai, la potion est ramassée
        drop.update(Pickup.DROP_PICKUP_DELAY_SECONDS + 0.05f);
        drop.tryCollect(player);
        assertFalse(drop.isActive());
        assertEquals(4, player.getHp());

        // Expiration après 10 secondes si personne ne la ramasse
        Pickup expiring = Pickup.potionDroppedByEnemy(50f, 50f);
        expiring.update(Pickup.POTION_LIFETIME_SECONDS + 0.1f);
        assertFalse(expiring.isActive());
    }
}
