package MapClasses;

import Helpers.SpriteSheetHelper;
import Helpers.SpriteSheetType;
import Objects.*;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.Map;

/**
 * The ultimate class responsible for all tiles of the map
 */
public class GameObject {
    private static final int TILE_SIZE = 16;
    private static final int SCALED_TILE = 16 * 5;
    private static SpriteSheetHelper tilesSpriteSheet, objectsSpriteSheet, mobsSpriteSheet, thingsSpriteSheet, wallSpriteSheet;
    private static TextureRegion wallTexture, floorTexture, stairsTexture, voidTexture;
    private static Map<String, String> tileMap;

    public GameObject(Map<String, String> map) {
        loadTexturesAndMap(map);
        new Wall();
    }

    public GameObject() {
    }

    /**
     * This method is used to load multiple sprite sheets, which are essentially .png files containing multiple smaller sprites
     * */
    public static void loadTextureSheets() {
        tilesSpriteSheet = new SpriteSheetHelper("basictiles.png", TILE_SIZE, TILE_SIZE);
        objectsSpriteSheet = new SpriteSheetHelper("objects.png", TILE_SIZE, TILE_SIZE);
        mobsSpriteSheet = new SpriteSheetHelper("mobs.png", TILE_SIZE, TILE_SIZE);
        thingsSpriteSheet = new SpriteSheetHelper("things.png", TILE_SIZE, TILE_SIZE);
        wallSpriteSheet = new SpriteSheetHelper("wall.png", TILE_SIZE, TILE_SIZE);
    }

    /**
     * This method is designed to extract a TextureRegion from a specific sprite sheet based on the given row and column values
     * The purpose of this is to expose spriteSheetHelper.getTextureRegion(row, col) for object subclasses to use
     * @param row integer representing the row index of the desired texture within the sprite sheet
     * @param col integer representing the column index of the desired texture within the sprite sheet
     * @param spriteSheetType an enum type called SpriteSheetType that specifies which sprite sheet to use.
     * */
    public TextureRegion extractTextureRegion(int row, int col, SpriteSheetType spriteSheetType) {
        switch (spriteSheetType) {
            case TILES:
                return tilesSpriteSheet.getTextureRegion(row, col);
            case OBJECTS:
                return objectsSpriteSheet.getTextureRegion(row, col);
            case THINGS:
                return thingsSpriteSheet.getTextureRegion(row, col);
            case MOBS:
                return mobsSpriteSheet.getTextureRegion(row, col);
            case WALL:
                return wallSpriteSheet.getTextureRegion(row, col);
            default:
                return null;
        }
    }

    /**
     * This method is responsible for loading various textures and populating a map
     * First, assigning textures for static objects: walls, floors, and stairs,
     * @param map a map object with key-value pairs
     * */
    public void loadTexturesAndMap(Map<String, String> map) {
        wallTexture = (new Wall()).getWall();
        floorTexture = (new Floor()).getFloor();
        stairsTexture = (new Stairs()).getStairs();
        voidTexture = (new VoidSpace()).getVoidSpace();
        tileMap = map;
    }

    /**
     * This method is responsible for parsing a string containing coordinates and returning a Vector2 object representing those coordinates
     * @param key a string in the format "x, y" where x and y are integer values separated by a comma
     * Then splits the key string at the comma (,) using key.split(",") to separate the x and y coordinates
     * Then creates a Vector2 object with these parsed x and y values and returns it as the result
     * This method will be called on various subclasses to retrieve the map coordinates
     * */
    protected Vector2 parseCoordinates(String key) {
        //Split the entries into coordinates
        String[] coordinates = key.split(",");
        //Get X coordinate
        int x = Integer.parseInt(coordinates[0].trim());
        //Get Y coordinate
        int y = Integer.parseInt(coordinates[1].trim());
        return new Vector2(x, y);
    }

    /**
     * This method is used to draw Texture for non-moving objects (wall, floor, stairs)
     * This method is then fed to
     */
    private TextureRegion selectTextureToDraw(String value) {
        switch (value) {
            case "-1":
            case "4":
            case "3":
            case "5":
                return floorTexture;
            case "0":
                return wallTexture;
            case "1":
                return stairsTexture;
            case "2":
                return voidTexture;
            default:
                return null;
        }
    }

    /**
     * This method is used to draw Texture that then feeds into the render method
     */
    public void drawTexture(SpriteBatch spriteBatch, TextureRegion texture, Vector2 coordinates) {
        if (texture != null) {
            spriteBatch.draw(texture, coordinates.x * SCALED_TILE, coordinates.y * SCALED_TILE, SCALED_TILE, SCALED_TILE);
        }
    }

    /**
     * This method is used to render static (non-animated) tiles or textures onto the screen
     * @param spriteBatch a SpriteBatch used for efficiently rendering graphics
     * */
    public void drawStaticTiles(SpriteBatch spriteBatch) {
        for (Map.Entry<String, String> entry : tileMap.entrySet()) {
            TextureRegion texture = selectTextureToDraw(entry.getValue());
            Vector2 coordinates = parseCoordinates(entry.getKey());
            drawTexture(spriteBatch, texture, coordinates);
        }
    }

    /**
     * This method is used to render dynamic (animated) tiles or textures on top of static ones
     * Only use this method to render animated objects on top of the non-animated objects
     * @param delta the time elapsed since the last frame (used for animation timing)
     * @param spriteBatch SpriteBatch object used for rendering
     * @param mapValue a string value representing the value type on the map
     * @param specificAnimation animation object showing the animation to render
     * @param animationTime the current time for determining the animation frame
     * @param looping boolean indicating whether the animation should loop
     * */
    public void drawDynamicTiles(float delta, SpriteBatch spriteBatch, String mapValue, Animation<TextureRegion> specificAnimation, float animationTime, boolean looping) {
        for (Map.Entry<String, String> entry : tileMap.entrySet()) {
            if (entry.getValue().equals(mapValue)) {
                TextureRegion animationFrame = specificAnimation.getKeyFrame(animationTime, looping);
                Vector2 coordinates = parseCoordinates(entry.getKey());
                drawTexture(spriteBatch, animationFrame, coordinates);
            }
        }
    }

    // Getters
    public int getScaledTile() {
        return SCALED_TILE;
    }

    public static int getTileSize() {
        return TILE_SIZE;
    }
}