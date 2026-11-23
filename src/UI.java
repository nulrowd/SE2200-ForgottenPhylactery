import java.io.IOException;

public class UI {
    //Build the lines that populate the screen
    private String mainUI = "";
    private final String lineSeparator = "**************************************************";
    private Room room;

    /*
    mainUI = lineSeparator;
    mainUI = mainUI + createLine("WELCOME TO FORGOTTEN PHYLACTERY");
    mainUI = mainUI + lineSeparator;
     */

    public void refreshUI(String screenType) {
        //clear the screen
        System.out.println("\033[H\033[2J");
        System.out.flush();

        switch (screenType) {
            case "menu":
                menuScreen();
                break;
            case "loading":
                loadScreen();
                break;
            case "loadGame":
                loadGameScreen();
                break;
            case "title":
                titleScreen();
                break;
            case "saveGame":
                saveGameScreen();
                break;
            case "exit":
                exitScreen();
                break;
        }
    }
    //Below is an overloaded version of refreshUI for the play screen
    public void refreshUI(String screenType, String[] linesToPlay) {
        //clear the screen
        System.out.println("\033[H\033[2J");
        System.out.flush();

        switch (screenType) {
            case "play":
                playScreen(linesToPlay);
                break;
        }
    }

    private void loadScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("Now loading...,", 0));
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("PRESS [ENTER] TO CONTINUE", 0));
    }

    private void saveGameScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("Game saved...", 0));
        System.out.println(createLine("PRESS [ENTER] TO CONTINUE", 0));
    }

    private void loadGameScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("Game loaded...", 0));
        System.out.println(createLine("PRESS [ENTER] TO CONTINUE", 0));
    }

    private void exitScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("The battle waits for another day...", 0));
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("PRESS [ENTER] TO EXIT", 0));

    }

    /*private void playScreen() {
        System.out.println(lineSeparator);
        System.out.println(createLine("Game Screen Placeholder", 0));
        System.out.println(lineSeparator);
    }*/

    private void playScreen(String[] linesToPrint) {
        System.out.println(lineSeparator);
        for (int i = 0; i < linesToPrint.length; i++) {
            if (linesToPrint[i] != null) {
                //Do nothing.
                if (linesToPrint[i].equals("lineSeparator")) {
                    System.out.println(lineSeparator);
                } else {
                    System.out.println(createLine(linesToPrint[i], 0));
                }
            }
        }
        //System.out.println(createLine("Game Screen Placeholder", 0));
        System.out.println(lineSeparator);
    }

    private void titleScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("The Forgotten Phylactery", 0));
        System.out.println(createLine("A Text-Based Adventure", 0));
        System.out.println(createLine("Intro to Software Engineering - SE2200", 0));
        System.out.println(createLine("By:", 0));
        System.out.println(createLine("Hunter Bundy", 0));
        System.out.println(createLine("Kelly Izzard", 0));
        System.out.println(createLine("Gavin Sullivan", 0));
        System.out.println(createLine("Jonathan Worlund", 0));
        System.out.println(lineSeparator);
        System.out.println(createLine("Press [ENTER] to continue...", 0));
        System.out.println(lineSeparator);
    }

    private void menuScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("The Forgotten Phylactery", 0));
        System.out.println(createLine("A Text-Based Adventure", 0));
        System.out.println(createLine("----------", 0));
        System.out.println(createLine("Choose an option:", 0));
        System.out.println(createLine("1: New Game", 0));
        System.out.println(createLine("2: Load Game", 0));
        System.out.println(createLine("3: Exit", 0));
        System.out.println(createLine("----------", 0));
        System.out.println(lineSeparator);
        System.out.println(createLine("Press [ENTER] to continue...", 0));
        System.out.println(lineSeparator);
    }


    private String createLine(String text, int justification) {
        String outLine = "";
        String charBuffer = "";
        int sWidth = 50;
        if (text.length() % 2 == 1) { charBuffer = " "; }
        String inputLine = text + charBuffer;

        if (justification == 1) {
            //left justification
            outLine = inputLine;
            for (int i = 0; i < sWidth - inputLine.length(); i++) {
                outLine = outLine + " ";
            }
        } else if (justification == 2) {
            //right justification
            for (int i = 0; i < sWidth - inputLine.length(); i++) {
                outLine = outLine + " ";
            }
            outLine = outLine + inputLine;
        } else {
            //center justification
            int headerFooter = (sWidth - inputLine.length()) / 2;
            for (int i = 0; i < headerFooter; i++) {
                outLine = outLine + " ";
            }
            outLine = outLine + inputLine;
            for (int i = 0; i < headerFooter; i++) {
                outLine = outLine + " ";
            }
        }
        return outLine;
    }
}
