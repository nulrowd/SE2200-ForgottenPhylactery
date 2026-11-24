public class QuestContent {

    public static final String CRYPT_KEY =
            "Crypt Key";

    public static final String RITUAL_SCROLL =
            "Scroll of Severance";

    public static final String SOULBREAKER_BLADE =
            "Soulbreaker Blade";

    public static final String RIDDLE_ANSWER =
            "2";

    public static final String WARD_ANSWER =
            "231";

    public static Quest createQuestOne() {

        return new Quest(
                "Secrets of the Forgotten",

                "Discover the source of the undead plague "
                        + "and recover the Soulbreaker Blade.",

                new String[] {
                        "Investigate the forest and obtain "
                                + "the Crypt Key.",

                        "Solve the crypt riddle and recover "
                                + "the Scroll of Severance.",

                        "Defeat the Crypt Guardian and obtain "
                                + "the Soulbreaker Blade."
                }
        );
    }

    public static Quest createQuestTwo() {

        return new Quest(
                "The Last Soul",

                "Enter Malachar's fortress and destroy "
                        + "the Forgotten Phylactery.",

                new String[] {
                        "Enter the Fortress of the Deathless.",

                        "Deactivate the three magical wards.",

                        "Defeat Malachar and destroy "
                                + "the phylactery."
                }
        );
    }

    public static Enemy createSkeleton() {

        return new Enemy(
                "Skeleton",
                10,
                1,
                0,
                15,
                false
        );
    }

    public static Enemy createCryptGuardian() {

        return new Enemy(
                "Crypt Guardian",
                20,
                3,
                2,
                50,
                true
        );
    }

    public static Enemy createMalachar() {

        return new Enemy(
                "Malachar the Deathless",
                30,
                4,
                3,
                100,
                true
        );
    }
}