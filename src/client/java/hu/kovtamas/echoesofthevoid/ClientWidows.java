package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

/** Client-thread index shared by the encounter renderer and the music selector. */
final class ClientWidows {
    private static final List<Widow> bodies = new ArrayList<>();

    static void register() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof Widow w) bodies.add(w);
        });
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            // Entity IDs can be reused. Only retire this exact instance.
            if (entity instanceof Widow w) {
                w.releaseField();
                bodies.removeIf(b -> b == w);
            }
        });
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> {
            bodies.removeIf(w -> w.level() != level);
            WidowMusic.reset();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            bodies.clear();
            WidowMusic.reset();
        });
    }

    static final List<Widow> LOADED = java.util.Collections.unmodifiableList(bodies);

    private ClientWidows() {}
}
