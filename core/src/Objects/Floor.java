package Objects;

import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Floor extends GameObject {
    /**
     * Returns floor texture by calling the extract texture method from superClass
     */
    public TextureRegion getFloor() {
        return extractTextureRegion(9, 1, SpriteSheetType.TILES);
    }

}
