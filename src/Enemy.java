public class Enemy {
    private final String name;
    private final int maxHealth;
    private int health;
    private final int attackBonus;
    private final int defenseBonus;
    private final int experienceReward;
    private final boolean boss;

    public Enemy(String name, int maxHealth, int attackBonus, int defenseBonus,
                 int experienceReward, boolean boss) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enemy name cannot be blank.");
        }
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("Maximum health must be positive.");
        }

        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.attackBonus = attackBonus;
        this.defenseBonus = defenseBonus;
        this.experienceReward = experienceReward;
        this.boss = boss;
    }

    public String getName() {
        return name;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public int getDefenseBonus() {
        return defenseBonus;
    }

    public int getExperienceReward() {
        return experienceReward;
    }

    public boolean isBoss() {
        return boss;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void takeDamage(int damage) {
        health = Math.max(0, health - Math.max(0, damage));
    }
}
