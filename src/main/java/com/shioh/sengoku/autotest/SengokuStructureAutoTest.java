package com.shioh.sengoku.autotest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shioh.sengoku.Constants;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Mutational structure lookup autotest, three stages via the real {@code /locate structure}
 * command: overworld, nether, end. Run a client with
 * {@code JAVA_TOOL_OPTIONS=-Dsengoku.autotest.structures=1}; after the first player joins it runs
 * every structure id from the bundled manifest, captures the command's own answer and writes
 * {@code sengoku-structure-locate-report.txt} to the game directory. Inert without the property.
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class SengokuStructureAutoTest {
    private static final String PROPERTY = "sengoku.autotest.structures";
    private static final String REPORT_FILE = "sengoku-structure-locate-report.txt";
    private static final String MANIFEST_RESOURCE = "/sengoku_structure_locate_manifest.json";
    private static final Pattern COORDS = Pattern.compile("\\[(-?\\d+), ~, (-?\\d+)\\]");
    private static final Pattern DISTANCE = Pattern.compile("\\((\\d+) blocks away\\)");
    private static final int[][] RETRY_POSITIONS = {
        {0, 64, 0}, {5000, 64, 0}, {-5000, 64, 0}, {0, 64, 5000}, {0, 64, -5000}
    };
    private static final String[][] DIMENSIONS = {
        {"overworld", "OVERWORLD"},
        {"nether", "NETHER"},
        {"end", "END"}
    };
    private static final List<String> LINES = new ArrayList<>();
    private static boolean finished;
    private static boolean started;
    private static long startedAt;

    private SengokuStructureAutoTest() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (finished || !"1".equals(System.getProperty(PROPERTY, ""))) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server.getPlayerList().getPlayers().isEmpty()) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayers().get(0);
        if (player.tickCount < 80) {
            return;
        }
        if (!started) {
            started = true;
            startedAt = System.currentTimeMillis();
            try {
                run(server);
            } catch (Throwable t) {
                fail("structure autotest crashed", t.toString());
            } finally {
                finish(server);
            }
        }
    }

    private static void run(MinecraftServer server) throws Exception {
        JsonObject root = readManifest();
        JsonObject dimensions = root.getAsJsonObject("dimensions");
        int totalPass = 0;
        int totalFail = 0;
        line("Sengoku structure /locate autotest — " + LINES.size());
        line("manifest: " + MANIFEST_RESOURCE + " (overworld/nether/end)");
        line("command form: locate structure <id>; source position = x0 z0 (retry positions only if needed)");
        for (String[] dimInfo : DIMENSIONS) {
            String dimName = dimInfo[0];
            ResourceKey<Level> dimension = switch (dimName) {
                case "nether" -> Level.NETHER;
                case "end" -> Level.END;
                default -> Level.OVERWORLD;
            };
            ServerLevel level = server.getLevel(dimension);
            JsonArray ids = dimensions.getAsJsonArray(dimName);
            line("");
            line("===== STAGE " + dimName.toUpperCase() + " (" + ids.size() + " structures) =====");
            if (level == null) {
                for (JsonElement element : ids) {
                    totalFail++;
                    line("FAIL " + element.getAsString() + " :: server level " + dimName + " is null");
                }
                continue;
            }
            for (JsonElement element : ids) {
                String id = element.getAsString();
                boolean ok = false;
                String message = "";
                String coords = "";
                int attempts = 0;
                long t0 = System.currentTimeMillis();
                for (int[] pos : RETRY_POSITIONS) {
                    attempts++;
                    String reply = locate(server, level, id, pos[0], pos[1], pos[2]);
                    message = reply;
                    if (reply.contains("is at [")) {
                        ok = true;
                        Matcher m = COORDS.matcher(reply);
                        if (m.find()) {
                            coords = "@[" + m.group(1) + ", ~, " + m.group(2) + "]";
                        }
                        Matcher d = DISTANCE.matcher(reply);
                        if (d.find()) {
                            coords += " (" + d.group(1) + " blocks)";
                        }
                        break;
                    }
                }
                long ms = System.currentTimeMillis() - t0;
                String clean = message == null ? "" : message.replace("\n", " | ");
                if (ok) {
                    totalPass++;
                    line("PASS " + id + " " + coords + " [" + ms + " ms" + (attempts > 1 ? ", attempt " + attempts : "") + "]");
                } else {
                    totalFail++;
                    line("FAIL " + id + " [" + ms + " ms, " + attempts + " attempts] :: " + clean);
                }
            }
        }
        line("");
        line("orphans (defined but in no structure_set; not locatable, also upstream 2.1.5): " + root.getAsJsonArray("orphans"));
        line("RESULT " + (totalFail == 0 ? "PASS" : "FAIL") + " pass=" + totalPass + " fail=" + totalFail);
    }

    private static String locate(MinecraftServer server, ServerLevel level, String id, int x, int y, int z) {
        CaptureSource capture = new CaptureSource();
        CommandSourceStack source = server.createCommandSourceStack()
            .withSource(capture)
            .withPermission(4)
            .withLevel(level)
            .withPosition(new Vec3(x + 0.5, y, z + 0.5));
        try {
            server.getCommands().performPrefixedCommand(source, "locate structure " + id);
        } catch (Throwable t) {
            return "COMMAND-ERROR: " + t;
        }
        return capture.message == null ? "" : capture.message;
    }

    private static JsonObject readManifest() throws Exception {
        try (InputStream in = SengokuStructureAutoTest.class.getResourceAsStream(MANIFEST_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("missing resource " + MANIFEST_RESOURCE);
            }
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static void line(String text) {
        LINES.add(text);
        Constants.LOG.info("[SENGOKU-STRUCTURE-AUTOTEST] {}", text);
    }

    private static void fail(String name, String detail) {
        line("FAIL " + name + " :: " + detail);
    }

    private static void finish(MinecraftServer server) {
        if (finished) {
            return;
        }
        finished = true;
        LINES.add("elapsed: " + ((System.currentTimeMillis() - startedAt) / 1000.0) + " s");
        try {
            Path dir = server.getServerDirectory();
            Files.createDirectories(dir);
            Files.write(dir.resolve(REPORT_FILE), LINES, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Constants.LOG.error("[SENGOKU-STRUCTURE-AUTOTEST] cannot write report", t);
        }
        Constants.LOG.info("[SENGOKU-STRUCTURE-AUTOTEST] done: {}", LINES.get(LINES.size() - 1));
    }

    private static final class CaptureSource implements CommandSource {
        String message;

        @Override
        public void sendSystemMessage(Component component) {
            if (component != null) {
                message = component.getString();
            }
        }

        @Override
        public boolean acceptsSuccess() {
            return true;
        }

        @Override
        public boolean acceptsFailure() {
            return true;
        }

        @Override
        public boolean shouldInformAdmins() {
            return false;
        }
    }
}
