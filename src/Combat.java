import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Combat {
    private final Scanner scanner;
    private final Random random;
    // Ability state belongs to the current encounter, not the saved player.
    private boolean abilityUsed;
    private boolean shadowWalk;
    private int bindingTurns;
    private int strengthBonus;

    public Combat(Scanner scanner) {
        this(scanner, new Random());
    }

    public Combat(Scanner scanner, Random random) {
        this.scanner = scanner;
        this.random = random;
    }

    public CombatResult start(Player player, Enemy enemy) {
        abilityUsed = false;
        shadowWalk = false;
        bindingTurns = 0;
        strengthBonus = 0;
        player.setDefending(false);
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
                        + ".");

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

        System.out.println("5. " + player.getCharacterClass().ability
                + (abilityUsed ? " (used)" : " (available)"));
        System.out.print("Choose an action: ");
    }

    private boolean playerTurn(Player player, Enemy enemy) {

        while (true) {

            CombatAction action = getCombatAction(enemy);

            switch (action) {

                case ATTACK:

                    attack(
                            player.getName(),
                            player.getAttackBonus() + strengthBonus,
                            enemy.getName(),
                            enemy.getDefenseBonus(),
                            enemy::takeDamage, player.getDamageBonus() + (strengthBonus > 0 ? 2 : 0)
                    );

                    return false;

                case DEFEND:

                    player.setDefending(true);

                    System.out.println(
                            player.getName()
                                    + " braces for the next attack."
                                    + " Defense +3."
                    );

                    return false;

                case USE_ITEM:

                    if (useItem(player, enemy)) {
                        return false;
                    }

                    // Item use failed or was cancelled.
                    // Allow the player to choose again.
                    displayStatus(player, enemy);

                    break;

                case ABILITY:
                    if (abilityUsed) {
                        System.out.println("You already used your ability this battle.");
                        displayStatus(player, enemy);
                        break;
                    }
                    useAbility(player, enemy);
                    return false;

                case FLEE:

                    return flee(player, enemy);

                default:
                    break;
            }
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

                case "5":
                    return CombatAction.ABILITY;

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

    private void useAbility(Player player, Enemy enemy) {
        abilityUsed = true;
        switch (player.getCharacterClass()) {
            case WARRIOR:
                System.out.println("Berserker Attack!");
                attack(player.getName(), player.getAttackBonus() + strengthBonus, enemy.getName(),
                        enemy.getDefenseBonus(), enemy::takeDamage, player.getDamageBonus() + (strengthBonus > 0 ? 2 : 0), 2);
                break;
            case ROGUE:
                shadowWalk = true;
                System.out.println("Shadow Walk! Your next incoming hit will miss.");
                break;
            case WIZARD:
                bindingTurns = 2;
                System.out.println("Binding Spell! The next two enemy turns will miss.");
                break;
        }
    }

    private void enemyTurn(Player player, Enemy enemy) {
        if (!enemy.isAlive()) {
            return;
        }
        if (bindingTurns > 0) {
            bindingTurns--;
            System.out.println(enemy.getName() + " misses due to Binding Spell.");
            return;
        }

        attack(
                enemy.getName(),
                enemy.getAttackBonus(),
                player.getName(),
                player.getDefenseBonus(),
                player::takeDamage, 0, 1, true);
    }

    private void attack(String attackerName, int attackBonus,
            String defenderName, int defenseBonus,
            DamageReceiver receiver, int damageBonus) {
        attack(attackerName, attackBonus, defenderName, defenseBonus, receiver, damageBonus, 1);
    }

    private void attack(String attackerName, int attackBonus,
            String defenderName, int defenseBonus,
            DamageReceiver receiver, int damageBonus, int multiplier) {
        attack(attackerName, attackBonus, defenderName, defenseBonus, receiver, damageBonus, multiplier, false);
    }

    private void attack(String attackerName, int attackBonus,
            String defenderName, int defenseBonus,
            DamageReceiver receiver, int damageBonus, int multiplier, boolean enemyAttack) {

        int attackRoll = rollDie(20) + attackBonus;
        int defenseRoll = rollDie(20) + defenseBonus;

        System.out.println(attackerName + " rolls " + attackRoll
                + " against " + defenderName
                + "'s defense roll of " + defenseRoll + ".");

        if (attackRoll >= defenseRoll) {
            if (enemyAttack && shadowWalk) {
                shadowWalk = false;
                System.out.println("Shadow Walk! " + attackerName + " misses.");
                return;
            }
            int damage = (rollDie(6) + damageBonus) * multiplier;

            receiver.takeDamage(damage);

            System.out.println(attackerName + " hits "
                    + defenderName + " for " + damage + " damage.");
        } else {
            System.out.println(attackerName + " misses "
                    + defenderName + ".");
        }
    }

    private boolean useItem(Player player, Enemy enemy) {

        List<Player.Item> items = player.getInventory();

        if (items.isEmpty()) {
            System.out.println("You have no items to use.");
            return false;
        }

        System.out.println("Items:");

        for (int i = 0; i < items.size(); i++) {

            System.out.println(
                    (i + 1) + ". " + items.get(i).getName()
            );
        }

        System.out.print(
                "Choose an item number, or 0 to cancel: "
        );

        int itemChoice;

        try {
            itemChoice = Integer.parseInt(
                    scanner.nextLine().trim()
            );
        } catch (NumberFormatException exception) {

            System.out.println("Invalid item selection.");
            return false;
        }

        if (itemChoice == 0) {

            System.out.println("Item use cancelled.");
            return false;
        }

        if (itemChoice < 1 || itemChoice > items.size()) {

            System.out.println("Invalid item selection.");
            return false;
        }

        Player.Item item = items.get(itemChoice - 1);

        switch (item.getType()) {

            case HEALING_POTION:

                int previousHealth = player.getHealth();

                player.heal(item.getEffectAmount());
                player.removeItem(item);

                System.out.println(
                        "You use " + item.getName()
                                + " and restore "
                                + (player.getHealth() - previousHealth)
                                + " HP."
                );

                return true;

            case STRENGTH_POTION:

                if (strengthBonus > 0) {
                    System.out.println("A Strength Potion is already active.");
                    return false;
                }

                strengthBonus = item.getEffectAmount();
                player.removeItem(item);
                System.out.println("Strength Potion: +" + strengthBonus
                        + " attack and +2 damage for this battle.");
                return true;

            case HOLY_WATER:

                enemy.takeDamage(item.getEffectAmount());
                player.removeItem(item);

                System.out.println(
                        "You throw " + item.getName()
                                + " at " + enemy.getName() + "."
                );

                return true;

            default:

                System.out.println(
                        "This item cannot be used in combat."
                );

                return false;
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