package Objects;

import MapClasses.GameObject;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.Map;

public class Key extends GameObject {
    private static Map<String, String> tileMap;
    private boolean hasKey;
    private final TextureRegion key;

    /**
     * Key Constructor that loads its texture
     */
    public Key() {
        Texture key = new Texture(Gdx.files.internal("key_color.png"));
        this.key = new TextureRegion(key);
    }

    public static void loadMap(Map<String, String> Map) {
        tileMap = Map;
    }

    /**
     * Render method that draws key if its not collected yet.
     * @param spriteBatch
     */
    public void render(SpriteBatch spriteBatch) {
        if (!hasKey) {
            for (Map.Entry<String, String> entry : tileMap.entrySet()) {
                if (entry.getValue().equals("5")) {
                    Vector2 coordinates = parseCoordinates(entry.getKey());
                    drawTexture(spriteBatch, key, coordinates);
                }
            }
        }
    }

    public void setHasKey(boolean hasKey) {
        this.hasKey = hasKey;
    }

    public boolean getHasKey() {
        return hasKey;
    }
}
