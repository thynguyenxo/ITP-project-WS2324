package Objects;

import Helpers.SpriteSheetType;
import MapClasses.GameObject;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.Map;

/**
 * The Bonus feature of collectible hearts
 */
public class CollectableHearts extends GameObject {
    private final Array<CollectableHearts> hearts;
    private static Animation<TextureRegion> animatedCollectableHeart;
    private static Array<Vector2> availableCoordinates;
    private final Vector2 position;
    private static float animationTime;
    private static Map<String, String> tileMap;
    private float spawnTimer, spawnInterval, timer;
    private final float lifetime;
    private boolean isExpired;
    private float cooldownTimer = 0f;
    private boolean isCooldownActive = false;

    /**
     * This method is the constructor and is used to load heart texture
     * @param position the initial position of the collectable heart
     * @param lifetime a float value representing the duration of collectable heart
     */
    public CollectableHearts(Vector2 position, float lifetime) {
        this.position = position;
        this.lifetime = lifetime;
        spawnTimer = 0;
        isExpired = false;

        hearts = new Array<>();
        Array<TextureRegion> animationSet = new Array<>();
        for (int i = 0; i <= 3; i++) {
            animationSet.add(extractTextureRegion(3, i, SpriteSheetType.OBJECTS));
        }
        animatedCollectableHeart = new Animation<>(0.15f, animationSet);
    }

    public static Animation<TextureRegion> getAnimatedCollectableHeart() {
        return animatedCollectableHeart;
    }

    /**
     * This method is used to load map and extract x,y coordinates when key values are not 0, 1, 2, 3, 4, 5
     * as these numbers represents objects to be drawn on the map. We want to spawn the key where coordinates are not
     * one of these numbers.
     * Initialize an empty array "availableCoordinates" to store parsed x,y coordinates
     * Run through the for loop to get each x,y coordinates, then add these values to the availableCoordinates array
     *
     * @param Map map that needs to be extract
     */
    public static void loadMap(Map<String, String> Map) {
        tileMap = Map;
        availableCoordinates = new Array<>();

        for (Map.Entry<String, String> entry : tileMap.entrySet()) {
            String value = entry.getValue();
            if (!value.equals("0") && !value.equals("1") && !value.equals("2") && !value.equals("3") && !value.equals("4") && !value.equals("5")) {
                String[] coordinates = entry.getKey().split(",");
                int x = Integer.parseInt(coordinates[0].trim());
                int y = Integer.parseInt(coordinates[1].trim());
                availableCoordinates.add(new Vector2(x, y));
            }
        }
    }

    /**
     * This method gets the length of the "availableCoordinates" array then randomly get a pair of x,y coordinate
     * and return that as this info will be used to spawn hearts
     */
    public static Vector2 getRandomCoordinate() {
        if (availableCoordinates.size == 0) {
            return null;
        }
        int randomIndex = MathUtils.random(0, availableCoordinates.size - 1);
        return availableCoordinates.get(randomIndex);
    }

    /**
     * This method is used to spawn hearts on the maps
     * If the number of heart is not 2 (which is the number of hearts to spawn by default) and the coolDown is not active,
     * then set the position to be the random position generated using the getRandomCoordinate
     * Else, add a collectableHeart to the hearts collection with the lifetime value of 5 seconds
     */
    private void spawnHearts() {
        if (hearts.size < 2 && !isCooldownActive) {
            Vector2 position = getRandomCoordinate();
            if (position != null) {
//                System.out.println("Spawning heart at: " + position);
                hearts.add(new CollectableHearts(position, 5.0f));
            }
        }
    }

    /**
     * The render method draws each of the animated collectableHearts stored in the heart collections on the screen at the position
     * Multiply the x,y coordinates by the scaledTile value of 80 (16*5) since we scaled the game 5x for ease of use
     * Set the with and height of the collectableHeart animation to 50x50
     * Then called updateHearts, updateSpawning, updateCooldown, and spawnHearts if cooldownIsNotActive
     */
    public void render(float delta, SpriteBatch spriteBatch) {
        spawnHearts();
        animationTime += delta;
        for (CollectableHearts heart : hearts) {
            TextureRegion currentFrame = heart.getAnimatedCollectableHeart().getKeyFrame(animationTime, true);
            spriteBatch.draw(currentFrame, heart.position.x * getScaledTile() + 18, heart.position.y * getScaledTile() + 10, 50, 50);
        }
        updateHearts(delta);
        updateSpawning(delta);
        updateCooldown(delta);
        if (!isCooldownActive) {
            spawnHearts();
        }
    }

    /**
     * This method is used to update the state of a SINGLE collectableHeart
     * It adds deltaTime to timer and check if timer is greater than the lifetime duration, then set heart as expired
     *
     * @param deltaTime the time since last frame
     */
    public void update(float deltaTime) {
        timer += deltaTime;
        if (timer > lifetime) {
            isExpired = true; // Mark this heart as expired
        }
    }

    /**
     * This method is used to update the collectable heart COLLECTION
     * It iterates through the hearts collection in reverse order
     *
     * @param deltaTime for each heart, it calls the update method on that heart passing the parameter
     *                  then check if the heart is expired, if the heart is expired, remove it from the heart collection
     */
    public void updateHearts(float deltaTime) {
        for (int i = hearts.size - 1; i >= 0; i--) {
            CollectableHearts heart = hearts.get(i);
            heart.update(deltaTime);
            if (heart.isExpired()) {
                hearts.removeIndex(i);
            }
        }
    }

    /**
     * This method is used to update spawning of new collectable hearts
     * It runs through an if-statement and checks spawnTimer and if the number of hearts is less than 2
     * Then run spawnHeart method and reset the spawnTimer to 0;
     */
    public void updateSpawning(float deltaTime) {
        spawnTimer += deltaTime;
        if (spawnTimer >= spawnInterval && hearts.size < 2) {
            spawnHearts();
            spawnTimer = 0; // Reset spawn timer
        }
    }

    /**
     * This method is used to initiate a cooldown period during which the spawning of new hearts may be temporarily disabled
     * It sets cooldown to be activated and set the timer to 20 seconds
     */
    public void startCooldown() {
        isCooldownActive = true;
        cooldownTimer = 20f;
    }

    /**
     * This method is responsible for updating the cooldown status
     */
    public void updateCooldown(float deltaTime) {
        if (isCooldownActive) {
            cooldownTimer -= deltaTime;
            if (cooldownTimer <= 0) {
                isCooldownActive = false;
                cooldownTimer = 0;
            }
        }
    }

    /**
     * Methods for getters
     * */
    public boolean isExpired() {
        return isExpired;
    }

    public Array<CollectableHearts> getHearts() {
        return hearts;
    }

    public Rectangle getHitBox() {
        return new Rectangle(position.x * getScaledTile(), position.y * getScaledTile(), 50, 50);
    }
}
