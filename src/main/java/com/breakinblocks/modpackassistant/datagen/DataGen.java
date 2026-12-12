package com.breakinblocks.modpackassistant.datagen;

import com.breakinblocks.modpackassistant.ModpackAssistant;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = ModpackAssistant.MOD_ID)
public final class DataGen {
    private DataGen() {
    }

    @SubscribeEvent
    public static void gather(GatherDataEvent.Client event) {
        event.addProvider(LangProvider::new);
        event.addProvider(output -> new EntityTagProvider(output, event.registries()));
    }
}
