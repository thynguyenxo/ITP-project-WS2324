package Objects;

import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Stairs extends GameObject {
    public TextureRegion getStairs() {
        return extractTextureRegion(7, 0, SpriteSheetType.TILES);
    }
}
