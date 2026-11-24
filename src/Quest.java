public class Quest {

    private final String name;
    private final String description;
    private final String[] objectives;

    private int currentObjective;
    private boolean started;

    public Quest(String name, String description,
                 String[] objectives) {

        this.name = name;
        this.description = description;
        this.objectives = objectives.clone();

        this.currentObjective = 0;
        this.started = false;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isStarted() {
        return started;
    }

    public void start() {
        started = true;
    }

    public int getCurrentObjectiveIndex() {
        return currentObjective;
    }

    public String getCurrentObjective() {

        if (!started) {
            return "Quest not started.";
        }

        if (isComplete()) {
            return "Quest completed!";
        }

        return objectives[currentObjective];
    }

    public void advanceObjective() {

        if (started && !isComplete()) {
            currentObjective++;
        }
    }

    public boolean isComplete() {
        return started
                && currentObjective >= objectives.length;
    }

    public int getCompletedObjectives() {
        return currentObjective;
    }

    public int getTotalObjectives() {
        return objectives.length;
    }

    void restoreProgress(boolean started, int objective) {
        if (objective < 0 || objective > objectives.length || (!started && objective != 0))
            throw new IllegalArgumentException("Invalid quest progress");
        this.started = started;
        this.currentObjective = objective;
    }

    public void displayProgress() {

        System.out.println("Quest: " + name);

        for (int i = 0; i < objectives.length; i++) {

            if (i < currentObjective) {
                System.out.println("[X] " + objectives[i]);
            } else {
                System.out.println("[ ] " + objectives[i]);
            }
        }
    }
}
