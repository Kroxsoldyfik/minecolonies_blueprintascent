package de.blueprintascent;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Blueprint Ascent: Die eigentliche Arbeit passiert in den Mixins (Paket "mixin").
 */
@Mod(BlueprintAscent.MOD_ID)
public class BlueprintAscent
{
    public static final String MOD_ID = "blueprintascent";
    public static final Logger LOGGER = LoggerFactory.getLogger("BlueprintAscent");

    public BlueprintAscent()
    {
        LOGGER.info("Blueprint Ascent geladen");
    }
}
