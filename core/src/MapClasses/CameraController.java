package MapClasses;

import Helpers.MapReader;
import Objects.Player;
import com.badlogic.gdx.graphics.OrthographicCamera;
import de.tum.cit.ase.maze.MazeRunnerGame;

/**
 * The Camera class
 */
public class CameraController {
    private final MazeRunnerGame game;
    private final Player player;
    private final OrthographicCamera camera;
    private final int mapLeft, mapRight, mapTop, mapBottom;

    /**
     * This method is a constructor for the CameraController class
     */
    public CameraController(MazeRunnerGame game, Player player) {
        this.game = game;
        this.player = player;
        this.mapLeft = 0;
        this.mapRight = MapReader.getMapWidth();
        this.mapTop = MapReader.getMapHeight();
        this.mapBottom = 0;
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 1f;
    }

    public void render(){
        game.getSpriteBatch().setProjectionMatrix(camera.combined);
        cameraBoundaries();
        camera.update();
    }

    /**
     * This method adjusts the camera's position within a game, ensuring it follows the player while respecting the boundaries of the game map.
     * It updates the camera's position based on the player's movements and the size of the game map.
     */
    private void cameraBoundaries() {
        float camHalfWidth, camHalfHeight, cameraLeft, cameraRight, cameraTop, cameraBottom;
        camHalfWidth = camera.viewportWidth / 2;
        camHalfHeight = camera.viewportHeight / 2;

        //Check map size. If smaller than 15x15, we use different camera (otherwise broken on ex. level 1)
        if (!(MapReader.getMapWidth() <= 1200) && !(MapReader.getMapHeight() <= 1200)) {

            //This section follows the player with interpolation effect
            camera.position.x += ((player.getPosition().x + ((float) player.getFrameWidth() / 2)) - camera.position.x) * 0.075f;
            camera.position.y += ((player.getPosition().y + ((float) player.getFrameHeight() / 2)) - camera.position.y) * 0.075f;

            //This is required for setting bounds, gives coordinates of each corner of the camera
            cameraLeft = camera.position.x - camHalfWidth;
            cameraRight = camera.position.x + camHalfWidth;
            cameraBottom = camera.position.y - camHalfHeight;
            cameraTop = camera.position.y + camHalfHeight;

            //The boundary checker
            //Based upon https://gamedev.stackexchange.com/questions/74926/libgdx-keep-camera-within-bounds-of-tiledmap
            if (cameraLeft <= mapLeft && player.getPosition().x < mapLeft + camHalfWidth) {
                camera.position.x = mapLeft + camHalfWidth;
            }
            if (cameraRight >= mapRight && player.getPosition().x > mapRight - camHalfWidth) {
                camera.position.x = mapRight - camHalfWidth;
            }
            if (cameraTop >= mapTop && player.getPosition().y > mapTop - camHalfHeight) {
                camera.position.y = mapTop - camHalfHeight;
            }
            if (cameraBottom <= mapBottom && player.getPosition().y < mapBottom + camHalfHeight) {
                camera.position.y = mapBottom + camHalfHeight;
            }
        } else {
            //If map is too small, the camera ONLY moves in the Y direction, according to players movement
            cameraBottom = camera.position.y - camHalfHeight;
            cameraTop = camera.position.y + camHalfHeight;
            camera.position.x = mapRight / 2;
            camera.position.y += (player.getPosition().y - camera.position.y) * 0.075f;

            //Bounds for Y Coordinates
            if (cameraTop >= mapTop && player.getPosition().y > mapTop - camHalfHeight) {
                camera.position.y = mapTop - camHalfHeight;
            }
            if (cameraBottom <= mapBottom && player.getPosition().y < mapBottom + camHalfHeight) {
                camera.position.y = mapBottom + camHalfHeight;
            }
        }
    }

    public void resize() {
        camera.setToOrtho(false);
    }
}
