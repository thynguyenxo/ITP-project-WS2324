package MapClasses;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

public class MusicManager {
    private final Music tensionMusic1, tensionMusic2, tensionMusic3, tensionMusic4, tensionMusic5;
    private static Music currentTrack;

    /**
     * This method is a constructor for the MusicManager class and loads the necessary tension tracks
     */
    public MusicManager() {
        tensionMusic1 = Gdx.audio.newMusic(Gdx.files.internal("TensionMusic/1.wav"));
        tensionMusic2 = Gdx.audio.newMusic(Gdx.files.internal("TensionMusic/2.wav"));
        tensionMusic3 = Gdx.audio.newMusic(Gdx.files.internal("TensionMusic/3.wav"));
        tensionMusic4 = Gdx.audio.newMusic(Gdx.files.internal("TensionMusic/4.wav"));
        tensionMusic5 = Gdx.audio.newMusic(Gdx.files.internal("TensionMusic/5.wav"));
        currentTrack = tensionMusic1;
    }

    /**
     * This method is responsible for playing tension music based on the health level of the game character
     * The method calls getTensionMusicForHealthLevel to retrieve the appropriate tension music (a Music object) for the specified healthLevel
     * It runs through the if-statement and check whether the currentTrack is not the same as the music to play or if the currentTrack is not playing
     * If the conditions are met, it stops the current track (if it's playing), sets the currentTrack to the new music, sets the volume to 0.1f (10% volume), sets the music to loop, and then plays the new music
     * @param healthLevel is used to determine which tension music to play based on the character's health
     */
    public void playTensionMusic(int healthLevel) {
        Music trackToPlay = getTensionMusicForHealthLevel(healthLevel);

        if (currentTrack != trackToPlay || !currentTrack.isPlaying()) {
            currentTrack.stop();
            currentTrack = trackToPlay;
            currentTrack.setVolume(0.1f);
            currentTrack.setLooping(true);
            currentTrack.play();
        }
    }

    /**
     * A helper method used internally by the playTensionMusic method to select the appropriate tension music based on the health level
     * */
    private Music getTensionMusicForHealthLevel(int healthLevel) {
        switch (healthLevel) {
            case 4:
                return tensionMusic1;
            case 3:
                return tensionMusic2;
            case 2:
                return tensionMusic3;
            case 1:
                return tensionMusic4;
            default:
                return tensionMusic5;
        }
    }

    /**
     * This static method is called to stop any currently playing music or sound
     * */
    public static void stopSounds() {
        if (currentTrack != null && currentTrack.isPlaying()) {
            currentTrack.stop();
        }
    }

    /**
     * This method is used to release and dispose of the resources associated with the tension music
     * It is called to clean up and free the memory used by the music objects
     * */
    public void dispose() {
        tensionMusic1.dispose();
        tensionMusic2.dispose();
        tensionMusic3.dispose();
        tensionMusic4.dispose();
        tensionMusic5.dispose();
    }
}
