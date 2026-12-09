package com.twodgame;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.twodgame.rules.input.ControlPreset;
import com.twodgame.rules.input.GameAction;
import com.twodgame.rules.behavior.EnemyFactory;
import com.twodgame.rules.combat.Attack;
import com.twodgame.rules.entities.Campfire;
import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.EnemyType;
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
import com.twodgame.rules.items.Pickup;
import com.twodgame.rules.quest.DefeatTheMonster;
import com.twodgame.rules.quest.Dialogue;
import com.twodgame.rules.quest.EscortTheGirl;
import com.twodgame.rules.quest.FindTheGirl;
import com.twodgame.rules.quest.Quest;
import com.twodgame.rules.quest.ReturnToHamlet;
import com.twodgame.rules.quest.RunStats;
import com.twodgame.rules.quest.TakeTheSword;
import com.twodgame.rules.quest.TalkToShepherdess;
import com.twodgame.rules.world.TiledCollisionMap;
import com.twodgame.view.audio.GameAudio;
import com.twodgame.view.keyboard.KeyBindings;
import com.twodgame.view.keyboard.LibGdxInput;
import com.twodgame.view.lighting.AtmosphereMood;
import com.twodgame.view.lighting.AtmosphereOverlay;
import com.twodgame.view.lighting.LightSpot;
import com.twodgame.view.map.TiledMapView;
import com.twodgame.view.sprites.CharacterSprites;
import com.twodgame.view.sprites.Direction8;
import com.twodgame.view.sprites.DirectionalSheet;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Point d'entrée : titre, pause, cartes Tiled, quête, audio.
 */
public class Main extends ApplicationAdapter {

    private static final float DEATH_RESTART_SECONDS = 1.2f;
    private static final float FOOTSTEP_INTERVAL = 0.38f;
    private static final float SWORD_BANNER_SECONDS = 2.4f;
    private static final float BOSS_VICTORY_DELAY_SECONDS = 3.5f;
    /** Plafond dt : évite de sauter l'intro après une longue attente / alt-tab. */
    private static final float MAX_DELTA = 1f / 30f;
    /** Fin d'intro : héros assez visible depuis la gauche. */
    private static final float INTRO_VISIBLE_X = 36f;
    /** Marche d'entrée volontairement lente (l'intro démarre seulement après Entrée). */
    private static final float INTRO_SPEED = 42f;
    private static final float INTRO_START_X = -48f;
    private static final String TITLE_PATH = "ui/title.png";

    private enum Area {
        HAMLET, EDGE, FOREST, RETURN
    }

    private enum AppScreen {
        TITLE, PLAYING, PAUSED
    }

    private enum PausePage {
        ROOT, CONTROLS
    }

    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;
    private GlyphLayout glyphLayout;
    private OrthographicCamera hudCamera;
    private Viewport hudViewport;
    private Viewport titleViewport;
    private Texture titleTexture;
    private TiledMapView mapView;
    private TiledCollisionMap world;
    private GameAudio audio;
    private KeyBindings bindings;
    private AtmosphereOverlay atmosphere;
    private CharacterSprites characters;
    private final List<LightSpot> lightSpots = new ArrayList<>();
    private Player player;
    private LibGdxInput input;
    private EventBus bus;
    private Quest quest;
    private RunStats stats;
    private Shepherdess shepherdess;
    private LittleGirl littleGirl;
    private Campfire campfire;
    private Attack activeAttack;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Pickup> pickups = new ArrayList<>();
    private float deathTimer;
    private boolean deathSfxPlayed;
    private float footstepTimer;
    private float statusBannerTimer;
    private String statusBannerText;
    private boolean bossVictoryPending;
    private float bossVictoryTimer;
    private Area area = Area.HAMLET;
    private boolean edgeFilled;
    private boolean forestFilled;
    private boolean returnFilled;
    private boolean campfireSpawned;
    private boolean returnPathSignaled;
    private boolean introPending;
    private boolean introActive;
    private float introTargetX;
    private boolean endingCutsceneActive;
    private float endingHeroTargetX;
    private float endingHeroTargetY;
    private float endingGirlTargetX;
    private float endingGirlTargetY;
    private AppScreen appScreen = AppScreen.TITLE;
    private PausePage pausePage = PausePage.ROOT;
    private int pauseIndex;
    private boolean waitingRebind;
    private boolean runStarted;
    private float titleAnimTime;
    private float walkAnimTime;

    @Override
    public void create() {
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        glyphLayout = new GlyphLayout();
        hudCamera = new OrthographicCamera();
        hudViewport = new ScreenViewport(hudCamera);
        titleViewport = new FitViewport(960f, 640f);
        bindings = new KeyBindings();
        input = new LibGdxInput(bindings);
        audio = new GameAudio();
        atmosphere = new AtmosphereOverlay(shapes);
        characters = new CharacterSprites();
        if (Gdx.files.internal(TITLE_PATH).exists()) {
            titleTexture = new Texture(Gdx.files.internal(TITLE_PATH));
        }
        audio.stopAmbient();
        String titleMusic = Gdx.files.internal(GameAudio.MUSIC_TITLE).exists()
                ? GameAudio.MUSIC_TITLE
                : GameAudio.MUSIC_MENU_WAV;
        audio.playMusic(titleMusic);
        appScreen = AppScreen.TITLE;
        input.setGameplayEnabled(false);
    }

    private void startRun() {
        bus = new EventBus();
        quest = new Quest();
        stats = new RunStats();
        bus.subscribe(quest);
        bus.subscribe(stats);

        player = null;
        shepherdess = null;
        littleGirl = null;
        campfire = null;
        enemies.clear();
        pickups.clear();
        activeAttack = null;
        deathTimer = 0f;
        deathSfxPlayed = false;
        footstepTimer = 0f;
        statusBannerTimer = 0f;
        statusBannerText = null;
        bossVictoryPending = false;
        bossVictoryTimer = 0f;
        edgeFilled = false;
        forestFilled = false;
        returnFilled = false;
        campfireSpawned = false;
        returnPathSignaled = false;
        introPending = true;
        introActive = false;
        endingCutsceneActive = false;
        runStarted = true;
        appScreen = AppScreen.PLAYING;
        // Pendant l'intro : pas de contrôle joueur (réactivé à la fin de updateIntro).
        input.setGameplayEnabled(true);
        input.setMovementEnabled(false);

        loadArea(Area.HAMLET, true);
    }

    private void updateTitleScreen() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), MAX_DELTA);
        titleAnimTime += delta;
        // L'intro du héros ne tourne PAS ici : elle commence seulement dans startRun() après Entrée.
        if (input.wantsConfirm() || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            audio.playSfx(GameAudio.SFX_UI_SELECT);
            startRun();
        }
    }

    private void drawTitleScreen() {
        ScreenUtils.clear(0.02f, 0.03f, 0.05f, 1f);
        titleViewport.apply();
        float worldW = titleViewport.getWorldWidth();
        float worldH = titleViewport.getWorldHeight();

        batch.setProjectionMatrix(titleViewport.getCamera().combined);
        batch.begin();
        if (titleTexture != null) {
            batch.draw(titleTexture, 0f, 0f, worldW, worldH);
        } else {
            font.getData().setScale(2f);
            font.setColor(Color.WHITE);
            font.draw(batch, "LOST IN THE WOOD", 0f, worldH * 0.55f, worldW, Align.center, false);
        }
        batch.end();

        // Masque léger sur le texte figé de l'affiche, puis phrase animée par-dessus.
        float bandH = 56f;
        float bandY = 28f;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(titleViewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.12f, 0.18f, 0.10f, 0.55f);
        shapes.rect(worldW * 0.12f, bandY, worldW * 0.76f, bandH);
        shapes.end();

        drawTitlePrompt(worldW, bandY + bandH * 0.72f);
    }

    /** « APPUIE SUR ENTREE » : clignote + pulse pour attirer l'œil. */
    private void drawTitlePrompt(float worldW, float textY) {
        float wave = 0.5f + 0.5f * MathUtils.sin(titleAnimTime * 5.2f);
        float alpha = 0.35f + 0.65f * wave;
        float scale = 1.55f + 0.18f * wave;
        String prompt = "APPUIE SUR ENTRÉE";

        batch.setProjectionMatrix(titleViewport.getCamera().combined);
        batch.begin();
        font.getData().setScale(scale);

        glyphLayout.setText(font, prompt);
        float x = (worldW - glyphLayout.width) * 0.5f;

        font.setColor(0f, 0f, 0f, alpha);
        font.draw(batch, prompt, x + 3f, textY - 3f);
        font.setColor(1f, 0.95f, 0.45f, alpha);
        font.draw(batch, prompt, x + 1f, textY - 1f);
        font.setColor(1f, 1f, 1f, alpha);
        font.draw(batch, prompt, x, textY);

        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void openPause() {
        appScreen = AppScreen.PAUSED;
        pausePage = PausePage.ROOT;
        pauseIndex = 0;
        waitingRebind = false;
        input.setGameplayEnabled(false);
        input.setMovementEnabled(false);
        audio.playSfx(GameAudio.SFX_UI_SELECT);
    }

    private void closePause() {
        appScreen = AppScreen.PLAYING;
        waitingRebind = false;
        input.setGameplayEnabled(true);
        input.setMovementEnabled(!introActive);
    }

    private void updatePauseMenu() {
        if (waitingRebind) {
            captureRebindKey();
            return;
        }

        if (input.wantsPause()) {
            if (pausePage == PausePage.CONTROLS) {
                pausePage = PausePage.ROOT;
                pauseIndex = 1;
            } else {
                closePause();
            }
            return;
        }

        GameAction[] actions = bindings.rebindableActions();
        int maxIndex = pausePage == PausePage.ROOT ? 3 : actions.length + 1;
        if (Gdx.input.isKeyJustPressed(bindings.keyCode(GameAction.MOVE_UP))
                || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            pauseIndex = Math.floorMod(pauseIndex - 1, maxIndex + 1);
            audio.playSfx(GameAudio.SFX_UI_SELECT);
        }
        if (Gdx.input.isKeyJustPressed(bindings.keyCode(GameAction.MOVE_DOWN))
                || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            pauseIndex = Math.floorMod(pauseIndex + 1, maxIndex + 1);
            audio.playSfx(GameAudio.SFX_UI_SELECT);
        }

        if (pausePage == PausePage.CONTROLS && pauseIndex == 0) {
            if (Gdx.input.isKeyJustPressed(bindings.keyCode(GameAction.MOVE_LEFT))
                    || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
                cyclePreset(-1);
            }
            if (Gdx.input.isKeyJustPressed(bindings.keyCode(GameAction.MOVE_RIGHT))
                    || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
                cyclePreset(1);
            }
        }

        if (input.wantsConfirm() || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            activatePauseItem();
        }
    }

    private void cyclePreset(int delta) {
        ControlPreset[] values = ControlPreset.values();
        int index = bindings.getPreset().ordinal() + delta;
        index = Math.floorMod(index, values.length);
        bindings.applyPreset(values[index]);
        audio.playSfx(GameAudio.SFX_UI_SELECT);
    }

    private void activatePauseItem() {
        if (pausePage == PausePage.ROOT) {
            switch (pauseIndex) {
                case 0 -> closePause();                       // Reprendre
                case 1 -> {                                    // Recommencer (NOUVEAU)
                    // Reset audio (évite que la musique de mort/ambiance continue)
                    audio.stopMusic();
                    audio.stopAmbient();
                    // Relance complète : startRun() reset quest, enemies, player, timers...
                    startRun();
                    // Fermer la pause pour rendre la main au joueur
                    closePause();
                }
                case 2 -> {                                    // Touches (était case 1)
                    pausePage = PausePage.CONTROLS;
                    pauseIndex = 0;
                }
                case 3 -> Gdx.app.exit();                      // Quitter (était case 2)
                default -> {}
            }
            return;
        }

        GameAction[] actions = bindings.rebindableActions();
        if (pauseIndex == 0) {
            cyclePreset(1);
            return;
        }
        if (pauseIndex == actions.length + 1) {
            pausePage = PausePage.ROOT;
            pauseIndex = 1;
            return;
        }
        waitingRebind = true;
    }

    private void captureRebindKey() {
        GameAction[] actions = bindings.rebindableActions();
        int actionIndex = pauseIndex - 1;
        if (actionIndex < 0 || actionIndex >= actions.length) {
            waitingRebind = false;
            return;
        }
        for (int code = 0; code < 256; code++) {
            if (Gdx.input.isKeyJustPressed(code)) {
                if (code == Input.Keys.ESCAPE) {
                    waitingRebind = false;
                    return;
                }
                bindings.rebind(actions[actionIndex], code);
                waitingRebind = false;
                audio.playSfx(GameAudio.SFX_UI_SELECT);
                return;
            }
        }
    }

    private void drawPauseOverlay() {
        float w = hudViewport.getWorldWidth();
        float h = hudViewport.getWorldHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(hudCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.62f);
        shapes.rect(0f, 0f, w, h);
        float panelW = Math.min(420f, w * 0.7f);
        float panelH = pausePage == PausePage.ROOT ? 242f : 340f;
        float panelX = (w - panelW) * 0.5f;
        float panelY = (h - panelH) * 0.5f;
        shapes.setColor(0.05f, 0.07f, 0.09f, 0.92f);
        shapes.rect(panelX, panelY, panelW, panelH);
        shapes.end();

        hudViewport.apply();
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        font.getData().setScale(1.3f);
        font.setColor(Color.WHITE);
        font.draw(batch, pausePage == PausePage.ROOT ? "PAUSE" : "TOUCHES", panelX, panelY + panelH - 18f, panelW, Align.center, false);
        font.getData().setScale(1.05f);

        float lineY = panelY + panelH - 55f;
        if (pausePage == PausePage.ROOT) {
            drawPauseLine(panelX, lineY, panelW, 0, "Reprendre");
            drawPauseLine(panelX, lineY - 32f, panelW, 1, "Nouvelle partie");
            drawPauseLine(panelX, lineY - 64f, panelW, 2, "Touches");
            drawPauseLine(panelX, lineY - 96f, panelW, 3, "Quitter");
            font.getData().setScale(0.9f);
            font.setColor(0.75f, 0.75f, 0.75f, 1f);
            font.draw(batch, "Esc = fermer", panelX, panelY + 24f, panelW, Align.center, false);
        } else {
            String presetLine = "Preset: < " + bindings.getPreset().label() + " >";
            drawPauseLine(panelX, lineY, panelW, 0, presetLine);
            GameAction[] actions = bindings.rebindableActions();
            for (int i = 0; i < actions.length; i++) {
                String row = actions[i].label() + " : " + bindings.keyName(actions[i]);
                if (waitingRebind && pauseIndex == i + 1) {
                    row = actions[i].label() + " : ...";
                }
                drawPauseLine(panelX, lineY - 28f * (i + 1), panelW, i + 1, row);
            }
            drawPauseLine(panelX, lineY - 28f * (actions.length + 1), panelW, actions.length + 1, "Retour");
            font.getData().setScale(0.85f);
            font.setColor(0.75f, 0.75f, 0.75f, 1f);
            String tip = waitingRebind ? "Appuie sur une touche (Esc = annuler)" : "Entrée = choisir / rebind";
            font.draw(batch, tip, panelX, panelY + 22f, panelW, Align.center, false);
        }
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void drawPauseLine(float x, float y, float w, int index, String text) {
        boolean selected = pauseIndex == index;
        font.setColor(selected ? new Color(1f, 0.9f, 0.35f, 1f) : Color.WHITE);
        String prefix = selected ? "> " : "  ";
        font.draw(batch, prefix + text, x + 24f, y, w - 48f, Align.left, false);
    }

    private void loadArea(Area next, boolean placeAtSpawn) {
        if (mapView != null) {
            mapView.dispose();
        }
        area = next;

        switch (next) {
            case HAMLET -> {
                mapView = new TiledMapView(TiledMapView.ACTE1_PATH, TiledMapView.CameraMode.FIXED);
                audio.playMusic(GameAudio.MUSIC_HAMLET);
            }
            case EDGE -> {
                mapView = new TiledMapView(TiledMapView.ACTE2_PATH, TiledMapView.CameraMode.FOLLOW);
                audio.playMusic(GameAudio.MUSIC_FOREST);
            }
            case FOREST -> {
                mapView = new TiledMapView(TiledMapView.ACTE3_PATH, TiledMapView.CameraMode.FOLLOW);
                audio.playMusic(GameAudio.MUSIC_FOREST);
            }
            case RETURN -> {
                mapView = new TiledMapView(TiledMapView.ACTE4_PATH, TiledMapView.CameraMode.FIXED);
                audio.playMusic(GameAudio.MUSIC_BOSS);
            }
        }
        syncAmbientForArea(next);

        world = mapView.getCollisions();
        Vector2 spawn = pointOr(mapView.findPoint("spawn_player"), 24f, 184f);

        if (player == null) {
            player = new Player(spawn.x, spawn.y);
            player.setInput(input);
        } else if (placeAtSpawn) {
            player.setPosition(spawn.x, spawn.y);
        }
        player.setWorld(world);
        world.setPlayer(player);

        enemies.clear();
        pickups.clear();
        activeAttack = null;
        campfire = null;
        shepherdess = null;
        introActive = false;
        endingCutsceneActive = false;
        bossVictoryPending = false;

        if (next == Area.HAMLET && introPending) {
            introTargetX = Math.max(spawn.x, INTRO_VISIBLE_X);
            player.setPosition(INTRO_START_X, spawn.y);
            introActive = true;
            introPending = false;
            input.setMovementEnabled(false);
        }

        if (next != Area.FOREST && next != Area.RETURN) {
            // La fille ne reste au hameau que lors du retour final auprès de la bergère.
            boolean keepForEnding = next == Area.HAMLET
                    && quest != null
                    && (quest.stage() instanceof ReturnToHamlet || quest.isFinished());
            if (next == Area.HAMLET && !keepForEnding) {
                littleGirl = null;
            }
        }

        fillAreaContent();
        // Important : après l'écran titre, le viewport carte doit prendre la taille fenêtre
        // sinon la map reste noire (HUD OK, tuiles invisibles).
        mapView.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        mapView.follow(player.getX() + player.getWidth() * 0.5f, player.getY() + player.getHeight() * 0.5f);
    }

    private void fillAreaContent() {
        switch (area) {
            case HAMLET -> {
                Vector2 bergere = pointOr(mapView.findPoint("bergere"), 218f, 181f);
                shepherdess = new Shepherdess(bergere.x, bergere.y);
                if (!(quest.stage() instanceof TalkToShepherdess)) {
                    shepherdess.markQuestAlreadyGiven();
                }
                if (quest.stage() instanceof ReturnToHamlet || quest.isFinished()) {
                    Vector2 fire = pointOr(mapView.findPoint("feu_de_camp"), 248f, 205f);
                    campfire = new Campfire(fire.x, fire.y);
                    campfireSpawned = true;
                    if (quest.isFinished()) {
                        if (littleGirl != null) {
                            littleGirl.setPosition(bergere.x + 14f, bergere.y);
                            littleGirl.setWorld(null);
                        }
                    } else {
                        // Cinématique de retour : arrivée naturelle depuis la droite (sortie forêt)
                        Vector2 rightEntry = pointOr(mapView.findPoint("sortie_foret"), 472f, 136f);
                        float startX = Math.max(448f, rightEntry.x - 6f);
                        float startY = rightEntry.y;
                        player.setPosition(startX, startY);
                        player.setFacing(-1f, 0f);
                        endingHeroTargetX = bergere.x + 36f;
                        endingHeroTargetY = bergere.y;

                        if (littleGirl == null) {
                            littleGirl = new LittleGirl(startX + 12f, startY);
                        } else {
                            littleGirl.setPosition(startX + 12f, startY);
                        }
                        littleGirl.setWorld(null);
                        endingGirlTargetX = bergere.x + 14f;
                        endingGirlTargetY = bergere.y;
                        endingCutsceneActive = true;
                        input.setMovementEnabled(false);
                    }
                }
            }
            case EDGE -> {
                if (!edgeFilled) {
                    Vector2 sword = mapView.findPoint("epee");
                    if (sword != null && quest.stage() instanceof TakeTheSword) {
                        pickups.add(Pickup.sword(sword.x, sword.y));
                    } else if (sword != null && !player.hasSword()) {
                        pickups.add(Pickup.sword(sword.x, sword.y));
                    }
                    spawnEnemiesFromMap(new EnemyKind[]{EnemyKind.WOLF, EnemyKind.WISP});
                    Vector2 bearSpot = mapView.findPoint("spawn_ours");
                    if (bearSpot != null) {
                        enemies.add(bind(EnemyFactory.bear(bearSpot.x, bearSpot.y)));
                    }

                    if (!player.hasSword()) {
                        showBanner("Une épée est plantée dans une souche... Ramasse-la !", 3.5f);
                    }
                    edgeFilled = true;
                }
            }
            case FOREST -> {
                if (!forestFilled) {
                    Vector2 potion = mapView.findPoint("potion");
                    if (potion != null) {
                        pickups.add(Pickup.potion(potion.x, potion.y));
                    }
                    spawnEnemiesFromMap(new EnemyKind[]{
                            EnemyKind.WOLF, EnemyKind.BOAR, EnemyKind.WISP, EnemyKind.WOLF, EnemyKind.BOAR
                    });
                    Vector2 girl = pointOr(mapView.findPoint("petite_fille"), 552f, 168f);
                    littleGirl = new LittleGirl(girl.x, girl.y);
                    littleGirl.setWorld(world);
                    forestFilled = true;
                } else if (littleGirl != null) {
                    littleGirl.setWorld(world);
                }
            }
            case RETURN -> {
                if (!returnFilled) {
                    Vector2 boss = pointOr(mapView.findPoint("spawn_boss"), 184f, 168f);
                    enemies.add(bind(EnemyFactory.forestMonster(boss.x, boss.y)));
                    if (littleGirl != null) {
                        Vector2 child = pointOr(mapView.findPoint("spawn_enfant"), 456f, 184f);
                        littleGirl.setPosition(child.x, child.y);
                        littleGirl.setWorld(world);
                    }
                    returnFilled = true;
                }
                if (!returnPathSignaled) {
                    bus.publish(new ReturnPathEntered());
                    returnPathSignaled = true;
                }
            }
        }
    }

    private enum EnemyKind {
        WOLF, BOAR, WISP
    }

    private void spawnEnemiesFromMap(EnemyKind[] cycle) {
        List<Vector2> spots = mapView.findAllPoints("spawn_ennemi");
        for (int i = 0; i < spots.size(); i++) {
            Vector2 spot = spots.get(i);
            EnemyKind kind = cycle[i % cycle.length];
            Enemy enemy = switch (kind) {
                case WOLF -> EnemyFactory.wolf(spot.x, spot.y);
                case BOAR -> EnemyFactory.boar(spot.x, spot.y);
                case WISP -> EnemyFactory.wisp(spot.x, spot.y);
            };
            enemies.add(bind(enemy));
        }
    }

    private Enemy bind(Enemy enemy) {
        enemy.setWorld(world);
        return enemy;
    }

    private static Vector2 pointOr(Vector2 found, float x, float y) {
        return found != null ? found : new Vector2(x, y);
    }

    @Override
    public void resize(int width, int height) {
        if (mapView != null) {
            mapView.resize(width, height);
        }
        hudViewport.update(width, height, true);
        titleViewport.update(width, height, true);
    }

    @Override
    public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), MAX_DELTA);

        if (appScreen == AppScreen.TITLE) {
            updateTitleScreen();
            drawTitleScreen();
            return;
        }

        if (appScreen == AppScreen.PAUSED) {
            updatePauseMenu();
            draw();
            drawPauseOverlay();
            return;
        }

        if (input.wantsPause() && !introActive && !endingCutsceneActive) {
            openPause();
            return;
        }

        stats.update(delta);
        walkAnimTime += delta;
        if (statusBannerTimer > 0f) {
            statusBannerTimer = Math.max(0f, statusBannerTimer - delta);
            if (statusBannerTimer <= 0f) {
                statusBannerText = null;
            }
        }
        syncQuestWorld(delta);
        if (!introActive && !endingCutsceneActive) {
            checkMapTransitions();
        }

        boolean inDialogue = shepherdess != null && shepherdess.isInDialogue();
        boolean inCutscene = introActive || endingCutsceneActive;
        input.setMovementEnabled(!inCutscene && !inDialogue);
        input.setGameplayEnabled(true);

        if (player.isDead()) {
            if (!deathSfxPlayed) {
                audio.playSfx(GameAudio.SFX_DEATH);
                deathSfxPlayed = true;
            }
            deathTimer += delta;
            if (deathTimer >= DEATH_RESTART_SECONDS) {
                startRun();
            }
        } else if (introActive) {
            updateIntro(delta);
        } else if (endingCutsceneActive) {
            updateEndingCutscene(delta);
        } else if (!inDialogue && !quest.isFinished()) {
            player.update(delta);
            updateFootsteps(delta);
            Attack swung = player.pollAttack();
            if (swung != null) {
                activeAttack = swung;
                audio.playSfx(GameAudio.SFX_SWORD);
            }
        }

        if (!inCutscene && !player.isDead() && shepherdess != null) {
            applyShepherdessResult(shepherdess.updateProximity(player, quest));
            shepherdess.update(delta);
        }

        if (!inCutscene && !player.isDead() && input.wantsInteract()) {
            handleInteract();
        }

        if (player.pollSwordEquipped()) {
            bus.publish(new SwordPickedUp());
            showBanner("Epee equipee — Espace pour frapper", SWORD_BANNER_SECONDS);
            // Son de récupération : on utilise SFX_POTION (boisson) au lieu de SFX_SWORD
            // pour distinguer le pickup du bruit des coups d'épée en combat (ligne ~688).
            audio.playSfx(GameAudio.SFX_POTION);
        }

        if (littleGirl != null) {
            littleGirl.update(delta);
            if (littleGirl.pollJustRevealed()) {
                bus.publish(new GirlFound());
                audio.playSfx(GameAudio.SFX_TALK);
                showBanner("Petite fille retrouvee ! Ramene-la vers la sortie a gauche", 3.0f);
            }
        }

        if (campfire != null) {
            campfire.update(delta);
        }

        if (activeAttack != null) {
            activeAttack.update(delta);
            for (Enemy enemy : enemies) {
                if (enemy.isActive()) {
                    int hpBefore = enemy.getHp();
                    activeAttack.applyTo(enemy);
                    if (enemy.getHp() < hpBefore && !enemy.isDead()) {
                        audio.playSfx(GameAudio.SFX_HIT);
                    }
                }
            }
            if (!activeAttack.isActive()) {
                activeAttack = null;
            }
        }

        Iterator<Enemy> enemyIt = enemies.iterator();
        while (enemyIt.hasNext()) {
            Enemy enemy = enemyIt.next();
            if (enemy.isDead()) {
                handleEnemyDefeated(enemy);
                enemyIt.remove();
                continue;
            }
            if (!enemy.isActive()) {
                continue;
            }
            if (!inDialogue) {
                enemy.update(delta);
                separateFromPlayer(enemy);
            }
        }

        Iterator<Pickup> it = pickups.iterator();
        while (it.hasNext()) {
            Pickup pickup = it.next();
            pickup.update(delta);
            boolean wasActive = pickup.isActive();
            boolean potion = pickup.isPotion();
            if (!player.isDead() && !inDialogue) {
                pickup.tryCollect(player);
            }
            if (wasActive && !pickup.isActive() && potion) {
                audio.playSfx(GameAudio.SFX_POTION);
                showBanner("Potion de baies (+1 PV)", 1.8f);
            }
            if (!pickup.isActive()) {
                it.remove();
            }
        }

        mapView.follow(
                player.getX() + player.getWidth() * 0.5f,
                player.getY() + player.getHeight() * 0.5f
        );
        draw();
    }

    private void showBanner(String text, float seconds) {
        statusBannerText = text;
        statusBannerTimer = seconds;
    }

    /** Évite que les sprites des ennemis et du héros ne se superposent. */
    private void separateFromPlayer(Enemy enemy) {
        if (player == null || player.isDead() || enemy == null || !enemy.isActive()) {
            return;
        }
        float minDist = switch (enemy.getType()) {
            case MONSTER -> 23f;
            case WOLF, BOAR -> 17f;
            case WISP -> 12f;
            case BEAR -> 19f;
        };
        float px = player.getX() + player.getWidth() * 0.5f;
        float py = player.getY() + player.getHeight() * 0.5f;
        float ex = enemy.getX() + enemy.getWidth() * 0.5f;
        float ey = enemy.getY() + enemy.getHeight() * 0.5f;
        float dx = ex - px;
        float dy = ey - py;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist >= minDist) {
            return;
        }
        float nx;
        float ny;
        if (dist < 0.01f) {
            nx = -player.getFacingX();
            ny = -player.getFacingY();
            if (nx * nx + ny * ny < 0.01f) {
                nx = 1f;
                ny = 0f;
            }
        } else {
            nx = dx / dist;
            ny = dy / dist;
        }
        float push = minDist - dist;
        float targetX = enemy.getX() + nx * push;
        float targetY = enemy.getY() + ny * push;
        if (world == null || !world.blocked(targetX, targetY, enemy.getWidth(), enemy.getHeight())) {
            enemy.setPosition(targetX, targetY);
        } else if (!world.blocked(targetX, enemy.getY(), enemy.getWidth(), enemy.getHeight())) {
            enemy.setPosition(targetX, enemy.getY());
        } else if (!world.blocked(enemy.getX(), targetY, enemy.getWidth(), enemy.getHeight())) {
            enemy.setPosition(enemy.getX(), targetY);
        }
    }

    private void handleEnemyDefeated(Enemy enemy) {
        if (enemy.getType() == EnemyType.MONSTER) {
            bus.publish(new MonsterDefeated());
            audio.playSfx(GameAudio.SFX_MONSTER);
            audio.playMusicOnce(GameAudio.MUSIC_BOSS_VICTORY);
            bossVictoryPending = true;
            bossVictoryTimer = BOSS_VICTORY_DELAY_SECONDS;
            showBanner("Monstre vaincu ! Retour au hameau...", 3.2f);
        } else {
            bus.publish(new BeastDefeated());
            if (enemy.dropsPotion()) {
                float dropX = enemy.getX() + (enemy.getWidth() - Pickup.DEFAULT_SIZE) * 0.5f;
                float dropY = enemy.getY() + (enemy.getHeight() - Pickup.DEFAULT_SIZE) * 0.5f;
                pickups.add(Pickup.potionDroppedByEnemy(dropX, dropY));
            }
            audio.playSfx(GameAudio.SFX_HIT);
        }
    }

    private void syncQuestWorld(float delta) {
        if (area == Area.HAMLET
                && quest.stage() instanceof ReturnToHamlet
                && !campfireSpawned) {
            Vector2 fire = pointOr(mapView.findPoint("feu_de_camp"), 248f, 205f);
            campfire = new Campfire(fire.x, fire.y);
            campfireSpawned = true;
        }

        if (quest.isFinished()) {
            stats.stop();
        }

        if (area == Area.RETURN && bossVictoryPending) {
            bossVictoryTimer -= delta;
            if (bossVictoryTimer <= 0f) {
                bossVictoryPending = false;
                loadArea(Area.HAMLET, true);
            }
        }
    }

    private void updateIntro(float delta) {
        // delta déjà plafonné : même après 1 h sur le titre, l'intro se joue entière.
        float nextX = player.getX() + INTRO_SPEED * delta;
        if (nextX >= introTargetX) {
            player.setPosition(introTargetX, player.getY());
            introActive = false;
            input.setMovementEnabled(true);
        } else {
            player.setPosition(nextX, player.getY());
        }
    }

    private void updateEndingCutscene(float delta) {
        boolean girlArrived = true;
        if (littleGirl != null) {
            girlArrived = moveTowardTarget(littleGirl, endingGirlTargetX, endingGirlTargetY, 76f * delta);
        }
        boolean heroArrived = moveTowardTarget(player, endingHeroTargetX, endingHeroTargetY, 62f * delta);
        player.setFacing(-1f, 0f);

        if (girlArrived && heroArrived) {
            endingCutsceneActive = false;
            if (shepherdess != null) {
                applyShepherdessResult(shepherdess.startEndingDialogue(player, quest));
            }
        }
    }

    private static boolean moveTowardTarget(com.twodgame.rules.entities.Entity entity, float targetX, float targetY, float step) {
        float dx = targetX - entity.getX();
        float dy = targetY - entity.getY();
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist <= step || dist < 0.5f) {
            entity.setPosition(targetX, targetY);
            return true;
        }
        entity.setPosition(entity.getX() + (dx / dist) * step, entity.getY() + (dy / dist) * step);
        return false;
    }

    private void checkMapTransitions() {
        if (player.isDead() || quest.isFinished() || introActive) {
            return;
        }
        if (shepherdess != null && shepherdess.isInDialogue()) {
            return;
        }

        if (area == Area.HAMLET
                && !(quest.stage() instanceof TalkToShepherdess)
                && mapView.overlapsTrigger(
                "sortie_foret",
                player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
            loadArea(Area.EDGE, true);
            return;
        }

        if (area == Area.EDGE
                && mapView.overlapsTrigger(
                "sortie_foret_profonde",
                player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
            if (!player.hasSword()) {
                showBanner("Prends l'epee avant d'entrer dans la foret", 2.0f);
                return;
            }
            loadArea(Area.FOREST, true);
            return;
        }

        if (area == Area.FOREST
                && canLeaveForest()
                && mapView.overlapsTrigger(
                "sortie_retour",
                player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
            loadArea(Area.RETURN, true);
            return;
        }

        if (area == Area.RETURN
                && quest.stage() instanceof ReturnToHamlet
                && mapView.overlapsTrigger(
                "sortie_hameau",
                player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
            bossVictoryPending = false;
            loadArea(Area.HAMLET, true);
        }
    }

    private boolean canLeaveForest() {
        if (quest.stage() instanceof EscortTheGirl
                || quest.stage() instanceof DefeatTheMonster
                || quest.stage() instanceof ReturnToHamlet) {
            return true;
        }
        return littleGirl != null && !littleGirl.isHidden();
    }

    private void handleInteract() {
        if (shepherdess != null) {
            applyShepherdessResult(shepherdess.tryInteract(player, quest));
        }

        if (littleGirl != null && quest.stage() instanceof FindTheGirl) {
            littleGirl.tryInteract(player);
        }
    }

    private void applyShepherdessResult(Shepherdess.InteractResult result) {
        switch (result) {
            case QUEST_DIALOGUE_DONE -> {
                bus.publish(new ShepherdessTalked());
                audio.playSfx(GameAudio.SFX_TALK);
            }
            case ENDING_DONE -> {
                bus.publish(new QuestCompleted());
                stats.stop();
                // Fin du jeu : enfant ramené à sa mère, son de réussite du challenge
                audio.stopAmbient();
                audio.playSfx(GameAudio.SFX_REUSSITE_CHALLENGE);
            }
            case DIALOGUE_STARTED, DIALOGUE_ADVANCED, ENCOURAGEMENT -> audio.playSfx(GameAudio.SFX_TALK);
            default -> {
            }
        }
    }

    private void drawWorldCharacters() {
        if (shepherdess != null) {
            drawSheet(
                    characters.shepherdess(),
                    shepherdess.getX(),
                    shepherdess.getY(),
                    shepherdess.getWidth(),
                    shepherdess.getHeight(),
                    faceToward(shepherdess.getX(), shepherdess.getY(), shepherdess.getWidth(), shepherdess.getHeight()),
                    1f,
                    1f,
                    false,
                    0f
            );
        }

        if (littleGirl != null && littleGirl.isActive()) {
            float alpha = littleGirl.isHidden() ? 0.40f : 1f;
            boolean girlWalking = isLittleGirlWalking();
            drawSheet(
                    characters.littleGirl(),
                    littleGirl.getX(),
                    littleGirl.getY(),
                    littleGirl.getWidth(),
                    littleGirl.getHeight(),
                    faceToward(littleGirl.getX(), littleGirl.getY(), littleGirl.getWidth(), littleGirl.getHeight()),
                    1f,
                    alpha,
                    girlWalking,
                    1.2f
            );
        }

        int enemyIdx = 0;
        for (Enemy enemy : enemies) {
            enemyIdx++;
            if (!enemy.isActive()) {
                continue;
            }
            boolean enemyWalking = isEnemyWalking(enemy);
            float enemyAlpha = enemy.isInvincible() ? 0.55f : 1f;
            drawSheet(
                    characters.forEnemy(enemy.getType()),
                    enemy.getX(),
                    enemy.getY(),
                    enemy.getWidth(),
                    enemy.getHeight(),
                    faceToward(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight()),
                    1f,
                    enemyAlpha,
                    enemyWalking,
                    enemyIdx * 1.7f
            );
        }

        if (!player.isDead()) {
            float alpha = player.isInvincible() ? 0.55f : 1f;
            boolean heroWalking = isHeroWalking();
            drawSheet(
                    characters.hero(),
                    player.getX(),
                    player.getY(),
                    player.getWidth(),
                    player.getHeight(),
                    Direction8.fromFacing(player.getFacingX(), player.getFacingY()),
                    1f,
                    alpha,
                    heroWalking,
                    0f
            );
        }
    }

    private boolean isHeroWalking() {
        if (player == null || player.isDead()) {
            return false;
        }
        if (introActive) {
            return true;
        }
        if (endingCutsceneActive) {
            return Math.abs(player.getX() - endingHeroTargetX) > 1f
                    || Math.abs(player.getY() - endingHeroTargetY) > 1f;
        }
        if (quest.isFinished() || (shepherdess != null && shepherdess.isInDialogue())) {
            return false;
        }
        float mx = input.moveX();
        float my = input.moveY();
        return mx * mx + my * my > 0.01f;
    }

    private boolean isLittleGirlWalking() {
        if (littleGirl == null || !littleGirl.isActive() || littleGirl.isHidden() || player == null) {
            return false;
        }
        if (endingCutsceneActive) {
            return Math.abs(littleGirl.getX() - endingGirlTargetX) > 1f
                    || Math.abs(littleGirl.getY() - endingGirlTargetY) > 1f;
        }
        if (area == Area.HAMLET) {
            return false;
        }
        float dx = (player.getX() + player.getWidth() * 0.5f) - (littleGirl.getX() + littleGirl.getWidth() * 0.5f);
        float dy = (player.getY() + player.getHeight() * 0.5f) - (littleGirl.getY() + littleGirl.getHeight() * 0.5f);
        return dx * dx + dy * dy > 30f * 30f;
    }

    private boolean isEnemyWalking(Enemy enemy) {
        if (enemy == null || !enemy.isActive() || player == null || player.isDead()) {
            return false;
        }
        if (shepherdess != null && shepherdess.isInDialogue()) {
            return false;
        }
        return switch (enemy.getType()) {
            case BOAR -> enemy.isCharging();
            case WISP -> true;
            case WOLF -> {
                float dx = (player.getX() + player.getWidth() * 0.5f) - (enemy.getX() + enemy.getWidth() * 0.5f);
                float dy = (player.getY() + player.getHeight() * 0.5f) - (enemy.getY() + enemy.getHeight() * 0.5f);
                float d2 = dx * dx + dy * dy;
                yield d2 > 19f * 19f && d2 <= 140f * 140f;
            }
            case BEAR -> {
                float dx = (player.getX() + player.getWidth() * 0.5f) - (enemy.getX() + enemy.getWidth() * 0.5f);
                float dy = (player.getY() + player.getHeight() * 0.5f) - (enemy.getY() + enemy.getHeight() * 0.5f);
                float d2 = dx * dx + dy * dy;
                yield d2 > 19f * 19f && d2 <= 70f * 70f;
            }
            case MONSTER -> {
                float dx = (player.getX() + player.getWidth() * 0.5f) - (enemy.getX() + enemy.getWidth() * 0.5f);
                float dy = (player.getY() + player.getHeight() * 0.5f) - (enemy.getY() + enemy.getHeight() * 0.5f);
                float d2 = dx * dx + dy * dy;
                yield d2 > 25f * 25f && d2 <= 220f * 220f;
            }
        };
    }

    private void drawSheet(
            DirectionalSheet sheet,
            float x,
            float y,
            float width,
            float height,
            int direction,
            float scale,
            float alpha,
            boolean walking,
            float phaseOffset
    ) {
        if (sheet == null) {
            return;
        }
        float cx = x + width * 0.5f;
        float cy = y + height * 0.5f;
        if (!walking) {
            sheet.drawCentered(batch, cx, cy, direction, scale, alpha);
            return;
        }
        float phase = walkAnimTime * 14.5f + phaseOffset;
        float bounce = Math.abs(MathUtils.sin(phase));
        float bobY = bounce * 2.5f;
        float tilt = MathUtils.sin(phase) * 6.0f;
        float scaleX = 1.04f - 0.07f * bounce;
        float scaleY = 0.95f + 0.09f * bounce;
        sheet.drawCentered(batch, cx, cy, direction, scale, alpha, bobY, scaleX, scaleY, tilt);
    }

    private int faceToward(float x, float y, float width, float height) {
        if (player == null) {
            return Direction8.SOUTH;
        }
        float fx = (player.getX() + player.getWidth() * 0.5f) - (x + width * 0.5f);
        float fy = (player.getY() + player.getHeight() * 0.5f) - (y + height * 0.5f);
        return Direction8.fromFacing(fx, fy);
    }

    private void syncAmbientForArea(Area next) {
        switch (next) {
            case EDGE, FOREST -> audio.playAmbient(GameAudio.AMBIENT_FOREST);
            case RETURN -> audio.playAmbient(GameAudio.AMBIENT_NIGHT);
            case HAMLET -> {
                if (quest != null && quest.stage() instanceof ReturnToHamlet) {
                    audio.playAmbient(GameAudio.AMBIENT_CRICKETS);
                } else {
                    audio.stopAmbient();
                }
            }
        }
    }

    private void updateFootsteps(float delta) {
        float mx = input.moveX();
        float my = input.moveY();
        if (mx * mx + my * my < 0.01f) {
            footstepTimer = 0f;
            return;
        }
        footstepTimer -= delta;
        if (footstepTimer <= 0f) {
            // audio.playSfx(GameAudio.SFX_FOOTSTEP, 0.28f);   // pas désactivés
            footstepTimer = FOOTSTEP_INTERVAL;
        }
    }

    private void draw() {
        ScreenUtils.clear(0.05f, 0.06f, 0.08f, 1f);

        mapView.render();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(mapView.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        drawCharacterShadows();

        for (Pickup pickup : pickups) {
            if (pickup.isSword()) {
                if (characters.sword() == null) {
                    shapes.setColor(0.75f, 0.78f, 0.82f, 1f);
                    shapes.rect(pickup.getX(), pickup.getY(), pickup.getWidth(), pickup.getHeight());
                }
            } else {
                drawPotionPickup(pickup);
            }
        }

        if (activeAttack != null && activeAttack.isActive()) {
            shapes.setColor(0.95f, 0.90f, 0.55f, 1f);
            shapes.rect(
                    activeAttack.getX(),
                    activeAttack.getY(),
                    activeAttack.getWidth(),
                    activeAttack.getHeight()
            );
        }

        shapes.end();

        batch.setProjectionMatrix(mapView.getCamera().combined);
        batch.begin();
        for (Pickup pickup : pickups) {
            if (pickup.isSword() && characters.sword() != null) {
                float size = 22f;
                float sx = pickup.getX() + (pickup.getWidth() - size) * 0.5f;
                float sy = pickup.getY() + (pickup.getHeight() - size) * 0.5f;
                batch.draw(characters.sword(), sx, sy, size, size);
            }
        }
        drawWorldCharacters();
        batch.end();

        collectLightSpots();
        atmosphere.render(mapView.getCamera(), moodForCurrentArea(), lightSpots);
        drawEnemiesOverhead();

        hudViewport.apply();
        drawHud();

        if (quest.isFinished()) {
            drawEndingOverlay();
        } else if (player.isDead()) {
            drawBottomSubtitle(null, "Mort... reprise en cours", false);
        } else if (introActive) {
            drawBottomSubtitle(null, "Arrivee au hameau...", false);
        } else if (endingCutsceneActive) {
            drawBottomSubtitle(null, "Retour au hameau...", false);
        } else if (shepherdess != null && shepherdess.isInDialogue()) {
            Dialogue d = shepherdess.getActiveDialogue();
            drawBottomSubtitle(d.speaker(), d.currentLine(), true);
        } else if (statusBannerTimer > 0f && statusBannerText != null) {
            drawBottomSubtitle(null, statusBannerText, false);
        } else if (shepherdess != null && shepherdess.hasBark()) {
            drawBottomSubtitle("Bergere", shepherdess.getBarkLine(), false);
        }
    }

    private void drawHud() {
        float screenW = hudViewport.getWorldWidth();
        float screenH = hudViewport.getWorldHeight();
        float margin = 12f;

        float leftW = 360f;
        float leftH = 78f;
        float leftX = margin;
        float leftY = screenH - margin - leftH;

        String controlsText = "ZQSD/Fleches : Bouger   |   "
                + bindings.keyName(GameAction.INTERACT) + " : Interagir   |   "
                + bindings.keyName(GameAction.ATTACK) + " : Attaquer   |   Esc : Pause";
        font.getData().setScale(0.88f);
        glyphLayout.setText(font, controlsText);
        float rightW = glyphLayout.width + 24f;
        float rightH = 30f;
        float rightX = screenW - margin - rightW;
        float rightY = screenH - margin - rightH;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(hudCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Cartouche principale en haut à gauche (Vie + Objectif + Lieu)
        shapes.setColor(0.55f, 0.45f, 0.22f, 0.85f);
        shapes.rect(leftX - 2f, leftY - 2f, leftW + 4f, leftH + 4f);
        shapes.setColor(0.08f, 0.09f, 0.14f, 0.86f);
        shapes.rect(leftX, leftY, leftW, leftH);

        // Dessin des cœurs de vie
        float heartStartX = leftX + 48f;
        float heartY = leftY + leftH - 22f;
        for (int i = 0; i < player.getMaxHp(); i++) {
            drawHeartIcon(heartStartX + i * 22f, heartY, i < player.getHp());
        }

        // Cartouche discrète des contrôles en haut à droite
        if (rightX > leftX + leftW + 12f) {
            shapes.setColor(0.35f, 0.32f, 0.22f, 0.70f);
            shapes.rect(rightX - 1f, rightY - 1f, rightW + 2f, rightH + 2f);
            shapes.setColor(0.08f, 0.09f, 0.14f, 0.80f);
            shapes.rect(rightX, rightY, rightW, rightH);
        }

        shapes.end();

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();

        font.getData().setScale(0.95f);
        font.setColor(0.95f, 0.90f, 0.78f, 1f);
        font.draw(batch, "Vie", leftX + 12f, leftY + leftH - 9f);

        String hpRatio = player.getHp() + "/" + player.getMaxHp();
        font.setColor(0.82f, 0.84f, 0.88f, 1f);
        font.draw(batch, hpRatio, heartStartX + player.getMaxHp() * 22f + 4f, leftY + leftH - 9f);

        if (player.hasSword()) {
            font.setColor(0.96f, 0.80f, 0.35f, 1f);
            font.draw(batch, "[Epee equipee]", leftX + leftW - 112f, leftY + leftH - 9f);
        }

        font.getData().setScale(1.0f);
        font.setColor(0.98f, 0.85f, 0.42f, 1f);
        font.draw(batch, "Objectif : " + quest.objective(), leftX + 12f, leftY + leftH - 33f);

        font.getData().setScale(0.88f);
        font.setColor(0.76f, 0.84f, 0.78f, 1f);
        font.draw(batch, areaLabel(area) + "  -  " + hintFor(area), leftX + 12f, leftY + 18f);

        if (rightX > leftX + leftW + 12f) {
            font.getData().setScale(0.88f);
            font.setColor(0.86f, 0.88f, 0.90f, 1f);
            font.draw(batch, controlsText, rightX + 12f, rightY + 20f);
        }

        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void drawHeartIcon(float x, float y, boolean full) {
        // Ombre du cœur
        shapes.setColor(0.04f, 0.04f, 0.07f, 0.95f);
        shapes.rect(x + 2f, y - 1f, 12f, 10f);
        if (full) {
            shapes.setColor(0.78f, 0.20f, 0.30f, 1f);
        } else {
            shapes.setColor(0.22f, 0.20f, 0.30f, 1f);
        }
        // Forme pixel-art d'un cœur (16x13)
        shapes.rect(x + 2f, y + 6f, 5f, 5f);
        shapes.rect(x + 9f, y + 6f, 5f, 5f);
        shapes.rect(x + 1f, y + 4f, 14f, 5f);
        shapes.rect(x + 3f, y + 2f, 10f, 3f);
        shapes.rect(x + 5f, y, 6f, 2f);
        shapes.rect(x + 7f, y - 1f, 2f, 1f);
        if (full) {
            shapes.setColor(0.95f, 0.55f, 0.65f, 1f);
            shapes.rect(x + 3f, y + 8f, 2f, 2f);
        }
    }

    /** Affiche la barre de vie et le niveau au-dessus de la tête de chaque ennemi. */
    private void drawEnemiesOverhead() {
        if (enemies.isEmpty()) {
            return;
        }
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(mapView.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Enemy enemy : enemies) {
            if (!enemy.isActive() || enemy.isDead()) {
                continue;
            }
            float cx = enemy.getX() + enemy.getWidth() * 0.5f;
            float topY = enemy.getY() + enemy.getHeight() + (enemy.getType() == EnemyType.MONSTER ? 18f : 11f);
            float barW = enemy.getType() == EnemyType.MONSTER ? 34f : 22f;
            float barH = 3.5f;
            float bx = cx - barW * 0.5f;
            float by = topY;

            shapes.setColor(0.05f, 0.05f, 0.08f, 0.88f);
            shapes.rect(bx - 1f, by - 1f, barW + 2f, barH + 2f);

            float ratio = MathUtils.clamp((float) enemy.getHp() / (float) enemy.getMaxHp(), 0f, 1f);
            if (ratio > 0.5f) {
                shapes.setColor(0.30f, 0.82f, 0.38f, 0.95f);
            } else if (ratio > 0.25f) {
                shapes.setColor(0.95f, 0.72f, 0.22f, 0.95f);
            } else {
                shapes.setColor(0.90f, 0.25f, 0.28f, 0.95f);
            }
            shapes.rect(bx, by, barW * ratio, barH);
        }
        shapes.end();

        batch.setProjectionMatrix(mapView.getCamera().combined);
        batch.begin();
        font.getData().setScale(0.52f);
        for (Enemy enemy : enemies) {
            if (!enemy.isActive() || enemy.isDead()) {
                continue;
            }
            float cx = enemy.getX() + enemy.getWidth() * 0.5f;
            float topY = enemy.getY() + enemy.getHeight() + (enemy.getType() == EnemyType.MONSTER ? 18f : 11f);
            String label = (enemy.getType() == EnemyType.MONSTER ? "Boss " : "")
                    + "Niv." + enemy.getLevel() + " (" + enemy.getHp() + "/" + enemy.getMaxHp() + ")";
            glyphLayout.setText(font, label);
            float tx = cx - glyphLayout.width * 0.5f;
            float ty = topY + 11f;
            font.setColor(0f, 0f, 0f, 0.85f);
            font.draw(batch, label, tx + 0.6f, ty - 0.6f);
            font.setColor(1f, 0.96f, 0.82f, 0.95f);
            font.draw(batch, label, tx, ty);
        }
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void drawCharacterShadows() {
        shapes.setColor(0f, 0f, 0f, 0.30f);
        if (shepherdess != null) {
            drawShadowUnder(shepherdess.getX(), shepherdess.getY(), shepherdess.getWidth(), shepherdess.getHeight(), 12f, 5f);
        }
        if (littleGirl != null && littleGirl.isActive() && !littleGirl.isHidden()) {
            drawShadowUnder(littleGirl.getX(), littleGirl.getY(), littleGirl.getWidth(), littleGirl.getHeight(), 10f, 4f);
        }
        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }
            float sw = enemy.getType() == EnemyType.MONSTER ? 24f : 14f;
            float sh = enemy.getType() == EnemyType.MONSTER ? 8f : 5f;
            drawShadowUnder(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight(), sw, sh);
        }
        if (player != null && !player.isDead()) {
            drawShadowUnder(player.getX(), player.getY(), player.getWidth(), player.getHeight(), 12f, 5f);
        }
    }

    private void drawShadowUnder(float x, float y, float width, float height, float shadowW, float shadowH) {
        float cx = x + width * 0.5f;
        float footY = y + 1f;
        shapes.ellipse(cx - shadowW * 0.5f, footY - shadowH * 0.5f, shadowW, shadowH);
    }

    private void drawPotionPickup(Pickup pickup) {
        float blinkAlpha = 1f;
        if (pickup.hasLifetime() && pickup.getSecondsRemaining() < 2.5f) {
            blinkAlpha = 0.35f + 0.65f * (0.5f + 0.5f * MathUtils.sin(pickup.getSecondsRemaining() * 18f));
        }
        float px = pickup.getX();
        float py = pickup.getY();
        shapes.setColor(0.11f, 0.10f, 0.17f, blinkAlpha);
        shapes.rect(px + 2f, py + 1f, 8f, 7f);
        shapes.setColor(0.22f, 0.78f, 0.42f, blinkAlpha);
        shapes.rect(px + 3f, py + 2f, 6f, 5f);
        shapes.setColor(0.55f, 0.95f, 0.65f, blinkAlpha);
        shapes.rect(px + 4f, py + 4f, 2f, 2f);
        shapes.setColor(0.75f, 0.88f, 0.92f, blinkAlpha);
        shapes.rect(px + 4f, py + 8f, 4f, 2f);
        shapes.setColor(0.62f, 0.40f, 0.22f, blinkAlpha);
        shapes.rect(px + 4.5f, py + 10f, 3f, 2f);
    }

    private void drawEndingOverlay() {
        float w = hudViewport.getWorldWidth();
        float h = hudViewport.getWorldHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(hudCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.02f, 0.04f, 0.06f, 0.72f);
        shapes.rect(0f, 0f, w, h);
        shapes.setColor(0.08f, 0.14f, 0.10f, 0.92f);
        shapes.rect(w * 0.18f, h * 0.32f, w * 0.64f, h * 0.36f);
        shapes.end();

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        font.getData().setScale(2f);
        font.setColor(1f, 0.92f, 0.55f, 1f);
        font.draw(batch, "FIN", 0f, h * 0.62f, w, Align.center, false);
        font.getData().setScale(1.2f);
        font.setColor(Color.WHITE);
        font.draw(batch, "La fille est rentree au hameau.", 0f, h * 0.52f, w, Align.center, false);
        font.setColor(0.85f, 0.90f, 0.80f, 1f);
        font.draw(batch, stats.summary(), 0f, h * 0.44f, w, Align.center, false);
        font.getData().setScale(1f);
        font.setColor(0.75f, 0.78f, 0.70f, 1f);
        font.draw(batch, "Esc = pause / quitter", 0f, h * 0.36f, w, Align.center, false);
        font.setColor(Color.WHITE);
        batch.end();
    }

    /**
     * Sous-titre bas centre : locuteur + texte blanc sur bandeau sombre.
     * Si showContinue : touche E bien visible (pastille claire).
     */
    private void drawBottomSubtitle(String speaker, String line, boolean showContinue) {
        float screenW = hudViewport.getWorldWidth();
        float padX = 22f;
        float padY = 14f;
        float bottomMargin = 22f;
        float maxTextW = screenW * 0.78f;
        float keySize = 28f;
        float continueGap = 10f;

        String main = line == null ? "" : line;
        String speakerLine = (speaker == null || speaker.isBlank()) ? "" : speaker;

        font.getData().setScale(1.05f);
        float speakerH = 0f;
        float speakerW = 0f;
        if (!speakerLine.isEmpty()) {
            glyphLayout.setText(font, speakerLine);
            speakerH = glyphLayout.height + 6f;
            speakerW = glyphLayout.width;
        }

        font.getData().setScale(1.25f);
        glyphLayout.setText(font, main, Color.WHITE, maxTextW, Align.center, true);
        float textH = glyphLayout.height;
        float textW = glyphLayout.width;

        float continueH = showContinue ? keySize : 0f;
        float boxW = Math.min(screenW * 0.86f, Math.max(Math.max(textW, speakerW), 260f) + padX * 2f);
        float boxH = speakerH + textH + continueH + padY * 2f + (showContinue ? continueGap : 0f);
        float boxX = (screenW - boxW) * 0.5f;
        float boxY = bottomMargin;

        font.getData().setScale(1.1f);
        glyphLayout.setText(font, "continuer");
        float continueLabelW = showContinue ? glyphLayout.width : 0f;
        float keyGap = 10f;
        float continueRowW = showContinue ? keySize + keyGap + continueLabelW : 0f;
        float keyX = boxX + (boxW - continueRowW) * 0.5f;
        float keyY = boxY + padY;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(hudCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.78f);
        shapes.rect(boxX, boxY, boxW, boxH);

        if (showContinue) {
            shapes.setColor(1f, 0.92f, 0.28f, 1f);
            shapes.rect(keyX, keyY, keySize, keySize);
            shapes.setColor(0.12f, 0.10f, 0.04f, 1f);
            shapes.rect(keyX + 3f, keyY + 3f, keySize - 6f, keySize - 6f);
            shapes.setColor(1f, 0.92f, 0.28f, 1f);
            shapes.rect(keyX + 5f, keyY + 5f, keySize - 10f, keySize - 10f);
        }
        shapes.end();

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        float cursorY = boxY + boxH - padY;

        if (!speakerLine.isEmpty()) {
            font.getData().setScale(1.05f);
            if (speakerLine.equalsIgnoreCase("Voyageur")) {
                font.setColor(1f, 0.82f, 0.45f, 1f);
            } else {
                font.setColor(0.95f, 0.70f, 0.82f, 1f);
            }
            font.draw(batch, speakerLine, boxX + padX, cursorY, boxW - padX * 2f, Align.center, false);
            cursorY -= speakerH;
        }

        font.getData().setScale(1.25f);
        font.setColor(Color.WHITE);
        font.draw(batch, main, boxX + padX, cursorY, boxW - padX * 2f, Align.center, true);

        if (showContinue) {
            font.getData().setScale(1.4f);
            font.setColor(0.10f, 0.08f, 0.03f, 1f);
            glyphLayout.setText(font, "E");
            font.draw(
                    batch,
                    "E",
                    keyX + (keySize - glyphLayout.width) * 0.5f,
                    keyY + (keySize + glyphLayout.height) * 0.5f - 1f
            );
            font.getData().setScale(1.1f);
            font.setColor(1f, 1f, 1f, 1f);
            font.draw(batch, "continuer", keyX + keySize + keyGap, keyY + keySize * 0.68f);
        }

        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private AtmosphereMood moodForCurrentArea() {
        return switch (area) {
            case HAMLET -> quest != null && quest.stage() instanceof ReturnToHamlet
                    ? AtmosphereMood.NIGHT
                    : AtmosphereMood.DAY;
            case EDGE -> AtmosphereMood.AFTERNOON;
            case FOREST -> AtmosphereMood.DUSK;
            case RETURN -> AtmosphereMood.NIGHT;
        };
    }

    private void collectLightSpots() {
        lightSpots.clear();
        if (player != null && !player.isDead()) {
            lightSpots.add(LightSpot.warm(
                    player.getX() + player.getWidth() * 0.5f,
                    player.getY() + player.getHeight() * 0.5f,
                    52f,
                    0.95f
            ));
        }
        if (campfire != null) {
            lightSpots.add(LightSpot.warm(
                    campfire.getX() + campfire.getWidth() * 0.5f,
                    campfire.getY() + campfire.getHeight() * 0.5f,
                    78f,
                    1.15f
            ));
        }
        if (littleGirl != null && littleGirl.isActive() && !littleGirl.isHidden()) {
            lightSpots.add(LightSpot.softWhite(
                    littleGirl.getX() + littleGirl.getWidth() * 0.5f,
                    littleGirl.getY() + littleGirl.getHeight() * 0.5f,
                    36f,
                    0.55f
            ));
        }
        for (Pickup pickup : pickups) {
            if (!pickup.isActive()) {
                continue;
            }
            float cx = pickup.getX() + pickup.getWidth() * 0.5f;
            float cy = pickup.getY() + pickup.getHeight() * 0.5f;
            if (pickup.isSword()) {
                lightSpots.add(LightSpot.warm(cx, cy, 28f, 0.75f));
            } else if (pickup.isPotion()) {
                lightSpots.add(new LightSpot(cx, cy, 24f, 0.45f, 0.95f, 0.65f, 0.65f));
            }
        }
        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }
            float cx = enemy.getX() + enemy.getWidth() * 0.5f;
            float cy = enemy.getY() + enemy.getHeight() * 0.5f;
            switch (enemy.getType()) {
                case WISP -> lightSpots.add(LightSpot.cyan(cx, cy, 40f, 0.85f));
                case MONSTER -> lightSpots.add(LightSpot.violet(cx, cy, 70f, 1.05f));
                case WOLF, BOAR, BEAR -> lightSpots.add(LightSpot.softWhite(cx, cy, 28f, 0.35f));
            }
        }
    }

    private static String areaLabel(Area area) {
        return switch (area) {
            case HAMLET -> "Le Hameau";
            case EDGE -> "L'Oree du bois";
            case FOREST -> "La Foret profonde";
            case RETURN -> "Sentier du retour";
        };
    }

    private String hintFor(Area area) {
        return switch (area) {
            case HAMLET -> quest != null && quest.stage() instanceof ReturnToHamlet
                    ? "Retrouve la bergere au feu de camp"
                    : (shepherdess != null && shepherdess.isQuestDialogueDone()
                    ? "Pars vers la foret a droite"
                    : "Approche la bergere");
            case EDGE -> player != null && player.hasSword()
                    ? "Continue a droite vers la foret"
                    : "Ramasse l'epee dans la souche";
            case FOREST -> littleGirl != null && !littleGirl.isHidden()
                    ? "Ramene la fille vers la sortie a gauche"
                    : "Cherche la petite fille cachee";
            case RETURN -> quest != null && quest.stage() instanceof ReturnToHamlet
                    ? "Monstre vaincu ! Retour au hameau..."
                    : "Bats le monstre de la foret";
        };
    }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
        if (titleTexture != null) {
            titleTexture.dispose();
        }
        if (mapView != null) {
            mapView.dispose();
        }
        if (audio != null) {
            audio.dispose();
        }
        if (characters != null) {
            characters.dispose();
        }
    }
}
