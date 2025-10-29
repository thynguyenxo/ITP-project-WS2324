package Objects;

import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class HUDPanel extends GameObject {
    private final Stage hudPanel;
    private Texture keyTextureBW, keyTextureColor, multiplication, heartCount1, heartCount2, heartCount3, heartCount4, heartCount5;
    private Image heartImage, heartCountdown;
    private int defaultHeartCount = 5;
    private static final float X_COORD = Gdx.graphics.getWidth() / 2f;
    private static final float Y_COORD = 5;
    private static final float IMG_SIZE = 90;

    public HUDPanel() {
        hudPanel = new Stage(new ScreenViewport());
        loadHeartCountTextures();
    }

    public void render(boolean hasKey) {
        clearHUDPanel();
        addKeyImage(hasKey);
        addHeartImage();
        updateHUDPanel();
        updateHeartCount(defaultHeartCount);
    }

    /**
     * updating and rendering the HUD panel on the screen
     */
    private void updateHUDPanel() {
        hudPanel.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        hudPanel.draw();
    }

    /**
     * This method adds Key textures then check if the player has a key or not, if not add a key image to the hudPanel
     */
    private void addKeyImage(boolean hasKey) {
        keyTextureBW = new Texture(Gdx.files.internal("key_bw.png"));
        keyTextureColor = new Texture(Gdx.files.internal("key_color.png"));
        Image keyImage = new Image(hasKey ? keyTextureColor : keyTextureBW);
        keyImage.setPosition(X_COORD - 100, Y_COORD - 10);
        keyImage.setSize(IMG_SIZE, IMG_SIZE);
        hudPanel.addActor(keyImage);
    }

    /**
     * This method adds Heart texture to the screen
     */
    private void addHeartImage() {
        TextureRegion heartTexture = extractTextureRegion(3, 0, SpriteSheetType.OBJECTS);
        multiplication = new Texture(Gdx.files.internal("multiplication.png"));

        // Create image for the heart
        heartImage = new Image(heartTexture);
        heartImage.setPosition(X_COORD, Y_COORD);
        heartImage.setSize(IMG_SIZE - 15, IMG_SIZE - 15);
        hudPanel.addActor(heartImage);

        // Create Image for multiplication symbol
        Image multiplicationImage = new Image(multiplication);
        multiplicationImage.setPosition(X_COORD + 75, Y_COORD + 15);
        multiplicationImage.setSize(IMG_SIZE / 3, IMG_SIZE / 3);
        hudPanel.addActor(multiplicationImage);

        Texture heartCountTexture;
        switch (defaultHeartCount) {
            case 5:
                heartCountTexture = heartCount5;
                break;
            case 4:
                heartCountTexture = heartCount4;
                break;
            case 3:
                heartCountTexture = heartCount3;
                break;
            case 2:
                heartCountTexture = heartCount2;
                break;
            case 1:
                heartCountTexture = heartCount1;
                break;
            default:
                // Handle the case when no hearts are left
                heartCountTexture = heartCount5;
                break;
        }

        heartCountdown = new Image(heartCountTexture);
        heartCountdown.setPosition(X_COORD + 100, Y_COORD + 10);
        heartCountdown.setSize(IMG_SIZE / 2, IMG_SIZE / 2);
        hudPanel.addActor(heartCountdown); // Add the updated heartImage to the stage
    }

    public void loadHeartCountTextures() {
        heartCount1 = new Texture(Gdx.files.internal("no_1.png"));
        heartCount2 = new Texture(Gdx.files.internal("no_2.png"));
        heartCount3 = new Texture(Gdx.files.internal("no_3.png"));
        heartCount4 = new Texture(Gdx.files.internal("no_4.png"));
        heartCount5 = new Texture(Gdx.files.internal("no_5.png"));
    }

    /**
     * Update the heart count and change the heart texture accordingly
     * */
    public void updateHeartCount(int newHeartCount) {
        defaultHeartCount = newHeartCount;
        Texture countdownTexture;
        switch (defaultHeartCount) {
            case 5:
                countdownTexture = heartCount5;
                break;
            case 4:
                countdownTexture = heartCount4;
                break;
            case 3:
                countdownTexture = heartCount3;
                break;
            case 2:
                countdownTexture = heartCount2;
                break;
            case 1:
                countdownTexture = heartCount1;
                break;
            default:
                countdownTexture = heartCount1;
                break;
        }
        heartCountdown.setDrawable(new TextureRegionDrawable(new TextureRegion(countdownTexture)));
    }

    public void resizeViewport(int width, int height) {
        hudPanel.getViewport().update(width, height, true);
    }

    private void clearHUDPanel() {
        hudPanel.clear();
    }
}
