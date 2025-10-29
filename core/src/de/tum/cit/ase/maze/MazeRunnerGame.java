package de.tum.cit.ase.maze;

import MapClasses.GameObject;
import Screens.*;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch and Skin.
 */
public class MazeRunnerGame extends Game {
    // Screens
    private MenuScreen menuScreen;
    private static GameScreen gameScreen;
    private PauseScreen pauseScreen;
    private SplashScreen splashScreen;
    private GameLostScreen gameLostScreen;
    private GameWinScreen gameWinScreen;
    private final NativeFileChooser fileChooser;
    // Sprite Batch for rendering
    private SpriteBatch spriteBatch;
    // UI Skin
    private Skin skin;
    private Music mainTheme;

    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();

        //Instantiate a File-chooser here. Required, else a NullPointerException occurs when calling the menu.
        this.fileChooser = fileChooser;
    }

    /**
     * Called when the game is created. Initializes the SpriteBatch and Skin.
     */
    @Override
    public void create() {
        spriteBatch = new SpriteBatch(); // Create SpriteBatch
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json")); // Load UI skin

        // Background sound
        mainTheme = Gdx.audio.newMusic(Gdx.files.internal("sounds/MainTheme.wav"));
        mainTheme.setLooping(true);
        mainTheme.setVolume(0.5f);

        GameObject.loadTextureSheets();// Use to load sprite sheets for tiles, objects, and mobs

        goToSplash(); //Goes straight to the Logo Splash Screen
    }

    /**
     * Switches to the menu screen.
     * Makes sure that no other screens are instantiated and confirms the playing of the main theme.
     */
    public void goToMenu() {
        if (!mainTheme.isPlaying()) {
            mainTheme.play();
        }

        this.setScreen(new MenuScreen(this, fileChooser)); // Set the current screen to MenuScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
        if (gameLostScreen != null) {
            gameLostScreen.dispose(); // Dispose the game screen if it exists
            gameLostScreen = null;
        }
        if (gameWinScreen != null) {
            gameWinScreen.dispose();
            gameWinScreen = null;
        }
        if (splashScreen != null) {
            splashScreen.dispose();
            splashScreen = null;
        }
    }

    /**
     * Go to splashscreen
     */
    public void goToSplash(){
        mainTheme.play();
        this.setScreen(new SplashScreen(this));
    }

    /**
     * Switches to the game screen. Nullifies the menuScreen
     */
    public void goToGame() {
        this.setScreen(gameScreen = new GameScreen(this)); // Set the current screen to GameScreen
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
        mainTheme.stop();
    }

    /**
     * Opens the Pause menu overlay
     */
    public void goToPause(){
        this.setScreen(new PauseScreen(this));
    }

    /**
     * Continue method for the Pause Screen, which just nullifies the pause instance and sets the screen to the game
     */
    public void menuContinue(){
        if (pauseScreen != null) {
            pauseScreen.dispose();
            pauseScreen = null;
        }
        this.setScreen(gameScreen);
    }

    /**
     * Go to Lost Screen, nullifies gameScreen
     */
    public void goToLost(){
        this.setScreen(new GameLostScreen(this)); // Set the current screen to GameScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the menu screen if it exists
            gameScreen = null;
        }
    }

    /**
     * Go to Win Screen, nullifies gameScreen
     */
    public void goToWin(){
        this.setScreen(new GameWinScreen(this)); // Set the current screen to GameScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the menu screen if it exists
            gameScreen = null;
        }
    }

    /**
     * Loads the character animation from the character.png file.
     * Used ONLY in the Menu Screen (the little Alan walking beside the title)
     */
    private Animation<TextureRegion> loadCharacterAnimation() {
        Texture walkSheet = new Texture(Gdx.files.internal("character.png"));

        int frameWidth = 16;
        int frameHeight = 32;
        int animationFrames = 4;

        // libGDX internal Array instead of ArrayList because of performance
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);

        // Add all frames to the animation
        for (int col = 0; col < animationFrames; col++) {
            walkFrames.add(new TextureRegion(walkSheet, col * frameWidth, 0, frameWidth, frameHeight));
        }
        return new Animation<>(0.1f, walkFrames);
    }

    /**
     * Cleans up resources when the game is disposed.
     */
    @Override
    public void dispose() {
        getScreen().hide(); // Hide the current screen
        getScreen().dispose(); // Dispose the current screen
        spriteBatch.dispose(); // Dispose the spriteBatch
        skin.dispose(); // Dispose the skin
    }

    // Getter methods

    /**
     * Getter for the game Skin, used for texts and dialog boxes
     * @return Skin of the game
     */
    public Skin getSkin() {
        return skin;
    }

    /**
     * Only used for little Alan (menu Screen)
     * @return Animation of running Alan
     */
    public Animation<TextureRegion> getCharacterDownAnimation() {
        return loadCharacterAnimation();
    }

    /**
     * Sprite Batch of the game
     * @return spriteBatch
     */
    public SpriteBatch getSpriteBatch() {
        return spriteBatch;
    }

}
