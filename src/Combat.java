import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Combat {
    private final Scanner scanner;
    private final Random random;

    public Combat(Scanner scanner) {
        this(scanner, new Random());
    }

    public Combat(Scanner scanner, Random random) {
        this.scanner = scanner;
        this.random = random;
    }

    public CombatResult start(Player player, Enemy enemy) {
        System.out.println("\nA " + enemy.getName() + " appears!");

        while (player.isAlive() && enemy.isAlive()) {
            displayStatus(player, enemy);

            boolean fled = playerTurn(player, enemy);

            if (fled) {
                return CombatResult.FLED;
            }

            if (!enemy.isAlive()) {
                player.addExperience(enemy.getExperienceReward());

                System.out.println("You defeated " + enemy.getName()
                        + " and gained " + enemy.getExperienceReward() + " XP.");

                return CombatResult.VICTORY;
            }

            enemyTurn(player, enemy);

            // The defense bonus only lasts through the enemy's next turn.
            player.setDefending(false);
        }

        return player.isAlive() ? CombatResult.VICTORY : CombatResult.DEFEAT;
    }

    private void displayStatus(Player player, Enemy enemy) {
        System.out.println("\n----------------------------------------");
        System.out.println(player.getName() + " HP: "
                + player.getHealth() + "/" + player.getMaxHealth());

        System.out.println(enemy.getName() + " HP: "
                + enemy.getHealth() + "/" + enemy.getMaxHealth());

        System.out.println("\n1. Attack");
        System.out.println("2. Defend");
        System.out.println("3. Use Item");

        if (!enemy.isBoss()) {
            System.out.println("4. Flee");
        }

        System.out.print("Choose an action: ");
    }

    private boolean playerTurn(Player player, Enemy enemy) {
        CombatAction action = getCombatAction(enemy);

        switch (action) {
            case ATTACK:
                attack(
                        player.getName(),
                        player.getAttackBonus(),
                        enemy.getName(),
                        enemy.getDefenseBonus(),
                        enemy::takeDamage);
                return false;

            case DEFEND:
                player.setDefending(true);
                System.out.println(player.getName()
                        + " braces for the next attack. Defense +3.");
                return false;

            case USE_ITEM:
                useItem(player, enemy);
                return false;

            case FLEE:
                return flee(player, enemy);

            default:
                return false;
        }
    }

    private CombatAction getCombatAction(Enemy enemy) {
        while (true) {
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    return CombatAction.ATTACK;

                case "2":
                    return CombatAction.DEFEND;

                case "3":
                    return CombatAction.USE_ITEM;

                case "4":
                    if (enemy.isBoss()) {
                        System.out.println("You cannot flee from a boss battle.");
                        System.out.print("Choose an action: ");
                    } else {
                        return CombatAction.FLEE;
                    }
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
                    System.out.print("Choose an action: ");
                    break;
            }
        }
    }

    private void enemyTurn(Player player, Enemy enemy) {
        if (!enemy.isAlive()) {
            return;
        }

        attack(
                enemy.getName(),
                enemy.getAttackBonus(),
                player.getName(),
                player.getDefenseBonus(),
                player::takeDamage);
    }

    private void attack(String attackerName, int attackBonus,
            String defenderName, int defenseBonus,
            DamageReceiver receiver) {

        int attackRoll = rollDie(20) + attackBonus;
        int defenseRoll = rollDie(20) + defenseBonus;

        System.out.println(attackerName + " rolls " + attackRoll
                + " against " + defenderName
                + "'s defense roll of " + defenseRoll + ".");

        if (attackRoll >= defenseRoll) {
            int damage = rollDie(6);

            receiver.takeDamage(damage);

            System.out.println(attackerName + " hits "
                    + defenderName + " for " + damage + " damage.");
        } else {
            System.out.println(attackerName + " misses "
                    + defenderName + ".");
        }
    }

    private void useItem(Player player, Enemy enemy) {
        List<Player.Item> items = player.getInventory();

        if (items.isEmpty()) {
            System.out.println("You have no items to use.");
            return;
        }

        System.out.println("Items:");

        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).getName());
        }

        System.out.print("Choose an item number, or 0 to cancel: ");

        int itemChoice;

        try {
            itemChoice = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException exception) {
            System.out.println("Invalid item selection.");
            return;
        }

        if (itemChoice == 0) {
            System.out.println("Item use cancelled.");
            return;
        }

        if (itemChoice < 1 || itemChoice > items.size()) {
            System.out.println("Invalid item selection.");
            return;
        }

        Player.Item item = items.get(itemChoice - 1);

        if (item.getType() == Player.ItemType.HEALING_POTION) {
            player.heal(item.getEffectAmount());
            player.removeItem(item);

            System.out.println("You use " + item.getName()
                    + " and restore " + item.getEffectAmount() + " HP.");

        } else if (item.getType() == Player.ItemType.HOLY_WATER) {
            enemy.takeDamage(item.getEffectAmount());
            player.removeItem(item);

            System.out.println("You throw " + item.getName()
                    + " and deal " + item.getEffectAmount() + " damage.");

        } else {
            System.out.println(item.getName()
                    + " cannot be used during combat.");
        }
    }

    private boolean flee(Player player, Enemy enemy) {
        Player.Item lostItem = player.removeRandomNonWeaponItem(random);

        if (lostItem == null) {
            System.out.println("You flee from " + enemy.getName()
                    + ", but have no non-weapon item to lose.");
        } else {
            System.out.println("You flee from " + enemy.getName()
                    + " and lose " + lostItem.getName() + ".");
        }

        return true;
    }

    private int rollDie(int sides) {
        return random.nextInt(sides) + 1;
    }

    @FunctionalInterface
    private interface DamageReceiver {
        void takeDamage(int damage);
    }
}