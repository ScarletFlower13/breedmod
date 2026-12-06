package com.example.breedmod;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/breedmod.json —— GUI 布局与孵化参数。 */
public final class BreedConfig {

    public String title = "繁殖";
    public int rows = 3;
    public int parent1Slot = 10;
    public int parent2Slot = 14;
    public int confirmSlot = 22;
    public String fillerItem = "minecraft:gray_stained_glass_pane";
    public int hatchStepsPerCycle = 200;

    public static BreedConfig load() {
        BreedConfig config = new BreedConfig();
        Path path = FabricLoader.getInstance().getConfigDir().resolve("breedmod.json");

        if (!Files.exists(path)) {
            writeSample(path);
            return config;
        }

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("title")) {
                config.title = root.get("title").getAsString();
            }
            if (root.has("rows")) {
                config.rows = root.get("rows").getAsInt();
            }
            if (root.has("gui")) {
                JsonObject gui = root.getAsJsonObject("gui");
                if (gui.has("parent1_slot")) {
                    config.parent1Slot = gui.get("parent1_slot").getAsInt();
                }
                if (gui.has("parent2_slot")) {
                    config.parent2Slot = gui.get("parent2_slot").getAsInt();
                }
                if (gui.has("confirm_slot")) {
                    config.confirmSlot = gui.get("confirm_slot").getAsInt();
                }
                if (gui.has("filler")) {
                    config.fillerItem = gui.get("filler").getAsString();
                }
            }
            if (root.has("hatch") && root.getAsJsonObject("hatch").has("steps_per_cycle")) {
                config.hatchStepsPerCycle = root.getAsJsonObject("hatch").get("steps_per_cycle").getAsInt();
            }
        } catch (Throwable throwable) {
            System.out.println("[breedmod] could not read breedmod.json: " + throwable);
        }

        return config;
    }

    private static void writeSample(Path path) {
        String sample = "{\n"
                + "  \"title\": \"繁殖\",\n"
                + "  \"gui\": {\n"
                + "    \"parent1_slot\": 10,\n"
                + "    \"parent2_slot\": 14,\n"
                + "    \"confirm_slot\": 22,\n"
                + "    \"filler\": \"minecraft:gray_stained_glass_pane\"\n"
                + "  },\n"
                + "  \"hatch\": { \"steps_per_cycle\": 200 }\n"
                + "}\n";
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, sample, StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
        }
    }
}
