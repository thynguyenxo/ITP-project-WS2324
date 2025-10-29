package MapClasses;

import Objects.HeartHUD;
import Objects.Player;
import Screens.GameScreen;
import Screens.GameWinScreen;
import de.tum.cit.ase.maze.MazeRunnerGame;

public class CheckScreens {
    private final MazeRunnerGame game;

    public CheckScreens(MazeRunnerGame game) {
        this.game = game;
    }

    /**
     * This method checks if the player lost the game, if they did, run method goToLost
     * @param heartHUD heart level on top of the character
     * */
    public void checkGameOver(HeartHUD heartHUD) {
        if (heartHUD.isGameOver()) {
            game.goToLost();
        }
    }


    /**
    * This method checks if the player won the game, if they did, run method goToWin and set the score
     * @param heartHUD heart level on top of the character
     * @param player player
     * */
    public void checkGameWon(Player player, HeartHUD heartHUD) {
        if (player.getHasWon()) {
            GameWinScreen.setFinalScore(GameScreen.calculateScore(heartHUD));
            game.goToWin();
        }
    }
}
