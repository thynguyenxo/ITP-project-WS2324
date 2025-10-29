package Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.ase.maze.MazeRunnerGame;

/**
 * Logo splash screen that is skippable with space or esc
 */
public class SplashScreen implements Screen {
    private final Stage stage;
    private final MazeRunnerGame game;
    private final Label raybitProductions;
    private float timer;

    public SplashScreen(MazeRunnerGame game){
        this.game = game;

        stage = new Stage(new ScreenViewport());

        //Set up logo label
        raybitProductions = new Label("Raybit Productions Presents...", game.getSkin(), "title");
        raybitProductions.setFontScale(0.5f);
        raybitProductions.setAlignment(Align.center);

        //Set position to center of screen based on origin point in bottom left corner
        raybitProductions.setPosition(stage.getWidth() / 2f - raybitProductions.getWidth() / 2f,
                stage.getHeight() / 2f - raybitProductions.getHeight() / 2f);

        //Add to stage
        stage.addActor(raybitProductions);
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
        Gdx.gl.glClearColor(0.102f,0.431f,0.8f,1); //Set color
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f)); // Update the stage
        stage.draw(); // Draw the stage

        //Timer counter
        goToMenuTimer(delta);
    }

    /**
     * Menu timer that is aligned to main Theme song. Can be skipped with Space bar or ESC.
     * @param delta time delta
     */
    private void goToMenuTimer(float delta){
        timer += delta;
        if (timer > 6.5f || Gdx.input.isKeyPressed(Input.Keys.SPACE) || Gdx.input.isKeyPressed(Input.Keys.ESCAPE)){
            game.goToMenu();
        }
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
