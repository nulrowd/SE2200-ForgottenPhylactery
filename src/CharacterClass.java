public enum CharacterClass {
    WARRIOR(65, 3, 2, 0, "Iron Sword", "Berserker Attack", "Armored frontline warrior with high health."),
    ROGUE(45, 4, 6, 0, "Steel Dagger", "Shadow Walk", "Agile scout with superior defense."),
    WIZARD(30, 9, 1, 2, "Oak Staff", "Binding Spell", "Arcane caster with high offensive power.");

    public final int hp, attack, defense, damage;
    public final String weapon;
    public final String ability;
    public final String description;

    CharacterClass(int hp, int attack, int defense, int damage, String weapon,
                   String ability, String description) {
        this.hp = hp; this.attack = attack; this.defense = defense;
        this.damage = damage; this.weapon = weapon;
        this.ability = ability; this.description = description;
    }

    // Starting equipment and consumables adapted from the team's class definitions.
    public void applyStartingKit(Player player) {
        Player.Item startingWeapon = Player.Item.weapon(weapon, this == WARRIOR ? 2 : 3);
        Player.Item armor = switch (this) {
            case WARRIOR -> Player.Item.armor("Chainmail Armor", 2);
            case ROGUE -> Player.Item.armor("Leather Armor", 1);
            case WIZARD -> Player.Item.armor("Cloth Robes", 0);
        };
        player.addItem(startingWeapon);
        player.addItem(armor);
        player.equip(startingWeapon);
        player.equip(armor);
        player.addItem(Player.Item.healingPotion("Healing Potion", 15));
        if (this == ROGUE) player.addItem(Player.Item.healingPotion("Minor Potion", 6));
        if (this == WIZARD) player.addItem(Player.Item.holyWater("Holy Water", 8));
    }
}
