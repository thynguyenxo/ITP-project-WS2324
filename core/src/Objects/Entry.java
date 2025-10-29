package Objects;

import Helpers.SpriteSheetHelper;
import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.Map;

public class Entry extends GameObject {
    private final Animation<TextureRegion> openingDoor;
    private float animationTime;

    /**
     * Entry constructor that loads respective animation
     */
    public Entry() {
        Array<TextureRegion> animationSet = new Array<>();
        int numRows = 4;
        for (int i = numRows - 1; i >= 0; i--) {
            animationSet.add(extractTextureRegion(i, 0, SpriteSheetType.THINGS));
        }
        openingDoor = new Animation<>(0.25f, animationSet);
    }

    // Getter
    public Animation<TextureRegion> getOpeningDoor() {
        return openingDoor;
    }

    /**
     * Render method in superClass
     * @param delta delta time
     * @param spriteBatch spriteBatch
     */
    public void render(float delta, SpriteBatch spriteBatch) {
        animationTime += delta;
        drawDynamicTiles(delta, spriteBatch, "1", getOpeningDoor(), animationTime, false);
    }

}
