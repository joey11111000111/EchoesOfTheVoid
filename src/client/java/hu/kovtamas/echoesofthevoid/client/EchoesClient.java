package hu.kovtamas.echoesofthevoid.client;

import hu.kovtamas.echoesofthevoid.EchoesOfTheVoid;
import hu.kovtamas.echoesofthevoid.LensZoom;
import hu.kovtamas.echoesofthevoid.WindBloomSound;
import hu.kovtamas.echoesofthevoid.VoidCurrents;
import hu.kovtamas.echoesofthevoid.WhaleRenderer;
import hu.kovtamas.echoesofthevoid.StatusHud;
import hu.kovtamas.echoesofthevoid.SpiritRenderer;
import net.fabricmc.api.ClientModInitializer;
import hu.kovtamas.echoesofthevoid.MendingScreen;

public final class EchoesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LensZoom.register();
        hu.kovtamas.echoesofthevoid.SkyAnchorModel.register();
        WindBloomSound.register();
        VoidCurrents.register();
        WhaleRenderer.register();
        StatusHud.register();
        SpiritRenderer.register();
        MendingScreen.register();
        hu.kovtamas.echoesofthevoid.EbbScreen.register();
        EchoesOfTheVoid.LOGGER.info("Echoes of the Void client initialized");
    }
}
