package me.ggboy.modules.misc;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.mixins.accessors.CustomPayloadC2SPacketAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.StringSetting;
import net.minecraft.network.packet.BrandCustomPayload;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
public class Handshake extends Module {
   public StringSetting brand = new StringSetting("Brand", "The brand that the server will think you are playing on.", "vanilla");

   public Handshake() {
      super("Handshake", "Spoofs your client handshake to make the server think that you are playing on a different client.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("挥手");
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (mc.player != null && mc.world != null) {
         if (event.getPacket() instanceof CustomPayloadC2SPacket customPayloadC2SPacket) {
            if (!customPayloadC2SPacket.payload().getId().id().equals(BrandCustomPayload.ID.id())) {
               return;
            }

            CustomPayloadC2SPacketAccessor customPayloadC2SPacketAccessor = (CustomPayloadC2SPacketAccessor)(Object)customPayloadC2SPacket;
            BrandCustomPayload brandCustomPayload = new BrandCustomPayload(this.brand.getValue());
            customPayloadC2SPacketAccessor.setPayload(brandCustomPayload);
         }
      }
   }
}
