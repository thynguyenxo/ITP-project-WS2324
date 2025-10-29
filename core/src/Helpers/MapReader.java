package Helpers;

import MapClasses.GameObject;
import com.badlogic.gdx.files.FileHandle;

import java.util.*;

import Objects.*;

/**
 * The Class that reads the map and loads it into respective classes.
 */
public class MapReader {
    private Map<String, String> tileMap;
    private static GameObject gameObject;
    private static int maxX, maxY, enemyCount;

    /**
     * This method loads and processes a tile map for a game from a file.
     * Split the key-value pair at the "=" [0] will hold x,y coordinates
     * keyValue[1] will hold objectValue
     */
    public void getTileMap(FileHandle file) {
        // Create an empty map then create a new file
        tileMap = new HashMap<>();

        //Required counters for ex. score calculation or floor filling
        maxX = 0;
        maxY = 0;
        enemyCount = 0;

        // Read the file while catch error if the file is not found
        try {
            Scanner scanner = new Scanner(file.read());
            while (scanner.hasNext()) {
                String line = scanner.nextLine().trim();
                String[] keyValue = line.split("=", 2);
                if (keyValue.length == 2) {
                    // Further split keyValue[0] into x,y coordinates
                    String[] coordinates = keyValue[0].split(",");

                    //Find maxX and maxY values
                    if (Integer.parseInt(coordinates[0]) > maxX) {
                        maxX = Integer.parseInt(coordinates[0]);
                    }
                    if (Integer.parseInt(coordinates[1]) > maxY) {
                        maxY = Integer.parseInt(coordinates[0]);
                    }
                    String x = coordinates[0].trim();
                    String y = coordinates[1].trim();

                    // Extract keyValue for objects
                    String tileIndex = keyValue[1].trim();
                    String key = x + "," + y;
                    tileMap.put(key, tileIndex);
                }
            }
            scanner.close(); // Close the scanner when done
        } catch (Exception e) {
            e.printStackTrace(); // Handle the exception if the file is not found
        }
        countEnemies();

//      Fill out rest of the map with floor Index
        for (int i = 0; i < maxX; i++) {
            for (int y = 0; y < maxY; y++) {
                tileMap.putIfAbsent(i + "," + y, "-1");
            }
        }

        //Load Map on all the required classes
        gameObject = new GameObject(tileMap);
        Player.loadMap(tileMap);
        Key.loadMap(tileMap);
        Enemy.loadMap(tileMap);
        GhostEnemy.loadMap(tileMap);
        CollectableHearts.loadMap(tileMap);
    }

    /**
     * Simple method that counts total nr of enemies
     * Checks each entry for the index "4" and increments the counter
     * Used for score calculation
     */
    private void countEnemies() {
        for (Map.Entry<String, String> entry : tileMap.entrySet()) {
            if (entry.getValue().equals("4")) {
                enemyCount++;
            }
        }
    }

    public Map<String, String> getMap() {
        return tileMap;
    }

    public static int getMapWidth() {
        return maxX * gameObject.getScaledTile() + (gameObject.getScaledTile());
    }

    public static int getMapHeight() {
        return maxY * gameObject.getScaledTile() + (gameObject.getScaledTile());
    }

    public static int getMaxX() {
        return maxX;
    }

    public static int getMaxY() {
        return maxY;
    }

    public static int getEnemyCount() {
        return enemyCount;
    }

}
