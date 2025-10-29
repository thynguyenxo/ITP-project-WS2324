package Screens;

import MapClasses.MusicManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.ase.maze.MazeRunnerGame;

/**
 * Pause Screen used as a typical Pause screen. 3 Buttons
 * CONTINUE: Continue game from where you are
 * RESTART: Restart game state with confirmation dialog
 * EXIT: Exits the game to the menu
 */
public class PauseScreen implements Screen {
    private final Stage stage;
    private static final Sound buttonClick = Gdx.audio.newSound(Gdx.files.internal("sounds/ButtonClick.wav"));;

    public PauseScreen(MazeRunnerGame game) {
        var camera = new OrthographicCamera();
        camera.zoom = 1.8f; // Set camera zoom for a closer view

        Viewport viewport = new ScreenViewport(camera); // Create a viewport with the camera
        stage = new Stage(viewport, game.getSpriteBatch()); // Create a stage for UI elements

        Table table = new Table(); // Create a table for layout
        table.setFillParent(true); // Make the table fill the stage
        stage.addActor(table); // Add the table to the stage

        /*
         * Continue button that does nothing
         */
        TextButton goToGameButton = new TextButton("Continue", game.getSkin());
        table.add(goToGameButton).width(300).row();
        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playButtonClickSound();
                game.menuContinue();
            }
        });

        /*
         * Restart button that restarts the game by force reloading the map
         */
        TextButton restartButton = new TextButton("Restart", game.getSkin());
        table.add(restartButton).width(300).row();
        restartButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playButtonClickSound();
                Dialog restartConfirm = new Dialog("", game.getSkin()) {
                    @Override
                    protected void result(Object object) {
                        playButtonClickSound();
                        if ((boolean) object) {
                            // User clicked "Yes," so exit the game
//                            GameScreen.stopSounds();
                            MusicManager.stopSounds();
                            MenuScreen.loadMap(MenuScreen.getCurrentLevel());
                        }
                    }
                };
                restartConfirm.text("Restart level?");
                restartConfirm.button("Yes", true); // Sends "true" as the result when clicked
                restartConfirm.button("No", false); // Sends "false" as the result when clicked
                restartConfirm.show(stage);
            }
        });

        /*
         * Return to menu button with confirmation
         */
        TextButton returnToMenu = new TextButton("Return to Menu", game.getSkin());
        table.add(returnToMenu).width(300).row();
        returnToMenu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playButtonClickSound();
                Dialog returnDialog = new Dialog("", game.getSkin()) {
                    @Override
                    protected void result(Object object) {
                        playButtonClickSound();
                        if ((boolean) object) {
                            // User clicked "Yes," so exit the game
                            game.goToMenu();
                        }
                    }

                };
                returnDialog.text("Go back to menu?");
                returnDialog.button("Yes", true); // Sends "true" as the result when clicked
                returnDialog.button("No", false); // Sends "false" as the result when clicked
                returnDialog.show(stage);
            }
        });
    }

    /**
     * Play click sound
     */
    private void playButtonClickSound(){
        buttonClick.play(0.5f);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f)); // Update the stage
        stage.draw(); // Draw the stage
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true); // Update the stage viewport on resize
    }

    @Override
    public void dispose() {
        // Dispose of the stage when screen is disposed
        stage.dispose();
    }

    @Override
    public void show() {
        // Set the input processor so the stage can receive input events
        Gdx.input.setInputProcessor(stage);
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
}
