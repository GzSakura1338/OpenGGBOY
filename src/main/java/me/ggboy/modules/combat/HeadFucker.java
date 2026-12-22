package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.PacketMineTask;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class HeadFucker extends Module {
   public NumberSetting range = new NumberSetting("range", "距离", 6.0F, 1.0F, 6.0F);
   public NumberSetting breakDelay = new NumberSetting("breakDelay", "敲击水晶延迟", 3, 0, 5);
   public BooleanSetting pauseOnUse = new BooleanSetting("pauseOnUse", "使用时暂停", true);
   public BooleanSetting render = new BooleanSetting("render", "渲染", true);
   public ColorSetting sideColor = new ColorSetting("sideColor", "面颜色", ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("lineColor", "边框线颜色", ColorUtil.getLightBlue());
   public static final List ignoredBlocks = Arrays.asList(
      Blocks.COMMAND_BLOCK,
      Blocks.LAVA_CAULDRON,
      Blocks.LAVA,
      Blocks.WATER_CAULDRON,
      Blocks.WATER,
      Blocks.BEDROCK,
      Blocks.BARRIER,
      Blocks.END_PORTAL,
      Blocks.NETHER_PORTAL,
      Blocks.END_PORTAL_FRAME
   );
   public static BlockPos pos = null;
   public static Stopwatch stopwatch = new Stopwatch();
   public boolean active = false;
   public PacketMineTask packetMineTask = null;
   public BlockPos secondaryPos = null;

   public Direction getClosestFace(BlockPos pos2) {
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (0 < i) {
         Direction direction = values[0];
         Vec3d toCenterPos = pos2.offset(direction).toCenterPos();
         double d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;

            do {
               if (++i2 >= i) {
                  return mc.player.getHorizontalFacing().getOpposite();
               }

               direction = values[i2];
               toCenterPos = pos2.offset(direction).toCenterPos();
               d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
               if (doubleValue == null) {
                  continue outerLoop;
               }
            } while (!(d < doubleValue));

            outerLoop2:
            while (true) {
               doubleValue = d;
               Direction direction2 = direction;

               while (++i2 < i) {
                  direction = values[i2];
                  toCenterPos = pos2.offset(direction).toCenterPos();
                  d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
                  if (doubleValue == null) {
                     doubleValue = d;
                  } else if (d < doubleValue) {
                     continue outerLoop2;
                  }
               }

               if (direction2 != null) {
                  return direction2;
               }

               return mc.player.getHorizontalFacing().getOpposite();
            }
         }
      } else {
         return mc.player.getHorizontalFacing().getOpposite();
      }
   }

   public int findFastestToolSlot(BlockState state) {
      int i;
      outerLoop2: {
         double d = -1.0;
         i = -1;
         int i2 = 0;
         double d2 = mc.player.getInventory().getStack(i2).getMiningSpeedMultiplier(state);
         if (d2 > d) {
            d = d2;
            i = i2++;
         } else if (++i2 >= 9) {
            break outerLoop2;
         }

         do {
            d2 = mc.player.getInventory().getStack(i2).getMiningSpeedMultiplier(state);
            if (d2 > d) {
               d = d2;
               i = i2;
            }
         } while (++i2 < 9);
      }

      Item item = mc.player.getInventory().getStack(i).getItem();
      return !(item instanceof PickaxeItem) && !(item instanceof AxeItem) && !(item instanceof ShovelItem) && !(item instanceof SwordItem) ? -1 : i;
   }

   public List expandTopPositions(List list) {
      ArrayList list2 = new ArrayList();
      ((List)list2).addAll(list);

      for (BlockPos pos2 : (Iterable<BlockPos>) (list)) {
         list2.add(0, pos2.up());
      }

      return list2;
   }

   @Override
   public void onDisable() {
      if (this.active) {
         this.sendInfoMessage("炸头关闭，自动挖脚开启。。。");
         ((AutoMine)GGBoyClient.moduleManager.getModule(AutoMine.class)).setEnabled(true);
         this.active = false;
      }
   }

   private static int comparePlayerDistance(PlayerEntity player, PlayerEntity player2) {
      return (int)(player.distanceTo(mc.player) - player2.distanceTo(mc.player));
   }

   public boolean isValidTargetBlock(BlockPos pos2) {
      return !ignoredBlocks.contains(mc.world.getBlockState(pos2).getBlock()) && PlayerUtils.distanceTo(pos2) <= this.range.getValue().floatValue();
   }

   public HeadFucker() {
      super("HeadFucker", "炸头", ModuleCategory.COMBAT);
      this.setDescription("炸头");
   }

   @Override
   public void onEnable() {
      stopwatch.setElapsedMillis(20000L);
      pos = null;
      this.packetMineTask = null;
      this.secondaryPos = null;
      Class<AutoMine> classValue = AutoMine.class;
      if (((AutoMine)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
         this.active = true;
      }
   }

   public EndCrystalEntity findCrystalAt(BlockPos pos2) {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof EndCrystalEntity) {
            Box boundingBox = entity.getBoundingBox();
            Box box = new Box(pos2);
            if (boundingBox.intersects(box)) {
               return (EndCrystalEntity)entity;
            }
         }
      }

      return null;
   }

   public boolean checkTargetHeadSpace(List list, PlayerEntity player) {
      if (player.getPose() != EntityPose.SWIMMING) {
         list = this.expandTopPositions(list);
      } else if (player.getPose() == EntityPose.SWIMMING) {
         ClientWorld world = mc.world;
         BlockPos blockPos = player.getBlockPos();
         return world.getBlockState(blockPos).getBlock().asItem() != Items.AIR;
      }

      Iterator iterator = list.iterator();

      while (iterator.hasNext()) {
         BlockPos pos2 = (BlockPos)iterator.next();
         if (mc.world.getBlockState(pos2).getBlock().asItem() != Items.AIR) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         this.sendInfoMessage("功能调整 暂时无法使用");
         this.setEnabled(false);
      }
   }

   public void attackCrystal(EndCrystalEntity endCrystalEntity) {
      if (endCrystalEntity != null) {
         BlockPos blockPos = endCrystalEntity.getBlockPos();
         GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(blockPos), (float)AngleUtils.getPitchTo(blockPos)).setPriority(10));
         ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
         PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(endCrystalEntity, mc.player.isSneaking());
         networkHandler.sendPacket(playerInteractEntityC2SPacket);
         PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
         GGBoyClient.rotationPacketSender.syncRotation();
      }
   }
}
