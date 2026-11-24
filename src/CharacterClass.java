import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CharacterClass {
    private final String name;
    private final String description;

    // Base stats & level-up scaling
    private final int startingHp;
    private final int startingAttackBonus;
    private final int startingDefenseBonus;
    private final int hpPerLevel;
    private final int attackPerLevel;
    private final int defensePerLevel;

    // Passive ability bonuses (set to 0 until abilities are finalized)
    private final int passiveAbilityAttack;
    private final int passiveAbilityDefense;
    private final List<String> abilities;

    public CharacterClass(String name, String description,
                          int startingHp, int startingAttackBonus, int startingDefenseBonus,
                          int hpPerLevel, int attackPerLevel, int defensePerLevel,
                          int passiveAbilityAttack, int passiveAbilityDefense,
                          List<String> abilities) {
        this.name = name;
        this.description = description;
        this.startingHp = startingHp;
        this.startingAttackBonus = startingAttackBonus;
        this.startingDefenseBonus = startingDefenseBonus;
        this.hpPerLevel = hpPerLevel;
        this.attackPerLevel = attackPerLevel;
        this.defensePerLevel = defensePerLevel;
        this.passiveAbilityAttack = passiveAbilityAttack;
        this.passiveAbilityDefense = passiveAbilityDefense;
        this.abilities = new ArrayList<>(abilities);
    }

    public static CharacterClass fighter() {
        return new CharacterClass(
                "Fighter",
                "Armored frontline warrior with high health and steady defense.",
                30, 2, 2,
                8, 1, 1,
                0, 0,
                Arrays.asList("TBD Fighter Ability 1")
        );
    }

    public static CharacterClass rogue() {
        return new CharacterClass(
                "Rogue",
                "Quick-striking scout with high hit accuracy and evasion.",
                24, 4, 1,
                6, 2, 1,
                0, 0,
                Arrays.asList("TBD Rogue Ability 1")
        );
    }

    public static CharacterClass mage() {
        return new CharacterClass(
                "Mage",
                "Arcane caster with high offensive power and holy consumables.",
                20, 5, 0,
                5, 2, 1,
                0, 0,
                Arrays.asList("TBD Mage Ability 1")
        );
    }

    public void applyStartingKit(Player player) {
        if (player == null) {
            return;
        }

        player.setAbilityBonuses(passiveAbilityAttack, passiveAbilityDefense);

        switch (name.toLowerCase()) {
            case "fighter":
                Player.Item sword = Player.Item.weapon("Iron Sword", 2);
                Player.Item chainmail = Player.Item.armor("Chainmail Armor", 2);
                player.addItem(sword);
                player.addItem(chainmail);
                player.addItem(Player.Item.healingPotion("Healing Potion", 10));
                player.equip(sword);
                player.equip(chainmail);
                break;

            case "rogue":
                Player.Item dagger = Player.Item.weapon("Steel Dagger", 3);
                Player.Item leather = Player.Item.armor("Leather Armor", 1);
                player.addItem(dagger);
                player.addItem(leather);
                player.addItem(Player.Item.healingPotion("Healing Potion", 10));
                player.addItem(Player.Item.healingPotion("Minor Potion", 6));
                player.equip(dagger);
                player.equip(leather);
                break;

            case "mage":
                Player.Item staff = Player.Item.weapon("Oak Staff", 3);
                Player.Item robes = Player.Item.armor("Cloth Robes", 0);
                player.addItem(staff);
                player.addItem(robes);
                player.addItem(Player.Item.healingPotion("Healing Potion", 10));
                player.addItem(Player.Item.holyWater("Holy Water", 8));
                player.equip(staff);
                player.equip(robes);
                break;

            default:
                break;
        }
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getStartingHp() { return startingHp; }
    public int getStartingAttackBonus() { return startingAttackBonus; }
    public int getStartingDefenseBonus() { return startingDefenseBonus; }
    public int getHpPerLevel() { return hpPerLevel; }
    public int getAttackPerLevel() { return attackPerLevel; }
    public int getDefensePerLevel() { return defensePerLevel; }
    public int getPassiveAbilityAttack() { return passiveAbilityAttack; }
    public int getPassiveAbilityDefense() { return passiveAbilityDefense; }
    public List<String> getAbilities() { return Collections.unmodifiableList(abilities); }
}