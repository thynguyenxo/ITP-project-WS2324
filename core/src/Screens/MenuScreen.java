package Screens;

import Helpers.MapReader;
import Helpers.PlayerSkin;
import Objects.Player;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.ase.maze.MazeRunnerGame;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;
import games.spooky.gdx.nativefilechooser.NativeFileChooserCallback;
import games.spooky.gdx.nativefilechooser.NativeFileChooserConfiguration;

import java.io.File;
import java.io.FilenameFilter;

/**
 * The MenuScreen class is responsible for displaying the main menu of the game.
 * It extends the LibGDX Screen class and sets up the UI components for the menu.
 */
public class MenuScreen implements Screen {

    private static MazeRunnerGame game;
    private final Stage stage;
    private float sinusInput = 0f;
    private final Animation<TextureRegion> characterDownAnimation;
    private final Image characterImage;
    private final Texture background;
    //Using fileHandle here due to requirement of the FileChooser...
    private static FileHandle mapFile;
    private static final Sound buttonClick = Gdx.audio.newSound(Gdx.files.internal("sounds/ButtonClick.wav"));
    private static int currentLevelTracker;
    private static boolean isCustomLevel = false;

    /**
     * Constructor for MenuScreen. Sets up the camera, viewport, stage, and UI elements.
     *
     * @param gameInstance The main game class, used to access global resources and methods.
     */
    public MenuScreen(MazeRunnerGame gameInstance, NativeFileChooser fileChooser) {
        game = gameInstance;
        var camera = new OrthographicCamera();
        camera.zoom = 1.8f; // Set camera zoom for a closer view

        Viewport viewport = new ScreenViewport(camera); // Create a viewport with the camera
        stage = new Stage(viewport, game.getSpriteBatch()); // Create a stage for UI elements

        //Load background image
        this.background = new Texture("wallpaper.jpg");

        // Add character animation
        characterDownAnimation = game.getCharacterDownAnimation();
        characterImage = new Image(characterDownAnimation.getKeyFrame(0));

        Label creditLabel = new Label("A Raybit Production®", game.getSkin(), "title");
        creditLabel.setFontScale(0.4f);
        creditLabel.setPosition(Gdx.graphics.getWidth() / 2f - creditLabel.getWidth() / (2f / 0.4f), 1);

        Table table = new Table(); // Create a table for layout
        table.setFillParent(true); // Make the table fill the stage
        stage.addActor(table); // Add the table to the stage

        // Add a label as the title
        Label titleLabel = new Label("Alan's Atrocious Adventures", game.getSkin(), "title");

        // Add character image next to the title
        Table titleTable = new Table(); // Create a table for layout
        titleTable.add(titleLabel);
        titleTable.add(characterImage).width(70).height(135).padBottom(30).padLeft(25);

        // Animate the titleTable up and down
        titleTable.addAction(Actions.forever(
                Actions.sequence(
                        Actions.moveBy(0, 25, 0.5f), // Move up by 20 units in less than 1 second
                        Actions.moveBy(0, -25, 0.5f) // Move down by 20 units in less than 1 second
                )
        ));
        table.add(titleTable).center().top().padBottom(50).row();

        /*
         * The Play button with
         * Level Select functionality.
         * How it works: Create a PlayButton that is added to menuTable.
         * Create 4 TextButtons (TextButtons) that represent each level.
         * Create a table to incorporate these buttons in a 2x2 field.
         * Give it a label and add the dialog conception to it.
         */
        TextButton goToGameButton = new TextButton("New Game", game.getSkin());
        table.add(goToGameButton).width(300).row();

        TextButton option1 = new TextButton("1", game.getSkin());
        TextButton option2 = new TextButton("2", game.getSkin());
        TextButton option3 = new TextButton("3", game.getSkin());
        TextButton option4 = new TextButton("4", game.getSkin());
        TextButton option5 = new TextButton("5", game.getSkin());
        TextButton option6 = new TextButton("Custom", game.getSkin());
        TextButton goBack = new TextButton("Go back", game.getSkin());

        Table levelSelector = new Table();
        levelSelector.defaults().pad(10);

        levelSelector.row();
        levelSelector.add(option1).padRight(10);
        levelSelector.add(option2).row();
        levelSelector.add(option3).padRight(10);
        levelSelector.add(option4).row();
        levelSelector.add(option5).padRight(10);
        levelSelector.add(option6).row();
        levelSelector.add(goBack).center();

        Label LevelLabel = new Label("Select level", game.getSkin());

        Dialog dialog = new Dialog("", game.getSkin());
        dialog.getContentTable().add(LevelLabel).center().padBottom(20).row();
        dialog.getContentTable().add(levelSelector).center();

        {
            option1.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    loadMap(1);
                    dialog.hide();
                }
            });
            option2.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    loadMap(2);
                    dialog.hide();
                }
            });
            option3.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    loadMap(3);
                    dialog.hide();
                }
            });
            option4.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    loadMap(4);
                    dialog.hide();
                }
            });
            option5.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    loadMap(5);
                    dialog.hide();
                }
            });


            /*
             * The Custom button.
             * Functionality:
             * Implements a NativeFileChooser to allow the user to custom select a map file, which will then be loaded instead of one of the given levels.
             */
            option6.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    playButtonClickSound();
                    //Create the NativeFileChooser Configuration
                    NativeFileChooserConfiguration conf = new NativeFileChooserConfiguration();
                    //Starting directory when browser opens
                    conf.directory = Gdx.files.absolute(System.getProperty("user.home"));
                    //Filters files to only be files with ending "properties".
                    conf.nameFilter = new FilenameFilter() {
                        @Override
                        public boolean accept(File dir, String name) {
                            return name.endsWith("properties");
                        }
                    };

                    //Adds a title "Choose a Map File"
                    conf.title = "Choose a Map File";

                    //Calls the method which then instantiates a browser window.

                    fileChooser.chooseFile(conf, new NativeFileChooserCallback() {
                        @Override
                        public void onFileChosen(FileHandle file) {
                            isCustomLevel = true;

                            if (file != null) {
                                mapFile = file;

                                MapReader mapReader = new MapReader();
                                mapReader.getTileMap(mapFile);

                                game.goToGame();
                                dialog.hide();
                            }
                        }

                        @Override
                        public void onCancellation() {
                            game.goToMenu();
                        }

                        @Override
                        public void onError(Exception exception) {
                            // Handle error (hint: use exception type)
                        }
                    });
                }
            });

            goBack.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    playButtonClickSound();
                    dialog.hide();
                }
            });
        }
        /*
         * Play button itself that activates the showing of the level selector.
         */
        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playButtonClickSound();
                dialog.show(stage);
            }});

        /*
         * Change Skin Button that shows a dialog option menu with 5 options
         */
        TextButton changeSkinButton = new TextButton("Change Skin", game.getSkin());
        table.add(changeSkinButton).width(300).row();

        TextButton defaultSkin = new TextButton("Alan", game.getSkin());
        TextButton johnSkin = new TextButton("John", game.getSkin());
        TextButton jeanetteSkin = new TextButton("Jeanette", game.getSkin());
        TextButton cloneSkin = new TextButton("Clone", game.getSkin());
        TextButton terminatorSkin = new TextButton("Terminator", game.getSkin());

        Table skinSelector = new Table();
        skinSelector.defaults().pad(10);

        skinSelector.row();
        skinSelector.add(defaultSkin).padRight(10);
        skinSelector.add(cloneSkin).row();
        skinSelector.add(johnSkin).padRight(10);
        skinSelector.add(jeanetteSkin).row();
        skinSelector.add(terminatorSkin).center();

        Label skinSelectorLabel = new Label("Select a Skin", game.getSkin());

        Dialog skinSelectDialog = new Dialog("", game.getSkin());
        skinSelectDialog.getContentTable().add(skinSelectorLabel).center().padBottom(20).row();
        skinSelectDialog.getContentTable().add(skinSelector).center();

        defaultSkin.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                changePlayerSkin(PlayerSkin.DEFAULT);
                skinSelectDialog.hide();
            }
        });
        johnSkin.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                changePlayerSkin(PlayerSkin.JOHN);
                skinSelectDialog.hide();
            }
        });
        jeanetteSkin.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                changePlayerSkin(PlayerSkin.JEANETTE);
                skinSelectDialog.hide();
            }
        });
        cloneSkin.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                changePlayerSkin(PlayerSkin.MENACE1);
                skinSelectDialog.hide();
            }
        });
        terminatorSkin.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                changePlayerSkin(PlayerSkin.MENACE2);
                skinSelectDialog.hide();
            }
        });

        changeSkinButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playButtonClickSound();
                skinSelectDialog.show(stage);
            }
        });


        /*
          Quit Game button that closes the game after confirmation
         */
        TextButton quitButton = new TextButton("Quit", game.getSkin());
        table.add(quitButton).width(300).row();
        quitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playButtonClickSound();
                Dialog dialog = new Dialog("", game.getSkin()) {
                    @Override
                    protected void result(Object object) {
                        playButtonClickSound();
                        if ((boolean) object) {
                            // User clicked "Yes," so exit the game
                            Gdx.app.exit();
                        }
                        // If "No" or the dialog is closed, do nothing
                    }
                };
                dialog.text("Are you sure you want to exit?");
                dialog.button("Yes", true); // Sends "true" as the result when clicked
                dialog.button("No", false); // Sends "false" as the result when clicked
                dialog.show(stage);
            }
        });

        table.add(creditLabel).padTop(50);
    }


    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
        Gdx.gl.glClearColor(0.102f,0.431f,0.8f,1);

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f)); // Update the stage
        stage.draw(); // Draw the stage
        sinusInput += delta; // Increment time for animation

        // Animate the character icon
        TextureRegion currentFrame = characterDownAnimation.getKeyFrame(sinusInput, true);
        characterImage.setDrawable(new TextureRegionDrawable(currentFrame));
    }

    /**
     * Method that plays button sound
     */
    private static void playButtonClickSound(){
        buttonClick.play(0.5f);
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true); // Update the stage viewport on resize
    }

    @Override
    public void dispose() {
        // Dispose of the stage when screen is disposed
        stage.dispose();
        background.dispose();
    }

    @Override
    public void show() {
        // Set the input processor so the stage can receive input events
        Gdx.input.setInputProcessor(stage);
    }

    // The following methods are part of the Screen interface but are not used in this screen.
    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    /**
     * Load map method that simply takes an integer and loads the respective map
     * @param level level index
     */
    public static void loadMap(int level){
        isCustomLevel = false;
        currentLevelTracker = level;
        playButtonClickSound();
        mapFile = Gdx.files.internal("maps/level-" + level +".properties");
//        mapFile = Gdx.files.internal("maps/Debug.properties");

        MapReader mapReader = new MapReader();
        mapReader.getTileMap(mapFile);

        game.goToGame();
    }

    /**
     * Change skin by calling skinChange method with respective index
     * @param playerSkin from enum
     */
    public static void changePlayerSkin(PlayerSkin playerSkin){
        playButtonClickSound();
        Player.skinChange(playerSkin);
    }

    /**
     * Iterate and loadMap with the currentLevelTracker + 1
     */
    public static void nextLevel(){
        loadMap(currentLevelTracker + 1);
    }

    public static int getCurrentLevel(){
        return currentLevelTracker;
    }

    public static boolean getIsCustomLevel(){
        return isCustomLevel;
    }
}
