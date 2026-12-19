package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperUnbakedModel;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

import static java.lang.Math.*;

/** The item and both block states share a mesh baked once per resource reload. */
public final class SkyAnchorModel {
    static final ExtraModelKey<QuadCollection> GEM = ExtraModelKey.create(() -> "Sky Anchor crystal");
    static final ExtraModelKey<QuadCollection> FRAME = ExtraModelKey.create(() -> "Sky Anchor cradle");

    public static void register() {
        var idle = GardenContent.id("block/ebb_core");
        var awake = GardenContent.id("block/ebb_awake");
        ModelLoadingPlugin.register(plugin -> {
            plugin.addModel(FRAME, new SimpleUnbakedExtraModel<>(awake, (model, baker) ->
                    model.bakeTopGeometry(model.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY)));
            plugin.addModel(GEM, new SimpleUnbakedExtraModel<>(awake, (model, baker) ->
                    new SkyAnchorModel(model.resolveParticleMaterial(model.getTopTextureSlots(), baker), true).gem()));
            plugin.modifyModelOnLoad().register((model, context) -> {
                boolean lit = context.id().equals(awake);
                if (!lit && !context.id().equals(idle)) return model;
                return new WrapperUnbakedModel(model) {
                    @Override public UnbakedGeometry geometry() {
                        return (slots, baker, state, name) -> new SkyAnchorModel(
                                baker.materials().resolveSlot(slots, "particle", name), lit).build();
                    }
                };
            });
        });
        BlockEntityRenderers.register(GardenContent.RESERVOIR, context -> new SkyAnchorRenderer());
    }

    private final QuadCollection.Builder mesh = new QuadCollection.Builder();
    private final BakedQuad.MaterialInfo stone, light;
    private final long[] uv = new long[16];
    private final boolean lit;

    private SkyAnchorModel(Material.Baked material, boolean lit) {
        this.lit = lit;
        var sprite = material.sprite();
        stone = BakedQuad.MaterialInfo.of(material, sprite.transparency(), -1, false, 0);
        light = BakedQuad.MaterialInfo.of(material, sprite.transparency(), -1, false, lit ? 15 : 7);
        for (int i=0; i<16; i++) {
            uv[i] = UVPair.pack(sprite.getU((i%4+.5f)/4), sprite.getV((i/4+.5f)/4));
        }
    }

    // Local dimensions in sixteenths of a block, with the origin under the gem.
    private static Vector3f point(double angle, double radius, double y, double tangent) {
        return new Vector3f((float)(8+radius*cos(angle)-tangent*sin(angle)), (float)y,
                (float)(8+radius*sin(angle)+tangent*cos(angle))).div(16);
    }

    private void face(Vector3f a, Vector3f b, Vector3f c, int color) {
        var n = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
        if (n.lengthSquared() < 1e-12f) return;
        long tex = uv[color];
        var normal = Direction.getApproximateNearest(n.x,n.y,n.z);
        mesh.addUnculledFace(new BakedQuad(a,b,c,c,tex,tex,tex,tex,normal,
                color>=5 && color<=7 ? light : stone));
    }

    private void join(Vector3f[] lower, Vector3f[] upper, int... colors) {
        for (int i=0; i<lower.length; i++) {
            int j = (i+1)%lower.length;
            int color = colors[i%colors.length];
            face(lower[i],upper[i],upper[j],color);
            face(lower[i],upper[j],lower[j],color);
        }
    }

    private static Vector3f[] ring(double y, double radius) {
        Vector3f[] points = new Vector3f[6];
        for (int i=0; i<6; i++) points[i] = point(i*PI/3,radius,y,0);
        return points;
    }

    // Kites in cross section give each swept arm a sharp spine and a hollow inner face.
    private static Vector3f[] blade(double angle, double y, double radius, double depth, double width) {
        return new Vector3f[]{point(angle,radius+depth,y,0),point(angle,radius,y,width),
                point(angle,radius-depth,y,0),point(angle,radius,y,-width)};
    }

    private QuadCollection build() {
        // Low, bevelled socket, with a narrow brass fillet.
        var foot = ring(0,5.3);
        var lip = ring(.8,5.8);
        var neck = ring(1.25,5.6);
        var seat = ring(3.4,3);
        join(ring(0,0),foot,0);
        join(foot,lip,0,1);
        join(lip,neck,10,9,11);
        join(neck,seat,2,1,3);
        join(seat,ring(3.8,1.9),4,3);
        join(ring(3.8,1.9),ring(3.8,0),lit ? 6 : 5);

        for (int i=0; i<3; i++) {
            double a = i*2*PI/3;
            var root = blade(a-.38,1.55,3.8,1.2,1.6);
            var elbow = blade(a-.17,5.6,6,1.85,3.05);
            var rim = blade(a,9.3,6.45,1.42,2.1);
            var band = blade(a+.035,9.85,6.4,1.38,1.95);
            var peak = blade(a+.38,14.9,5.3,0,0);
            join(root,elbow,2,1,3,1);
            join(elbow,rim,3,1,4,2);
            join(rim,band,10,9,11,9);
            join(band,peak,2,4,5,3);
            // A slim luminous vein down the outward ridge.
            var ridge = point(a-.17,7.92,5.6,0);
            var l = point(a-.17,7.71,5.6,-.38);
            var r = point(a-.17,7.71,5.6,.38);
            face(l,rim[0],ridge,5);
            face(ridge,rim[0],r,lit ? 7 : 6);
            face(l,ridge,root[0],4);
            face(ridge,r,root[0],5);
        }

        // The active crystal is drawn separately so the pedestal stays fixed.
        return lit ? mesh.build() : gem();
    }

    private QuadCollection gem() {
        // Suspended seed with a bright equator and a dark, pointed keel.
        var belly = ring(10.3,3.55);
        var edge = ring(10.85,3.55);
        var cap = ring(12.5,2.35);
        join(ring(5.25,0),belly,3,5,2,4,5,4);
        join(belly,edge,lit ? 7 : 6);
        join(edge,cap,6,4,5);
        join(cap,ring(13.45,0),7,6,5);
        return mesh.build();
    }
}
