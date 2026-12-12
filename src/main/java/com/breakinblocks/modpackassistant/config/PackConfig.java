package com.breakinblocks.modpackassistant.config;

import com.breakinblocks.modpackassistant.ModpackAssistant;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

import java.util.LinkedHashSet;
import java.util.List;

public final class PackConfig {
    public static final String FILE = "modpackassistant-packs.toml";
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ConfigValue<List<? extends String>> RESOURCE_REQUIRED;
    private static final ConfigValue<List<? extends String>> RESOURCE_TOP;
    private static final ConfigValue<List<? extends String>> RESOURCE_COMPATIBLE;
    private static final ConfigValue<List<? extends String>> DATA_REQUIRED;
    private static final ConfigValue<List<? extends String>> DATA_TOP;
    private static final ConfigValue<List<? extends String>> DATA_DEFAULT;
    private static final ModConfigSpec.BooleanValue AUTO_ENABLE;
    public static final ModConfigSpec SPEC;

    static {
        BUILDER.push("resource_packs");
        RESOURCE_REQUIRED = ids("required", "file/", "Always select these local resource packs. Players can reorder them.");
        RESOURCE_TOP = ids("top", "file/", "Require these packs in low-to-high priority order. Last wins.");
        RESOURCE_COMPATIBLE = ids("compatible", "file/", "Treat these resource pack formats as compatible. Does not select them.");
        BUILDER.pop();
        BUILDER.push("data_packs");
        AUTO_ENABLE = BUILDER.comment("Enable newly discovered global datapacks by default. Worlds may disable them.")
                .gameRestart().define("auto_enable", true);
        DATA_DEFAULT = ids("enable_by_default", "global/", "Also enable these new globals by default when auto_enable is false.");
        DATA_REQUIRED = ids("required", "global/", "Require these global datapacks outside safe mode.");
        DATA_TOP = ids("top", "global/", "Order enabled global datapacks from low to high priority. Last wins.");
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private PackConfig() {}

    private static ConfigValue<List<? extends String>> ids(String key, String prefix, String comment) {
        return BUILDER.comment(comment, "Use exact IDs such as " + prefix + "MyPack.zip or " + prefix + "MyFolder.")
                .gameRestart().defineListAllowEmpty(key, List.<String>of(), () -> prefix + "MyPack.zip",
                        value -> value instanceof String id && id.startsWith(prefix) && id.length() > prefix.length()
                                && id.indexOf('/', prefix.length()) < 0 && !id.contains("\\"));
    }

    public record Policy(List<String> required, List<String> top, List<String> compatible,
                         List<String> enableByDefault, boolean autoEnable) {}

    // STARTUP config has loaded by the first normal pack discovery. Use one policy throughout this launch.
    private static class Snapshot {
        static final Policy RESOURCE = new Policy(read(RESOURCE_REQUIRED), read(RESOURCE_TOP),
                read(RESOURCE_COMPATIBLE), List.of(), false);
        static final Policy DATA = new Policy(read(DATA_REQUIRED), read(DATA_TOP), List.of(),
                read(DATA_DEFAULT), AUTO_ENABLE.get());
    }

    public static Policy resources() { return Snapshot.RESOURCE; }
    public static Policy data() { return Snapshot.DATA; }

    private static List<String> read(ConfigValue<List<? extends String>> value) {
        var ids = new LinkedHashSet<String>();
        for (String id : value.get()) {
            if (!ids.add(id)) {
                ModpackAssistant.LOGGER.warn("{}: duplicate {} in {} (first occurrence wins)", FILE, id, value.getPath());
            }
        }
        return List.copyOf(ids);
    }
}
