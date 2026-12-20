package me.micahcode.sweaty;

//? if neoforge {
/*import me.micahcode.sweaty.hud.HudElements;
import me.micahcode.sweaty.server.ServerChannel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(value = "sweaty", dist = Dist.CLIENT)
public final class SweatyNeoForge {
    public SweatyNeoForge(IEventBus bus) {
        bus.addListener(RegisterPayloadHandlersEvent.class, ServerChannel::register);
        bus.addListener(RegisterGuiLayersEvent.class, event -> event.registerBelow(VanillaGuiLayers.BOSS_OVERLAY,
                Identifier.fromNamespaceAndPath("sweaty", "huds"), SweatyNeoForge::renderHuds));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> ServerChannel.announce(event.getPlayer().connection));
    }

    //? if <26.4
    private static void renderHuds(GuiGraphics graphics, net.minecraft.client.DeltaTracker delta) {
    //? if >=26.4
    private static void renderHuds(GuiGraphics graphics) {
        //? if <26.2
        if (!Minecraft.getInstance().options.hideGui) HudElements.render(graphics);
        //? if >=26.2
        if (!Minecraft.getInstance().gui.hud.isHidden()) HudElements.render(graphics);
    }
}
*///?}
