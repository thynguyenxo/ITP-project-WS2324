package Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.ase.maze.MazeRunnerGame;

public class GameWinScreen implements Screen {
    private final Stage stage;
    private final Music winSong;
    private static int finalScore;

    /**
     * Constructor that loads and shows whats necessary
     * @param game
     */
    public GameWinScreen(MazeRunnerGame game) {
        var camera = new OrthographicCamera();
        camera.zoom = 1.8f; // Set camera zoom for a closer view

        Viewport viewport = new ScreenViewport(camera); // Create a viewport with the camera
        stage = new Stage(viewport, game.getSpriteBatch()); // Create a stage for UI elements

        Gdx.input.setInputProcessor(stage);

        //Load winSong and play
        winSong = Gdx.audio.newMusic(Gdx.files.internal("sounds/WinSong.wav"));
        winSong.setLooping(true);
        winSong.play();
        winSong.setVolume(0.5f);

        Table table = new Table(); // Create a table for layout
        table.setFillParent(true); // Make the table fill the stage
        stage.addActor(table); // Add the table to the stage

        // Add a label as the title
        Label titleLabel = new Label("WINWINWINWIN", game.getSkin(), "title");
        Label scoreLabel = new Label("Your Score: " + finalScore, game.getSkin(), "title");
        scoreLabel.setFontScale(0.5f);

        Table titleTable = new Table(); // Create a table for layout
        titleTable.add(titleLabel);
        table.add(titleTable).center().top().padBottom(50).row();
        table.add(scoreLabel).padBottom(50).row();

        if (MenuScreen.getCurrentLevel() < 5 && !MenuScreen.getIsCustomLevel()) {
            TextButton nextLevel = new TextButton("Next Level", game.getSkin());
            table.add(nextLevel).width(300).row();
            nextLevel.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    MenuScreen.nextLevel();
                    winSong.dispose();
                }
            });
        }

        TextButton backToMenuButton = new TextButton("Back to Menu", game.getSkin());
        table.add(backToMenuButton).width(300).row();
        backToMenuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
                winSong.dispose();
            }
        });
    }

    /**
     * Called to set the representative score on the win screen
     * @param score the Final score from gameScreen
     */
    public static void setFinalScore(int score) {
        finalScore = score;
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
        Gdx.gl.glClearColor(0, 1, 0, 1);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));// Update the stage
        stage.draw(); // Draw the stage
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
    }
}

