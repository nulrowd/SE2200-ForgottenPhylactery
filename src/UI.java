public class UI {
    //Build the lines that populate the screen
    private final String lineSeparator = "**************************************************";
    private Room room;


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
            case "load":
                loadGameScreen();
                break;
            case "title":
                titleScreen();
                break;
            case "save":
                saveGameScreen();
                break;
            case "exit":
                exitScreen();
                break;
            default:
                System.out.println("Unknown screen type "  + screenType);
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
        System.out.println(createLine("Now loading...,", 1));
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("PRESS [ENTER] TO CONTINUE", 1));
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
        System.out.println(createLine("Game saved...", 1));
        System.out.println(createLine("PRESS [ENTER] TO CONTINUE", 1));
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
        System.out.println(createLine("Game loaded...", 1));
        System.out.println(createLine("PRESS [ENTER] TO CONTINUE", 1));
    }

    private void exitScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("The battle waits for another day...", 1));
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("PRESS [ENTER] TO EXIT", 1));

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
                    System.out.println(createLine(linesToPrint[i], 1));
                }
            }
        }
        //System.out.println(createLine("Game Screen Placeholder", 0));
        System.out.println(lineSeparator);
    }

    private void titleScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("The Forgotten Phylactery", 1));
        System.out.println(createLine("A Text-Based Adventure", 1));
        System.out.println(createLine("Intro to Software Engineering - SE2200", 1));
        System.out.println(createLine("By:", 1));
        System.out.println(createLine("Hunter Bundy", 1));
        System.out.println(createLine("Kelly Izzard", 1));
        System.out.println(createLine("Gavin Sullivan", 1));
        System.out.println(createLine("Jonathan Worlund", 1));
        System.out.println(lineSeparator);
        System.out.println(createLine("Press [ENTER] to continue...", 1));
        System.out.println(lineSeparator);
    }

    private void menuScreen() {
        System.out.println(lineSeparator);
        System.out.println(lineSeparator);
        System.out.println(createLine("The Forgotten Phylactery", 1));
        System.out.println(createLine("A Text-Based Adventure", 1));
        System.out.println(createLine("----------", 1));
        System.out.println(createLine("Choose an option:", 1));
        System.out.println(createLine("1: New Game", 1));
        System.out.println(createLine("2: Load Game", 1));
        System.out.println(createLine("3: Exit", 1));
        System.out.println(createLine("----------", 1));
        System.out.println(lineSeparator);
        System.out.println(createLine("Press [ENTER] to continue...", 1));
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


    public void storyScreen(String title, String[] lines) {

        String[] screen = new String[lines.length + 5];

        screen[0] = title;
        screen[1] = "lineSeparator";

        for (int i = 0; i < lines.length; i++) {
            screen[i + 2] = lines[i];
        }

        screen[screen.length - 3] = " ";
        screen[screen.length - 2] = "lineSeparator";
        screen[screen.length - 1] =
                "PRESS [ENTER] TO CONTINUE";

        refreshUI("play", screen);
    }

}
