package Objects;

import Helpers.PlayerSkin;
import Helpers.SpriteSheetHelper;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.*;
import java.util.List;

/**
 * Player class which has internal render method and loads animations upon instantiation.
 */
public class Player {
    //Attributes
    private final Vector2 position;
    //Used to actually depict the animations ; Skin sets are written to these variables
    private static Animation<TextureRegion> characterDownAnimation, characterUpAnimation, characterLeftAnimation, characterRightAnimation, currentAnimation, idleU, idleD, idleR, idleL;
    private String lastDirection;
    private float animationTime;
    private final int frameWidth = 16, frameHeight = 32;
    private final int scaleFactor = 4;
    private final float scaleFactorExtra = 5.2f;
    private static Map<String, String> tileMap;
    private float previousX, previousY;
    private float coolDown, coolDown2;
    private boolean takingDamage;
    private float strobeCounter = 0;
    private boolean hasWon = false;
    private Sound steps, keyFound, damageTaken, healthFound, fullHealth;
    private boolean keyPickedUp = false;
    private Rectangle playerHitbox;
    private static int skinIndex = 0;
    //Used to organize extra skins and their respective animations
    private static Array<Animation<TextureRegion>> defaultSkin, johnSkin, jeanetteSkin, cloneSkin, terminatorSkin;
    private static List<Array<Animation<TextureRegion>>> skinSet;

    /**
     * Player constructor. Calls the loadCharAnimations() method and instantiates vector position.
     */
    public Player() {
        loadCharacterAnimations();

        //Spawn location setting
        int xCoord = 0;
        int yCoord = 0;

        for (Map.Entry<String, String> entry : tileMap.entrySet()) {
            if (entry.getValue().equals("1")) {
                //Split the entries into coordinates
                String[] coordinates = entry.getKey().split(",");
                //Get X coordinate
                xCoord = Integer.parseInt(coordinates[0].trim());
                //Get Y coordinate
                yCoord = Integer.parseInt(coordinates[1].trim());
            }
        }
        //Move player + 1 on x-axis to not spawn on door. Could break if the map has a door NOT on a left side...
        position = new Vector2((xCoord + 1) * 16 * 5 + frameWidth, yCoord * 16 * 5 - 15);
    }

    /**
     * Load Map for spawn location.
     * @param Map
     */
    public static void loadMap(Map<String, String> Map) {
        tileMap = Map;
    }

    /**
     * Character Animation loader called in the main game files.
     * Instantiates all Animation arrays with the required TextureRegions.
     */
    private Animation<TextureRegion> createAnimation(SpriteSheetHelper spriteSheetHelper, int startCol, int endCol, int row) {
        return new Animation<>(0.1f, spriteSheetHelper.createAnimationFrames(startCol, endCol, row));
    }

    private void loadCharacterAnimations() {
        //Initialize skinSet as arrayList, to be able to easily use skinIndex
        skinSet = new ArrayList<>();
        defaultSkin = new Array<>();
        johnSkin = new Array<>();
        jeanetteSkin = new Array<>();
        cloneSkin = new Array<>();
        terminatorSkin = new Array<>();

        //Load sounds, steps are NOT used
        steps = Gdx.audio.newSound(Gdx.files.internal("sounds/Steps.wav"));
        keyFound = Gdx.audio.newSound(Gdx.files.internal("sounds/KeyFound.wav"));
        damageTaken = Gdx.audio.newSound(Gdx.files.internal("sounds/HitSound.wav"));
        healthFound = Gdx.audio.newSound(Gdx.files.internal("sounds/HealthRegain.wav"));
        fullHealth = Gdx.audio.newSound(Gdx.files.internal("sounds/HeartsFull.wav"));

        //Required to not run into null errors with idle situations.
        lastDirection = "DOWN";
        SpriteSheetHelper spriteSheetHelper = new SpriteSheetHelper("character.png", frameWidth, frameHeight);
        SpriteSheetHelper extraSkinsHelper = new SpriteSheetHelper("mobs.png", 16, 16);

        //Add arrays (skinSets) to SkinSet
        skinSet.add(defaultSkin);
        skinSet.add(cloneSkin);
        skinSet.add(johnSkin);
        skinSet.add(jeanetteSkin);
        skinSet.add(terminatorSkin);

        //Load default (Alan) skinSet. MoveAnimations and Idle Animations
        Animation<TextureRegion> defaultDown = createAnimation(spriteSheetHelper, 0, 3, 0);
        Animation<TextureRegion> defaultUp = createAnimation(spriteSheetHelper, 0, 3, 2);
        Animation<TextureRegion> defaultLeft = createAnimation(spriteSheetHelper, 0, 3, 3);
        Animation<TextureRegion> defaultRight = createAnimation(spriteSheetHelper, 0, 3, 1);

        Animation<TextureRegion> defaultidleU = createAnimation(spriteSheetHelper, 0, 0, 2);
        Animation<TextureRegion> defaultidleD = createAnimation(spriteSheetHelper, 0, 0, 0);
        Animation<TextureRegion> defaultidleL = createAnimation(spriteSheetHelper, 0, 0, 3);
        Animation<TextureRegion> defaultidleR = createAnimation(spriteSheetHelper, 0, 0, 1);

        //Add these animations to their respective skinSet Array (Alan / Default)
        defaultSkin.add(defaultDown, defaultLeft, defaultRight, defaultUp);
        defaultSkin.add(defaultidleD, defaultidleL, defaultidleR, defaultidleU);

        //Animation loading for the other skins
        //ColSet there to simplify the asset loading (jump columns in steps of three)
        //IMPORTANT: Sequence is -> Clone, John, Jeanette, Terminator
        //ANIMATION SEQ -> down, left, right, up
        int[] colSet = new int[] {0, 3, 6, 9};

        //Animation loader for mobs.png
        for (int i = 0 ; i < 4 ; i++){
            Animation<TextureRegion> animation;
            for (int y = 0 ; y < 4 ; y++){
                animation = createAnimation(extraSkinsHelper, colSet[i], colSet[i] + 2, y);
                skinSet.get(i + 1).add(animation);
            }
        }

        //Animation loader for IdleMobsAnimations
        for (int i = 0 ; i < 4 ; i++){
            Animation<TextureRegion> idle;
            for (int y = 0 ; y < 4 ; y++){
                idle = createAnimation(extraSkinsHelper, colSet[i] + 1, colSet[i] + 1, y);
                skinSet.get(i + 1).add(idle);
            }
        }
        loadRespectiveSkin();
    }

    /**
     * Loads the respective attributes from the skinSet selected by the skinIndex.
     */
    private static void loadRespectiveSkin(){
        characterDownAnimation = skinSet.get(skinIndex).get(0);
        characterLeftAnimation = skinSet.get(skinIndex).get(1);
        characterRightAnimation = skinSet.get(skinIndex).get(2);
        characterUpAnimation = skinSet.get(skinIndex).get(3);

        idleD = skinSet.get(skinIndex).get(4);
        idleL = skinSet.get(skinIndex).get(5);
        idleR = skinSet.get(skinIndex).get(6);
        idleU = skinSet.get(skinIndex).get(7);
    }

    /**
     * Used to change the animation set depending on key press.
     * The else statement works as a "smooth" ending of each animation, letting the character idle on the first frame of the last walked direction.
     * Based on Patrick Bassners approach explained on Discord on 19th December 2023.
     */
    private void currentAnimationSetter() {
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            currentAnimation = characterUpAnimation;
            lastDirection = "UP";
        } else if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            currentAnimation = characterDownAnimation;
            lastDirection = "DOWN";
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            currentAnimation = characterLeftAnimation;
            lastDirection = "LEFT";
        } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            currentAnimation = characterRightAnimation;
            lastDirection = "RIGHT";
        } else {
            switch (lastDirection) {
                case "UP": {
                    currentAnimation = idleU;
                    break;
                }
                case "DOWN": {
                    currentAnimation = idleD;
                    break;
                }
                case "LEFT": {
                    currentAnimation = idleL;
                    break;
                }
                case "RIGHT": {
                    currentAnimation = idleR;
                    break;
                }
                default:
                    currentAnimation = idleD;
            }
        }
    }

    /**
     * Class internal render method. Handles movement and animation setting.
     *
     * @param delta passed delta time from main render method.
     * @param batch passed Sprite batch from main render method.
     */
    public void render(float delta, SpriteBatch batch, HeartHUD heartHUD, Key key, CollectableHearts collectableHearts) {
        previousX = position.x;
        previousY = position.y;

        handleInput(delta);
        currentAnimationSetter();

        if (handleCollision(heartHUD, key, collectableHearts)) {
            undoMove();
        }

        animationTime += delta;
        coolDown += delta;
        coolDown2 += delta;

        /*
         * Strobe of character when taking damage.
         * If taking damage == true, we branch off into this subsection where:
         * StrobeCounter is added to by the delta
         * If the StrobeCounter * 10 mod 2 is 0, we draw the character (kinda like a quarter second strobe)
         * If not, we don't, which creates a beautiful strobe to signify damage taken
         * Do prevent a perpetual loop, once the StrobeCounter reaches 2, it resets the takingDamage attribute
         * and resets the counter back to 0.
         */
        if (skinIndex == 0) {
            if (takingDamage) {
                strobeCounter += delta;
                //System.out.println(strobeCounter);
                if (Math.round(strobeCounter * 10) % 2 == 0) {
                    batch.draw(getCurrentAnimation().getKeyFrame(animationTime, true),
                            position.x, position.y,
                            frameWidth * scaleFactor, frameHeight * scaleFactor);
                }
                if (strobeCounter >= 2) {
                    takingDamage = false;
                    strobeCounter = 0;
                }
            } else {
                batch.draw(getCurrentAnimation().getKeyFrame(animationTime, true),
                        position.x, position.y,
                        frameWidth * scaleFactor, frameHeight * scaleFactor);
            }
        }
        else {
            if (takingDamage) {
                strobeCounter += delta;
                //System.out.println(strobeCounter);
                if (Math.round(strobeCounter * 10) % 2 == 0) {
                    batch.draw(getCurrentAnimation().getKeyFrame(animationTime, true),
                            position.x - 2 * scaleFactorExtra, position.y + 4 * scaleFactorExtra,
                            16 * scaleFactorExtra, 16 * scaleFactorExtra);
                }
                if (strobeCounter >= 2) {
                    takingDamage = false;
                    strobeCounter = 0;
                }
            } else {
                batch.draw(getCurrentAnimation().getKeyFrame(animationTime, true),
                        position.x - 2 * scaleFactorExtra, position.y + 4 * scaleFactorExtra,
                        16 * scaleFactorExtra, 16 * scaleFactorExtra);
            }
        }
    }

    /**
     * Class internal input handler / movement method... Arrow Keys + WASD works
     * @param deltaTime Passed delta from the main render method.
     */
    private void handleInput(float deltaTime) {
        float speed = 200;
        int moveX = 0;
        int moveY = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            moveY += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            moveY -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            moveX += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            moveX -= 1;
        }

        //Normalize vector to prevent doubling of speed with press of 2+ buttons
        Vector2 movement = new Vector2(moveX, moveY).nor();
        position.x += movement.x * speed * deltaTime;
        position.y += movement.y * speed * deltaTime;
    }

    /**
     * Collision handling with walls
     */
    private boolean handleCollision(HeartHUD heartHUD, Key key, CollectableHearts collectableHearts) {
        playerHitbox = new Rectangle(position.x + frameWidth, position.y + frameHeight, frameWidth, frameHeight);

        //Iterate through each entry in the map
        for (Map.Entry<String, String> entry : tileMap.entrySet()) {
            String coordinates = entry.getKey();
            String tileIndex = entry.getValue();

            float x = Integer.parseInt(coordinates.split(",")[0]) * 16 * 5;
            float y = Integer.parseInt(coordinates.split(",")[1]) * 16 * 5;
            float width = 16 * 5;
            float height = 16 * 5;

            //Draw hitbox on each tile and check for specific indexes for overlap
            Rectangle tileHitbox = new Rectangle(x, y, width, height);
            if ("0".equals(tileIndex)) { // Check for wall tiles
                if (playerHitbox.overlaps(tileHitbox)) {
                    return true; // Collision with wall detected
                }
            } else if ("3".equals(tileIndex)) { // Check for trap tiles
                if (playerHitbox.overlaps(tileHitbox)) {
                    if (coolDown > 2) {
                        damageTaken.play();
                        coolDown = 0;
                        heartHUD.takeDamage();
                        takingDamage = true;
                        // Collision with trap detected
                    }
                }
            } else if ("1".equals(tileIndex)) { // Check for entry tiles
                if (playerHitbox.overlaps(tileHitbox)) {
                    return true;
                    // Collision with trap detected
                }
            } else if ("5".equals(tileIndex)) {
                if (playerHitbox.overlaps(tileHitbox)) {
                    if (!keyPickedUp) {
                        keyFound.play();
                        keyPickedUp = true;
                    }
                    key.setHasKey(true);
                }
            } else if ("2".equals(tileIndex)) {
                if (playerHitbox.overlaps(tileHitbox) && key.getHasKey()) {
                    hasWon = true;
                }
                if (playerHitbox.overlaps(tileHitbox)) {
                    return true;
                }
            } else if (playerHitbox.overlaps(GhostEnemy.getGhostHitBox()) && getHasKey()) {
                if (coolDown > 2) {
                    damageTaken.play();
                    coolDown = 0;
                    heartHUD.takeDamage();
                    takingDamage = true;
                    // Collision with trap detected
                }
            }
        }
        for (Enemy enemy : Enemy.getEnemySet()) {
            if (playerHitbox.overlaps(enemy.getEnemyHitBox())) {
                if (coolDown > 2) {
                    damageTaken.play();
                    coolDown = 0;
                    heartHUD.takeDamage();
                    takingDamage = true;
                }
            }
        }
        for (int i = collectableHearts.getHearts().size - 1; i >= 0; i--) {
            CollectableHearts heart = collectableHearts.getHearts().get(i);
            if (getHitBox().overlaps(heart.getHitBox()) && heartHUD.getHealthLevel() < 4) {
                healthFound.play(0.3f);
                collectableHearts.getHearts().removeIndex(i);  // Remove the collected heart
                collectableHearts.startCooldown();
                heartHUD.replenishHealth();
            }
            else if (getHitBox().overlaps(heart.getHitBox()) && coolDown2 > 1){
                fullHealth.play(0.7f);
                coolDown2 = 0;
            }
        }

        return false; // No collision with walls, enemies, or traps
    }

    /**
     * Used for collision detection. If hit with wall, just reset position to previous position.
     */
    private void undoMove() {
        position.y = previousY;
        position.x = previousX;
    }

    /**
     * Getter for the current Animation
     * @return currentAnimation in Animation type.
     */
    public Animation<TextureRegion> getCurrentAnimation() {
        return currentAnimation;
    }

    public Vector2 getPosition() {
        return position;
    }

    public int getFrameWidth() {
        return frameWidth * scaleFactor;
    }

    public int getFrameHeight() {
        return frameHeight * scaleFactor;
    }

    public boolean getHasWon() {
        return hasWon;
    }

    public boolean getHasKey() {
        return keyPickedUp;
    }

    public Rectangle getHitBox() {
        return playerHitbox;
    }

    /**
     * Method called from skinSelector dialog to change skin.
     * @param playerSkin skinIndex that then selects skin from skinSet
     */
    public static void skinChange(PlayerSkin playerSkin){
        switch (playerSkin){
            default:
            case DEFAULT: {
                skinIndex = 0;
                break;
            }
            case JOHN:{
                skinIndex = 2;
                break;
            }
            case JEANETTE:{
                skinIndex = 3;
                break;
            }
            case MENACE1:{
                skinIndex = 1;
                break;
            }
            case MENACE2:{
                skinIndex = 4;
            }
        }
    }
}

