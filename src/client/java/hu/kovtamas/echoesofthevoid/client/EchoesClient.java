package hu.kovtamas.echoesofthevoid.client;

import hu.kovtamas.echoesofthevoid.EchoesOfTheVoid;
import hu.kovtamas.echoesofthevoid.WindBloomSound;
import net.fabricmc.api.ClientModInitializer;

public final class EchoesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WindBloomSound.register();
        EchoesOfTheVoid.LOGGER.info("Echoes of the Void client initialized");
    }
}
