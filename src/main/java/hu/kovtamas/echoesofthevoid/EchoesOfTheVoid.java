package hu.kovtamas.echoesofthevoid;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EchoesOfTheVoid implements ModInitializer {
    public static final String MOD_ID = "echoes_of_the_void";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        GardenContent.initialize();
        LOGGER.info("Echoes of the Void initialized");
    }
}
