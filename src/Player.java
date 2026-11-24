import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Player extends Character {
    private CharacterClass characterClass = CharacterClass.WARRIOR;
    public static final int MAX_LEVEL = 5;
    private int level;
    private int experience;
    private int abilityAttackBonus;
    private int abilityDefenseBonus;
    private boolean defending;
    private Item equippedWeapon;
    private Item equippedArmor;
    private final List<Item> inventory;

    public Player(String name, int maxHealth, int baseAttackBonus, int baseDefenseBonus) {
        super(name, maxHealth, baseAttackBonus, baseDefenseBonus);
        this.level = 1;
        this.inventory = new ArrayList<>();
    }


    public int getLevel() {
        return level;
    }

    public Player(String name, CharacterClass characterClass) {
        this(name, characterClass.hp, characterClass.attack, characterClass.defense);
        this.characterClass = characterClass;
    }

    public CharacterClass getCharacterClass() { return characterClass; }
    public int getDamageBonus() { return characterClass.damage + level - 1; }
    public int getExperience() { return experience; }
    public int getXpToNextLevel() {
        return level == MAX_LEVEL ? 0 : level * 50 - experience;
    }

    public void addExperience(int amount) {
        if (amount <= 0) return;
        experience = (int) Math.min(Integer.MAX_VALUE, (long) experience + amount);
        System.out.println("Gained " + amount + " XP.");
        while (level < MAX_LEVEL && experience >= level * 50) {
            level++;
            maxHealth += 10;
            heal(10);
            System.out.println("LEVEL UP! Level " + level + " (+10 HP, +1 attack, +1 defense)");
        }
    }

    // Restore exact saved health after reconstructing level from XP.
    void restoreSavedStats(int xp, int savedHealth) {
        if (xp < 0) throw new IllegalArgumentException("Invalid XP");
        experience = xp;
        level = Math.min(MAX_LEVEL, 1 + xp / 50);
        maxHealth = characterClass.hp + 10 * (level - 1);
        if (savedHealth <= 0 || savedHealth > maxHealth)
            throw new IllegalArgumentException("Invalid health");
        health = savedHealth;
    }

    Item getEquippedWeapon() { return equippedWeapon; }
    Item getEquippedArmor() { return equippedArmor; }





    public void heal(int amount) {
        health = Math.min(maxHealth, health + Math.max(0, amount));
    }

    @Override
    public int getAttackBonus() {
        return attackBonus + level - 1 + abilityAttackBonus
                + (equippedWeapon == null ? 0 : equippedWeapon.getAttackBonus());
    }

    @Override
    public int getDefenseBonus() {
        int defendBonus = defending ? 3 : 0;

        return defenseBonus + level - 1 + abilityDefenseBonus + defendBonus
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
        if (!inventory.remove(item)) {
            return false;
        }

        if (item == equippedWeapon) {
            equippedWeapon = null;
        }

        if (item == equippedArmor) {
            equippedArmor = null;
        }
        return true;
    }

    public Item removeRandomNonWeaponItem(Random random) {
        List<Item> removableItems = new ArrayList<>();

        for (Item item : inventory) {
            if (item.getType() != ItemType.WEAPON && item.getType() != ItemType.ARMOR && item.getType() != ItemType.QUEST_ITEM) {
                removableItems.add(item);
            }
        }

        if (removableItems.isEmpty()) {
            return null;
        }

        Item lostItem = removableItems.get(random.nextInt(removableItems.size()));
        removeItem(lostItem);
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
        Player copy = new Player(name, maxHealth, attackBonus, defenseBonus);

        copy.characterClass = characterClass;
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

        characterClass = checkpoint.characterClass;
        maxHealth = checkpoint.maxHealth;
        attackBonus = checkpoint.attackBonus;
        defenseBonus = checkpoint.defenseBonus;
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
        STRENGTH_POTION,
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

        public static Item strengthPotion(String name, int attackAmount) {
            return new Item(name, ItemType.STRENGTH_POTION, attackAmount, 0, 0);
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

        public static Item questItem(String name) {
            return new Item(name, ItemType.QUEST_ITEM, 0, 0, 0);
        }


    }

    public boolean hasItem(String itemName) {
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return true;
            }
        }
        return false;
    }
}
