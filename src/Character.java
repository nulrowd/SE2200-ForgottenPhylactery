public abstract class Character {
    protected String name;
    protected int maxHealth;
    protected int health;
    protected int attackBonus;
    protected int defenseBonus;

    public Character(String name, int maxHealth, int attackBonus, int defenseBonus) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Character name cannot be blank.");
        }
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("Maximum health must be positive.");
        }

        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.attackBonus = Math.max(0, attackBonus);
        this.defenseBonus = Math.max(0, defenseBonus);
    }

    public void takeDamage(int damageAmount) {
        this.health = Math.max(0, this.health - Math.max(0, damageAmount));
    }

    public boolean isAlive() {
        return this.health > 0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(this.maxHealth, health));
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = Math.max(1, maxHealth);
        this.health = Math.min(this.health, this.maxHealth);
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public void setAttackBonus(int attackBonus) {
        this.attackBonus = Math.max(0, attackBonus);
    }

    public int getDefenseBonus() {
        return defenseBonus;
    }

    public void setDefenseBonus(int defenseBonus) {
        this.defenseBonus = Math.max(0, defenseBonus);
    }
}