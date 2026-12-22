package me.ggboy.modules.combat;

import java.util.Iterator;
import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.MutableVec3d;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityMoveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.modes.SwitchMode;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class MoveCrit extends Module {
   public BooleanSetting moveStop = new BooleanSetting("moveStop", "移动时停止", true);
   public BooleanSetting onlyPhase = new BooleanSetting("OnlyPhase", "只在穿墙时生效", false);
   public BooleanSetting placeOnHead = new BooleanSetting("PlaceOnHead", "头顶放置", new BooleanVisibility(this.onlyPhase, true), false);
   public NumberSetting jumpHeight = new NumberSetting("jumpHeight", "起跳高度", 1.0E-10F, 0.0F, 1.0F);
   private boolean attacked = false;
   private boolean falling = false;
   private boolean packetSent = false;
   public int cooldownTicks = 10;

   public MoveCrit() {
      super("MoveCrit", "屎一样的移动刀爆", ModuleCategory.COMBAT);
      this.setDescription("屎一样的移动刀暴");
   }

   @Override
   public void onEnable() {
      this.attacked = false;
      this.cooldownTicks = 10;
      this.packetSent = false;
   }

   @EventHandler
   public void onEntityMove(EntityMoveEvent event) {
      if (this.moveStop.getValue()
         && (
            mc.options.backKey.isPressed()
               || mc.options.forwardKey.isPressed()
               || mc.options.leftKey.isPressed()
               || mc.options.rightKey.isPressed()
               || mc.options.jumpKey.isPressed()
         )
         && mc.cameraEntity.equals(mc.player)) {
         this.resetFlags();
      } else {
         Class<PacketMine> classValue = PacketMine.class;
         if (!((PacketMine)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()
            || ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).secondaryTask == null
               && ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).packetMineTask == null) {
            if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()) {
               Class<FlyOnFirstTime> classValue2 = FlyOnFirstTime.class;
               if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue2)).armorFly.getValue()) {
                  this.resetFlags();
                  return;
               }
            }

            if ((
                  !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                     || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
               )
               && !mc.player.isGliding()) {
               if (this.onlyPhase.getValue() && !this.isInsideSolidBlock()) {
                  this.resetFlags();
               } else {
                  if (this.falling && !mc.player.isOnGround()) {
                     this.attacked = true;
                     if (!this.packetSent) {
                        this.sendInfoMessage("MoveCrit Success!");
                        this.packetSent = true;
                     }

                     ((MutableVec3d)event.movement).setY(0.0);
                     ((MutableVec3d)event.movement).setXZ(0.0, 0.0);
                  }
               }
            } else {
               this.resetFlags();
            }
         } else {
            this.resetFlags();
         }
      }
   }

   public boolean isSideExposed(BlockPos pos) {
      ClientWorld world = mc.world;
      BlockPos pos2 = pos.add(1, 0, 0);
      BlockState state = world.getBlockState(pos2);
      byte b = 0;
      byte b2 = 0;
      byte b3 = 1;
      if (!state.isFullCube(mc.world, pos.add(b3, b2, b))) {
         world = mc.world;
         BlockPos pos3 = pos.add(-1, 0, 0);
         if (!world.getBlockState(pos3).isFullCube(mc.world, pos.add(-1, 0, 0))
            && !mc.world.getBlockState(pos.add(0, 0, 1)).isFullCube(mc.world, pos.add(0, 0, 1))) {
            byte b4 = -1;
            byte b5 = 0;
            byte b6 = 0;
            BlockState state2 = mc.world.getBlockState(pos.add(b6, b5, b4));
            ClientWorld world2 = mc.world;
            BlockPos pos4 = pos.add(0, 0, -1);
            ClientWorld clientWorld = world2;
            if (!state2.isFullCube(clientWorld, pos4)) {
               byte b7 = 0;
               byte b8 = 1;
               byte b9 = 0;
               if (!mc.world.getBlockState(pos.add(b9, b8, b7)).isFullCube(mc.world, pos.add(0, 1, 0))) {
                  BlockState state3 = mc.world.getBlockState(pos.add(0, -1, 0));
                  byte b10 = 0;
                  byte b11 = -1;
                  byte b12 = 0;
                  if (!state3.isFullCube(mc.world, pos.add(b12, b11, b10))) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
   }

   public void attackBlockingCrystal() {
      Iterable entities = mc.world.getEntities();
      Iterator iterator = entities.iterator();

      while (iterator.hasNext()) {
         Entity entity = (Entity)iterator.next();
         if (entity instanceof EndCrystalEntity && entity.getBoundingBox().intersects(new Box(mc.player.getBlockPos().add(0, 2, 0)))) {
            mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
            PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.Server);
         }

         if (entity instanceof LivingEntity) {
            Box boundingBox = entity.getBoundingBox();
            Box box = new Box(mc.player.getBlockPos().add(0, 2, 0));
            if (boundingBox.intersects(box)) {
               return;
            }
         }
      }

      int i = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
      int i2 = mc.player.getInventory().selectedSlot;
      HotbarUtils.selectSlot(SwitchMode.Silent.getValue(), i, i2);
      PlacementUtils.canPlaceAt(mc.player.getBlockPos().add(0, 2, 0), false, true);
      HotbarUtils.restoreSlot(SwitchMode.Silent.getValue(), i, i2);
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.moveStop.getValue()
            && (
               mc.options.backKey.isPressed()
                  || mc.options.forwardKey.isPressed()
                  || mc.options.leftKey.isPressed()
                  || mc.options.rightKey.isPressed()
                  || mc.options.jumpKey.isPressed()
            )
            && mc.cameraEntity.equals(mc.player)) {
            this.resetFlags();
         } else if (!((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()
            || ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).secondaryTask == null
               && ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).packetMineTask == null) {
            if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
               && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
               this.resetFlags();
            } else if (this.onlyPhase.getValue() && !this.isInsideSolidBlock()) {
               this.resetFlags();
            } else {
               if (!this.falling && mc.player.prevY - mc.player.getY() > 0.0) {
                  this.falling = true;
                  if (this.placeOnHead.getValue()
                     && this.isSideExposed(mc.player.getBlockPos().add(0, 2, 0))
                     && mc.world.getBlockState(mc.player.getBlockPos().add(0, 2, 0)).isReplaceable()) {
                     this.attackBlockingCrystal();
                  }
               }

               if (!this.attacked && this.cooldownTicks <= 0) {
                  this.cooldownTicks = 10;
                  mc.player
                     .networkHandler
                     .sendPacket(
                        new PositionAndOnGround(
                           mc.player.getX(),
                           mc.player.getY() + this.jumpHeight.getValue().floatValue(),
                           mc.player.getZ(),
                           false,
                           mc.player.horizontalCollision
                        )
                     );
                  mc.player
                     .setPosition(mc.player.getX(), mc.player.getY() + this.jumpHeight.getValue().floatValue(), mc.player.getZ());
               } else {
                  this.cooldownTicks--;
               }
            }
         } else {
            this.resetFlags();
         }
      }
   }

   @Override
   public boolean isInsideSolidBlock() {
      if (mc.world.getBlockState(mc.player.getBlockPos()).isSolid() && mc.world.getBlockState(mc.player.getBlockPos().up()).isSolid()) {
         return true;
      } else {
         for (Direction direction : Direction.values()) {
            if (direction != Direction.UP
               && direction != Direction.DOWN
               && mc.world.getBlockState(mc.player.getBlockPos().offset(direction)).isSolid()
               && mc.world.getBlockState(mc.player.getBlockPos().offset(direction).up()).isSolid()
               && mc.player.getBoundingBox().intersects(new Box(mc.player.getBlockPos().offset(direction)))) {
               return true;
            }
         }

         return false;
      }
   }

   public void resetFlags() {
      this.attacked = false;
      this.falling = false;
      this.packetSent = false;
   }
}
