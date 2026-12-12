package com.breakinblocks.modpackassistant.packs;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

public final class PackOrder {
    private PackOrder() {}

    public static List<Pack> apply(List<Pack> selected, List<String> pins, PackType type) {
        if (pins.isEmpty()) return selected;
        var roots = new LinkedHashMap<String, Pack>();
        for (Pack pack : selected) {
            boolean eligible = type == PackType.CLIENT_RESOURCES
                    ? pack.getPackSource() == PackSource.DEFAULT : PackPolicySource.isGlobal(pack);
            if (eligible && pins.contains(pack.getId()) && !pack.isHidden()) roots.put(pack.getId(), pack);
        }
        if (roots.isEmpty()) return selected;

        var moved = new HashSet<Pack>();
        var ordered = new ArrayList<Pack>();
        for (String id : pins) {
            Pack root = roots.get(id);
            if (root != null) {
                if (moved.add(root)) ordered.add(root);
            }
        }
        var result = new ArrayList<>(selected);
        result.removeAll(moved);
        // Downloaded multiplayer or bundled world overlays take precedence over all local assets.
        var overlays = new ArrayList<Pack>();
        if (type == PackType.CLIENT_RESOURCES) {
            for (Pack pack : result) {
                if (pack.getId().equals("server") && (pack.getPackSource() == PackSource.SERVER || pack.getPackSource() == PackSource.WORLD)) {
                    overlays.add(pack);
                }
            }
            result.removeAll(overlays);
        }
        result.addAll(ordered);
        result.addAll(overlays);
        return List.copyOf(result);
    }
}
