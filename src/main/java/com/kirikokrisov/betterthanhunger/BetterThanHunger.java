package com.kirikokrisov.betterthanhunger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.neoforged.fml.common.Mod;

/**
 * Main entry point for Better Than Hunger.
 *
 * Gameplay systems are registered from here as their implementation is added.
 */
@Mod(BetterThanHunger.MOD_ID)
public final class BetterThanHunger {
    public static final String MOD_ID = "betterthanhunger";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public BetterThanHunger() {
        LOGGER.info("Better Than Hunger initialized.");
    }
}
