import java.io.*;
import java.nio.file.*;
import java.util.Set;

// Explicit, versioned binary format; no Java object deserialization.
public final class SaveGame {
    private static final Path FILE = Path.of("forgotten-phylactery.sav").toAbsolutePath();
    private static final Set<String> ROOMS = Set.of("town", "inn", "forest", "crypt", "cryptChamber", "fortress", "wardChamber", "throneRoom", "phylactery");
    public record Data(Player player, Quest questOne, Quest questTwo, String room, boolean malacharDefeated, boolean villageRewardPending) {
        public Data(Player player, Quest questOne, Quest questTwo, String room, boolean malacharDefeated) {
            this(player, questOne, questTwo, room, malacharDefeated, false);
        }
    }
    public static Path path() { return FILE; }

    public static void save(Data data) throws IOException {
        Path temp = Files.createTempFile(FILE.getParent(), "phylactery-", ".tmp");
        try {
            try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(temp))) {
                Player p = data.player();
                out.writeUTF("FP2");
                out.writeUTF(p.getName());
                out.writeUTF(p.getCharacterClass().name());
                out.writeInt(p.getExperience());
                out.writeInt(p.getHealth());
                out.writeInt(p.getInventory().size());
                for (Player.Item item : p.getInventory()) {
                    out.writeUTF(item.getName());
                    out.writeUTF(item.getType().name());
                    out.writeInt(item.getEffectAmount());
                    out.writeInt(item.getAttackBonus());
                    out.writeInt(item.getDefenseBonus());
                }
                out.writeInt(p.getInventory().indexOf(p.getEquippedWeapon()));
                out.writeInt(p.getInventory().indexOf(p.getEquippedArmor()));
                writeQuest(out, data.questOne());
                writeQuest(out, data.questTwo());
                out.writeUTF(data.room());
                out.writeBoolean(data.malacharDefeated());
                out.writeBoolean(data.villageRewardPending());
            }
            try { Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temp); }
    }
    private static void writeQuest(DataOutputStream out, Quest q) throws IOException {
        out.writeBoolean(q.isStarted()); out.writeInt(q.getCurrentObjectiveIndex());
    }
    public static Data load() throws IOException {
        try (DataInputStream in = new DataInputStream(Files.newInputStream(FILE))) {
            String version = in.readUTF();
            if (!version.equals("FP1") && !version.equals("FP2")) throw new IOException("Unsupported save format");
            Player p = new Player(in.readUTF(), CharacterClass.valueOf(in.readUTF()));
            p.restoreSavedStats(in.readInt(), in.readInt());
            int count = in.readInt();
            if (count < 0 || count > 1000) throw new IOException("Invalid inventory size");
            for (int i = 0; i < count; i++) {
                p.addItem(new Player.Item(in.readUTF(), Player.ItemType.valueOf(in.readUTF()), in.readInt(), in.readInt(), in.readInt()));
            }
            equip(p, in.readInt(), Player.ItemType.WEAPON);
            equip(p, in.readInt(), Player.ItemType.ARMOR);
            Quest q1 = QuestContent.createQuestOne(), q2 = QuestContent.createQuestTwo();
            q1.restoreProgress(in.readBoolean(), in.readInt());
            q2.restoreProgress(in.readBoolean(), in.readInt());
            String room = in.readUTF();
            boolean defeated = in.readBoolean();
            boolean rewardPending = version.equals("FP2") && in.readBoolean();
            if (!ROOMS.contains(room) || in.read() != -1) throw new IOException("Invalid save data");
            return new Data(p, q1, q2, room, defeated, rewardPending);
        } catch (IllegalArgumentException e) { throw new IOException("Invalid save data", e); }
    }
    private static void equip(Player p, int index, Player.ItemType type) throws IOException {
        if (index == -1) return;
        if (index < 0 || index >= p.getInventory().size() || p.getInventory().get(index).getType() != type)
            throw new IOException("Invalid equipment");
        p.equip(p.getInventory().get(index));
    }
}
