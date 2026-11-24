import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Player extends Character {
    private int level;
    private int experience;
    private int abilityAttackBonus;
    private int abilityDefenseBonus;
    private boolean defending;
    private Item equippedWeapon;
    private Item equippedArmor;
    private final List<Item> inventory;
    private CharacterClass characterClass;

    // Constructor 1: Direct stat constructor (supports copy() and direct stat instantiation)
    public Player(String name, int maxHealth, int baseAttackBonus, int baseDefenseBonus) {
        super(name, maxHealth, baseAttackBonus, baseDefenseBonus);
        this.level = 1;
        this.experience = 0;
        this.characterClass = CharacterClass.fighter();
        this.inventory = new ArrayList<>();
    }

    // Constructor 2: Class-selection constructor (Fighter, Rogue, Mage)
    public Player(String name, CharacterClass characterClass) {
        super(
                name,
                characterClass.getStartingHp(),
                characterClass.getStartingAttackBonus(),
                characterClass.getStartingDefenseBonus()
        );
        this.level = 1;
        this.experience = 0;
        this.characterClass = characterClass;
        this.inventory = new ArrayList<>();
        characterClass.applyStartingKit(this);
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

    public CharacterClass getCharacterClass() {
        return characterClass;
    }

    public void addExperience(int amount) {
        if (amount > 0) {
            experience += amount;
            int xpToNextLevel = level * 30;
            while (experience >= xpToNextLevel) {
                experience -= xpToNextLevel;
                levelUp();
                xpToNextLevel = level * 30;
            }
        }
    }

    private void levelUp() {
        level++;
        if (characterClass != null) {
            maxHealth += characterClass.getHpPerLevel();
            attackBonus += characterClass.getAttackPerLevel();
            defenseBonus += characterClass.getDefensePerLevel();
        } else {
            maxHealth += 5;
            attackBonus += 1;
            defenseBonus += 1;
        }
        health = maxHealth;
    }

    public void heal(int amount) {
        health = Math.min(maxHealth, health + Math.max(0, amount));
    }

    @Override
    public int getAttackBonus() {
        return attackBonus + abilityAttackBonus
                + (equippedWeapon == null ? 0 : equippedWeapon.getAttackBonus());
    }

    @Override
    public int getDefenseBonus() {
        int defendBonus = defending ? 3 : 0;

        return defenseBonus + abilityDefenseBonus + defendBonus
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
        if (item == equippedWeapon) {
            equippedWeapon = null;
        }
        if (item == equippedArmor) {
            equippedArmor = null;
        }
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

    public Item getEquippedWeapon() {
        return equippedWeapon;
    }

    public Item getEquippedArmor() {
        return equippedArmor;
    }

    // Used to reload the player to their state before combat.
    public Player copy() {
        Player copy = new Player(name, maxHealth, attackBonus, defenseBonus);

        copy.level = level;
        copy.experience = experience;
        copy.health = health;
        copy.characterClass = characterClass;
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
        maxHealth = checkpoint.maxHealth;
        health = checkpoint.health;
        attackBonus = checkpoint.attackBonus;
        defenseBonus = checkpoint.defenseBonus;
        characterClass = checkpoint.characterClass;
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