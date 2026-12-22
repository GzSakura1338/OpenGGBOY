package me.ggboy.modules.movement;

import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.DisconnectEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.BlinkPlayerEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
public class Blink extends Module {
   public BooleanSetting antiSlow = new BooleanSetting("AntiSlow", "反神龟减速", false);
   public BooleanSetting pulse = new BooleanSetting("Pulse", "Releases packets at intervals", false);
   public NumberSetting factor = new NumberSetting("Factor", "The factor for packet intervals", new BooleanVisibility(this.pulse, true), 0.0F, 1.0F, 10.0F);
   public BooleanSetting render = new BooleanSetting("Render", "Renders the serverside player position", true);
   private boolean active;
   private final Queue<Packet> packets = new LinkedBlockingQueue<>();
   private BlinkPlayerEntity blinkPlayerEntity;

   @EventHandler
   public void onDisconnect(DisconnectEvent event) {
      this.setEnabled(false);
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         if (!this.packets.isEmpty()) {
            Iterator iterator = this.packets.iterator();

            while (iterator.hasNext()) {
               Packet packet2 = (Packet)iterator.next();
               mc.player.networkHandler.sendPacket(packet2);
            }

            this.packets.clear();
         }

         if (mc.world != null && this.blinkPlayerEntity != null) {
            mc.world.removeEntity(this.blinkPlayerEntity.getId(), RemovalReason.DISCARDED);
         }
      }
   }

   @Override
   public void onEnable() {
      if (mc.player != null && this.render.getValue()) {
         this.blinkPlayerEntity = new BlinkPlayerEntity(mc.player, mc.player.getGameProfile().getName(), 20.0F, true);
         this.blinkPlayerEntity.spawned = true;
         this.blinkPlayerEntity.removedFlag = true;
         this.blinkPlayerEntity.spawn();
      }
   }

   public Blink() {
      super("Blink", "Withholds packets from the server, creating clientside lag", ModuleCategory.MOVEMENT);
      this.setDescription("瞬移");
   }

   private void clearNegativeSpeedModifiers() {
      EntityAttributeInstance entityAttributeInstance = mc.player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
      if (entityAttributeInstance != null) {
         Iterator iterator = entityAttributeInstance.getModifiers().iterator();

         while (iterator.hasNext()) {
            EntityAttributeModifier entityAttributeModifier = (EntityAttributeModifier)iterator.next();
            if (entityAttributeModifier.value() < 0.0) {
               entityAttributeInstance.removeModifier(entityAttributeModifier);
            }
         }
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (mc.player != null && !mc.player.isRiding() && !this.active) {
         if (event.getPacket() instanceof PlayerActionC2SPacket
            || event.getPacket() instanceof PlayerMoveC2SPacket
            || event.getPacket() instanceof ClientCommandC2SPacket
            || event.getPacket() instanceof HandSwingC2SPacket
            || event.getPacket() instanceof PlayerInteractEntityC2SPacket
            || event.getPacket() instanceof PlayerInteractBlockC2SPacket
            || event.getPacket() instanceof PlayerInteractItemC2SPacket) {
            event.setCancelled(true);
            this.packets.add(event.getPacket());
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         this.clearNegativeSpeedModifiers();
         if (this.pulse.getValue() && this.packets.size() > this.factor.getValue().floatValue() * 10.0F) {
            this.active = true;
            if (!this.packets.isEmpty()) {
               for (Packet packet2 : this.packets) {
                  mc.player.networkHandler.sendPacket(packet2);
               }
            }

            this.packets.clear();
            this.active = false;
         }
      }
   }
}
