package com.example.echocompass;

import com.example.echocompass.event.DeathHandler;
import com.example.echocompass.item.EchoCompassItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EchoCompassMod implements ModInitializer {
    public static final String MOD_ID = "echocompass";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item ECHO_COMPASS = new EchoCompassItem(
            new FabricItemSettings().maxCount(1)
    );

    @Override
    public void onInitialize() {
        Registry.register(
                Registries.ITEM,
                new Identifier(MOD_ID, "echo_compass"),
                ECHO_COMPASS
        );

        // Добавляем предмет во вкладку «Инструменты и приспособления»
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(ECHO_COMPASS);
        });

        DeathHandler.register();
        LOGGER.info("Эхо-компас инициализирован!");
    }
}
