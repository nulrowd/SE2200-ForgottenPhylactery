import java.util.Scanner;
import java.lang.String;
public class Main {
    static void main(String[] args) {
        //Create new Scanner object for user input
        Scanner scanner = new Scanner(System.in);

        //Create new UI object
        UI ui = new UI();

        //Create new Room object
        Room room = new Room();

        //Create new Game object to be used as the main game loop and logic
        Game game = new Game(scanner, ui, room);

        //Start the game object
        game.start();

        //Close out scanner object as the game is closing1
        scanner.close();
    }
}
