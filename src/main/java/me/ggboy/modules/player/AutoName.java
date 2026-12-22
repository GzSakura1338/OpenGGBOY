package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.NameUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
public class AutoName extends Module {
   public NumberSetting range = new NumberSetting("Range", "距离", 4, 1.0F, 8.0F);
   public NumberSetting delay = new NumberSetting("Delay", "延迟", 0, 0, 20);
   public NumberSetting times = new NumberSetting("Times", "次数", 1, 1, 20);
   public int delayTicks = 0;

   public AutoName() {
      super("AutoName", "自动命名", ModuleCategory.PLAYER);
      this.setDescription("自动命名");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.delayTicks < this.delay.getValue().intValue()) {
            this.delayTicks++;
         } else {
            this.delayTicks = 0;
            ArrayList list = new ArrayList();
            Iterator iterator = mc.world.getEntities().iterator();

            while (iterator.hasNext()) {
               Entity entity = (Entity)iterator.next();
               if (entity instanceof LivingEntity
                  && entity != mc.player
                  && entity.isAlive()
                  && !(entity instanceof PlayerEntity)
                  && PlayerUtils.distanceTo(entity) < this.range.getValue().floatValue()
                  && !entity.hasCustomName()) {
                  list.add((LivingEntity)entity);
               }
            }

            if (!list.isEmpty()) {
               int i = Math.min(((List)list).size(), this.times.getValue().intValue());
               int i2 = InventoryUtils.indexOfItem(Items.NAME_TAG);
               if (i2 != -1) {
                  for (int i3 = 0; i3 < i; i3++) {
                     InventoryUtils.swapWithSelectedSlot(i2);
                     LivingEntity entity2 = (LivingEntity)list.get(i3);
                     GGBoyClient.rotationPacketSender.sendRotation(new Rotation(entity2.getEyePos()).setPriority(15));
                     sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
                     mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.interact(entity2, mc.player.isSneaking(), Hand.MAIN_HAND));
                     NameUtils.triggerRightClick();
                     GGBoyClient.rotationPacketSender.syncRotation();
                     PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                     InventoryUtils.swapWithSelectedSlot(i2);
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.delayTicks = 0;
   }
}
