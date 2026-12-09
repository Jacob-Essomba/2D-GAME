package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.EnemyType;

/**
 * Un seul endroit connaît les chiffres des bêtes.
 * Plus tard : les points Tiled appelleront wolf / boar / wisp.
 */
public final class EnemyFactory {

    private EnemyFactory() {
    }

    /** Loup : poursuit, s'arrête à distance de crocs, puis mord (1 dégât). */
    public static Enemy wolf(float x, float y) {
        return new Enemy(
                x, y, 16f, 16f, 4,
                EnemyType.WOLF,
                new Chase(140f, 65f, 18f),
                new FangBite(1, 24f, 0.75f),
                true
        );
    }

    /** Sanglier : charge modérée, blesse au contact pendant la charge (2 dégâts), s'étourdit contre un mur. */
    public static Enemy boar(float x, float y) {
        return new Enemy(
                x, y, 18f, 16f, 6,
                EnemyType.BOAR,
                new Charge(150f, 100f, 1.8f),
                new BodyContact(2, true),
                true
        );
    }

    /** Feu follet : erre, le toucher blesse (1 dégât) et peut tuer. */
    public static Enemy wisp(float x, float y) {
        return new Enemy(
                x, y, 12f, 12f, 2,
                EnemyType.WISP,
                new Drift(35f, 1.4f),
                new BodyContact(1, false),
                true
        );
    }

    /** Monstre de la forêt : 10 PV, poursuit à vitesse modérée, 2 coups du boss retirent 1 PV au héros. */
    public static Enemy forestMonster(float x, float y) {
        return new Enemy(
                x, y, 28f, 28f, 10,
                EnemyType.MONSTER,
                new Chase(220f, 60f, 24f),
                new AlternatingStrike(0, 1, 28f, 1.1f, 0.75f),
                false
        );
    }


    /** Ours : dort dans sa tanière, ne charge que si le héros s'approche, frappe fort (2 dégâts). */
        public static Enemy bear(float x, float y) {
            return new Enemy(
                    x, y, 20f, 18f, 8,
                    EnemyType.BEAR,
                    new Chase(70f, 55f, 18f),
                    new FangBite(1, 24f, 1.2f),
                    true
            );
        }

}
