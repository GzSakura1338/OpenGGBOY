package me.ggboy.modules.combat;

import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.InteractEntityPacketAccess;
import me.ggboy.api.ducks.MutableVec3d;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityMoveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.modes.SwitchMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.EntityInteractionType;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public class AutoCrit extends Module {
   public BooleanSetting moveStop = new BooleanSetting("moveStop", "移动时停止", true);
   public BooleanSetting closeByElytra = new BooleanSetting("closeByElytra", "飞行时停止", true);
   public BooleanSetting placeOnHead = new BooleanSetting("placeOnHead", "自动在头顶放黑曜石", true);
   public BooleanSetting autoDisable = new BooleanSetting("autoDisable", "自动停止放黑曜石", new BooleanVisibility(this.placeOnHead, true), true);
   public BooleanSetting packetJump = new BooleanSetting("PacketJump", "发包跳", false);
   public NumberSetting jumpHeight = new NumberSetting("JumpHeight", "跳的高度", 1.0E-6, 0.0, 1);
   private boolean falling = false;
   public boolean readyToCrit = false;
   private boolean attacked = false;
   private Stopwatch stopwatch = new Stopwatch();

   public AutoCrit() {
      super("AutoCrit", "卡刀暴", ModuleCategory.COMBAT);
      this.setDescription("卡刀暴");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            this.setEnabled(false);
         } else if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
            this.setEnabled(false);
         } else {
            if (!this.falling && mc.player.prevY - mc.player.getY() > 0.0) {
               this.falling = true;
            }

            if (this.falling) {
               mc.player.setPosition(mc.player.getX(), mc.player.getY(), mc.player.getZ());
               mc.player.setVelocity(Vec3d.ZERO);
            }

            if (this.moveStop.getValue()
               && (
                  mc.options.backKey.isPressed()
                     || mc.options.forwardKey.isPressed()
                     || mc.options.leftKey.isPressed()
                     || mc.options.rightKey.isPressed()
               )
               && this.readyToCrit
               && mc.cameraEntity.equals(mc.player)) {
               this.sendInfoMessage("Player move!!!");
               this.setEnabled(false);
            } else if ((mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA || mc.player.isGliding())
               && this.closeByElytra.getValue()) {
               this.sendInfoMessage("do not use elytra during AutoCrit");
               this.setEnabled(false);
            } else {
               if (this.placeOnHead.getValue() && this.isSideExposed(mc.player.getBlockPos().add(0, 2, 0))) {
                  if (this.autoDisable.getValue()) {
                     if (!this.readyToCrit) {
                        this.attackBlockingCrystal();
                     }
                  } else {
                     this.attackBlockingCrystal();
                  }
               }
            }
         }
      }
   }

   public boolean isSideExposed(BlockPos pos) {
      if (!mc.world.getBlockState(pos.add(1, 0, 0)).isFullCube(mc.world, pos.add(1, 0, 0))
         && !mc.world.getBlockState(pos.add(-1, 0, 0)).isFullCube(mc.world, pos.add(-1, 0, 0))
         && !mc.world.getBlockState(pos.add(0, 0, 1)).isFullCube(mc.world, pos.add(0, 0, 1))) {
         ClientWorld world = mc.world;
         BlockPos pos2 = pos.add(0, 0, -1);
         if (!world.getBlockState(pos2).isFullCube(mc.world, pos.add(0, 0, -1))) {
            BlockState state = mc.world.getBlockState(pos.add(0, 1, 0));
            ClientWorld world2 = mc.world;
            BlockPos pos3 = pos.add(0, 1, 0);
            ClientWorld clientWorld = world2;
            if (!state.isFullCube(clientWorld, pos3)) {
               BlockState state2 = mc.world.getBlockState(pos.add(0, -1, 0));
               world2 = mc.world;
               BlockPos pos4 = pos.add(0, -1, 0);
               ClientWorld clientWorld2 = world2;
               if (!state2.isFullCube(clientWorld2, pos4)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   @EventHandler
   public void onEntityMove(EntityMoveEvent event) {
      if (mc.world != null && mc.player != null && (this.falling || this.readyToCrit)) {
         if (!this.attacked) {
            this.sendInfoMessage("done!!!");
            this.attacked = true;
         }

         this.readyToCrit = true;
         ((MutableVec3d)event.movement).setY(0.0);
         ((MutableVec3d)event.movement).setXZ(0.0, 0.0);
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (this.packetJump.getValue() && event.getPacket() instanceof InteractEntityPacketAccess arg && arg.getType() == EntityInteractionType.ATTACK) {
         if (mc.player.isRiding()
            || mc.player.isGliding()
            || mc.player.isTouchingWater()
            || mc.player.isInLava()
            || mc.player.isHoldingOntoLadder()
            || mc.player.hasStatusEffect(StatusEffects.BLINDNESS)) {
            return;
         }

         if (!this.readyToCrit) {
            mc.player.setVelocity(mc.player.getVelocity().getX(), this.jumpHeight.getValue().doubleValue(), mc.player.getVelocity().getZ());
            mc.player
               .networkHandler
               .sendPacket(
                  new Full(
                     mc.player.getX(),
                     mc.player.getY() + this.jumpHeight.getValue().doubleValue(),
                     mc.player.getZ(),
                     mc.player.getYaw(),
                     mc.player.getPitch(),
                     false,
                     mc.player.horizontalCollision
                  )
               );
            mc.player.setPosition(mc.player.getX(), mc.player.getY() + this.jumpHeight.getValue().doubleValue(), mc.player.getZ());
         }
      }
   }

   @Override
   public void onEnable() {
      this.readyToCrit = false;
      this.attacked = false;
      this.stopwatch.reset();
      this.falling = false;
   }

   public void attackBlockingCrystal() {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof EndCrystalEntity) {
            Box boundingBox = entity.getBoundingBox();
            Box box = new Box(mc.player.getBlockPos().add(0, 2, 0));
            if (boundingBox.intersects(box)) {
               mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
               PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.Server);
            }
         }
      }

      int i = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
      int i2 = mc.player.getInventory().selectedSlot;
      HotbarUtils.selectSlot(SwitchMode.Silent.getValue(), i, i2);
      PlacementUtils.canPlaceAt(mc.player.getBlockPos().add(0, 2, 0), false, true);
      HotbarUtils.restoreSlot(SwitchMode.Silent.getValue(), i, i2);
   }
}
