import java.util.Scanner;

public class CombatDemo {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Player player = new Player("Aric", 30, 2, 1);

        Player.Item sword = Player.Item.weapon("Iron Sword", 1);
        Player.Item potion = Player.Item.healingPotion("Healing Potion", 10);
        Player.Item holyWater = Player.Item.holyWater("Holy Water", 8);

        player.addItem(sword);
        player.addItem(potion);
        player.addItem(holyWater);
        player.equip(sword);

        System.out.println("Choose a test:");
        System.out.println("1. Normal enemy combat");
        System.out.println("2. Boss combat");
        System.out.println("3. Flee test");
        System.out.print("Choice: ");

        String choice = scanner.nextLine().trim();

        Enemy enemy;

        switch (choice) {
            case "2":
                enemy = new Enemy("The Lich", 40, 4, 3, 100, true);
                break;

            case "3":
                enemy = new Enemy("Graveyard Wolf", 18, 1, 0, 20, false);
                break;

            case "1":
            default:
                enemy = new Enemy("Graveyard Wolf", 18, 1, 0, 20, false);
                break;
        }

        Player checkpoint = player.copy();

        Combat combat = new Combat(scanner);
        CombatResult result = combat.start(player, enemy);

        System.out.println("\nCombat result: " + result);

        if (result == CombatResult.DEFEAT) {
            System.out.println("Reloading player to pre-combat checkpoint...");
            player.restoreFrom(checkpoint);

            System.out.println(player.getName() + " HP after reload: "
                    + player.getHealth() + "/" + player.getMaxHealth());
        }

        if (result == CombatResult.FLED) {
            System.out.println("Player should now return to town.");
        }

        scanner.close();
    }
}