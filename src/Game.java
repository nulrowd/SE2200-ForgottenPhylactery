import java.io.IOException;
import java.util.Scanner;
import java.util.Random;

//Main game object; controls game loop, input, ui, quests, etc.
public class Game {
    //Create scanner object to take in input
    private final Scanner scanner;
    //Create UI object that will be used to determine the screens displayed in the game and refresh screen
    private final UI ui;
    //Create Room object that will be used to determine current room.
    private final Room room;
    //Maintains the game state
    private GameState gameState;

    private Player player;
    private GameState loadReturnState = GameState.menu;
    private final Combat combat;
    private Quest questOne;
    private Quest questTwo;

    // One villager reward can be claimed after a successful encounter.
    private boolean villageRewardPending;
    private final Random rewardRandom = new Random();

    private boolean malacharDefeated = false;
    private String endingText = "";
    private final Story story;

    //Variable to end the game loop
    private boolean running = true;

    //Constructor for game object
    public Game(Scanner scanner, UI ui, Room room) {
        this.scanner = scanner;
        this.ui = ui;
        this.room = room;
        this.gameState = GameState.title;
        this.combat = new Combat(scanner);
        this.story = new Story(scanner, ui);
    }

    //Launches the game and contains main game loop
    public void start() {
        //ui.refreshUI("load");

        while (running) {
            //each loop iteration performs different functions based on the current state of the game

            switch (gameState) {
                case title:
                    loadTitle();
                    break;
                case menu:
                    loadMainMenu();
                    break;
                case load:
                    loadGame();
                    break;
                case play:
                    playGame();
                    break;
                case save:
                    saveGame();
                    break;
                case ending:
                    displayEnding();
                    break;
                case exit:
                    exitGame();
                    break;
            }
        }

        //ui.refreshUI("exit");
    }

    private void  loadTitle() {
        ui.refreshUI("title");
        confirmScreen();
        gameState = GameState.menu;
    }
    private void loadMainMenu() {
        ui.refreshUI("menu");
        String optionSelected = gameMenu();

        switch (optionSelected) {
            case "1":
                newGame();
                break;
            case "2":
                loadReturnState = GameState.menu;
                gameState = GameState.load;
                break;
            case "3":
                gameState = GameState.exit;
                break;
            default:
                break;
        }
    }

    private void loadGame() {
        // Original placeholder implementation (retained for reference).
        /*
        ui.refreshUI("load");
        confirmScreen();
        gameState = GameState.load;
        */

        try {
            SaveGame.Data data = SaveGame.load();
            player = data.player();
            questOne = data.questOne();
            questTwo = data.questTwo();
            room.currentRoom = data.room();
            malacharDefeated = data.malacharDefeated();
            villageRewardPending = data.villageRewardPending();
            endingText = "";
            gameState = GameState.play;
            showMessage("Game loaded.");
        } catch (IOException e) {
            gameState = loadReturnState;
            showMessage("Unable to load game: " + e.getMessage());
        }
    }

    private void saveGame() {
        // Original placeholder implementation (retained for reference).
        /*
        ui.refreshUI("save");
        confirmScreen();
        gameState = GameState.play;
        */

        try {
            SaveGame.save(new SaveGame.Data(player, questOne, questTwo,
                    room.currentRoom, malacharDefeated, villageRewardPending));
            showMessage("Game saved to " + SaveGame.path());
        } catch (IOException e) {
            showMessage("Unable to save game: " + e.getMessage());
        }
        gameState = GameState.play;
    }

    private void exitGame() {
        ui.refreshUI("exit");
        confirmScreen();
        gameState = GameState.exit;
        running = false;
    }

    private void playGame() {
        //**Under the assumption that merging with character creation will come later
        //**A starting room will be directly loaded into play the session. -Hunter

        if ("town".equals(room.currentRoom) && villageRewardPending) {
            giveVillageReward();
        }

        String[] printList =
                room.loadRoom(room.currentRoom);

        ui.refreshUI("play", printList);

        String input =
                gameMenu().trim().toUpperCase();

        switch (input) {

            case "I":
                displayInventory();
                break;

            case "J":
                displayQuestJournal();
                break;

            case "S":
                gameState = GameState.save;
                break;

            case "L":
                loadReturnState = GameState.play;
                gameState = GameState.load;
                break;

            case "Q":
                gameState = GameState.menu;
                break;

            default:

                String action =
                        room.getSelectedOption(input);

                handleRoomAction(action);

                break;
        }
    }

    //Input method to take in user input value
    private String gameMenu() {
        String input = scanner.nextLine();
        return input;
    }

    //Input method to get confirmation from the player
    private void confirmScreen() {

        while (true) {

            String input = scanner.nextLine();

            if (input.isEmpty()) {
                return;
            }

            System.out.println(
                    "Please press ENTER to continue."
            );
        }
    }

    private void newGame() {

        System.out.println("Enter your character's name:");

        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            name = "Adventurer";
        }

        // Initialize the player.
        CharacterClass selected = chooseCharacterClass();
        player = new Player(name, selected);

        selected.applyStartingKit(player);

        // Initialize both quests.
        questOne = QuestContent.createQuestOne();
        questTwo = QuestContent.createQuestTwo();

        // Reset game progress.
        room.currentRoom = "town";
        malacharDefeated = false;
        villageRewardPending = false;
        endingText = "";

        // Display the introductory story.
        story.play(
                "PROLOGUE",
                StoryContent.prologue()
        );

        // Begin normal gameplay.
        gameState = GameState.play;
    }

    private CharacterClass chooseCharacterClass() {
        while (true) {
            System.out.println("Choose your class:");
            System.out.println("1. Warrior (65 HP, 3 attack, 2 defense)");
            System.out.println("2. Rogue (45 HP, 4 attack, 6 defense)");
            System.out.println("3. Wizard (30 HP, 9 attack, 1 defense)");
            System.out.println("Stats shown before equipment. Each class has a unique battle ability.");
            switch (scanner.nextLine().trim()) {
                case "1": return CharacterClass.WARRIOR;
                case "2": return CharacterClass.ROGUE;
                case "3": return CharacterClass.WIZARD;
                default: System.out.println("Invalid class selection.");
            }
        }
    }

    private void handleRoomAction(String action) {

        if (action == null) {
            showMessage("Invalid selection.");
            return;
        }

        switch (action) {

            case "speakKnight":
                speakToKnight();
                break;

            case "rest":
                player.heal(player.getMaxHealth());
                showMessage("Your health has been restored.");
                break;

            case "fightSkeleton":
                fightSkeleton();
                break;

            case "crypt":

                if (player.hasItem(QuestContent.CRYPT_KEY)) {
                    room.currentRoom = "crypt";
                } else {
                    showMessage("The crypt is locked.");
                }

                break;

            case "cryptRiddle":
                solveCryptRiddle();
                break;

            case "cryptChamber":

                if (player.hasItem(QuestContent.RITUAL_SCROLL)) {
                    room.currentRoom = "cryptChamber";
                } else {
                    showMessage("The magical door is sealed.");
                }

                break;

            case "fightGuardian":
                fightGuardian();
                break;

            case "fortress":

                if (!questOne.isComplete()) {

                    showMessage(
                            "You must complete the first quest."
                    );

                    break;
                }

                if (!questTwo.isStarted()) {

                    story.play(
                            "QUEST II",
                            StoryContent.questTwoIntro()
                    );

                    questTwo.start();

                    questTwo.advanceObjective();
                }

                room.currentRoom = "fortress";

                break;

            case "wardPuzzle":
                solveWardPuzzle();
                break;

            case "throneRoom":

                if (questTwo.getCurrentObjectiveIndex() >= 2) {
                    room.currentRoom = "throneRoom";
                } else {
                    showMessage("The wards are still active.");
                }

                break;

            case "fightMalachar":
                fightMalachar();
                break;

            case "phylactery":

                if (malacharDefeated) {
                    room.currentRoom = "phylactery";
                } else {
                    showMessage("Malachar blocks your path.");
                }

                break;

            case "destroyPhylactery":
                finishGame("destroy");
                break;

            case "claimPhylactery":
                finishGame("claim");
                break;

            case "leavePhylactery":
                finishGame("leave");
                break;

            case "town":
            case "inn":
            case "forest":
            case "wardChamber":
                room.currentRoom = action;
                break;
            default:
                showMessage("Invalid action.");
                break;
        }
    }

    // Grant one random consumable, then lock rewards until another victory.
    private void giveVillageReward() {
        Player.Item reward = switch (rewardRandom.nextInt(3)) {
            case 0 -> Player.Item.healingPotion("Healing Potion", 15);
            case 1 -> Player.Item.strengthPotion("Strength Potion", 3);
            default -> Player.Item.holyWater("Holy Water", 8);
        };
        player.addItem(reward);
        villageRewardPending = false;
        showMessage("The villagers thank you for your courage!\n"
                + "You received: " + reward.getName() + ".");
    }

    private void showMessage(String message) {

        System.out.println();
        System.out.println(message);
        System.out.println("Press ENTER to continue.");

        confirmScreen();
    }

    private void speakToKnight() {

        if (questOne.isStarted()) {

            showMessage(
                    "The knight says: "
                            + questOne.getCurrentObjective()
            );

            return;
        }

        story.play(
                "QUEST I",
                StoryContent.questOneIntro(player.getName())
        );

        questOne.start();

        showMessage(
                "Quest started: " + questOne.getName()
        );
    }

    private void fightSkeleton() {

        if (!questOne.isStarted()) {
            showMessage("Speak to the knight at the inn first.");
            return;
        }

        if (questOne.getCurrentObjectiveIndex() != 0) {
            showMessage("The forest guardian is already defeated.");
            return;
        }

        CombatResult result = runEncounter(
                QuestContent.createSkeleton()
        );

        if (result == CombatResult.VICTORY) {

            player.addItem(
                    Player.Item.questItem(QuestContent.CRYPT_KEY)
            );

            questOne.advanceObjective();

            showMessage(
                    "You discover a Crypt Key among the bones."
            );
        }
    }

    private CombatResult runEncounter(Enemy enemy) {

        Player checkpoint = player.copy();

        CombatResult result = combat.start(player, enemy);

        switch (result) {

            case DEFEAT:

                player.restoreFrom(checkpoint);

                room.currentRoom = "inn";

                showMessage(
                        "You were defeated and returned to the inn."
                );

                break;

            case FLED:

                room.currentRoom = "town";

                showMessage("You escaped from combat.");

                break;

            case VICTORY:
                villageRewardPending = true;
                break;
        }

        return result;
    }

    private void solveCryptRiddle() {

        if (questOne.getCurrentObjectiveIndex() != 1) {
            showMessage("There is nothing more to discover here.");
            return;
        }

        System.out.println(
                "An inscription appears on the sealed door."
        );

        System.out.println(
                "I have no flesh, yet I can be broken."
        );

        System.out.println(
                "I have no voice, yet I can be spoken."
        );

        System.out.println(
                "I bind the living without chains."
        );

        System.out.println("What am I?");

        System.out.println("1. A sword");
        System.out.println("2. An oath");
        System.out.println("3. A shadow");
        System.out.println("4. A spirit");

        String answer = scanner.nextLine().trim();

        if (answer.equals(QuestContent.RIDDLE_ANSWER)) {
            villageRewardPending = true;
            player.addExperience(35);

            player.addItem(
                    Player.Item.questItem(
                            QuestContent.RITUAL_SCROLL
                    )
            );

            questOne.advanceObjective();

            showMessage(
                    "The door opens. You recover the "
                            + "Scroll of Severance."
            );

        } else {

            player.takeDamage(5);

            if (!player.isAlive()) {

                player.heal(player.getMaxHealth());
                room.currentRoom = "inn";

                showMessage(
                        "The ward overwhelms you. "
                                + "You awaken at the inn."
                );

            } else {
                showMessage("Incorrect. You suffer 5 damage.");
            }
        }
    }

    private void fightGuardian() {

        if (questOne.getCurrentObjectiveIndex() != 2) {

            showMessage(
                    "The guardian has already been defeated."
            );

            return;
        }

        CombatResult result = runEncounter(
                QuestContent.createCryptGuardian()
        );

        if (result == CombatResult.VICTORY) {

            Player.Item blade = Player.Item.weapon(
                    QuestContent.SOULBREAKER_BLADE,
                    5
            );

            player.addItem(blade);
            player.equip(blade);

            questOne.advanceObjective();

            player.heal(player.getMaxHealth());

            story.play(
                    "QUEST I - EPILOGUE",
                    StoryContent.questOneComplete()
            );

            room.currentRoom = "town";

            showMessage(
                    "Quest complete: " + questOne.getName()
                            + "\nYou obtained the Soulbreaker Blade!"
                            + "\nThe path to the fortress is open."
            );
        }
    }

    private void solveWardPuzzle() {

        if (questTwo.getCurrentObjectiveIndex() != 1) {
            showMessage("The wards are already deactivated.");
            return;
        }

        System.out.println(
                "You examine the Scroll of Severance."
        );

        System.out.println(
                "First the vessel, then the spirit,"
        );

        System.out.println(
                "and finally the blood that binds them."
        );

        System.out.println("1. Ward of Blood");
        System.out.println("2. Ward of Bone");
        System.out.println("3. Ward of Soul");

        System.out.print("Enter the three-digit sequence: ");

        String answer = scanner.nextLine().trim();

        if (answer.equals(QuestContent.WARD_ANSWER)) {
            villageRewardPending = true;
            player.addExperience(50);

            questTwo.advanceObjective();

            showMessage(
                    "The magical wards fade. "
                            + "The throne room is now accessible."
            );

        } else {

            player.takeDamage(5);

            if (!player.isAlive()) {

                player.heal(player.getMaxHealth());
                room.currentRoom = "inn";

                showMessage("You awaken at the inn.");

            } else {
                showMessage("The wards strike you for 5 damage.");
            }
        }
    }

    private void fightMalachar() {

        if (malacharDefeated) {

            showMessage(
                    "Malachar has already fallen."
            );

            return;
        }

        if (questTwo.getCurrentObjectiveIndex() != 2) {

            showMessage(
                    "The magical wards must be broken."
            );

            return;
        }

        // Display the final boss introduction.
        story.play(
                "THE FINAL BATTLE",
                StoryContent.finalBattleIntro()
        );

        CombatResult result = runEncounter(
                QuestContent.createMalachar()
        );

        if (result == CombatResult.VICTORY) {

            malacharDefeated = true;

            story.play(
                    "THE LAST REMNANT",
                    StoryContent.phylacteryDiscovery()
            );

            room.currentRoom = "phylactery";
        }
    }

    private void finishGame(String choice) {
        if (!malacharDefeated) {
            showMessage("Malachar must first be defeated.");
            return;
        }

        switch (choice) {

            case "destroy":

                if (!player.hasItem(
                        QuestContent.SOULBREAKER_BLADE)) {

                    showMessage(
                            "You need the Soulbreaker Blade."
                    );

                    return;
                }

                questTwo.advanceObjective();

                endingText =
                        "TRUE VICTORY\n"
                                + "You strike the phylactery with the "
                                + "Soulbreaker Blade.\n"
                                + "The crystal shatters, releasing "
                                + "Malachar's soul.\n"
                                + "Peace returns to Hollowmere.";

                break;

            case "claim":

                endingText =
                        "THE NEW LICH\n"
                                + "You reach for the phylactery.\n"
                                + "Dark magic consumes your soul.\n"
                                + "Malachar has fallen, but a new "
                                + "lich has risen.";

                break;

            case "leave":

                endingText =
                        "THE FALSE VICTORY\n"
                                + "You leave the fortress victorious.\n"
                                + "But deep within the phylactery, "
                                + "Malachar's soul remains.\n"
                                + "He will return.";

                break;

            default:
                return;
        }

        gameState = GameState.ending;
    }

    private void displayEnding() {

        String[] endingLines = endingText.split("\n");

        ui.refreshUI("play", endingLines);

        System.out.println("Press ENTER to return to the menu.");

        confirmScreen();

        gameState = GameState.menu;
    }

    private void displayInventory() {

        System.out.println("==============================");
        System.out.println("CHARACTER STATUS");
        System.out.println("==============================");

        System.out.println("Name: " + player.getName());
        System.out.println("Class: " + player.getCharacterClass());
        System.out.println("Ability: " + player.getCharacterClass().ability + " (once per battle)");
        System.out.println("XP to next level: " + (player.getLevel() == Player.MAX_LEVEL ? "MAX" : player.getXpToNextLevel()));

        System.out.println(
                "Health: " + player.getHealth()
                        + "/" + player.getMaxHealth()
        );

        System.out.println("Level: " + player.getLevel());

        System.out.println(
                "Experience: " + player.getExperience()
        );

        System.out.println(
                "Attack Bonus: " + player.getAttackBonus()
        );

        System.out.println(
                "Defense Bonus: " + player.getDefenseBonus()
        );

        System.out.println("\nINVENTORY");

        for (Player.Item item : player.getInventory()) {

            System.out.println(
                    "- " + item.getName()
                            + " (" + item.getType() + ")"
            );
        }

        confirmScreen();
    }

    private void displayQuestJournal() {

        System.out.println("==============================");
        System.out.println("QUEST JOURNAL");
        System.out.println("==============================");

        if (questOne.isStarted()) {
            questOne.displayProgress();
        } else {
            System.out.println("No active quests.");
        }

        if (questTwo.isStarted()) {

            System.out.println();

            questTwo.displayProgress();
        }

        System.out.println("\nPress ENTER to continue.");

        confirmScreen();
    }
}
