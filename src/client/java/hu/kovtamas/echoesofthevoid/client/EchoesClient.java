package hu.kovtamas.echoesofthevoid.client;

import hu.kovtamas.echoesofthevoid.EchoesOfTheVoid;
import hu.kovtamas.echoesofthevoid.WindBloomSound;
import hu.kovtamas.echoesofthevoid.VoidCurrents;
import hu.kovtamas.echoesofthevoid.WhaleRenderer;
import hu.kovtamas.echoesofthevoid.WhaleHud;
import net.fabricmc.api.ClientModInitializer;

public final class EchoesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WindBloomSound.register();
        VoidCurrents.register();
        WhaleRenderer.register();
        WhaleHud.register();
        EchoesOfTheVoid.LOGGER.info("Echoes of the Void client initialized");
    }
}
