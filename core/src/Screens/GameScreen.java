package Screens;

import Helpers.MapReader;
import MapClasses.CameraController;
import MapClasses.CheckScreens;
import MapClasses.GameObject;
import MapClasses.MusicManager;
import Objects.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import de.tum.cit.ase.maze.MazeRunnerGame;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {
    private final MazeRunnerGame game;
    private final Player player;
    private final SpriteBatch spriteBatch;
    private final Entry entry;
    private final Exit exit;
    private final Trap trap;
    private Enemy enemy;
    private final GhostEnemy ghostEnemy;
    private final Key key;
    private final GameObject gameObject;
    private final HeartHUD heartHUD;
    private final HUDPanel hudPanel;
    private final CollectableHearts collectableHearts;
    private final CameraController cameraController;
    private final MusicManager musicManager;
    private final CheckScreens checkScreens;
    private static float gameTime;
    private Stage stage;
    private Label timerLabel;
    private static boolean firstLoad;

    /**
     * Constructor for GameScreen. Sets up the camera and font.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public GameScreen(MazeRunnerGame game) {
        this.game = game;
        this.spriteBatch = game.getSpriteBatch();
        this.player = new Player(); // Instantiates player class and loads the animations
        this.hudPanel = new HUDPanel();
        this.heartHUD = new HeartHUD(hudPanel);
        this.collectableHearts = new CollectableHearts(new Vector2(), 5.0f);
        this.ghostEnemy = new GhostEnemy();
        this.entry = new Entry();
        this.exit = new Exit();
        this.trap = new Trap();
        this.enemy = new Enemy();
        this.key = new Key();
        this.gameObject = new GameObject();
        this.cameraController = new CameraController(game, player);
        this.musicManager = new MusicManager();
        this.checkScreens = new CheckScreens(game);
        gameTime = 0;
        firstLoad = true;
        createTimer();
    }

    /**
     * Screen interface methods with necessary functionality
     * This method is responsible for rendering all objects in the game
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        // Check for escape key press to go back to the menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToPause();
        }

        musicManager.playTensionMusic(heartHUD.getHealthLevel()); // Call the music track
        cameraController.render(); //Camera smooth player following

        // Set up and begin drawing with the sprite batch
        game.getSpriteBatch().begin(); // Important to call this before drawing anything

        // Call render method for each object
        gameObject.drawStaticTiles(spriteBatch);
        entry.render(delta, spriteBatch);
        exit.render(delta, spriteBatch);
        trap.render(delta, spriteBatch);
        enemy.render(delta, spriteBatch);
        key.render(game.getSpriteBatch());
        collectableHearts.render(delta, spriteBatch);
        heartHUD.render(player, delta, spriteBatch);
        player.render(delta, spriteBatch, heartHUD, key, collectableHearts);
        if (player.getHasKey()) {
            ghostEnemy.render(delta, spriteBatch, player);
        }

        game.getSpriteBatch().end(); // Important to call this after drawing everything

        createGameScore(delta);
        hudPanel.render(player.getHasKey());
    }

    /**
     * This method creates a timer to display on the screen
     */
    public void createTimer() {
        this.stage = new Stage();
        timerLabel = new Label("", game.getSkin(), "title");
        timerLabel.setFontScale(0.5f);
        timerLabel.setPosition(40, 40);
        stage.addActor(timerLabel);
    }

    /**
     * This method updates and renders the game timer on the screen
     * It calculates and updates the timer's text to display the elapsed game time in minutes and seconds
     */
    public void createGameScore(float delta) {
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();

        //Format from chatGPT as we couldn't figure it out with https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/util/Formatter.html#syntax
        int minutes = (int) gameTime / 60;
        int seconds = (int) gameTime % 60;
        timerLabel.setText(String.format("%d:%02d", minutes, seconds));

        gameTime += delta;
        if (firstLoad) {
            gameTime = 0;
            firstLoad = false;
        }
        checkScreens.checkGameOver(heartHUD);
        checkScreens.checkGameWon(player, heartHUD);
    }

    /**
     * This static method calculates the player's score based on various factors
     * It computes the final score based on the completion time, heart count, enemy-to-size ratio, and a multiplier of 100
     */
    public static int calculateScore(HeartHUD heartHUD) {
        int mapX = MapReader.getMaxX();
        int mapY = MapReader.getMaxY();
        int enemyCount = MapReader.getEnemyCount();
        int enemyToSizeRatio = (int) Math.round(enemyCount / Math.sqrt(mapX * mapY) * 10);
        int heartCount = Math.max(heartHUD.getHealthLevel(), 1);
        int timeScore = Math.max(Math.round(((180 - gameTime) / 180)), 0); //Based on an estimate of max 3 min per map. If longer, score is 0.
        return timeScore * heartCount * enemyToSizeRatio * 100;
    }

    @Override
    public void resize(int width, int height) {
        cameraController.resize();
        hudPanel.resizeViewport(width, height);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        musicManager.dispose();
        stage.dispose();
    }
}
