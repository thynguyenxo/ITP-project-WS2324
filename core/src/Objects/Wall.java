package Objects;

import Helpers.SpriteSheetHelper;
import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Wall extends GameObject {
    /**
     * Wall texture getter
     * @return wall texture
     */
    public TextureRegion getWall() {
        return extractTextureRegion(0,0, SpriteSheetType.WALL);
    }
}
