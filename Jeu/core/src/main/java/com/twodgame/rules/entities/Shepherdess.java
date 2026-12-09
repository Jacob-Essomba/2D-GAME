package com.twodgame.rules.entities;

import com.twodgame.rules.quest.Dialogue;
import com.twodgame.rules.quest.Quest;

/**
 * Bergère : donne la quête (auto à proximité), encourage ensuite, soigne à la fin.
 */
public class Shepherdess extends Npc {

    public static final float TALK_RANGE = 40f;
    public static final float BARK_SECONDS = 2.8f;

    private static final String ENCOURAGEMENT = "Courage. Va la chercher dans la forêt.";

    private Dialogue activeDialogue;
    private boolean questDialogueDone;
    private boolean endingDialogueDone;
    private boolean wasNear;
    private String barkLine;
    private float barkSecondsLeft;

    public Shepherdess(float x, float y) {
        super(x, y, 16f, 18f);
    }

    /** Si la quête a déjà été donnée (rechargement de carte, reprise d'étape). */
    public void markQuestAlreadyGiven() {
        questDialogueDone = true;
    }

    @Override
    public void update(float deltaSeconds) {
        if (barkSecondsLeft > 0f) {
            barkSecondsLeft = Math.max(0f, barkSecondsLeft - deltaSeconds);
            if (barkSecondsLeft <= 0f) {
                barkLine = null;
            }
        }
    }

    public boolean isInDialogue() {
        return activeDialogue != null && !activeDialogue.isFinished();
    }

    public Dialogue getActiveDialogue() {
        return activeDialogue;
    }

    public boolean hasBark() {
        return barkLine != null && barkSecondsLeft > 0f;
    }

    public String getBarkLine() {
        return barkLine;
    }

    public boolean isQuestDialogueDone() {
        return questDialogueDone;
    }

    /**
     * Chaque frame : ouvre le dialogue de quête tout seul, ou lance un encouragement.
     */
    public InteractResult updateProximity(Player player, Quest quest) {
        boolean near = isNear(player, TALK_RANGE);

        if (!questDialogueDone && !isInDialogue() && near) {
            activeDialogue = questConversation();
            wasNear = true;
            return InteractResult.DIALOGUE_STARTED;
        }

        if (questDialogueDone
                && !quest.allowsHeal()
                && !quest.isFinished()
                && !isInDialogue()
                && near
                && !wasNear) {
            showBark(ENCOURAGEMENT);
            wasNear = true;
            return InteractResult.ENCOURAGEMENT;
        }

        if (!near) {
            wasNear = false;
        } else {
            wasNear = true;
        }
        return InteractResult.NONE;
    }

    /**
     * Touche E : avance le dialogue en cours, ou démarre le dialogue de fin.
     */
    public InteractResult tryInteract(Player player, Quest quest) {
        if (!isNear(player, TALK_RANGE)) {
            return InteractResult.NONE;
        }

        if (activeDialogue != null && !activeDialogue.isFinished()) {
            activeDialogue.advance();
            if (activeDialogue.isFinished()) {
                activeDialogue = null;
                if (!questDialogueDone) {
                    questDialogueDone = true;
                    showBark(ENCOURAGEMENT);
                    return InteractResult.QUEST_DIALOGUE_DONE;
                }
                if (quest.allowsHeal()) {
                    endingDialogueDone = true;
                    if (player != null && player.getHp() < player.getMaxHp()) {
                        heal(player);
                    }
                    return InteractResult.ENDING_DONE;
                }
            }
            return InteractResult.DIALOGUE_ADVANCED;
        }

        if (quest.allowsHeal() && !quest.isFinished() && !endingDialogueDone) {
            activeDialogue = endingConversation(player);
            return InteractResult.DIALOGUE_STARTED;
        }

        if (questDialogueDone && !quest.allowsHeal() && !quest.isFinished()) {
            showBark(ENCOURAGEMENT);
            return InteractResult.ENCOURAGEMENT;
        }

        return InteractResult.NONE;
    }

    private void showBark(String line) {
        barkLine = line;
        barkSecondsLeft = BARK_SECONDS;
    }

    /** Vraie discussion : le joueur n'écrit rien, il appuie seulement sur E. */
    private static Dialogue questConversation() {
        return new Dialogue(
                new Dialogue.Line("Voyageur", "Bonjour... Que se passe-t-il ?"),
                new Dialogue.Line("Bergère", "Ma petite fille s'est perdue dans la forêt..."),
                new Dialogue.Line("Voyageur", "Dans la forêt ? Seule ?"),
                new Dialogue.Line("Bergère", "Oui. Elle n'est pas rentrée. J'ai si peur pour elle."),
                new Dialogue.Line("Voyageur", "Je vais la chercher."),
                new Dialogue.Line("Bergère", "Merci... Ramène-la-moi, je t'en prie.")
        );
    }

    /** Démarre automatiquement le dialogue de fin (cinématique de retour au hameau). */
    public InteractResult startEndingDialogue(Player player, Quest quest) {
        if (quest == null || !quest.allowsHeal() || quest.isFinished() || endingDialogueDone || isInDialogue()) {
            return InteractResult.NONE;
        }
        activeDialogue = endingConversation(player);
        wasNear = true;
        return InteractResult.DIALOGUE_STARTED;
    }

    private static Dialogue endingConversation(Player player) {
        boolean wounded = player != null && player.getHp() < player.getMaxHp();
        if (wounded) {
            return new Dialogue(
                    new Dialogue.Line("Bergère", "Tu l'as ramenée... merci du fond du cœur !"),
                    new Dialogue.Line("Petite fille", "Maman !"),
                    new Dialogue.Line("Voyageur", "Elle est saine et sauve."),
                    new Dialogue.Line("Bergère", "Tu es blessé... Tiens, prends ce remède et ces vivres, repose-toi au feu.")
            );
        }
        return new Dialogue(
                new Dialogue.Line("Bergère", "Tu l'as ramenée... merci du fond du cœur !"),
                new Dialogue.Line("Petite fille", "Maman !"),
                new Dialogue.Line("Voyageur", "Elle est saine et sauve."),
                new Dialogue.Line("Bergère", "Tu n'es même pas blessé ! Prends tout de même ce pain chaud et ce talisman en remerciement.")
        );
    }

    @Override
    public boolean tryInteract(Player player) {
        return false;
    }

    public void heal(Player player) {
        if (player != null && !player.isDead()) {
            player.heal(player.getMaxHp());
        }
    }

    public enum InteractResult {
        NONE,
        DIALOGUE_STARTED,
        DIALOGUE_ADVANCED,
        QUEST_DIALOGUE_DONE,
        ENDING_DONE,
        ENCOURAGEMENT
    }
}
