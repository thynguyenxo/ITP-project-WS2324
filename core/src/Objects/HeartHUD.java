package Objects;

import Helpers.SpriteSheetHelper;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

public class HeartHUD {
    private Array<TextureRegion> heartTextures;
    private boolean gameOver;
    private int healthLevel;
    private float animationTime;
    private final int frameWidth = 16, frameHeight = 16;
    private Sound deathSound;
    private final HUDPanel hudPanel;

    /**
     * The constructor for this class that takes HUDPanel as a parameter that is used to update the HUD
     * Then call the initializeResource method to initialize textures and sound effect
     * */
    public HeartHUD(HUDPanel hudPanel) {
        this.hudPanel = hudPanel;
        initializeResources();
        gameOver = false;
        healthLevel = 4;
    }

    /**
     * This method is used to initialize texture and sound effect for the heart HUD
     * */
    private void initializeResources() {
        SpriteSheetHelper spriteSheetHelper = new SpriteSheetHelper("objects.png", 16, 16);
        heartTextures = spriteSheetHelper.createAnimationFrames(4, 8, 0);
        deathSound = Gdx.audio.newSound(Gdx.files.internal("sounds/DeathSound.wav"));
    }

    /**
     * The render method draws the heart on top of the character's head as the HUD
     * */
    public void render(Player player, float delta, SpriteBatch spriteBatch) {
        animationTime += delta;
        spriteBatch.draw(heartTextures.get(heartTextures.size - healthLevel - 1),
                (player.getPosition().x + player.getFrameWidth() / 2 - frameWidth),
                player.getPosition().y + player.getFrameHeight() - frameHeight,
                16 * 2, 16 * 2);
    }

    /**
     * This method implements the logic for the character when taking damage
     * If there are remaining hearts, it reduces the healthLevel and updates the heart count in the HUD panel
     * Else, if the healthLevel becomes zero, call the triggerGameOver method
     */
    public void takeDamage() {
        if (!(healthLevel - 1 < 0)) {
            healthLevel--;
            hudPanel.updateHeartCount(healthLevel + 1); // Add 1 to compensate for the heartLevel
        } else {
            triggerGameOver();
        }
    }

    /**
     * This method sets gameOver boolean check to true and play sound effect for when game is over
     * */
    private void triggerGameOver() {
        gameOver = true;
        deathSound.play(0.5f);
    }

    /**
     * This method replenishes the heart level when the character gains a heart.
     * It increases the heartLevel incrementally and update the HUD Panel to display the correct number of hearts on screen
     * */
    public void replenishHealth() {
        if (healthLevel < 4) {
            healthLevel++;
            hudPanel.updateHeartCount(getHealthLevel() + 1);
        }
    }

    /**
     * Getter methods
     * */
    public boolean isGameOver() {
        return gameOver;
    }

    public int getHealthLevel(){
        return healthLevel;
    }
}

