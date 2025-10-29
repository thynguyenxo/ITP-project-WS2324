package Objects;

import Helpers.SpriteSheetHelper;
import MapClasses.GameObject;
import Screens.GameScreen;
import Screens.MenuScreen;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import de.tum.cit.ase.maze.MazeRunnerGame;

import java.util.Map;
import java.util.Random;

/**
 * The Enemy class with movement logic.
 */
public class Enemy extends GameObject {
    //Adds each newly created Enemy into this array, which will then be used to iterate through when updating movements
    private static Array<Enemy> enemySet;
    private static Array<Rectangle> enemyHitBoxSet;
    private SpriteSheetHelper spriteSheetHelper;
    private Vector2 position;
    private static Animation<TextureRegion> enemyIdle, enemyUp, enemyDown, enemyLeft, enemyRight;
    private Animation<TextureRegion> currentAnimation;
    private static float animationTime;
    private static float movementTime;
    private static boolean firstLoad = true;
    private static Map<String, String> tileMap;
    private static Random randomDistance, randomAxis, randomPlusMinus;
    private boolean isMoving;
    private float tempPosX, tempPosY;
    private int moveX = 0, moveY = 0;
    private float lastMove;
    private int distanceCounter;
    private Rectangle enemyHitBox;
    //Required to fix bug when coming from the file selector
    private static boolean firstDraw;
    private static boolean firstMoveCheck;

    /**
     * Constructor for Enemy
     * Sets necessary attributes and checks if it's the first load, as to not load the assets once per enemy
     */
    public Enemy() {
    }

    public Enemy(int x, int y) {
        isMoving = false;
        if (firstLoad) {
            loadAnimations();
            firstMoveCheck = true;
            firstLoad = false;
        }
        this.currentAnimation = enemyIdle;
        this.position = new Vector2(x, y);
        this.enemyHitBox = new Rectangle(this.position.x, this.position.y, getScaledTile(), getScaledTile());
    }

    /**
     * Loads animations for each direction and instantiates the random variables
     */
    private void loadAnimations() {
        randomDistance = new Random();
        randomAxis = new Random();
        randomPlusMinus = new Random();

        float frameDuration = 0.15f;
        spriteSheetHelper = new SpriteSheetHelper("mobs.png", getTileSize(), getTileSize());
        enemyIdle = new Animation<>(frameDuration, spriteSheetHelper.createAnimationFrames(0, 2, 4));
        enemyDown = enemyIdle;
        enemyUp = new Animation<>(frameDuration, spriteSheetHelper.createAnimationFrames(0, 2, 7));
        enemyLeft = new Animation<>(frameDuration, spriteSheetHelper.createAnimationFrames(0, 2, 5));
        enemyRight = new Animation<>(frameDuration, spriteSheetHelper.createAnimationFrames(0, 2, 6));
    }

    /**
     * Map loader called from MapReader. Creates a new Enemy with the required coordinates + its hit box
     * @param Map is the map
     */
    public static void loadMap(Map<String, String> Map) {
        firstDraw = true;
        enemySet = new Array<>();
        enemyHitBoxSet = new Array<>();
        tileMap = Map;

        for (Map.Entry<String, String> entry : tileMap.entrySet()) {
            if (entry.getValue().equals("4")) {
                String[] coordinates = entry.getKey().split(",");
                int x = Integer.parseInt(coordinates[0].trim());
                int y = Integer.parseInt(coordinates[1].trim());
                Enemy enemy = new Enemy(x, y);
                Rectangle enemyHitBox = new Rectangle(x, y, enemy.getScaledTile(), enemy.getScaledTile());
                enemySet.add(enemy);
                enemyHitBoxSet.add(enemyHitBox);
            }
        }
    }


    /**
     * The render method. Checks if it's the first draw to reset the "delta" (movementTime and animationTime) and draw each enemy from the
     * Array enemySet at their respective position. Calls the enemyUpdate methods on each enemy to allow movement.
     * @param delta delta time
     * @param batch spritebatch
     */
    public void render(float delta, SpriteBatch batch) {
        animationTime += delta;
        movementTime = delta;
//        System.out.println(delta);
//        System.err.println(movementTime);
        if (firstDraw){
            movementTime = 0;
            animationTime = 0;
            firstDraw = false;
        }


        for (Enemy enemy : enemySet) {
            enemy.enemyHitBox.set(enemy.position.x * getScaledTile(), enemy.position.y * getScaledTile(), getScaledTile(), getScaledTile());

            enemyUpdate(enemy, delta);

            batch.draw(enemy.currentAnimation.getKeyFrame(animationTime, true),
                    enemy.position.x * getScaledTile(), enemy.position.y * getScaledTile(),
                    getScaledTile(), getScaledTile());
        }
    }

    /**
     * A revised random enemy movement method. Uses 3 random variables: distance, axis and plusminus.
     * The axis is analyzed in the switch statement, same as the plusminus, before writing the new coordinates based on the distance to a tempCoord.
     * This tempCoord is used to then check when the enemy has reached its new position, before allowing a new movement to be calculated, on top of
     * a 2 second countdown timer. More info in the method...
     *
     * @param enemy The specific enemy and its movements
     * @param delta Delta time
     */
    private void enemyUpdate(Enemy enemy, float delta) {
        float speed = 1.6f;

        //Call random integers into existence
        int travelDistance = Math.max(1, randomDistance.nextInt(6));
        int axis = randomAxis.nextInt(2);
        int plusOrMinus = randomPlusMinus.nextInt(2);

        //Increment time between moves
        enemy.lastMove += movementTime;

        int cooldown = 2;

        //This was needed for some cases, where opening a custom level would break enemies as the timer would go off before the game screen is reached
        //One day though, it suddenly worked just like that... Fixed through the firstDraw check in render
//        if (MenuScreen.getIsCustomLevel()){
//            cooldown = 2;
//        } else {
//            cooldown = 2;
//        }

        //Check for last move condition and that enemy is NOT moving
        if (enemy.lastMove > cooldown) {
            if (!enemy.isMoving) {
                //Check if any tiles are on randomly chosen path
                travelDistance = checkFreePath(enemy, travelDistance, axis, plusOrMinus);

                //If path is free, i.e. travel distance is not 0...
                //Calculate based off random variables the new location, which is stored in the tempPos attributes. Sets animations too.
                if (travelDistance != 0) {
                    switch (axis) {
                        //X case
                        case 0: {
                            //If + else -
                            if (plusOrMinus == 0) {
                                enemy.tempPosX = enemy.position.x + travelDistance;
                                enemy.tempPosY = enemy.position.y;
                                enemy.isMoving = true;
                                enemy.moveX = 1;
                                enemy.currentAnimation = enemyRight;
                                break;
                            } else {
                                enemy.tempPosX = enemy.position.x - travelDistance;
                                enemy.tempPosY = enemy.position.y;
                                enemy.isMoving = true;
                                enemy.moveX = -1;
                                enemy.currentAnimation = enemyLeft;
                            }
                            break;
                        }
                        //Y Case
                        case 1: {
                            if (plusOrMinus == 0) {
                                enemy.tempPosY = enemy.position.y + travelDistance;
                                enemy.tempPosX = enemy.position.x;
                                enemy.isMoving = true;
                                enemy.moveY = 1;
                                enemy.currentAnimation = enemyUp;
                                break;
                            } else {
                                enemy.tempPosY = enemy.position.y - travelDistance;
                                enemy.tempPosX = enemy.position.x;
                                enemy.isMoving = true;
                                enemy.moveY = -1;
                                enemy.currentAnimation = enemyDown;
                            }
                            break;
                        }
                    }
                }
            }

            //Used to actually move the enemy to the new position
            if (travelDistance != 0) {
                //Moves enemy based on speed and selected axis from above
                enemy.position.x += speed * movementTime * enemy.moveX;
                enemy.position.y += speed * movementTime * enemy.moveY;
                //Moves hit box too
                enemy.enemyHitBox.set(enemy.position.x * getScaledTile(), enemy.position.y * getScaledTile(), getScaledTile(), getScaledTile());

                //Maths function (simple) that checks if the enemy has reached its position. Uses squaring and rooting to remove any negatives and checks if its within one
                //tile.
                if (Math.sqrt(Math.pow(enemy.tempPosX - enemy.position.x, 2)) <= 0.1f && Math.sqrt(Math.pow(enemy.tempPosY - enemy.position.y, 2)) <= 0.1f) {
                    //Stop enemy moving
                    enemy.isMoving = false;

                    //Round enemy position to create the illusion of it being grid based
                    enemy.position.x = Math.round(enemy.position.x);
                    enemy.position.y = Math.round(enemy.position.y);

                    //Arbitrary reset of tempPos to prevent accidentally going into this if statement
                    enemy.tempPosX = -10000;
                    enemy.tempPosY = -10000;

                    //Stop all movement and reset last move timer
                    enemy.moveX = 0;
                    enemy.moveY = 0;
                    enemy.lastMove = 0;
                }
            }
        }
    }

    /**
     * A path checker that confirms if the randomly chosen path is movable.
     * If the randomly chosen path can be traversed, it will allow it by returning an integer grater than 0 (the new travelDistance).
     * It checks for every tile in the direction of random movement, and confirms if it is traversable.
     * If not, it returns the furthest distance that CAN be travelled in that direction, which is anywhere from 0 to enemy.traveldistance.
     * <p>
     * Static objects checked through tileMap
     * @return Integer that represents max amount of free fields until it reaches its randomly chosen destination
     */
    private int checkFreePath(Enemy enemy, int travelDistance, int axis, int plusOrMinus) {
        int oneBlockX;
        int oneBlockY;
        String coordinateToSearch = null;

        //For loop that iterates as many times as the randomly chosen distance (start at i = 1 with tD + 1 to NOT check enemies current position. Start at next field...)
        for (int i = 1; i <= travelDistance + 1; i++) {
            switch (axis) {
                //Case X Axis
                case 0: {
                    if (plusOrMinus == 0) {
                        //Calculate Coordinate to search for a tile
                        oneBlockX = Math.round(enemy.position.x) + i;
                        oneBlockY = Math.round(enemy.position.y);
                        coordinateToSearch = oneBlockX + "," + oneBlockY;
                    } else {
                        oneBlockX = Math.round(enemy.position.x) - i;
                        oneBlockY = Math.round(enemy.position.y);

                        coordinateToSearch = oneBlockX + "," + oneBlockY;
                    }
                    break;
                }
                //Case Y Axis
                case 1: {
                    if (plusOrMinus == 0) {
                        oneBlockX = Math.round(enemy.position.x);
                        oneBlockY = Math.round(enemy.position.y) + i;
                        coordinateToSearch = oneBlockX + "," + oneBlockY;
                    } else {
                        oneBlockX = Math.round(enemy.position.x);
                        oneBlockY = Math.round(enemy.position.y) - i;
                        coordinateToSearch = oneBlockX + "," + oneBlockY;
                    }
                    break;
                }
            }
            //Search for a tile on the given coordinate, if there is one, we return the distance counter - 1, since we start with i = 1 (to output the distance BEFORE the tile)
            if (tileMap.containsKey(coordinateToSearch) && tileMap.get(coordinateToSearch).equals("0")
                    || tileMap.get(coordinateToSearch).equals("1")
                    || tileMap.get(coordinateToSearch).equals("2")
                    || tileMap.get(coordinateToSearch).equals("3")) {
                distanceCounter = i - 1;
                return distanceCounter;
            }
        }
        //If nothing is found, it just returns the initial value
        return travelDistance;
    }

    public static Array<Enemy> getEnemySet() {
        return enemySet;
    }

    public Rectangle getEnemyHitBox() {
        return enemyHitBox;
    }
}