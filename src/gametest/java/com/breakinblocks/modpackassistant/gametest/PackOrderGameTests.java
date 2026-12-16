package com.breakinblocks.modpackassistant.gametest;

import com.breakinblocks.modpackassistant.ModpackAssistant;
import com.breakinblocks.modpackassistant.packs.PackOrder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.nio.file.Path;
import java.util.List;

@GameTestHolder(ModpackAssistant.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PackOrderGameTests {
    @GameTest(template = CoreGameTests.EMPTY, batch = "pack_priority")
    public static void configuredOrderSurvivesSavedSelections(GameTestHelper helper) {
        Pack base = pack("file/Base", PackSource.DEFAULT);
        Pack apple = pack("file/Apple", PackSource.DEFAULT);
        Pack zulu = pack("file/Zulu", PackSource.DEFAULT);
        Pack overlay = pack("server", PackSource.SERVER);
        var saved = List.of(zulu, overlay, apple, base);
        var pins = List.of(apple.getId(), "file/Missing", zulu.getId());
        var ordered = PackOrder.apply(saved, pins, PackType.CLIENT_RESOURCES);
        helper.assertTrue(ordered.equals(List.of(base, apple, zulu, overlay)), "configured pins and server overlay");
        helper.assertTrue(PackOrder.apply(ordered, pins, PackType.CLIENT_RESOURCES).equals(ordered), "reload is idempotent");
        helper.assertTrue(PackOrder.apply(saved, List.of(zulu.getId(), apple.getId()), PackType.CLIENT_RESOURCES)
                .equals(List.of(base, zulu, apple, overlay)), "reversed policy changes the winner");
        helper.assertTrue(PackOrder.apply(saved, pins, PackType.SERVER_DATA).equals(saved), "client pins do not alter server data");
        helper.succeed();
    }

    private static Pack pack(String id, PackSource source) {
        var metadata = new Pack.Info(Component.literal(id), 15, FeatureFlagSet.of());
        return Pack.create(id, Component.literal(id), false, name -> new PathPackResources(name, Path.of("."), false),
                metadata, PackType.CLIENT_RESOURCES, Pack.Position.TOP, false, source);
    }
}
