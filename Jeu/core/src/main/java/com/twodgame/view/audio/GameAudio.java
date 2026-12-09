package com.twodgame.view.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

/**
 * Sons et musiques côté affichage.
 * Les règles annoncent le moment ; ici on lance le fichier.
 */
public class GameAudio implements Disposable {

    public static final String MUSIC_TITLE = "audio/music/music_ecran_chargement_debut.mp3";
    public static final String MUSIC_MENU_WAV = "audio/ui interface/menu.wav";
    public static final String MUSIC_HAMLET = "audio/music/debut_du_jeu.wav";
    public static final String MUSIC_FOREST = "audio/music/foret.wav";
    public static final String MUSIC_BOSS = "audio/music/boss.wav";
    public static final String MUSIC_BOSS_VICTORY = "audio/music/victoire.wav";

    public static final String AMBIENT_FOREST = "audio/ambient/foret.wav";
    public static final String AMBIENT_NIGHT = "audio/ambient/nuit.wav";
    public static final String AMBIENT_CRICKETS = "audio/ambient/crickets.wav";

    public static final String SFX_SWORD = "audio/sound effects/epee.wav";
    public static final String SFX_HIT = "audio/sound effects/coup.wav";
    public static final String SFX_TALK = "";   // son de dialogue désactivé
    public static final String SFX_POTION = "audio/sound effects/boisson_vie.wav";
    public static final String SFX_HEAL = "audio/sound effects/plus_de_vie.wav";
    public static final String SFX_DEATH = "audio/sound effects/fin_de_vie.wav";
    public static final String SFX_FOOTSTEP = "audio/sound effects/marche.wav";
    public static final String SFX_MONSTER = "audio/sound effects/monstre_2.wav";
    public static final String SFX_UI_SELECT = "audio/ui interface/selection.wav";
    public static final String SFX_REUSSITE_CHALLENGE = "audio/sound effects/reussite_challenge.wav"; 
   
    private Music music;
    private String musicPath;
    private Music ambient;
    private String ambientPath;
    private final Map<String, Sound> sounds = new HashMap<>();

    public void playMusic(String path) {
        if (path == null || path.isBlank()) {
            stopMusic();
            return;
        }
        if (path.equals(musicPath) && music != null) {
            if (!music.isPlaying()) {
                music.play();
            }
            return;
        }
        stopMusic();
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error("GameAudio", "Musique introuvable: " + path);
            return;
        }
        music = Gdx.audio.newMusic(Gdx.files.internal(path));
        music.setLooping(true);
        music.setVolume(0.4f);
        music.play();
        musicPath = path;
    } // <--- L'ACCOLADE QUI MANQUAIT ÉTAIT ICI !

    public void pauseMusic() {
        if (music != null && music.isPlaying()) {
            music.pause();
        }
        if (ambient != null && ambient.isPlaying()) {
            ambient.pause();
        }
    }

    public void resumeMusic() {
        if (music != null && !music.isPlaying()) {
            music.play();
        }
        if (ambient != null && !ambient.isPlaying()) {
            ambient.play();
        }
    }

    /** Musique de victoire boss : une fois, pas en boucle. */
    public void playMusicOnce(String path) {
        if (path == null || path.isBlank()) {
            stopMusic();
            return;
        }
        stopMusic();
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error("GameAudio", "Musique introuvable: " + path);
            return;
        }
        music = Gdx.audio.newMusic(Gdx.files.internal(path));
        music.setLooping(false);
        music.setVolume(0.45f);
        music.play();
        musicPath = path;
    }

    public void stopMusic() {
        if (music != null) {
            music.stop();
            music.dispose();
            music = null;
        }
        musicPath = null;
    }

    public void playAmbient(String path) {
        if (path == null || path.isBlank()) {
            stopAmbient();
            return;
        }
        if (path.equals(ambientPath) && ambient != null) {
            if (!ambient.isPlaying()) {
                ambient.play();
            }
            return;
        }
        stopAmbient();
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error("GameAudio", "Ambiance introuvable: " + path);
            return;
        }
        ambient = Gdx.audio.newMusic(Gdx.files.internal(path));
        ambient.setLooping(true);
        ambient.setVolume(0.22f);
        ambient.play();
        ambientPath = path;
    }

    public void stopAmbient() {
        if (ambient != null) {
            ambient.stop();
            ambient.dispose();
            ambient = null;
        }
        ambientPath = null;
    }

    public void playSfx(String path) {
        playSfx(path, 0.55f);
    }

    public void playSfx(String path, float volume) {
        if (path == null || path.isBlank()) {
            return;
        }
        Sound sound = sounds.get(path);
        if (sound == null) {
            if (!Gdx.files.internal(path).exists()) {
                Gdx.app.error("GameAudio", "Son introuvable: " + path);
                return;
            }
            sound = Gdx.audio.newSound(Gdx.files.internal(path));
            sounds.put(path, sound);
        }
        sound.play(Math.max(0f, Math.min(1f, volume)));
    }

    @Override
    public void dispose() {
        stopMusic();
        stopAmbient();
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
        sounds.clear();
    }
}