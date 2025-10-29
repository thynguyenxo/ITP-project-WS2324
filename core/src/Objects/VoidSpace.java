package Objects;

import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class VoidSpace extends GameObject {

    /**
     * Void tile of nothingness
     * @return texture of the void
     */
    public TextureRegion getVoidSpace() {
        return extractTextureRegion(12, 0, SpriteSheetType.TILES);
    }
}
