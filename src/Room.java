import java.util.Arrays;

public class Room {
    public String[] roomOptions = new String[16];
    public String currentRoom = "town"; //town is set to default.

    public String[] loadRoom(String roomName) {
        String boilerPlate = "So, what do you do Name?";
        Arrays.fill(roomOptions, null);
        String[] roomString = new String[32];

        switch (roomName) {
            case "town":

                roomString[0] = "HOLLOWMERE";
                roomString[1] = "An eerie silence fills the streets.";
                roomString[2] = "What would you like to do?";

                roomString[3] = "1. Visit the Inn.";
                roomString[4] = "2. Explore the haunted forest.";
                roomString[5] = "3. Travel to the fortress.";

                roomOptions[0] = "inn";
                roomOptions[1] = "forest";
                roomOptions[2] = "fortress";

                break;

            case "inn":

                roomString[0] = "THE HOLLOWMERE INN";
                roomString[1] = "An injured knight sits by the fire.";
                roomString[2] = "He appears troubled.";

                roomString[3] = "1. Return to town.";
                roomString[4] = "2. Speak to the knight.";
                roomString[5] = "3. Rest and recover health.";

                roomOptions[0] = "town";
                roomOptions[1] = "speakKnight";
                roomOptions[2] = "rest";

                break;

            case "forest":

                roomString[0] = "THE HAUNTED FOREST";
                roomString[1] = "Dark trees surround you.";
                roomString[2] = "Bones lie scattered along the path.";

                roomString[3] = "1. Return to town.";
                roomString[4] = "2. Investigate the forest.";
                roomString[5] = "3. Enter the forgotten crypt.";

                roomOptions[0] = "town";
                roomOptions[1] = "fightSkeleton";
                roomOptions[2] = "crypt";

                break;
            case "crypt":
                roomString[0] = "The Forgotten Crypt.";
                roomString[1] = "Ancient runes cover a sealed door.";

                roomString[3] = "1. Return to the forest.";
                roomString[4] = "2. Examine the ancient runes.";
                roomString[5] = "3. Enter the guardian's chamber.";

                roomOptions[0] = "forest";
                roomOptions[1] = "cryptRiddle";
                roomOptions[2] = "cryptChamber";
                break;
            case "cryptChamber":
                roomString[0] = "The Guardian's Chamber.";
                roomString[1] = "An ancient knight guards a blade.";

                roomString[3] = "1. Return to the crypt.";
                roomString[4] = "2. Challenge the Crypt Guardian.";

                roomOptions[0] = "crypt";
                roomOptions[1] = "fightGuardian";
                break;
            case "fortress":

                roomString[0] = "The Fortress of the Deathless";
                roomString[1] = "The gates stand open before you.";

                roomString[3] = "1. Return to town.";
                roomString[4] = "2. Enter the chamber of wards.";

                roomOptions[0] = "town";
                roomOptions[1] = "wardChamber";

                break;

            case "wardChamber":

                roomString[0] = "Three magical wards glow before you.";
                roomString[1] = "Their power seals the throne room.";

                roomString[3] = "1. Return to the entrance.";
                roomString[4] = "2. Deactivate the wards.";
                roomString[5] = "3. Enter the throne room.";

                roomOptions[0] = "fortress";
                roomOptions[1] = "wardPuzzle";
                roomOptions[2] = "throneRoom";

                break;

            case "throneRoom":

                roomString[0] = "Malachar rises from his throne.";
                roomString[1] = "Your soul shall belong to me!";

                roomString[3] = "1. Return to the ward chamber.";
                roomString[4] = "2. Confront Malachar.";
                roomString[5] = "3. Approach the phylactery.";

                roomOptions[0] = "wardChamber";
                roomOptions[1] = "fightMalachar";
                roomOptions[2] = "phylactery";

                break;

            case "phylactery":

                roomString[0] = "The Forgotten Phylactery";
                roomString[1] = "A dark crystal pulses with power.";

                roomString[3] = "1. Destroy the phylactery.";
                roomString[4] = "2. Claim its power.";
                roomString[5] = "3. Leave it untouched.";

                roomOptions[0] = "destroyPhylactery";
                roomOptions[1] = "claimPhylactery";
                roomOptions[2] = "leavePhylactery";

                break;
            default:
                break;
        }
        roomString[31] = "[I = Inventory/Status, J = Quest Journal, L = Load, S = Save, Q = Main Menu]";
        return roomString;
    }

    public String roomUpdate(String selection) {
        try {
            int index = Integer.parseInt(selection.trim()) - 1;

            if (index >= 0 && index < roomOptions.length && roomOptions[index] != null) {
                currentRoom = roomOptions[index];
            } else {
                System.out.println("Invalid room selection.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please select a valid option.");
        }

        return currentRoom;
    }

    public String getSelectedOption(String input) {

        try {

            int index = Integer.parseInt(input.trim()) - 1;

            if (index >= 0
                    && index < roomOptions.length
                    && roomOptions[index] != null) {

                return roomOptions[index];
            }

        } catch (NumberFormatException e) {
            return null;
        }

        return null;
    }
}
