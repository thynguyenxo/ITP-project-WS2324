<h1>Alan's Atrocious Adventures</h1>
<h4> <em> A Raybit Production </em> </h4>
Team members: Noah Plogmann & Thy Nguyen

![game_screenshot](assets/screenshots/screenshot_1.png)
![game_screenshot_terminator](assets/screenshots/screenshot_2.png)

Welcome to Alan's Atrocious Adventures, a 2D game where strategy, speed, and wit will lead you to victory. Traverse
through intricate maps, dodge dynamic foes, collect the key, and make it out of the maze alive to secure your win.

<h2>How to Run and Play the Game</h2>
Running Alan's Atrocious Adventures is straightforward:

* Navigate to the folder containing the main class.
* Execute the main class file.
* Select a skin (character) or be Alan
* ... and move with either the arrow keys or WASD.

The game is built using Java and LibGDX with a top-down view.

![game_sample](assets/screenshots/sample_game.gif)

<h2>Game Objectives</h2>
The essence of the game lies in guiding a character through an elaborate maze, filled with a variety of hurdles, to find
the key and exit the maze within 3 minutes to score points. The maze's layout is a complex intertwining of corridors and
dead-ends. Along the way, players will face a series
of challenges including traps to dodge, adversaries to elude, and an essential key that are
placed somewhere in the map to collect.

<h2>Code Structure</h2>
Alan's Atrocious Adventures is organized into five main directories, each serving a unique purpose in the game's
architecture:

* `de.tum.cit.ase.maze`: This directory contains one single file that serves as the entry point to run the game. It
  initializes the game environment and sets the stage for the adventure to begin.
* `Helpers`: This folder houses utility classes that provide support throughout the game. Functions range from texture
  extraction to map reader to character setup.
    * `MapReader`: Contains methods to parse map input into the game
    * `PlayerSkin`: An Enum that represents the different character skin sets
    * `SpriteSheetHelper`: Contains methods to import texture files and extract tiles
    * `SpriteSheetType`: An Enum that represents the different texture sheets
* `MapClasses`: Within this directory, classes are dedicated to managing various elements of the game's world. It
  includes crucial base classes for game objects, ensuring a structured and cohesive system.
    * `CameraController`: Contains essential methods for camera control
    * `CheckScreens`: Contains methods to check for screens and display corresponding screens
    * `GameObject`: The superclass for all objects created in the `Objects` folder
    * `MusicManager`: Contains methods to adjust music depending on the level of remaining hearts the player has
* `Objects`: Here, key objects used in the GameScreen are stored. All classes in this folder extend from the GameObject
  class found in the MapClasses folder. Each class is named after its function in the game.
    * `CollectableHearts`
    * `Enemy`
    * `Entry`
    * `Exit`
    * `Floor`
    * `GhostEnemy`
    * `HeartHUD`
    * `HUDPanel`
    * `Key`
    * `Player`
    * `Stairs`
    * `Trap`
    * `VoidSpace`
    * `Wall`
* `Screens`: The Screens folder contains classes responsible for generating the game's various interfaces, including the
  win screen, lose screen, menu, and pause screen, etc.. It's the backbone of the user's interaction with the game.
  * `GameLostScreen`
  * `GameScreen`
  * `GameWinScreen`
  * `MenuScreen`
  * `PauseScreen`
  * `SplashScreen`

<h2>Game Features</h2>
Alan's Atrocious Adventures goes beyond minimal requirements to offer a unique and challenging experience. We went above
and beyond to add some bonus features to the game to make it more fun for players.

1. **Collectable Hearts**: Did you lose a heart by hitting traps, slimy enemies, and the stalking ghost? Hearts are
   spawned randomly
   throughout the map for you to collect in each level.
    1. Two hearts will be spawned at a time. Each time for 5 seconds.
        * If you _were not able_ to collect them, they will be regenerated 20 seconds later. (20 seconds total)
        * If you _were able_ to collect one of them but not the second one, the second heart will be despawned within 5
          seconds before being regenerated 20 secs later. (25 seconds total)
2. **Dynamic Ghost Enemy**: Let it be the ghost from your past coming back to haunt you. It is a relentless foe that
   defies
   the law of physics and pursues you once the key is obtained. Avoid contact at all costs to preserve your points. The
   ultimate goal after collecting the key is to find the exit. Beware though, the ghost will make this no easy task for
   you!
3. **Point System**: Complete levels within 3 minutes to boost your score, adding an element of time-based
   strategy
   to the game. Points are calculated based on the completion time, remaining heart count, and enemy to map ratio. We compute the final score by multiplying these factors all together before **multiplying it by 100** to get the final
   score displayed on screen. Here is the breakdown of our formula:
    1. _Completion time_: We calculate the time it takes a player to complete each level using the formula `((180 second - TIME LAPSED) / 180)`. The goal
       is too complete each level within 3 minutes. The longer it takes, the smaller this multiplier... <em> (Min. value is 0)</em>
    2. _Heart count_: The more remaining hearts a player has, the higher the score.
    3. _Numbers of enemies on the map_: We consider a level difficult when there is a great number of enemies spawned on
       the map. The bigger the map, the harder a level is. Simply put, more enemies and larger map = more difficult =
       more points. We use the formula `ENEMY COUNT / SQRT(MAPX * MAPY) * 10` to get the ratio.
    4. _Multiply by 100_ to make the score grandiose, because why not? ;)
4. **Seamless Level Transition**: Progress to the next level with ease using the end-of-round button, keeping the
   adrenaline pumping without unnecessary interruptions.
5. **Different Skins For Player**: Tired of being Alan? No problem! The game features different characters for players
   to
   embody. Be it Alan's adventures, Jeannette's, the Clone's, or Terminator's adventures.
6. **Engaging Sound Effects and Music**: Immerse yourself in the game with custom-made music and sound effects that
   enhances the gaming
   experience. The game soundtrack is intentionally adjusted to match the game intensity when the player loses/gains a
   heart.
    1. Faster tempo when the player loses a heart
    2. Slower tempo when the player gains lives by collecting a heart on the map

<h2>Challenges</h2>
Some big challenges we faced while working on this project:
<h3>Wall tiles</h3>
* Due to the way our map is read, a dynamic wall allocation method became incredibly difficult to create (X and Y differentiation)
* Thus, with regard to the time constraints, we skipped this extra feature and instead opted for a universal texture.

<h3>Enemy</h3>
* The enemy class was likely the greatest challenge. In total, there were about 2 - 3 versions before arriving at our current iteration.
* Our first hurdle was effectively separating each enemy to have its own "brain", which we solved with the use of an Array.
* Following this, the movement mechanics and path finding were next, challenging us to come up with a way of allowing the enemies to randomly select a <em> possible </em> path.
  * This method is rather large, but ended up functioning rather well. Surely there are more effective ways, but we are happy with the current state.
* Quite in contrast, the ghost was very straightforward to implement, which may even seem contradictory. This is due to its rather simple pathfinding, which, due to any ghosts capabilities, does not follow the rules of physical interaction.

<h2>What We Learned</h2>
Through this project work, we got to improve our programming and Java skills as well as gaining skills and
knowledge that go beyond the technicality. Here are a couple of bullet points highlighting them:

1. Teamwork and communication
2. Collaboration and workload division
3. Problem-solving skill and ability to exercise our creativity
4. Project management
5. QA and testing
6. Learning from each other
7. Celebrating our wins

<h3>Teamwork and Communication</h3>
Effective communication is the foundation of successful team project. We learned to communicate effectively with each
other, especially when faced with roadblocks. We kept each other informed about the tasks we were working on to prevent
double work. We mainly utilized Discord for communication and regularly met-up on Fridays during tutorial
session to tackle more taxing issues. When one of us encountered code-related problems, we promply communicated them so that the other person can review and provide the support.

<h3>Collaboration and Workload Division</h3>
We found that dividing tasks based on team members' strengths and expertise was crucial for productivity.

<h3>Problem-solving Skill</h3>
Through problem-solving and creative thinking, we learned to adapt to unexpected obstacles. We were able to utilize our
ability to find
"creative" shortcuts and solutions (i.e. wall tile implementation) and embrace new approaches over time. In addition to
that, we were given the opportunity to "merge" our passion for music and university project work through the composition
of soundtracks
and sound effect.

<h3>Project Management</h3>
Managing project timelines and milestones was another key aspect of our collaboration. We learned how to set realistic
deadlines and prioritize tasks. We diligently followed the game requirement checklist to ensure that all essential
requirements are satisfied prior to working on the bonus features.

<h3>QA and Testing</h3>
Maintaining code readability is a key factor to ensure that the other person can read and understand the code. We allocated time
and effort to test the game to ensure minimal amount of bugs (no bug has been identified at the time of writing this
README doc). Additionally, we enlisted our friends to playtest the game and incoporate their feedback to add features that streamline a good
user experience. Cross testing each others work also ensured we understood our game inside and out.

<h3>Learning From Each Other</h3>
Each team member brought a unique set of skills and experiences to the project. We embraced the opportunity to learn
from one another, whether it was programming, communication skills, creative thinking, or other areas of expertise etc.

<h3>Celebrate the Wins</h3>
As a team, we celebrated our wins no matter what. Be it fixing a bug, resolving an issue that spanned several days, or
simply reaching the end of the project. Recognizing our weekly progress and acknowledging each other's contributions help
increase motivation and our pride in the final result.

<h2>Credits</h2>
This game would not be able to completed without the help of the following:

* [Kenney](https://kenney.nl/) for awesome 2D textures
* [Libgdx file handle.. reading a single line - Stack Overflow](https://stackoverflow.com/questions/37281063/libgdx-file-handle-reading-a-single-line)
* [Positioning partials of character sprite animations - Game Development Stack Exchange](https://gamedev.stackexchange.com/questions/113359/positioning-partials-of-character-sprite-animations)
* [Enemy object doesn't move LibGDX - Stack Overflow](https://stackoverflow.com/questions/28737361/enemy-object-doesnt-move-libgdx)
* [Camera Bounds](https://gamedev.stackexchange.com/questions/74926/libgdx-keep-camera-within-bounds-of-tiledmap), used for keeping the camera within the maps limits.
* [Camera Smooth Follow](https://stackoverflow.com/questions/13227994/how-to-make-a-smooth-camera-follow-algorithm), for the interpolation method used for the camera.
* [GDX-NativeFileChooser](https://github.com/spookygames/gdx-nativefilechooser), for the functional implementation.
* Patrick Bassner and Michael Dyer for the tips and tricks on Discord.
* [AHNO](https://ahno.xyz) for the incredible custom SFX and Soundtracks :)

... and us, for dedicatedly putting in the work :) 