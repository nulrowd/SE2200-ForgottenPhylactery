import java.util.Scanner;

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

    //Variable to end the game loop
    private boolean running = true;

    //Constructor for game object
    public Game(Scanner scanner, UI ui, Room room) {
        this.scanner = scanner;
        this.ui = ui;
        this.room = room;
        this.gameState = GameState.title;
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
        gameState = GameState.title;
        gameState = GameState.menu;
    }
    private void loadMainMenu() {
        ui.refreshUI("menu");
        String optionSelected = gameMenu();

        switch (optionSelected) {
            case "1":
                gameState = GameState.play;
                break;
            case "2":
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
        ui.refreshUI("load");
        confirmScreen();
        gameState = GameState.load;
    }

    private void saveGame() {
        ui.refreshUI("save");
        confirmScreen();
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
        String[] printList = new String[32];
        printList = room.loadRoom(room.currentRoom);
        ui.refreshUI("play", printList);
        room.roomUpdate(gameMenu());
    }

    //Input method to take in user input value
    private String gameMenu() {
        String input = scanner.nextLine();
        return input;
    }

    //Input method to get confirmation from the player
    private void confirmScreen() {
        String input = scanner.nextLine();
    }
}
