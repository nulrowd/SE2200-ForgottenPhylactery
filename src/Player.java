import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Player {
    private final String name;
    private int level;
    private int experience;
    private int maxHealth;
    private int health;
    private final int baseAttackBonus;
    private final int baseDefenseBonus;
    private int abilityAttackBonus;
    private int abilityDefenseBonus;
    private boolean defending;
    private Item equippedWeapon;
    private Item equippedArmor;
    private final List<Item> inventory;

    public Player(String name, int maxHealth, int baseAttackBonus, int baseDefenseBonus) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank.");
        }
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("Maximum health must be positive.");
        }

        this.name = name;
        this.level = 1;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.baseAttackBonus = baseAttackBonus;
        this.baseDefenseBonus = baseDefenseBonus;
        this.inventory = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("Level must be at least 1.");
        }
        this.level = level;
    }

    public int getExperience() {
        return experience;
    }

    public void addExperience(int amount) {
        if (amount > 0) {
            experience += amount;
        }
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void takeDamage(int damage) {
        health = Math.max(0, health - Math.max(0, damage));
    }

    public void heal(int amount) {
        health = Math.min(maxHealth, health + Math.max(0, amount));
    }

    public int getAttackBonus() {
        return baseAttackBonus + abilityAttackBonus
                + (equippedWeapon == null ? 0 : equippedWeapon.getAttackBonus());
    }

    public int getDefenseBonus() {
        int defendBonus = defending ? 3 : 0;

        return baseDefenseBonus + abilityDefenseBonus + defendBonus
                + (equippedArmor == null ? 0 : equippedArmor.getDefenseBonus());
    }

    public void setAbilityBonuses(int attackBonus, int defenseBonus) {
        abilityAttackBonus = attackBonus;
        abilityDefenseBonus = defenseBonus;
    }

    public void setDefending(boolean defending) {
        this.defending = defending;
    }

    public boolean isDefending() {
        return defending;
    }

    public void addItem(Item item) {
        if (item != null) {
            inventory.add(item);
        }
    }

    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    public boolean removeItem(Item item) {
        return inventory.remove(item);
    }

    public Item removeRandomNonWeaponItem(Random random) {
        List<Item> removableItems = new ArrayList<>();

        for (Item item : inventory) {
            if (item.getType() != ItemType.WEAPON) {
                removableItems.add(item);
            }
        }

        if (removableItems.isEmpty()) {
            return null;
        }

        Item lostItem = removableItems.get(random.nextInt(removableItems.size()));
        inventory.remove(lostItem);
        return lostItem;
    }

    public boolean equip(Item item) {
        if (item == null || !inventory.contains(item)) {
            return false;
        }

        if (item.getType() == ItemType.WEAPON) {
            equippedWeapon = item;
            return true;
        }

        if (item.getType() == ItemType.ARMOR) {
            equippedArmor = item;
            return true;
        }

        return false;
    }

    // Used to reload the player to their state before combat.
    public Player copy() {
        Player copy = new Player(name, maxHealth, baseAttackBonus, baseDefenseBonus);

        copy.level = level;
        copy.experience = experience;
        copy.health = health;
        copy.abilityAttackBonus = abilityAttackBonus;
        copy.abilityDefenseBonus = abilityDefenseBonus;
        copy.defending = defending;
        copy.inventory.addAll(inventory);
        copy.equippedWeapon = equippedWeapon;
        copy.equippedArmor = equippedArmor;

        return copy;
    }

    public void restoreFrom(Player checkpoint) {
        if (checkpoint == null) {
            throw new IllegalArgumentException("Checkpoint cannot be null.");
        }

        level = checkpoint.level;
        experience = checkpoint.experience;
        health = checkpoint.health;
        abilityAttackBonus = checkpoint.abilityAttackBonus;
        abilityDefenseBonus = checkpoint.abilityDefenseBonus;
        defending = checkpoint.defending;
        equippedWeapon = checkpoint.equippedWeapon;
        equippedArmor = checkpoint.equippedArmor;

        inventory.clear();
        inventory.addAll(checkpoint.inventory);
    }

    public enum ItemType {
        WEAPON,
        ARMOR,
        HEALING_POTION,
        HOLY_WATER,
        LOOT,
        QUEST_ITEM
    }

    public static final class Item {
        private final String name;
        private final ItemType type;
        private final int effectAmount;
        private final int attackBonus;
        private final int defenseBonus;

        public Item(String name, ItemType type, int effectAmount,
                int attackBonus, int defenseBonus) {
            this.name = name;
            this.type = type;
            this.effectAmount = effectAmount;
            this.attackBonus = attackBonus;
            this.defenseBonus = defenseBonus;
        }

        public String getName() {
            return name;
        }

        public ItemType getType() {
            return type;
        }

        public int getEffectAmount() {
            return effectAmount;
        }

        public int getAttackBonus() {
            return attackBonus;
        }

        public int getDefenseBonus() {
            return defenseBonus;
        }

        public static Item healingPotion(String name, int healingAmount) {
            return new Item(name, ItemType.HEALING_POTION, healingAmount, 0, 0);
        }

        public static Item holyWater(String name, int damageAmount) {
            return new Item(name, ItemType.HOLY_WATER, damageAmount, 0, 0);
        }

        public static Item weapon(String name, int attackBonus) {
            return new Item(name, ItemType.WEAPON, 0, attackBonus, 0);
        }

        public static Item armor(String name, int defenseBonus) {
            return new Item(name, ItemType.ARMOR, 0, 0, defenseBonus);
        }
    }
}
