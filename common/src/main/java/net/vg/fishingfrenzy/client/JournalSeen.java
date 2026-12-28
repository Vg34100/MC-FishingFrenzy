package net.vg.fishingfrenzy.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.storage.LevelResource;
import net.vg.fishingfrenzy.Constants;

/**
 * Which journal entries the player has already looked at, so the journal can open on a fish
 * that is new since last time. Single player keeps the list in the world folder; on a server it
 * only lasts for the session.
 */
final class JournalSeen {
    private static final String FILE = "fishingfrenzy_journal_seen.txt";
    private static final Map<String, Set<String>> SESSION = new HashMap<>();

    private JournalSeen() {}

    private static Path file(Minecraft minecraft) {
        var server = minecraft.getSingleplayerServer();
        return server == null ? null : server.getWorldPath(LevelResource.ROOT).resolve(FILE);
    }

    private static String sessionKey(Minecraft minecraft) {
        var server = minecraft.getCurrentServer();
        return server == null ? "?" : server.ip;
    }

    static Set<String> load(Minecraft minecraft) {
        Path file = file(minecraft);
        if (file == null) return new LinkedHashSet<>(SESSION.getOrDefault(sessionKey(minecraft), Set.of()));
        Set<String> seen = new LinkedHashSet<>();
        try {
            if (Files.isRegularFile(file)) {
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    if (!line.isBlank()) seen.add(line.trim());
                }
            }
        } catch (IOException e) {
            Constants.LOGGER.warn("Could not read {}", file, e);
        }
        return seen;
    }

    static void save(Minecraft minecraft, Set<String> seen) {
        Path file = file(minecraft);
        if (file == null) {
            SESSION.put(sessionKey(minecraft), new LinkedHashSet<>(seen));
            return;
        }
        try {
            Files.write(file, seen, StandardCharsets.UTF_8);
        } catch (IOException e) {
            Constants.LOGGER.warn("Could not write {}", file, e);
        }
    }
}
