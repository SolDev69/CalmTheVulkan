package dev.solcraft.calmthevulkan;

import net.fabricmc.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CalmTheVulkan implements ModInitializer {
    public static final Logger LOGGER = LogManager.getLogger();
    @Override
    public void onInitialize() {
        LOGGER.info("[CalmTheVulkan/SolDev] Loading CalmTheVulkan...");
        LOGGER.info("[CalmTheVulkan/SolDev] ChatGPT did the mixins btw, I've been making sure these mixins don't break.");
    }
}
