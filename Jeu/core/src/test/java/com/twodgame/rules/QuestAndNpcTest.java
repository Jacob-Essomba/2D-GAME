package com.twodgame.rules;

import com.twodgame.rules.entities.LittleGirl;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.entities.Shepherdess;
import com.twodgame.rules.events.BeastDefeated;
import com.twodgame.rules.events.EventBus;
import com.twodgame.rules.events.GirlFound;
import com.twodgame.rules.events.MonsterDefeated;
import com.twodgame.rules.events.QuestCompleted;
import com.twodgame.rules.events.ReturnPathEntered;
import com.twodgame.rules.events.ShepherdessTalked;
import com.twodgame.rules.events.SwordPickedUp;
import com.twodgame.rules.quest.DefeatTheMonster;
import com.twodgame.rules.quest.EscortTheGirl;
import com.twodgame.rules.quest.FindTheGirl;
import com.twodgame.rules.quest.Quest;
import com.twodgame.rules.quest.QuestFinished;
import com.twodgame.rules.quest.ReturnToHamlet;
import com.twodgame.rules.quest.RunStats;
import com.twodgame.rules.quest.TakeTheSword;
import com.twodgame.rules.quest.TalkToShepherdess;
import com.twodgame.rules.world.BoundsWorld;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuestAndNpcTest {

    @Test
    void questAdvancesThroughAllSevenStagesAndRunStatsCountsBeasts() {
        EventBus bus = new EventBus();
        Quest quest = new Quest();
        RunStats stats = new RunStats();
        bus.subscribe(quest);
        bus.subscribe(stats);

        assertTrue(quest.stage() instanceof TalkToShepherdess);

        bus.publish(new ShepherdessTalked());
        assertTrue(quest.stage() instanceof TakeTheSword);

        bus.publish(new SwordPickedUp());
        assertTrue(quest.stage() instanceof FindTheGirl);

        bus.publish(new BeastDefeated());
        bus.publish(new BeastDefeated());
        stats.update(12.4f);

        bus.publish(new GirlFound());
        assertTrue(quest.stage() instanceof EscortTheGirl);

        bus.publish(new ReturnPathEntered());
        assertTrue(quest.stage() instanceof DefeatTheMonster);

        bus.publish(new MonsterDefeated());
        assertTrue(quest.stage() instanceof ReturnToHamlet);
        assertTrue(quest.allowsHeal());

        bus.publish(new QuestCompleted());
        stats.stop();
        assertTrue(quest.stage() instanceof QuestFinished);
        assertTrue(quest.isFinished());

        // Temps figé après stop()
        stats.update(10f);
        assertEquals(3, stats.getBeastsDefeated());
        assertEquals(12.4f, stats.getTimeSeconds(), 0.001f);
    }

    @Test
    void shepherdessStartsQuestAndHealsWoundedPlayerAtEnding() {
        Player player = new Player(100f, 100f);
        Shepherdess shepherdess = new Shepherdess(110f, 100f);
        Quest quest = new Quest();

        assertEquals(Shepherdess.InteractResult.DIALOGUE_STARTED, shepherdess.updateProximity(player, quest));
        assertTrue(shepherdess.isInDialogue());

        // Avance jusqu'à la fin du dialogue de quête
        Shepherdess.InteractResult result = Shepherdess.InteractResult.NONE;
        while (shepherdess.isInDialogue()) {
            result = shepherdess.tryInteract(player, quest);
        }
        assertEquals(Shepherdess.InteractResult.QUEST_DIALOGUE_DONE, result);
        assertTrue(shepherdess.isQuestDialogueDone());

        // Passe la quête à ReturnToHamlet et blesse le joueur
        quest.onEvent(new ShepherdessTalked());
        quest.onEvent(new SwordPickedUp());
        quest.onEvent(new GirlFound());
        quest.onEvent(new ReturnPathEntered());
        quest.onEvent(new MonsterDefeated());
        player.takeDamage(2);

        assertEquals(Shepherdess.InteractResult.DIALOGUE_STARTED, shepherdess.startEndingDialogue(player, quest));
        while (shepherdess.isInDialogue()) {
            result = shepherdess.tryInteract(player, quest);
        }
        assertEquals(Shepherdess.InteractResult.ENDING_DONE, result);
        assertEquals(4, player.getHp());
    }

    @Test
    void littleGirlRevealsNearPlayerAndFollows() {
        BoundsWorld world = new BoundsWorld(400f, 400f);
        Player player = new Player(100f, 100f);
        world.setPlayer(player);

        LittleGirl girl = new LittleGirl(115f, 100f);
        girl.setWorld(world);
        assertTrue(girl.isHidden());

        // Proche du joueur : se révèle automatiquement
        girl.update(0.1f);
        assertFalse(girl.isHidden());
        assertTrue(girl.pollJustRevealed());

        // Le joueur s'éloigne : elle le suit
        player.setPosition(220f, 100f);
        girl.update(0.5f);
        assertTrue(girl.getX() > 115f);
    }
}
