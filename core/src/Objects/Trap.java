package Objects;

import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.Map;

public class Trap extends GameObject {
    private static Animation<TextureRegion> animatedTrap;
    private static float animationTime;

    /**
     * Trap (Fire) constructor that loads its animation
     */
    public Trap() {
        Array<TextureRegion> animationSet = new Array<>();

        for (int i = 6; i <= 10; i++) {
            animationSet.add(extractTextureRegion(3, i,SpriteSheetType.OBJECTS));
        }
        animatedTrap = new Animation<>(0.15f, animationSet);
    }

    public static Animation<TextureRegion> getAnimatedTrap() {
        return animatedTrap;
    }

    public void render(float delta, SpriteBatch spriteBatch) {
        animationTime += delta;
        drawDynamicTiles(delta, spriteBatch, "3", getAnimatedTrap(), animationTime, true);
    }
}
