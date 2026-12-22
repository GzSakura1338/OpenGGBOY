package me.ggboy.modules.movement;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.EntityInfoUtils;
import net.minecraft.block.CobwebBlock;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class FastWeb extends Module {
   public ModeSetting mode = new ModeSetting(
      "Mode", "The method that will be used to speed you through webs.", "Normal", new String[]{"Normal", "Ignore", "Strong"}
   );
   public NumberSetting speed = new NumberSetting("Speed", "The speed at which you will fall through webs.", new ModeVisibility(this.mode, "Normal"), 3.0, 0.1, 10.0);
   public NumberSetting horizontal = new NumberSetting(
      "Horizontal", "The speed at which you will move horizontally.", new ModeVisibility(this.mode, "Strong"), 2.5, 0.1, 5.0
   );
   public NumberSetting vertical = new NumberSetting("Vertical", "The speed at which you will move vertically.", new ModeVisibility(this.mode, "Strong"), 2.5, 0.1, 5.0);
   public BooleanSetting sneak = new BooleanSetting("Sneak", "Only bypasses web slowdown when sneaking.", new ModeVisibility(this.mode, "Normal"), false);
   public BooleanSetting grim = new BooleanSetting("Grim", "Includes bypasses for the Grim anticheat.", false);
   public BooleanSetting pauseOnFly = new BooleanSetting("PauseOnFly", "飞行时暂停", false);
   public BooleanSetting onlyInterct = new BooleanSetting("OnlyInterct", "只对有碰撞的蜘蛛网进行处理", false);

   public List findNearbyCobwebs() {
      ArrayList list = new ArrayList();
      int i = 2;
      int i2 = 2;
      int i3 = 2;

      while (true) {
         BlockPos pos = mc.player.getBlockPos().add(i, i2, i3);
         if (mc.world.getBlockState(pos).getBlock() instanceof CobwebBlock
            && (!this.onlyInterct.getValue() || mc.player.getBoundingBox().intersects(new Box(pos)))) {
            list.add(pos);
         }

         i3--;

         while (i3 <= -2) {
            if (--i2 <= -2) {
               i--;

               do {
                  for (int i4 = 2; i4 > -2; i4--) {
                     for (int j = 2; j > -2; j--) {
                        pos = mc.player.getBlockPos().add(i, i4, j);
                        if (mc.world.getBlockState(pos).getBlock() instanceof CobwebBlock
                           && (!this.onlyInterct.getValue() || mc.player.getBoundingBox().intersects(new Box(pos)))) {
                           list.add(pos);
                        }
                     }
                  }
               } while (--i > -2);

               return list;
            }

            i3 = 2;
         }
      }
   }

   @EventHandler(priority = -1)
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null && mc.world != null) {
         if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
            Class<PacketMine> classValue = PacketMine.class;
            if (((PacketMine)GGBoyClient.moduleManager.getModule(classValue)).switchPending) {
               return;
            }
         }

         if (mc.options.sneakKey.isPressed() || !this.sneak.getValue()) {
            String value = this.mode.getValue();
            if (Objects.equals("Normal", value) && !mc.player.isOnGround() && EntityInfoUtils.isInCobweb(mc.player)) {
               mc.player
                  .setVelocity(
                     mc.player.getVelocity().x, mc.player.getVelocity().y - this.speed.getValue().doubleValue(), mc.player.getVelocity().z
                  );
            }

            label47:
            if (!this.grim.getValue() && !mc.player.isGliding()) {
               if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()) {
                  Class<FlyOnFirstTime> classValue2 = FlyOnFirstTime.class;
                  if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue2)).armorFly.getValue()) {
                     break label47;
                  }
               }

               if (!mc.options.jumpKey.isPressed() && (mc.player.isOnGround() || !EntityInfoUtils.isInCobweb(mc.player))) {
                  return;
               }
            }

            for (BlockPos pos : (Iterable<BlockPos>) (this.findNearbyCobwebs())) {
               sendSequencedPacket(
                  arg -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, BlockPos.ofFloored(mc.player.getPos()).withY(11451), Direction.DOWN, arg)
               );
               mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.DOWN));
            }
         }
      }
   }

   public FastWeb() {
      super("FastWeb", "Allows you to move quickly through webs.", ModuleCategory.MOVEMENT);
      this.setDescription("蜘蛛网不减速");
   }

   @Override
   public String getSuffix() {
      return this.mode.getValue();
   }
}
