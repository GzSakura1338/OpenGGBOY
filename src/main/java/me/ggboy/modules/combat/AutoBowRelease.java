package me.ggboy.modules.combat;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.network.PacketUtils;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
public class AutoBowRelease extends Module {
   public NumberSetting ticks = new NumberSetting("Ticks", "The number of ticks that have to be waited for before releasing the bow.", 3, 0, 20);

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (!((SelfBow)GGBoyClient.moduleManager.getModule(SelfBow.class)).isEnabled()) {
         if ((mc.player.getOffHandStack().getItem() == Items.BOW || mc.player.getMainHandStack().getItem() == Items.BOW)
            && mc.player.isUsingItem()
            && mc.player.getItemUseTime() >= this.ticks.getValue().intValue()) {
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, mc.player.getHorizontalFacing()));
            PacketUtils.sendSequencedPacket(
               arg -> new PlayerInteractItemC2SPacket(
                  mc.player.getOffHandStack().getItem() == Items.BOW ? Hand.OFF_HAND : Hand.MAIN_HAND,
                  arg,
                  mc.player.getYaw(),
                  mc.player.getPitch()
               )
            );
            mc.player.stopUsingItem();
         }
      }
   }

   public AutoBowRelease() {
      super("AutoBowRelease", "Automatically releases your bow after a certain amount of time has passed.", ModuleCategory.COMBAT);
      this.setDescription("自动放箭");
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.ticks.getValue().intValue());
   }
}
