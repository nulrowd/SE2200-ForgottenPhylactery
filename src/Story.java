
import java.util.Scanner;

public class Story {

    private final Scanner scanner;
    private final UI ui;

    public Story(Scanner scanner, UI ui) {
        this.scanner = scanner;
        this.ui = ui;
    }

    public void play(String title, String[][] pages) {

        for (int i = 0; i < pages.length; i++) {

            String pageTitle = title
                    + " (" + (i + 1)
                    + "/" + pages.length + ")";

            ui.storyScreen(pageTitle, pages[i]);

            waitForEnter();
        }
    }

    private void waitForEnter() {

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
}
