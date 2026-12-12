package hu.kovtamas.echoesofthevoid.client;

import hu.kovtamas.echoesofthevoid.EchoesOfTheVoid;
import net.fabricmc.api.ClientModInitializer;

public final class EchoesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EchoesOfTheVoid.LOGGER.info("Echoes of the Void client initialized");
    }
}
