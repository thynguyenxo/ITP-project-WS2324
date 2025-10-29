package Helpers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/**
 * SpriteSheetHelper exists to help in the creation of animation frames.
 * !Works only with consistently spaced TextureRegions!
 * Use example:
 * SpriteSheetHelper spriteSheet = new SpriteSheetHelper("NAME", w, h);
 * characterDownAnimation = new Animation<>(0.1f, spriteSheet.createAnimationFrames(0, 3, 0));
 *
 * Based on Idea provided by Michael Dyer, from a message on Discord on the 19th December 2023 explaining his approach.
 */
public class SpriteSheetHelper {
    private final Texture spriteSheet;
    private final int frameWidth;
    private final int frameHeight;

    /**
     * Typical constructor. Uses a file path to determine texture.
     * @param file File path of the texture
     * @param frameWidth width of the texture
     * @param frameHeight height of the texture
     */
    public SpriteSheetHelper(String file, int frameWidth, int frameHeight){
        this.spriteSheet = new Texture(file);
        this.frameHeight = frameHeight;
        this.frameWidth = frameWidth;
    }

    /**
     * Returns a texture region defined by a Column and a Row both starting with index 0.
     * @param row row
     * @param col column
     * @return defined texture region
     */
    public TextureRegion getTextureRegion(int row, int col){
        return new TextureRegion(spriteSheet, col * frameWidth, row * frameHeight, frameWidth, frameHeight);
    }

    /**
     * Animation array creator. Takes a start frame and end frame and row to determine what regions to add to the
     * "frames" array. which consists of each region adding up to an animation.
     * @param startCol starting frame
     * @param endCol ending frame
     * @param row row of frames
     * @return array of texture regions
     */
    public Array<TextureRegion> createAnimationFrames(int startCol, int endCol, int row){
        Array<TextureRegion> frames = new Array<>(TextureRegion.class);
        for (int i = startCol ; i <= endCol ; i++){
            frames.add(getTextureRegion(row, i));
        }
        return frames;
    }
}
