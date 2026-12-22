package me.ggboy.modules.player;

import java.util.Iterator;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class BoxReplenish extends Module {
   public NumberSetting range = new NumberSetting("range", "范围", 4.0F, 1.0F, 6.0F);
   private boolean pendingBreak = false;
   private BlockPos pos = null;

   public BoxReplenish() {
      super("BoxReplenish", "自动放置末影箱并打开箱子", ModuleCategory.PLAYER);
      this.setDescription("末影箱补给");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (mc.currentScreen != null) {
            this.setEnabled(false);
         } else {
            for (BlockPos pos : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.range.getValue().floatValue()))) {
               if (mc.world.getBlockState(pos).getBlock().asItem() == Items.ENDER_CHEST
                  && (
                     mc.world.getBlockState(pos.up()).getBlock().asItem() == Items.AIR
                        || mc.world.getBlockState(pos.up()).getBlock().asItem() == Items.ENDER_CHEST
                  )) {
                  if (mc.player.isSneaking()) {
                     mc.options.sneakKey.setPressed(false);
                  } else {
                     mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
                  }

                  GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(pos), (float)AngleUtils.getPitchTo(pos)));
                  mc.interactionManager
                     .interactBlock(
                        mc.player, Hand.MAIN_HAND, new BlockHitResult(new Vec3d(pos.toCenterPos().toVector3f()), this.getClosestFace(pos), pos, false)
                     );
                  return;
               }
            }

            int i = InventoryUtils.findItems(Items.ENDER_CHEST).slot();
            if (i == -1) {
               this.sendInfoMessage("no ender chest found!");
               this.setEnabled(true);
            } else {
               if (this.pendingBreak && this.pos != null) {
                  if (PlayerUtils.distanceTo(this.pos) > this.range.getValue().floatValue()) {
                     this.pendingBreak = false;
                     this.pos = null;
                     return;
                  }

                  if (mc.player.isSneaking()) {
                     mc.options.sneakKey.setPressed(false);
                  } else {
                     ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                     ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY);
                     networkHandler.sendPacket(clientCommandC2SPacket);
                  }

                  GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(this.pos), (float)AngleUtils.getPitchTo(this.pos)));
                  mc.interactionManager
                     .interactBlock(
                        mc.player,
                        Hand.MAIN_HAND,
                        new BlockHitResult(new Vec3d(this.pos.toCenterPos().toVector3f()), this.getClosestFace(this.pos), this.pos, false)
                     );
                  this.setEnabled(false);
               } else {
                  int i2 = mc.player.getInventory().selectedSlot;
                  Iterator iterator = MiningUtils.getBlocksInRange(this.range.getValue().floatValue()).iterator();

                  while (iterator.hasNext()) {
                     BlockPos pos2 = (BlockPos)iterator.next();
                     if (PlacementUtils.hasPlaceDirection(pos2, true) && MiningUtils.canPlaceObsidian(pos2)) {
                        ClientWorld world = mc.world;
                        BlockPos pos3 = pos2.up();
                        if (world.getBlockState(pos3).getBlock().asItem() == Items.AIR) {
                           if (i < 9) {
                              InventoryUtils.selectHotbarSlot(i);
                              PlacementUtils.canPlaceAt(pos2, true, true);
                              InventoryUtils.selectHotbarSlot(i2);
                           } else {
                              InventoryUtils.swapWithSelectedSlot(i);
                              PlacementUtils.canPlaceAt(pos2, true, true);
                              InventoryUtils.swapWithSelectedSlot(i);
                           }

                           this.pendingBreak = true;
                           this.pos = pos2;
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public Direction getClosestFace(BlockPos pos) {
      Direction direction = null;
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (0 < i) {
         Direction direction2 = values[0];
         Vec3d toCenterPos = pos.offset(direction2).toCenterPos();
         double d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;
            direction = direction2;

            while (++i2 < i) {
               direction2 = values[i2];
               toCenterPos = pos.offset(direction2).toCenterPos();
               d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
               if (doubleValue == null) {
                  continue outerLoop;
               }

               if (d < doubleValue) {
                  doubleValue = d;
                  direction = direction2;
               }
            }

            return direction;
         }
      } else {
         return direction;
      }
   }

   @Override
   public void onDisable() {
      this.pendingBreak = false;
      this.pos = null;
   }
}
