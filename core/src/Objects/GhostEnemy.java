package Objects;

import Helpers.SpriteSheetHelper;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.Map;

public class GhostEnemy extends GameObject {
    private Vector2 position;
    private static Map<String, String> tileMap;
    private static Animation<TextureRegion> currentAnimation;
    private SpriteSheetHelper spriteSheetHelper;
    private float animationTime;
    private static Rectangle ghostHitBox;
    private final float FRAME_SIZE = 16 * 5;
    private static boolean firstLoad = true;


    /**
     * The constructor for GhostEnemy
     * It calls the loadAnimations() method to initialize the animations for the ghost (if it's the first time loading)
     * Then iterates through the map to get the coordinates for the entrance, where it will spawn
     * */
    public GhostEnemy(){
        if (firstLoad){
            loadAnimations();
            firstLoad = false;
        }


        for (Map.Entry<String, String> entry : tileMap.entrySet()) {
            if (entry.getValue().equals("1")) {
                Vector2 coordinates = parseCoordinates(entry.getKey());
                this.position = new Vector2(coordinates.x * getScaledTile(), coordinates.y * getScaledTile());
                ghostHitBox = new Rectangle(position.x, position.y, getScaledTile(), getScaledTile());
            }
        }
    }

    /**
     * This method is used to load map
     * @param map map that is input from mapReader
     */
    public static void loadMap(Map<String, String> map){
        tileMap = map;
    }

    /**
     * This method loads the animation of the ghost using SpriteSheetHelper for loading sprite sheets
     * Sets up the simple "down" animation as a universal animation
     */
    private void loadAnimations(){
        spriteSheetHelper = new SpriteSheetHelper("mobs.png", 16, 16);

        float frameRate = 0.1f;
        currentAnimation = new Animation<>(frameRate, spriteSheetHelper.createAnimationFrames(6, 7, 4));
    }

    /**
     * The render method draws the ghost at its position
     * It updates the animation time and calls the moveGhost method to update the ghost's position based on the character's position
     * It then updates the ghost's hitbox (ghostHitBox) to match its current position
     * */
    public void render(float delta, SpriteBatch spriteBatch, Player player){
        animationTime += delta;
        spriteBatch.draw(currentAnimation.getKeyFrame(animationTime, true), position.x, position.y, FRAME_SIZE, FRAME_SIZE);
        moveGhost(delta, player);
        ghostHitBox.set(position.x, position.y, FRAME_SIZE, FRAME_SIZE);
    }

    /**
     * This method controls the movement of the ghost
     * We calculate a vector from the ghost to the player, before normalizing it (for constant speeds)
     * We then check the distance from the ghost to the player to allow for it to catch up if it is too far away.
     * Then we iterate its position, similar to the movement concept in the player class.
     *
     * @param delta the time since last frame
     * @param player
     * */
    private void moveGhost(float delta, Player player){
        float speed = 150;

        //Create a vector for the enemy to move along
        float directionX = player.getPosition().x - position.x;
        float directionY = player.getPosition().y - position.y;

        //Normalize vector for constant speeds
        Vector2 normalizedVector = new Vector2(directionX, directionY).nor();

        //Distance checker for speed differences: If distance is large, speed is increased
        double distance = Math.sqrt(directionX * directionX + directionY * directionY);
        if (distance > 1000) {
            speed = 250;
        }

        //Essentially same movement concept as the player
        position.x += normalizedVector.x * speed * delta;
        position.y += normalizedVector.y * speed * delta;
    }

    public static Rectangle getGhostHitBox(){
        return ghostHitBox;
    }
}
