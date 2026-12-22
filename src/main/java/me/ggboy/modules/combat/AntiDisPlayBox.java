package me.ggboy.modules.combat;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.PlayerPart;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
public class AntiDisPlayBox extends Module {
   public AntiDisPlayBox() {
      super("AntiDisPlayBox", "敲掉脚下的展示框", ModuleCategory.COMBAT);
      this.setDescription("敲掉脚下展示框");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof ItemFrameEntity
               && PlayerUtils.distanceTo(entity) < 3.0
               && (entity.getBlockPos().equals(mc.player.getBlockPos()) || entity.getBlockPos().equals(mc.player.getBlockPos().up()))) {
               GGBoyClient.rotationPacketSender
                  .sendRotation(new Rotation((float)AngleUtils.getYawTo(entity), (float)AngleUtils.getTargetY(entity, PlayerPart.Body)).setPriority(10));
               ItemFrameEntity itemFrameEntity = (ItemFrameEntity)entity;
               if (!itemFrameEntity.getHeldItemStack().isEmpty()) {
                  mc.interactionManager.attackEntity(mc.player, entity);
               }

               mc.interactionManager.attackEntity(mc.player, entity);
               mc.player.swingHand(Hand.MAIN_HAND);
               GGBoyClient.rotationPacketSender.syncRotation();
            }

            if (entity instanceof PaintingEntity
               && PlayerUtils.distanceTo(entity) < 3.0
               && (
                  entity.getBoundingBox().intersects(new Box(mc.player.getBlockPos()))
                     || entity.getBoundingBox().intersects(new Box(mc.player.getBlockPos().up()))
               )) {
               GGBoyClient.rotationPacketSender
                  .sendRotation((new Rotation((float)AngleUtils.getYawTo(entity), (float)AngleUtils.getTargetY(entity, PlayerPart.Body))).setPriority(10));
               mc.interactionManager.attackEntity(mc.player, entity);
               mc.player.swingHand(Hand.MAIN_HAND);
               GGBoyClient.rotationPacketSender.syncRotation();
            }
         }
      }
   }
}
