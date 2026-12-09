package com.twodgame.rules.quest;

/**
 * Conversation : chaque réplique a un locuteur.
 * E avance d'une ligne. Quand c'est fini, isFinished() devient true.
 */
public class Dialogue {

    /** Une réplique : qui parle + ce qu'il dit. */
    public record Line(String speaker, String text) {
        public Line {
            speaker = speaker == null ? "" : speaker;
            text = text == null ? "" : text;
        }
    }

    private final Line[] lines;
    private int index;

    public Dialogue(Line... lines) {
        this.lines = lines == null ? new Line[0] : lines;
        this.index = 0;
    }

    /** Raccourci : toutes les lignes du même locuteur. */
    public Dialogue(String speaker, String... texts) {
        if (texts == null || texts.length == 0) {
            this.lines = new Line[0];
        } else {
            this.lines = new Line[texts.length];
            for (int i = 0; i < texts.length; i++) {
                this.lines[i] = new Line(speaker, texts[i]);
            }
        }
        this.index = 0;
    }

    public String speaker() {
        if (isFinished() || lines.length == 0) {
            return "";
        }
        return lines[index].speaker();
    }

    public String currentLine() {
        if (isFinished() || lines.length == 0) {
            return "";
        }
        return lines[index].text();
    }

    /** Passe à la ligne suivante. */
    public void advance() {
        if (!isFinished()) {
            index++;
        }
    }

    public boolean isFinished() {
        return index >= lines.length;
    }

    public boolean hasStarted() {
        return index > 0 || (lines.length > 0 && index == 0);
    }
}
