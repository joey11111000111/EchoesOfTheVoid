package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static hu.kovtamas.echoesofthevoid.GardenContent.*;

/** Show a quote, never take custody of the wings. Only the server can settle it. */
final class MendingMenu extends AbstractContainerMenu {
    record Quote(ItemStack wings, boolean affordable) {
        static final StreamCodec<RegistryFriendlyByteBuf,Quote> CODEC=StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Quote::wings, ByteBufCodecs.BOOL, Quote::affordable, Quote::new);
        boolean ready() { return affordable && wings.isDamaged(); }
    }
    static final ExtendedMenuType<MendingMenu,Quote> TYPE=new ExtendedMenuType<>(
            (id,inv,quote) -> new MendingMenu(id,null,quote,ItemStack.EMPTY),Quote.CODEC);
    static void register() { Registry.register(BuiltInRegistries.MENU,id("mend_wings"),TYPE); }

    final Quote quote;
    private final Shipwright smith;
    private final ItemStack original;

    private MendingMenu(int id, Shipwright smith, Quote quote, ItemStack original) {
        super(TYPE,id);
        this.smith=smith;
        this.quote=quote;
        this.original=original;
    }

    private static ItemStack wings(Player p) {
        // Holding a pair explicitly selects it. Otherwise prefer the equipped pair.
        if(p.getMainHandItem().is(Items.ELYTRA)) return p.getMainHandItem();
        var equipped=p.getItemBySlot(EquipmentSlot.CHEST);
        if(equipped.is(Items.ELYTRA) && equipped.isDamaged()) return equipped;
        if(p.getOffhandItem().is(Items.ELYTRA)) return p.getOffhandItem();
        var fallback=equipped.is(Items.ELYTRA) ? equipped : ItemStack.EMPTY;
        for(var item:p.getInventory().getNonEquipmentItems()) if(item.is(Items.ELYTRA)) {
            if(item.isDamaged()) return item;
            fallback=item;
        }
        return fallback;
    }

    private static ItemStack shard(Player p) {
        if(p.getOffhandItem().is(SHARD)) return p.getOffhandItem();
        for(var item:p.getInventory().getNonEquipmentItems()) if(item.is(SHARD)) return item;
        return ItemStack.EMPTY;
    }

    static void open(ServerPlayer visitor, Shipwright smith) {
        var original=wings(visitor);
        var quote=new Quote(original.copy(), !shard(visitor).isEmpty());
        visitor.openMenu(new ExtendedMenuProvider<Quote>() {
            @Override public Component getDisplayName() { return smith.getDisplayName(); }
            @Override public Quote getScreenOpeningData(ServerPlayer player) { return quote; }
            @Override public MendingMenu createMenu(int id, Inventory inv, Player player) {
                return new MendingMenu(id,smith,quote,original);
            }
        });
    }

    @Override public boolean stillValid(Player player) {
        return smith!=null && smith.isAlive() && player.isAlive() && !player.isSpectator()
                && player.level()==smith.level() && player.isWithinEntityInteractionRange(smith,1)
                && player.hasLineOfSight(smith);
    }

    @Override public boolean clickMenuButton(Player player, int action) {
        if(action!=0 || !(player instanceof ServerPlayer visitor) || visitor.containerMenu!=this) return false;
        var payment=shard(visitor);
        boolean ok=stillValid(visitor) && quote.ready() && !payment.isEmpty()
                && wings(visitor)==original && ItemStack.matches(original,quote.wings());
        if(ok) {
            original.setDamageValue(0);
            payment.shrink(1);
            visitor.getInventory().setChanged();
            var end=visitor.level();
            end.playSound(null,smith.blockPosition(),CHIME,SoundSource.NEUTRAL,.75f,1.25f);
            end.sendParticles(ParticleTypes.END_ROD,visitor.getX(),visitor.getY()+1,visitor.getZ(),16,.4,.45,.4,.02);
            visitor.sendOverlayMessage(Component.translatable("echoes_of_the_void.mend.done"));
        }
        visitor.closeContainer();
        visitor.inventoryMenu.broadcastChanges();
        return ok;
    }

    @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
}
