package com.twodgame.rules;

import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.TiledCollisionMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TiledCollisionMapTest {

    @Test
    void blocksOutOfBoundsAndWallRectangles() {
        TiledCollisionMap map = new TiledCollisionMap(480f, 320f);
        map.addBlocker(100f, 100f, 32f, 32f);

        // Hors carte
        assertTrue(map.blocked(-1f, 50f, 16f, 16f));
        assertTrue(map.blocked(470f, 50f, 16f, 16f));
        assertTrue(map.blocked(50f, 310f, 16f, 16f));

        // Mur ajouté
        assertTrue(map.blocked(110f, 110f, 16f, 16f));

        // Espace libre
        assertFalse(map.blocked(50f, 50f, 16f, 16f));

        Player player = new Player(50f, 50f);
        map.setPlayer(player);
        assertSame(player, map.player());
    }
}
