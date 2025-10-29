package Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.ase.maze.MazeRunnerGame;

public class GameLostScreen implements Screen {
    private final Stage stage;
    private final Music deathSong;

    /**
     * Constructor for GameLostScreen. Sets up the camera and font.
     * @param game The main game class, used to access global resources and methods.
     */
    public GameLostScreen(MazeRunnerGame game){
        var camera = new OrthographicCamera();
        camera.zoom = 1.8f; // Set camera zoom for a closer view

        Viewport viewport = new ScreenViewport(camera); // Create a viewport with the camera
        stage = new Stage(viewport, game.getSpriteBatch()); // Create a stage for UI elements

        Gdx.input.setInputProcessor(stage);

        //Load deathSong and play
        deathSong = Gdx.audio.newMusic(Gdx.files.internal("sounds/DeathSong.wav"));
        deathSong.setLooping(true);
        deathSong.play();
        deathSong.setVolume(0.5f);

        //Create table for button and title
        Table table = new Table(); // Create a table for layout
        table.setFillParent(true); // Make the table fill the stage
        stage.addActor(table); // Add the table to the stage

        // Add a label as the title
        Label titleLabel = new Label("Mortis", game.getSkin(), "title");
        Table titleTable = new Table(); // Create a table for layout
        titleTable.add(titleLabel);
        table.add(titleTable).center().top().padBottom(50).row();

        TextButton backToMenuButton = new TextButton("Back to Menu", game.getSkin());
        table.add(backToMenuButton).width(300).row();
        backToMenuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
                deathSong.dispose();
            }
        });
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
        Gdx.gl.glClearColor(0.65f,0.161f,0.161f,1);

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
