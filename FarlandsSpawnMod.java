package com.example.farlandsspawn;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FarlandsSpawnMod implements ModInitializer {
    public static final String MOD_ID = "farlandsspawn";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("[Farlands Spawn] 模组已加载：边境之地将从距离出生点(0,0)约 1000 格处开始生成并一直延续。");
    }
}