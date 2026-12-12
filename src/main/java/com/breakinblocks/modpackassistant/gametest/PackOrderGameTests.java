package com.breakinblocks.modpackassistant.gametest;

import com.breakinblocks.modpackassistant.ModpackAssistant;
import com.breakinblocks.modpackassistant.packs.PackOrder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@GameTestHolder(ModpackAssistant.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PackOrderGameTests {
    @GameTest(template = CoreGameTests.EMPTY, batch = "pack_priority")
    public static void configuredOrderSurvivesSavedSelections(GameTestHelper helper) {
        Pack base = pack("file/Base", PackSource.DEFAULT);
        Pack apple = pack("file/Apple", PackSource.DEFAULT).withChildren(List.of(pack("child", PackSource.DEFAULT)));
        Pack child = apple.getChildren().getFirst();
        Pack zulu = pack("file/Zulu", PackSource.DEFAULT);
        Pack overlay = pack("server/download", PackSource.SERVER);
        var saved = List.of(zulu, overlay, apple, child, base);
        var pins = List.of(apple.getId(), "file/Missing", zulu.getId());
        var ordered = PackOrder.apply(saved, pins, PackType.CLIENT_RESOURCES);
        helper.assertTrue(ordered.equals(List.of(base, apple, child, zulu, overlay)), "configured pins, children and server overlay");
        helper.assertTrue(PackOrder.apply(ordered, pins, PackType.CLIENT_RESOURCES).equals(ordered), "reload is idempotent");
        helper.assertTrue(PackOrder.apply(saved, pins.reversed(), PackType.CLIENT_RESOURCES)
                .equals(List.of(base, zulu, apple, child, overlay)), "reversed policy changes the winner");
        helper.assertTrue(PackOrder.apply(saved, pins, PackType.SERVER_DATA).equals(saved), "client pins do not alter server data");
        helper.succeed();
    }

    private static Pack pack(String id, PackSource source) {
        var location = new PackLocationInfo(id, Component.literal(id), source, Optional.empty());
        var metadata = new Pack.Metadata(Component.empty(), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of(), false);
        return new Pack(location, new PathPackResources.PathResourcesSupplier(Path.of(".")), metadata,
                new PackSelectionConfig(false, Pack.Position.TOP, false));
    }
}
