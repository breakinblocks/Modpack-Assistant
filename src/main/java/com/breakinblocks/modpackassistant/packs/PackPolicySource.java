package com.breakinblocks.modpackassistant.packs;

import com.breakinblocks.modpackassistant.ModpackAssistant;
import com.breakinblocks.modpackassistant.config.PackConfig;
import net.minecraft.util.FileUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public final class PackPolicySource implements RepositorySource {
    private static final PackSource DEFAULT_GLOBAL = PackSource.create(UnaryOperator.identity(), true);
    private static final PackSource OPTIONAL_GLOBAL = PackSource.create(UnaryOperator.identity(), false);
    private final PackType type;
    private final PackConfig.Policy policy;
    private boolean safeMode;

    private PackPolicySource(PackType type) {
        this.type = type;
        this.policy = type == PackType.SERVER_DATA ? PackConfig.data() : PackConfig.resources();
    }

    public static void register(AddPackFindersEvent event) {
        if (!event.isTrusted()) event.addRepositorySource(new PackPolicySource(event.getPackType()));
    }

    public void setSafeMode(boolean safeMode) {
        this.safeMode = safeMode;
    }

    @Override
    public void loadPacks(Consumer<Pack> output) {
        if (type != PackType.SERVER_DATA || safeMode) return;
        Path root = FMLPaths.GAMEDIR.get();
        Path folder = root.resolve("datapacks");
        var validator = LevelStorageSource.parseValidator(root.resolve("allowed_symlinks.txt"));
        try {
            FileUtil.createDirectoriesSafe(folder);
            FolderRepositorySource.discoverPacks(folder, validator, (path, resources) -> {
                String name = path.getFileName().toString();
                String id = "global/" + name;
                boolean auto = policy.autoEnable() || policy.enableByDefault().contains(id);
                var location = new PackLocationInfo(id, Component.literal(name), auto ? DEFAULT_GLOBAL : OPTIONAL_GLOBAL, Optional.empty());
                var selection = new PackSelectionConfig(policy.required().contains(id), Pack.Position.TOP, false);
                Pack pack = Pack.readMetaAndCreate(location, resources, type, selection);
                if (pack != null) output.accept(pack);
            });
        } catch (IOException e) {
            ModpackAssistant.LOGGER.warn("Could not discover global datapacks in {}", folder, e);
        }
    }

    public static boolean isGlobal(Pack pack) {
        return pack.getPackSource() == DEFAULT_GLOBAL || pack.getPackSource() == OPTIONAL_GLOBAL;
    }

    public static boolean isOptionalOnly(Pack pack) {
        return pack != null && pack.getPackSource() == OPTIONAL_GLOBAL && !pack.isRequired();
    }

    public boolean requires(Pack pack) {
        if (pack == null || !pack.isRequired()) return false;
        return type == PackType.SERVER_DATA ? isGlobal(pack) : pack.getPackSource() == PackSource.DEFAULT
                && (policy.required().contains(pack.getId()) || policy.top().contains(pack.getId()));
    }

    public List<Pack> order(List<Pack> selected) {
        var ordered = PackOrder.apply(selected, policy.top(), type);
        if (ModpackAssistant.LOGGER.isDebugEnabled() && (!policy.top().isEmpty() || !policy.required().isEmpty()
                || ordered.stream().anyMatch(PackPolicySource::isGlobal))) {
            ModpackAssistant.LOGGER.debug("{} low-to-high pack order: {} (configured top: {}, required: {})",
                    type, ordered.stream().map(Pack::getId).toList(), policy.top(), policy.required());
        }
        return ordered;
    }

    public void reportMissing(Map<String, Pack> available) {
        if (safeMode) return;
        reportMissing(available, "required", policy.required());
        reportMissing(available, "top", policy.top());
        reportMissing(available, "compatible", policy.compatible());
        reportMissing(available, "enable_by_default", policy.enableByDefault());
    }

    private void reportMissing(Map<String, Pack> available, String field, List<String> ids) {
        for (String id : ids) {
            if (!available.containsKey(id)) {
                ModpackAssistant.LOGGER.warn("{} {}.{}: missing or unreadable pack {}", PackConfig.FILE,
                        type == PackType.SERVER_DATA ? "data_packs" : "resource_packs", field, id);
            }
        }
    }
}
