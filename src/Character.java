public abstract class Character{
    
    protected String name;
    protected int maxHP;
    protected int currentHP;
    protected int attack;
    protected int defense;

    public Character(String name, int maxHP, int attack, int defnese){
        this.name = name;
        this.maxHP = maxHP;
        this.currentHP = this.maxHP;
        this.attack = attack;
        this.defense = defense;
    }

    public void takeDamage(int damageAmount){
        this.currentHP = this.currentHP - damageAmount;
    }

    public boolean isAlive(){
        return this.currentHP > 0;
    }


    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCurrentHp() { return currentHP; }
    public void setCurrentHp(int currentHp) {this.currentHP = currentHp;}

    public int getMaxHp() { return maxHP; }
    public void setMaxHp(int maxHp) { this.maxHP = maxHP; }

    public int getAttack() { return attack; }
    public void setAttack(int attack) { this.attack = attack; }

    public int getDefense() { return defense; }
    public void setDefense(int defense) { this.defense = defense; }
}
