public class Enemy extends Character {
    private final int experienceReward;
    private final boolean boss;

    public Enemy(String name, int maxHealth, int attackBonus, int defenseBonus,
                 int experienceReward, boolean boss) {
        super(name, maxHealth, attackBonus, defenseBonus);
        this.experienceReward = experienceReward;
        this.boss = boss;
    }

    public int getExperienceReward() {
        return experienceReward;
    }

    public boolean isBoss() {
        return boss;
    }
}