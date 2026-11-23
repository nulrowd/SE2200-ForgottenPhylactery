public class Room {
    public String[] roomOptions = new String[16];
    public String currentRoom = "town"; //town is set to default.

    public String[] loadRoom(String roomName) {
        String[] roomString = new String[32];
        String boilerPlate = "So, what do you do Name?";
        String lineSeparator = "lineSeparator";
        switch (roomName) {
            case "town":
                roomString[0] = "This is the town.";
                roomString[1] = " ";
                roomString[2] = boilerPlate;
                roomString[3] = "1. Go to the Inn.";
                roomString[4] = "2. Explore the forest.";
                roomOptions[0] = "inn";
                roomOptions[1] = "forest";
                break;
            case "inn":
                roomString[0] = "This is the Inn.";
                roomString[1] = " ";
                roomString[2] = boilerPlate;
                roomString[3] = "1. Go to the town.";
                roomOptions[0] = "town";
                break;
            case "forest":
                roomString[0] = "This is the Forest.";
                roomString[1] = " ";
                roomString[2] = boilerPlate;
                roomString[4] = "1. Go to the town.";
                roomOptions[0] = "town";
                break;
            default:
                break;
        }
        roomString[31] = "[I = Inventory/Status, L = Load, S = Save]";
        return roomString;
    }

    public String roomUpdate(String newRoom) {
        for (int i = 1; i < roomOptions.length+1; i++){
            if (newRoom.equals(Integer.toString(i)) && roomOptions[i-1] != null){
                currentRoom = roomOptions[i-1];
            }
        }
        return currentRoom;
    }
}
