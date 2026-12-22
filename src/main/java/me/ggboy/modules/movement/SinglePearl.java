package me.ggboy.modules.movement;

import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.MutableVec3d;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityMoveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwitchMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.ArmorSlot;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.Rotation;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.EntityPose;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
public class SinglePearl extends Module {
   private boolean jumped = false;
   private boolean elytraEquipped = false;
   public NumberSetting pitch = new NumberSetting("pitch", "角度", 70, 0, 90);
   public BooleanSetting jump = new BooleanSetting("jump", "是否跳", false);
   private boolean pendingJump = false;
   private boolean falling = false;

   public SinglePearl() {
      super("SinglePearl", "单坑起飞", ModuleCategory.MOVEMENT);
      this.setDescription("单坑起飞");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         int i = HotbarUtils.findLastItemSlot(Items.ENDER_PEARL);
         if (i == -1) {
            this.sendInfoMessage("未找到珍珠。。。");
            this.setEnabled(false);
         } else {
            if (!this.falling && mc.player.prevY - mc.player.getY() > 0.0) {
               this.falling = true;
            }

            if (!this.jumped && !this.pendingJump && this.jump.getValue()) {
               mc.player.jump();
               this.pendingJump = true;
            }

            if (this.elytraEquipped && !mc.player.isGliding() && mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA) {
               mc.player.jump();
            }

            if (mc.player.isGliding() && mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA) {
               if (HotbarUtils.findLastItemSlot(Items.FIREWORK_ROCKET) == -1) {
                  this.sendInfoMessage("未找到烟花火箭。。。");
                  this.setEnabled(false);
                  return;
               }

               ((OffFireWork)GGBoyClient.moduleManager.getModule(OffFireWork.class)).useFirework();
               this.setEnabled(false);
            }

            if (this.jumped && !this.elytraEquipped) {
               if (mc.player.getInventory().getArmorStack(2).isEmpty() || mc.player.getInventory().getArmorStack(2).getItem() instanceof ArmorItem) {
                  if (mc.currentScreen != null) {
                     mc.currentScreen.close();
                  }

                  if (HotbarUtils.findLastItemSlot(Items.ELYTRA) != -1) {
                     int i2 = HotbarUtils.findLastItemSlot(Items.ELYTRA);
                     HotbarUtils.equipArmor(i2, ArmorSlot.CHESTPLATE, true);
                     ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                     ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY);
                     networkHandler.sendPacket(clientCommandC2SPacket);
                  } else {
                     this.sendInfoMessage("未找到鞘翅。。。");
                     this.setEnabled(false);
                  }
               }

               GGBoyClient.rotationPacketSender.sendRotation(new Rotation(mc.player.getYaw(), this.pitch.getValue().intValue() * -1).setPriority(10));
               int i3 = mc.player.getInventory().selectedSlot;
               HotbarUtils.selectSlot(SwitchMode.AltSwap.getValue(), i, i3);
               sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), -45.0F));
               GGBoyClient.rotationPacketSender.syncRotation();
               HotbarUtils.restoreSlot(SwitchMode.AltSwap.getValue(), i, i3);
               this.elytraEquipped = true;
            }
         }
      }
   }

   @EventHandler
   public void onEntityMove(EntityMoveEvent event) {
      if (mc.world != null
         && mc.player != null
         && this.falling
         && !mc.player.isOnGround()
         && mc.player.getPose() == EntityPose.SWIMMING
         && mc.world.getBlockState(mc.player.getBlockPos().up()).isSolid()
         && !mc.player.isGliding()) {
         this.jumped = true;
         ((MutableVec3d)event.movement).setY(0.0);
         ((MutableVec3d)event.movement).setXZ(0.0, 0.0);
      }
   }

   @Override
   public void onEnable() {
      if (this.isInWorld()) {
         if (mc.player.getPose() != EntityPose.SWIMMING) {
            this.sendInfoMessage("玩家非趴下状态");
            this.setEnabled(false);
         } else {
            this.jumped = false;
            this.elytraEquipped = false;
            this.pendingJump = false;
            this.falling = false;
         }
      }
   }
}
