package Objects;

import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.Map;

public class Exit extends GameObject {
    private final Animation<TextureRegion> exitSwing;
    private float animationTime;

    /**
     * Exit constructor that loads the respective animation
     */
    public Exit() {
        Array<TextureRegion> animationSet = new Array<>();
        int numRows = 4;
        for (int i = numRows - 1; i >= 0; i--) {
            animationSet.add(extractTextureRegion(i, 3, SpriteSheetType.THINGS));
        }
        exitSwing = new Animation<>(0.9f, animationSet);
    }

    // Getter
    public Animation<TextureRegion> getExitDoor() {
        return exitSwing;
    }

    /**
     * Render call in superClass
     * @param delta delta time
     * @param spriteBatch spriteBatch
     */
    public void render(float delta, SpriteBatch spriteBatch) {
        animationTime += delta;
        drawDynamicTiles(delta, spriteBatch, "2", getExitDoor(), animationTime, false);
    }
}


