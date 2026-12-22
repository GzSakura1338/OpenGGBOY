package me.ggboy.modules.movement;

import java.util.Arrays;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.mixins.accessors.PlayerMoveC2SPacketAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.NoFallMode;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
public class NoFall extends Module {
   public ModeSetting mode = new ModeSetting(
      "Mode", "The mode to prevent fall damage", NoFallMode.PACKET.name(), (String[])Arrays.stream(NoFallMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting fallDis = new NumberSetting("FallDis", "The fall distance to prevent fall damage", new ModeVisibility(this.mode, NoFallMode.GRIM.name()), 8, 0, 50);
   private double groundY;
   private boolean packetPatched = false;

   public double findGroundY() {
      for (int i = (int)Math.round(mc.player.getY()); i > 0; i--) {
         Box boundingBox = mc.player.getBoundingBox();
         Box box = new Box(boundingBox.minX, i - 1.0, boundingBox.minZ, boundingBox.maxX, i, boundingBox.maxZ);
         if (mc.world.isSpaceEmpty(box) && !(box.minY > mc.player.getY())) {
            return i;
         }
      }

      return 0.0;
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (mc.player != null && this.isFalling()) {
         if (event.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
            if (this.mode.getValue().equals(NoFallMode.PACKET.name())) {
               ((PlayerMoveC2SPacketAccessor)playerMoveC2SPacket).setOnGround(true);
            } else if (this.mode.getValue().equals(NoFallMode.ANTI.name())) {
               double d = playerMoveC2SPacket.getY(mc.player.getY());
               ((PlayerMoveC2SPacketAccessor)playerMoveC2SPacket).hookSetY(d + 0.1F);
            } else if (this.mode.getValue().equals(NoFallMode.STRICT.name()) && this.isCloseToGround() && mc.player.fallDistance >= 3.0F) {
               ClientPlayerEntity player = mc.player;
               double d2 = mc.player.getVelocity().getZ();
               double d3 = mc.player.getVelocity().getX();
               player.setVelocity(d3, 0.0, d2);
               ((PlayerMoveC2SPacketAccessor)playerMoveC2SPacket).hookSetY(this.groundY);
               mc.player.fallDistance = 0.0F;
            }
         }
      }
   }

   public NoFall() {
      super("NoFall", "无摔伤", ModuleCategory.MOVEMENT);
      this.setDescription("无摔伤");
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.isInWorld()) {
         if (!mc.player.isOnGround()
            && !mc.player.isGliding()
            && (
               !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                  || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
            )) {
            if (mc.player.fallDistance > mc.player.getSafeFallDistance()
               && mc.player.fallDistance > this.fallDis.getValue().intValue()
               && !this.packetPatched) {
               this.packetPatched = true;
            }
         } else {
            this.packetPatched = false;
         }

         if (this.isFalling() && !mc.player.isTouchingWater() && !mc.player.isInLava()) {
            if (Objects.equals(NoFallMode.LIMIT.name(), this.mode.getValue())) {
               if (mc.world.getRegistryKey() == World.NETHER) {
                  mc.player
                     .networkHandler
                     .sendPacket(new PositionAndOnGround(mc.player.getX(), 0.0, mc.player.getZ(), true, mc.player.horizontalCollision));
               } else {
                  mc.player.networkHandler.sendPacket(new PositionAndOnGround(0.0, 64.0, 0.0, true, mc.player.horizontalCollision));
               }

               mc.player.fallDistance = 0.0F;
            } else if (this.mode.getValue().equals(NoFallMode.GRIM.name()) && this.packetPatched) {
               mc.player
                  .networkHandler
                  .sendPacket(
                     new Full(
                        mc.player.getX(),
                        mc.player.getY() + 1.0E-10,
                        mc.player.getZ(),
                        mc.player.getYaw(),
                        mc.player.getPitch(),
                        true,
                        mc.player.horizontalCollision
                     )
                  );
            }
         } else {
            this.packetPatched = false;
         }
      }
   }

   @Override
   public void onEnable() {
      this.packetPatched = false;
   }

   private boolean isFalling() {
      return mc.player.prevY - mc.player.getSafeFallDistance() > 0.0
         && !mc.player.isOnGround()
         && !mc.player.isGliding()
         && !((ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class)).isEnabled();
   }

   public boolean isCloseToGround() {
      this.groundY = this.findGroundY() - 0.1;
      return mc.player.getY() - this.groundY < 3.0;
   }
}
