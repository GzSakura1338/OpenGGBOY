package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.AttackBlockEvent;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.events.impl.MouseScrollEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.combat.AutoMine;
import me.ggboy.modules.modes.PacketMineMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PacketMineTask;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
public class PacketMine extends Module {
   public NumberSetting range = new NumberSetting("Range", "挖掘距离.", 5.5F, 1.0F, 6.0F);
   public NumberSetting speed = new NumberSetting("Speed", "硬方块挖掘速度.", 0.8F, 0.5F, 1.0F);
   public BooleanSetting cancleClick = new BooleanSetting("CancleClick", "取消click", false);
   public BooleanSetting clickReset = new BooleanSetting("clickReset", "点击重置", false);
   public BooleanSetting doubleBreak = new BooleanSetting("DoubleBreak", "双挖", false);
   public NumberSetting firstWait = new NumberSetting("FirstWait", "第一个没挖掉等待多久清空", new BooleanVisibility(this.doubleBreak, true), 5, 0, 50);
   public BooleanSetting bypassGround = new BooleanSetting("BypassGround", "", true);
   public BooleanSetting rebreak = new BooleanSetting("Rebreak", "秒挖", true);
   public NumberSetting rebreakDelay = new NumberSetting("RebreakDelay", "秒挖延迟.", new BooleanVisibility(this.rebreak, true), 0, 0, 10);
   public NumberSetting waitTime = new NumberSetting("WaitTime", "挖掘等待.", 0.0F, 0.0F, 5.0F);
   public ModeSetting swapMode = new ModeSetting("SwapMode", "工具切换模式", "Silent", HotbarUtils.SIMPLE_SWITCH_MODES);
   public BooleanSetting swapSync = new BooleanSetting("SwapSync", "显示服务器上你的真实手持物品。", new ModeVisibility(this.swapMode, "Silent"), true);
   public ModeSetting swingSide;
   public BooleanSetting clickSwing;
   public BooleanSetting swapBack;
   public BooleanSetting airEnd;
   public BooleanSetting resetMine;
   public NumberSetting rMDelay;
   public NumberSetting stopTimes;
   public BooleanSetting grimV3;
   public BooleanSetting pauseOnUse;
   public BooleanSetting onlyMainHand;
   public BindSetting pauseBind;
   public GroupSetting autoMineDown;
   public BooleanSetting mineDownEnable;
   public ModeSetting mineDownMode;
   public NumberSetting downTimes;
   public BindSetting mineDownBind;
   public GroupSetting enderChestBreaker;
   public BindSetting mineEnderChest;
   public BooleanSetting invSwap;
   public NumberSetting placeRange;
   public GroupSetting render;
   public BooleanSetting enable;
   public BooleanSetting rebreakRender;
   public BooleanSetting fade;
   public BooleanSetting text;
   public NumberSetting scale;
   public ColorSetting textColor;
   public ColorSetting fillColor;
   public ColorSetting outlineColor;
   public double lastBreakSpeed;
   public int savedSlot;
   public PacketMineTask packetMineTask;
   public PacketMineTask secondaryTask;
   public static PacketMineTask rebreakTask;
   public boolean switchPending;
   public boolean restoringSlot;
   public static final List unmineableBlocks = Arrays.asList(
      Blocks.COMMAND_BLOCK,
      Blocks.LAVA_CAULDRON,
      Blocks.LAVA,
      Blocks.WATER_CAULDRON,
      Blocks.WATER,
      Blocks.BEDROCK,
      Blocks.BARRIER,
      Blocks.END_PORTAL,
      Blocks.NETHER_PORTAL,
      Blocks.END_PORTAL_FRAME,
      Blocks.AIR
   );
   public static final List list = Arrays.asList(Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.ENDER_CHEST);
   public HashMap<Object, Stopwatch> stopwatches;
   private Stopwatch stopwatch;
   private Stopwatch mineTimer;
   public boolean needStartPacket;
   public boolean needStopPacket;
   public boolean needSwitchBack;
   public BlockPos pos;
   public int mineDownTicks;

   public int findFastestToolSlot(BlockState state) {
      int i;
      label42: {
         double d = -1.0;
         i = -1;
         int i2 = 0;
         if (InventoryUtils.isHighHashSword(mc.player.getInventory().getStack(i2))) {
            i2++;

            while (InventoryUtils.isHighHashSword(mc.player.getInventory().getStack(i2))) {
               if (++i2 >= 9) {
                  break label42;
               }
            }
         }

         outerLoop:
         while (true) {
            double d2 = mc.player.getInventory().getStack(i2).getMiningSpeedMultiplier(state);
            if (d2 > d) {
               d = d2;
               i = i2;
            }

            do {
               if (++i2 >= 9) {
                  break outerLoop;
               }
            } while (InventoryUtils.isHighHashSword(mc.player.getInventory().getStack(i2)));
         }
      }

      Item item = mc.player.getInventory().getStack(i).getItem();
      if (!(item instanceof PickaxeItem) && !(item instanceof AxeItem) && !(item instanceof ShovelItem) && !(item instanceof SwordItem)) {
         i = -1;
      }

      return i;
   }

   public boolean isMineableBlock(BlockPos pos) {
      return list.contains(mc.world.getBlockState(pos).getBlock());
   }

   @EventHandler
   public void onAttackBlock(AttackBlockEvent event) {
      if (mc.player.isCreative()) {
         this.abortPrimaryTask();
      } else {
         BlockPos pos = event.getPos();
         Direction direction = event.getDirection();
         if (this.secondaryTask != null && this.secondaryTask.pos.equals(pos) && this.cancleClick.getValue()) {
            if (this.clickSwing.getValue()) {
               PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
            }

            event.setCancelled(true);
         } else if (this.packetMineTask != null && this.packetMineTask.pos.equals(pos) && this.cancleClick.getValue()) {
            if (this.clickSwing.getValue()) {
               PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
            }

            event.setCancelled(true);
         } else if (mc.world.getBlockState(pos).getBlock() == Blocks.NETHERRACK
            && direction == Direction.UP
            && pos.getX() == mc.player.getBlockX()
            && pos.getZ() == mc.player.getBlockZ()
            && this.grimV3.getValue()) {
            int i = mc.player.getInventory().selectedSlot;
            BlockState state = mc.world.getBlockState(pos);
            int i2 = this.findFastestToolSlot(state);
            if (i2 != -1 && i2 != i) {
               InventoryUtils.selectHotbarSlot(i2);
            }

            if (this.packetMineTask != null && this.packetMineTask.completed) {
               mc.player
                  .networkHandler
                  .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)));
            }
         } else if (mc.world.getBlockState(pos).getBlock() != Blocks.NETHERRACK
            || this.packetMineTask == null
            || mc.world.getBlockState(this.packetMineTask.pos).getBlock() != Blocks.NETHERRACK
            || !this.grimV3.getValue()) {
            if (!unmineableBlocks.contains(mc.world.getBlockState(pos).getBlock())
               && (this.packetMineTask == null || !this.packetMineTask.pos.equals(pos))
               && (rebreakTask == null || !rebreakTask.pos.equals(pos) || this.clickReset.getValue())
               && !(pos.toCenterPos().distanceTo(mc.player.getPos()) > this.range.getValue().floatValue())) {
               if (this.cancleClick.getValue()) {
                  if (this.clickSwing.getValue()) {
                     PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                  }

                  event.setCancelled(true);
               }

               if (this.pos == null || !this.pos.equals(pos)) {
                  this.pos = pos;
               }

               if (this.pos.equals(mc.player.getBlockPos().down())) {
                  this.mineDownTicks++;
               } else if (pos.getX() != mc.player.getBlockX() || pos.getZ() != mc.player.getBlockZ()) {
                  this.mineDownTicks = 0;
               }

               if (this.mineDownTicks > this.downTimes.getValue().intValue()
                  && this.secondaryTask == null
                  && this.doubleBreak.getValue()
                  && this.mineDownEnable.getValue()
                  && this.mineDownMode.getValue().equals(PacketMineMode.Auto.name())
                  && !unmineableBlocks.contains(mc.world.getBlockState(pos.down()).getBlock())) {
                  this.handleMineDown(pos.down(), direction);
               }

               this.handleMineDown(pos, direction);
            }
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.enable.getValue()) {
         if (!this.stopwatches.isEmpty() && this.fade.getValue()) {
            Set keySet = this.stopwatches.keySet();
            ArrayList list2 = new ArrayList(keySet);
            Iterator iterator = list2.iterator();

            while (iterator.hasNext()) {
               BlockPos pos = (BlockPos)iterator.next();
               if (((Stopwatch)this.stopwatches.get(pos)).hasPassed(500L)) {
                  this.stopwatches.remove(pos);
               } else if (((Stopwatch)this.stopwatches.get(pos)).getElapsedMillis() < 150L) {
                  RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos), this.fillColor.getColor());
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos), this.outlineColor.getColor());
               } else if (((Stopwatch)this.stopwatches.get(pos)).getElapsedMillis() >= 150L && ((Stopwatch)this.stopwatches.get(pos)).getElapsedMillis() < 500L) {
                  java.awt.Color color = new java.awt.Color(
                     this.fillColor.getColor().getRed(),
                     this.fillColor.getColor().getGreen(),
                     this.fillColor.getColor().getBlue(),
                     (int)(
                        (this.fillColor.getColor().getAlpha() + 10 >= 255 ? 255 : this.fillColor.getColor().getAlpha() + 10)
                           * (1.0F - (float)(((Stopwatch)this.stopwatches.get(pos)).getElapsedMillis() - 150L) / 350.0F)
                     )
                  );
                  java.awt.Color color2 = new java.awt.Color(
                     this.outlineColor.getColor().getRed(),
                     this.outlineColor.getColor().getGreen(),
                     this.outlineColor.getColor().getBlue(),
                     (int)(
                        (this.outlineColor.getColor().getAlpha() + 10 >= 255 ? 255 : this.outlineColor.getColor().getAlpha() + 10)
                           * (1.0F - (float)(((Stopwatch)this.stopwatches.get(pos)).getElapsedMillis() - 150L) / 350.0F)
                     )
                  );
                  RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos), color);
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos), color2);
               }
            }
         }

         if (this.secondaryTask != null) {
            BlockPos pos2 = this.secondaryTask.pos;
            if (mc.world.getBlockState(pos2).getBlock() != Blocks.AIR) {
               BlockPos pos3 = this.secondaryTask.pos;
               double d = this.secondaryTask.progress / (!this.grimV3.getValue() ? 1.0F : this.speed.getValue().floatValue());
               double d2 = this.secondaryTask.prevProgress / (!this.grimV3.getValue() ? 1.0F : this.speed.getValue().floatValue());
               if (d > 1.0) {
                  d = 1.0;
                  d2 = 1.0;
               }

               if (d < 0.0) {
                  d = 0.0;
                  d2 = 0.0;
               }

               double d3 = pos3.getX() + (0.5 - 0.5 * d2);
               double d4 = pos3.getY() + (0.5 - 0.5 * d2);
               double d5 = pos3.getZ() + (0.5 - 0.5 * d2);
               double d6 = pos3.getX() + 0.5 + 0.5 * d2;
               double d7 = pos3.getY() + 0.5 + 0.5 * d2;
               double d8 = pos3.getZ() + 0.5 + 0.5 * d2;
               double d9 = pos3.getX() + (0.5 - 0.5 * d);
               double d10 = pos3.getY() + (0.5 - 0.5 * d);
               double d11 = pos3.getZ() + (0.5 - 0.5 * d);
               double d12 = pos3.getX() + 0.5 + 0.5 * d;
               double d13 = pos3.getY() + 0.5 + 0.5 * d;
               double d14 = pos3.getZ() + 0.5 + 0.5 * d;
               double d15 = MathHelper.lerp((double)getTickDelta(), d3, d9);
               double d16 = MathHelper.lerp((double)getTickDelta(), d4, d10);
               double d17 = MathHelper.lerp((double)getTickDelta(), d5, d11);
               double d18 = MathHelper.lerp((double)getTickDelta(), d6, d12);
               double d19 = MathHelper.lerp((double)getTickDelta(), d7, d13);
               double d20 = MathHelper.lerp((double)getTickDelta(), d8, d14);
               int i = 0;

               do {
                  RenderUtils.queueFilledBox(event.getMatrices(), new Box(d15, d16, d17, d18, d19, d20), this.fillColor.getColor());
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d15, d16, d17, d18, d19, d20), this.outlineColor.getColor());
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d15, d16, d17, d18, d19, d20), this.outlineColor.getColor());
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d15, d16, d17, d18, d19, d20), this.outlineColor.getColor());
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d15, d16, d17, d18, d19, d20), this.outlineColor.getColor());
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d15, d16, d17, d18, d19, d20), this.outlineColor.getColor());
               } while (++i < 10);
            }
         }

         if (this.packetMineTask != null && mc.world.getBlockState(this.packetMineTask.pos).getBlock() != Blocks.AIR) {
            BlockPos pos4 = this.packetMineTask.pos;
            double d21 = this.packetMineTask.progress / this.speed.getValue().floatValue();
            double d22 = this.packetMineTask.prevProgress / this.speed.getValue().floatValue();
            if (d21 > 1.0) {
               d21 = 1.0;
               d22 = 1.0;
            }

            if (d21 < 0.0) {
               d21 = 0.0;
               d22 = 0.0;
            }

            double d23 = pos4.getX() + (0.5 - 0.5 * d22);
            double d24 = pos4.getY() + (0.5 - 0.5 * d22);
            double d25 = pos4.getZ() + (0.5 - 0.5 * d22);
            double d26 = pos4.getX() + 0.5 + 0.5 * d22;
            double d27 = pos4.getY() + 0.5 + 0.5 * d22;
            double d28 = pos4.getZ() + 0.5 + 0.5 * d22;
            double d29 = pos4.getX() + (0.5 - 0.5 * d21);
            double d30 = pos4.getY() + (0.5 - 0.5 * d21);
            double d31 = pos4.getZ() + (0.5 - 0.5 * d21);
            double d32 = pos4.getX() + 0.5 + 0.5 * d21;
            double d33 = pos4.getY() + 0.5 + 0.5 * d21;
            double d34 = pos4.getZ() + 0.5 + 0.5 * d21;
            double d35 = MathHelper.lerp((double)getTickDelta(), d23, d29);
            double d36 = MathHelper.lerp((double)getTickDelta(), d24, d30);
            double d37 = MathHelper.lerp((double)getTickDelta(), d25, d31);
            double d38 = MathHelper.lerp((double)getTickDelta(), d26, d32);
            double d39 = MathHelper.lerp((double)getTickDelta(), d27, d33);
            double d40 = MathHelper.lerp((double)getTickDelta(), d28, d34);

            for (int i2 = 0; i2 < 10; i2++) {
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d35, d36, d37, d38, d39, d40), this.fillColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d35, d36, d37, d38, d39, d40), this.outlineColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d35, d36, d37, d38, d39, d40), this.outlineColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d35, d36, d37, d38, d39, d40), this.outlineColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d35, d36, d37, d38, d39, d40), this.outlineColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d35, d36, d37, d38, d39, d40), this.outlineColor.getColor());
            }
         }

         if (this.rebreak.getValue() && rebreakTask != null && this.packetMineTask == null && this.rebreakRender.getValue()) {
            BlockPos pos5 = rebreakTask.pos;
            double d41 = pos5.getX();
            double d42 = pos5.getY();
            double d43 = pos5.getZ();
            double d44 = pos5.getX() + 1;
            double d45 = pos5.getY() + 1;
            double d46 = pos5.getZ() + 1;
            RenderUtils.queueFilledBox(event.getMatrices(), new Box(d41, d42, d43, d44, d45, d46), this.fillColor.getColor());
            int i3 = 0;

            do {
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d41, d42, d43, d44, d45, d46), this.outlineColor.getColor());
            } while (++i3 < 20);
         }

         if (this.text.getValue()) {
            if (this.doubleBreak.getValue() && this.secondaryTask != null) {
               RenderUtils.drawScaledWorldText(
                  event.getMatrices(),
                  "第一个：" + String.format("%.2f", Math.min(100.0, this.secondaryTask.progress / this.speed.getValue().floatValue() * 100.0)) + "%",
                  this.secondaryTask.pos.toCenterPos().x,
                  this.secondaryTask.pos.toCenterPos().y,
                  this.secondaryTask.pos.toCenterPos().z,
                  this.scale.getValue().intValue(),
                  false,
                  this.textColor.getColor()
               );
            }

            if (this.packetMineTask != null) {
               RenderUtils.drawScaledWorldText(
                  event.getMatrices(),
                  (this.secondaryTask == null ? "第一个：" : "第二个") + String.format("%.2f", Math.min(100.0, this.packetMineTask.progress * 100.0)) + "%",
                  this.packetMineTask.pos.toCenterPos().x,
                  this.packetMineTask.pos.toCenterPos().y,
                  this.packetMineTask.pos.toCenterPos().z,
                  this.scale.getValue().intValue(),
                  false,
                  this.textColor.getColor()
               );
            }

            if (rebreakTask != null && mc.world.getBlockState(rebreakTask.pos).getBlock().asItem() != Items.AIR && this.rebreak.getValue()) {
               RenderUtils.drawScaledWorldText(
                  event.getMatrices(),
                  "秒挖",
                  rebreakTask.pos.toCenterPos().x,
                  rebreakTask.pos.toCenterPos().y,
                  rebreakTask.pos.toCenterPos().z,
                  this.scale.getValue().intValue(),
                  false,
                  this.textColor.getColor()
               );
            }

            if (rebreakTask != null
               && mc.world.getBlockState(rebreakTask.pos).getBlock().asItem() == Items.AIR
               && this.rebreak.getValue()
               && this.rebreakRender.getValue()) {
               RenderUtils.drawScaledWorldText(
                  event.getMatrices(),
                  "空",
                  rebreakTask.pos.toCenterPos().x,
                  rebreakTask.pos.toCenterPos().y,
                  rebreakTask.pos.toCenterPos().z,
                  this.scale.getValue().intValue(),
                  false,
                  this.textColor.getColor()
               );
            }
         }
      }
   }

   public void placeEnderChestAt(BlockPos pos) {
      if (!(PlayerUtils.eyeDistanceTo(pos) > this.placeRange.getValue().floatValue())) {
         int i = mc.player.getInventory().selectedSlot;
         int i2 = InventoryUtils.findItemsInHandOrHotbar(Items.ENDER_CHEST).slot();
         if (i2 == -1) {
            if (!this.invSwap.getValue()) {
               return;
            }

            i2 = InventoryUtils.findInMainInventory(Items.ENDER_CHEST).slot();
            if (i2 == -1) {
               return;
            }
         }

         if (PlacementUtils.hasPlaceDirection(pos, true)
            && mc.world.getBlockState(pos).isReplaceable()
            && mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR) {
            if (i2 < 9) {
               InventoryUtils.selectHotbarSlot(i2);
            } else {
               InventoryUtils.swapWithSelectedSlot(i2);
            }

            PlacementUtils.canPlaceAt(pos);
            if (i2 < 9) {
               InventoryUtils.selectHotbarSlot(i);
            } else {
               InventoryUtils.swapWithSelectedSlot(i2);
            }
         }
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (this.isInWorld()) {
         if (event.getPacket() instanceof PlayerActionC2SPacket arg
            && !this.grimV3.getValue()
            && (!this.doubleBreak.getValue() || mc.player.isInFluid())
            && arg.getAction() == Action.START_DESTROY_BLOCK
            && this.packetMineTask != null
            && this.packetMineTask.pos.equals(arg.getPos())) {
            this.switchPending = true;
            mc.player
               .networkHandler
               .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)));
         }
      }
   }

   public void handleMineDown(BlockPos pos, Direction direction) {
      if (this.doubleBreak.getValue()
         && this.mineDownEnable.getValue()
         && this.mineDownMode.getValue().equals(PacketMineMode.Auto.name())
         && (pos.getX() != mc.player.getBlockX() || pos.getZ() != mc.player.getBlockZ())) {
         this.mineDownTicks = 0;
      }

      if (this.packetMineTask != null) {
         if (this.packetMineTask.pos.equals(this.pos)) {
            if (this.resetMine.getValue()
               && this.packetMineTask.stopwatch != null
               && this.packetMineTask.stopwatch.hasPassed(this.rMDelay.getValue().intValue() * 100L)) {
               this.packetMineTask = new PacketMineTask(this, pos, direction);
               return;
            }

            if (!this.doubleBreak.getValue() || this.secondaryTask != null) {
               return;
            }
         }

         if (this.packetMineTask.pos.equals(pos)) {
            if (this.packetMineTask.started) {
               mc.player
                  .networkHandler
                  .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)));
               this.packetMineTask = new PacketMineTask(this, pos, direction);
            }

            return;
         }

         if (this.packetMineTask.completed) {
            if (this.doubleBreak.getValue()
               && mc.world.getBlockState(this.packetMineTask.pos).getBlock() != Blocks.NETHERRACK
               && mc.world.getBlockState(this.packetMineTask.pos).getBlock() != Blocks.AIR
               && (this.grimV3.getValue() || !mc.player.isInFluid())) {
               if (this.secondaryTask != null && this.secondaryTask.pos.equals(pos)) {
                  return;
               }

               if (this.grimV3.getValue() && this.packetMineTask.aborted) {
                  return;
               }

               if (this.grimV3.getValue()) {
                  sendSequencedPacket(
                     arg -> new PlayerActionC2SPacket(
                        Action.START_DESTROY_BLOCK, BlockPos.ofFloored(mc.player.getPos()).withY(11451), Direction.DOWN, arg
                     )
                  );
               }

               if (this.secondaryTask == null) {
                  this.secondaryTask = this.packetMineTask;
               }

               if (!this.packetMineTask.aborted) {
                  this.packetMineTask.aborted = true;
                  this.switchPending = true;
                  mc.player
                     .networkHandler
                     .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)));
               }
            } else {
               mc.player
                  .networkHandler
                  .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)));
            }
         } else if (this.doubleBreak.getValue()
            && this.secondaryTask == null
            && mc.world.getBlockState(this.packetMineTask.pos).getBlock() != Blocks.NETHERRACK) {
            BlockPos pos2 = this.packetMineTask.pos;
            if (mc.world.getBlockState(pos2).getBlock() != Blocks.AIR
               && !this.packetMineTask.aborted
               && (this.grimV3.getValue() || !mc.player.isInFluid())) {
               this.packetMineTask.aborted = true;
               if (!this.grimV3.getValue()) {
                  ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                  PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(
                     Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)
                  );
                  networkHandler.sendPacket(playerActionC2SPacket);
               }

               mc.player
                  .networkHandler
                  .sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)));
               if (this.grimV3.getValue()) {
                  if (list.contains(mc.world.getBlockState(this.packetMineTask.pos).getBlock())) {
                  }

                  sendSequencedPacket(
                     arg -> new PlayerActionC2SPacket(
                        Action.START_DESTROY_BLOCK, BlockPos.ofFloored(mc.player.getPos()).withY(11451), Direction.DOWN, arg
                     )
                  );
               }

               this.switchPending = true;
               ClientPlayNetworkHandler networkHandler2 = mc.player.networkHandler;
               PlayerActionC2SPacket playerActionC2SPacket2 = new PlayerActionC2SPacket(
                  Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)
               );
               networkHandler2.sendPacket(playerActionC2SPacket2);
               this.secondaryTask = this.packetMineTask;
            }
         }
      }

      if (rebreakTask != null) {
         if (this.grimV3.getValue()) {
            mc.player
               .networkHandler
               .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, rebreakTask.pos, PlayerUtils.getClosestFacing(rebreakTask.pos)));
         }

         rebreakTask = null;
      }

      this.packetMineTask = new PacketMineTask(this, pos, direction);
      this.mineTimer.reset();
   }

   public float estimateBreakDuration(BlockPos pos) {
      int i = this.findFastestToolSlot(mc.world.getBlockState(pos));
      double d = MiningUtils.getDestroyDelta(i != -1 ? i : mc.player.getInventory().selectedSlot, mc.world.getBlockState(pos));
      if (i == -1) {
         return this.waitTime.getValue().floatValue();
      } else {
         if (this.lastBreakSpeed == -1.0) {
            this.lastBreakSpeed = d;
         } else {
            if (Math.abs(this.lastBreakSpeed - d) > 1.5) {
               this.lastBreakSpeed = d;
               return this.waitTime.getValue().floatValue();
            }

            this.lastBreakSpeed = d;
         }

         return mc.world.getBlockState(pos).getBlock() == Blocks.NETHERRACK
            ? 0.0F
            : (float)Math.min(Math.max(0.18F, (1.0 - d) * 0.3F), this.waitTime.getValue().floatValue());
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.switchPending) {
         this.switchPending = false;
      }
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.isInWorld()) {
         if (event.getKey() == this.mineEnderChest.getKey()) {
            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
               this.sendInfoMessage("放置末影箱");
               this.needStartPacket = true;
            }

            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
               this.needStartPacket = false;
            }
         }

         if (event.getKey() == this.mineDownBind.getKey()
            && this.mineDownEnable.getValue()
            && this.doubleBreak.getValue()
            && this.mineDownMode.getValue().equals(PacketMineMode.Bind.name())) {
            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
               this.sendInfoMessage("自动下挖:开");
               this.needStopPacket = true;
            }

            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
               this.sendInfoMessage("自动下挖:关");
               this.needStopPacket = false;
            }
         }

         if (event.getKey() == this.pauseBind.getKey()) {
            KeyAction keyAction = KeyAction.fromId(event.getAction());
            KeyAction Press = KeyAction.Press;
            if (keyAction.equals(Press)) {
               this.sendInfoMessage("挖掘暂停");
               this.needSwitchBack = true;
            }

            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
               this.sendInfoMessage("挖掘恢复");
               this.needSwitchBack = false;
            }
         }
      }
   }

   @EventHandler
   public void onMouseScroll(MouseScrollEvent event) {
      if (this.savedSlot != -1) {
         this.savedSlot = -1;
         this.restoringSlot = true;
      }
   }

   @EventHandler
   public void onEntityAdd(EntityAddEvent event) {
      if (this.isInWorld()) {
         if (this.packetMineTask != null
            && event.getEntity() instanceof ItemEntity arg
            && PlayerUtils.distanceTo(arg) < this.range.getValue().floatValue()
            && arg.getBoundingBox().intersects(new Box(this.packetMineTask.pos))) {
            if (this.fade.getValue()) {
               HashMap stopwatches = this.stopwatches;
               BlockPos pos = this.packetMineTask.pos;
               Stopwatch stopwatch = new Stopwatch();
               BlockPos pos2 = pos;
               stopwatches.put(pos2, stopwatch);
            }

            rebreakTask = new PacketMineTask(this, this.packetMineTask.pos, this.packetMineTask.direction);
            this.packetMineTask = null;
            this.mineTimer.reset();
            this.pos = null;
         }

         if (this.secondaryTask != null
            && event.getEntity() instanceof ItemEntity arg2
            && PlayerUtils.distanceTo(arg2) < this.range.getValue().floatValue()
            && arg2.getBoundingBox().intersects(new Box(this.secondaryTask.pos))) {
            if (this.fade.getValue()) {
               HashMap stopwatches2 = this.stopwatches;
               BlockPos pos3 = this.secondaryTask.pos;
               Stopwatch stopwatch2 = new Stopwatch();
               BlockPos pos4 = pos3;
               stopwatches2.put(pos4, stopwatch2);
            }

            this.secondaryTask = null;
         }
      }
   }

   @Override
   public void onDisable() {
      this.abortPrimaryTask();
      if (this.savedSlot != -1 && this.savedSlot != mc.player.getInventory().selectedSlot && !this.restoringSlot && this.swapMode.getValue().equals("Silent")) {
         InventoryUtils.selectHotbarSlot(this.savedSlot);
         this.savedSlot = -1;
      }

      this.packetMineTask = null;
      rebreakTask = null;
      this.stopwatches.clear();
      this.stopwatch.reset();
      this.lastBreakSpeed = -1.0;
      this.needStartPacket = false;
      this.needStopPacket = false;
      this.needSwitchBack = false;
      this.pos = null;
      this.mineDownTicks = 0;
      this.restoringSlot = false;
   }

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (this.isInWorld()) {
         if (this.mineEnderChest.getKey() != KeyBind.createDefault().getValue() && -(event.getButton() + 1) == this.mineEnderChest.getKey()) {
            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
               this.sendInfoMessage("放置末影箱");
               this.needStartPacket = true;
            }

            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
               this.needStartPacket = false;
            }
         }

         if (this.mineDownBind.getKey() != KeyBind.createDefault().getValue()
            && -(event.getButton() + 1) == this.mineDownBind.getKey()
            && this.mineDownEnable.getValue()
            && this.doubleBreak.getValue()) {
            String value = this.mineDownMode.getValue();
            if (Objects.equals(PacketMineMode.Bind.name(), value)) {
               if (KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
                  this.sendInfoMessage("自动下挖:开");
                  this.needStopPacket = true;
               }

               if (KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
                  this.sendInfoMessage("自动下挖:关");
                  this.needStopPacket = false;
               }
            }
         }

         if (this.pauseBind.getKey() != KeyBind.createDefault().getValue() && -(event.getButton() + 1) == this.pauseBind.getKey()) {
            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
               this.sendInfoMessage("挖掘暂停");
               this.needSwitchBack = true;
            }

            if (KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
               this.sendInfoMessage("挖掘恢复");
               this.needSwitchBack = false;
            }
         }
      }
   }

   @EventHandler(priority = 10)
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.isInWorld()) {
         this.abortOutOfRangeSecondary();
         if (!this.needSwitchBack) {
            if (!this.pauseOnUse.getValue()
               || this.onlyMainHand.getValue()
               || !mc.player.isUsingItem()
                  && (!mc.options.useKey.isPressed() || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null)
                  && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
               if (!this.pauseOnUse.getValue()
                  || !this.onlyMainHand.getValue()
                  || !mc.player.isUsingItem()
                  || !mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
                  if (this.savedSlot != -1 && this.swapMode.getValue().equals("Silent") && !this.restoringSlot) {
                     InventoryUtils.selectHotbarSlot(this.savedSlot);
                     this.savedSlot = -1;
                  }

                  if (this.restoringSlot) {
                     this.restoringSlot = false;
                  }

                  if (this.needStartPacket && this.packetMineTask == null && rebreakTask != null) {
                     this.placeEnderChestAt(rebreakTask.pos);
                  }

                  if (this.needStopPacket) {
                     this.scanMineDownTarget();
                  }

                  if (this.secondaryTask != null) {
                     if (!this.secondaryTask.started) {
                        this.secondaryTask.updateProgress();
                     } else {
                        BlockPos pos = this.secondaryTask.pos;
                        if (mc.world.getBlockState(pos).getBlock().asItem() != Items.AIR
                           && !this.secondaryTask.stopwatch.hasPassed(this.firstWait.getValue().intValue() * 100L)) {
                           int i = mc.player.getInventory().selectedSlot;
                           BlockState state = mc.world.getBlockState(this.secondaryTask.pos);
                           int i2 = this.findFastestToolSlot(state);
                           if (i2 != -1 && i2 != mc.player.getInventory().selectedSlot) {
                              InventoryUtils.selectHotbarSlot(i2);
                           }

                           if (this.swapMode.getValue().equals("Silent") && i != i2 && this.savedSlot == -1) {
                              this.savedSlot = i;
                           }

                           PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(this.swingSide.getValue()));
                        } else {
                           this.secondaryTask = null;
                        }
                     }
                  }

                  if (this.packetMineTask != null) {
                     if (mc.world.getBlockState(this.packetMineTask.pos).getBlock() == Blocks.AIR
                        || mc.world.getBlockState(this.packetMineTask.pos).getBlock() == Blocks.WATER
                        || mc.world.getBlockState(this.packetMineTask.pos).getBlock() == Blocks.LAVA) {
                        if (this.fade.getValue()) {
                           this.stopwatches.put(this.packetMineTask.pos, new Stopwatch());
                        }

                        rebreakTask = new PacketMineTask(this, this.packetMineTask.pos, this.packetMineTask.direction);
                        this.packetMineTask = null;
                        this.mineTimer.reset();
                        this.pos = null;
                        return;
                     }

                     if (!this.packetMineTask.completed) {
                        if (!this.mineTimer.hasElapsedMillis(this.packetMineTask.initialSpeed * 1000.0F)) {
                           return;
                        }

                        if (this.swapMode.getValue().equals("Silent") && this.savedSlot == -1) {
                           this.savedSlot = mc.player.getInventory().selectedSlot;
                        }

                        this.packetMineTask.completed = true;
                        int i3 = this.findFastestToolSlot(mc.world.getBlockState(this.packetMineTask.pos));
                        if (i3 != -1 && i3 != mc.player.getInventory().selectedSlot) {
                           InventoryUtils.selectHotbarSlot(i3);
                        }

                        PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(this.swingSide.getValue()));
                        if (this.bypassGround.getValue()) {
                           Full full = new Full(
                              mc.player.getX(),
                              mc.player.getY() + 1.0E-9,
                              mc.player.getZ(),
                              mc.player.getYaw(),
                              mc.player.getPitch(),
                              true,
                              true
                           );
                           mc.getNetworkHandler().sendPacket(full);
                           mc.player.setOnGround(true);
                        }

                        if (!this.grimV3.getValue()) {
                           if (this.doubleBreak.getValue() && !mc.player.isInFluid()) {
                              mc.player
                                 .networkHandler
                                 .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, this.packetMineTask.direction));
                              mc.player
                                 .networkHandler
                                 .sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.packetMineTask.pos, this.packetMineTask.direction));
                              ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                              PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(
                                 Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, this.packetMineTask.direction
                              );
                              networkHandler.sendPacket(playerActionC2SPacket);
                              this.switchPending = true;
                           }

                           if (mc.player.isInFluid() || !this.doubleBreak.getValue()) {
                              mc.player
                                 .networkHandler
                                 .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.packetMineTask.pos, this.packetMineTask.direction));
                              mc.player
                                 .networkHandler
                                 .sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.packetMineTask.pos, this.packetMineTask.direction));
                              mc.player
                                 .networkHandler
                                 .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.packetMineTask.pos, this.packetMineTask.direction));
                           }
                        } else {
                           ClientPlayNetworkHandler networkHandler2 = mc.player.networkHandler;
                           PlayerActionC2SPacket playerActionC2SPacket2 = new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.packetMineTask.pos, this.packetMineTask.direction);
                           networkHandler2.sendPacket(playerActionC2SPacket2);
                        }

                        this.packetMineTask.updateProgress();
                        return;
                     }

                     if (this.packetMineTask.started) {
                        if (this.fade.getValue() && !this.airEnd.getValue()) {
                           this.stopwatches.put(this.packetMineTask.pos, new Stopwatch());
                        }

                        int i4 = mc.player.getInventory().selectedSlot;
                        int i5 = this.findFastestToolSlot(mc.world.getBlockState(this.packetMineTask.pos));
                        if (i5 != -1 && i5 != mc.player.getInventory().selectedSlot) {
                           InventoryUtils.selectHotbarSlot(i5);
                        }

                        if (this.swapMode.getValue().equals("Silent") && i4 != i5 && this.savedSlot == -1) {
                           this.savedSlot = i4;
                        }

                        PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(this.swingSide.getValue()));
                        if (list.contains(mc.world.getBlockState(this.packetMineTask.pos).getBlock())
                           && !this.doubleBreak.getValue()
                           && this.grimV3.getValue()) {
                           if (this.bypassGround.getValue()) {
                              mc.getNetworkHandler()
                                 .sendPacket(
                                    new Full(
                                       mc.player.getX(),
                                       mc.player.getY() + 1.0E-9,
                                       mc.player.getZ(),
                                       mc.player.getYaw(),
                                       mc.player.getPitch(),
                                       true,
                                       true
                                    )
                                 );
                              mc.player.setOnGround(true);
                           }

                           if (this.doubleBreak.getValue()) {
                              sendSequencedPacket(
                                 arg -> new PlayerActionC2SPacket(
                                    Action.START_DESTROY_BLOCK, BlockPos.ofFloored(mc.player.getPos()).withY(11451), Direction.DOWN, arg
                                 )
                              );
                           }

                           this.packetMineTask.aborted = true;
                           mc.player
                              .networkHandler
                              .sendPacket(
                                 new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos))
                              );
                           mc.player
                              .networkHandler
                              .sendPacket(
                                 new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos))
                              );
                           mc.player
                              .networkHandler
                              .sendPacket(
                                 new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos))
                              );
                        } else if (this.resetMine.getValue()) {
                           if (this.packetMineTask.retryCount < this.stopTimes.getValue().intValue()) {
                              if (this.bypassGround.getValue()) {
                                 mc.getNetworkHandler()
                                    .sendPacket(
                                       new Full(
                                          mc.player.getX(),
                                          mc.player.getY() + 1.0E-9,
                                          mc.player.getZ(),
                                          mc.player.getYaw(),
                                          mc.player.getPitch(),
                                          true,
                                          true
                                       )
                                    );
                                 mc.player.setOnGround(true);
                              }

                              if (this.doubleBreak.getValue() && this.grimV3.getValue()) {
                                 sendSequencedPacket(
                                    arg -> new PlayerActionC2SPacket(
                                       Action.START_DESTROY_BLOCK, BlockPos.ofFloored(mc.player.getPos()).withY(11451), Direction.DOWN, arg
                                    )
                                 );
                              }

                              this.packetMineTask.aborted = true;
                              mc.player
                                 .networkHandler
                                 .sendPacket(
                                    new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos))
                                 );
                              this.packetMineTask.retryCount++;
                              this.switchPending = true;
                           }
                        } else {
                           if (this.bypassGround.getValue()) {
                              mc.getNetworkHandler()
                                 .sendPacket(
                                    new Full(
                                       mc.player.getX(),
                                       mc.player.getY() + 1.0E-9,
                                       mc.player.getZ(),
                                       mc.player.getYaw(),
                                       mc.player.getPitch(),
                                       true,
                                       true
                                    )
                                 );
                              mc.player.setOnGround(true);
                           }

                           if (this.doubleBreak.getValue() && this.grimV3.getValue()) {
                              sendSequencedPacket(
                                 arg -> new PlayerActionC2SPacket(
                                    Action.START_DESTROY_BLOCK, BlockPos.ofFloored(mc.player.getPos()).withY(11451), Direction.DOWN, arg
                                 )
                              );
                           }

                           this.packetMineTask.aborted = true;
                           this.switchPending = true;
                           mc.player
                              .networkHandler
                              .sendPacket(
                                 new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos))
                              );
                        }

                        if (!this.airEnd.getValue()) {
                           rebreakTask = new PacketMineTask(this, this.packetMineTask.pos, this.packetMineTask.direction);
                           this.packetMineTask = null;
                           this.pos = null;
                        } else if (this.resetMine.getValue() && this.packetMineTask.stopwatch.hasPassed(this.rMDelay.getValue().intValue() * 100L)) {
                           mc.player
                              .networkHandler
                              .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.packetMineTask.pos, this.packetMineTask.direction));
                           this.handleMineDown(this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos));
                        }

                        this.mineTimer.reset();
                        if (((AutoMine)GGBoyClient.moduleManager.getModule(AutoMine.class)).isEnabled()) {
                           AutoMine.switchTimer.reset();
                        }

                        return;
                     }

                     this.packetMineTask.updateProgress();
                  }

                  if (rebreakTask != null
                     && this.packetMineTask == null
                     && mc.world.getBlockState(rebreakTask.pos).getBlock() != Blocks.AIR
                     && mc.world.getBlockState(rebreakTask.pos).getBlock() != Blocks.WATER) {
                     BlockPos pos2 = rebreakTask.pos;
                     if (mc.world.getBlockState(pos2).getBlock() != Blocks.LAVA
                        && this.rebreak.getValue()
                        && this.stopwatch.hasElapsed(this.rebreakDelay.getValue().intValue() * 100)) {
                        int i6 = mc.player.getInventory().selectedSlot;
                        if (this.swapMode.getValue().equals("Silent") && this.savedSlot == -1) {
                           this.savedSlot = i6;
                        }

                        this.stopwatch.reset();
                        int i7 = this.findFastestToolSlot(mc.world.getBlockState(rebreakTask.pos));
                        InventoryUtils.selectHotbarSlot(i7);
                        if (!rebreakTask.failed && this.grimV3.getValue()) {
                           rebreakTask.failed = true;
                           mc.player
                              .networkHandler
                              .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, rebreakTask.pos, PlayerUtils.getClosestFacing(rebreakTask.pos)));
                        } else {
                           mc.player
                              .networkHandler
                              .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, rebreakTask.pos, PlayerUtils.getClosestFacing(rebreakTask.pos)));
                           this.stopwatch.reset();
                           this.switchPending = true;
                        }

                        if (this.swapBack.getValue() && i7 != i6) {
                           InventoryUtils.selectHotbarSlot(i6);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void abortOutOfRangeSecondary() {
      if (this.secondaryTask != null && PlayerUtils.distanceTo(this.secondaryTask.pos) > this.range.getValue().floatValue()) {
         if (this.secondaryTask.completed) {
            mc.player
               .networkHandler
               .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.secondaryTask.pos, PlayerUtils.getClosestFacing(this.secondaryTask.pos)));
         }

         this.secondaryTask = null;
      }

      if (this.packetMineTask != null && PlayerUtils.distanceTo(this.packetMineTask.pos) > this.range.getValue().floatValue()) {
         if (this.packetMineTask.completed) {
            mc.player
               .networkHandler
               .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)));
         }

         this.packetMineTask = null;
      }

      if (rebreakTask != null && PlayerUtils.distanceTo(rebreakTask.pos) > this.range.getValue().floatValue()) {
         rebreakTask = null;
      }
   }

   public void abortPrimaryTask() {
      if (this.packetMineTask != null) {
         if (this.packetMineTask.completed) {
            ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
            PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(
               Action.ABORT_DESTROY_BLOCK, this.packetMineTask.pos, PlayerUtils.getClosestFacing(this.packetMineTask.pos)
            );
            networkHandler.sendPacket(playerActionC2SPacket);
         }

         this.packetMineTask = null;
      }

      if (rebreakTask != null) {
         ClientPlayNetworkHandler networkHandler2 = mc.player.networkHandler;
         PlayerActionC2SPacket playerActionC2SPacket2 = new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, rebreakTask.pos, PlayerUtils.getClosestFacing(rebreakTask.pos));
         networkHandler2.sendPacket(playerActionC2SPacket2);
         rebreakTask = null;
      }

      this.pos = null;
   }

   public PacketMine() {
      super("PacketMine", "发包挖掘", ModuleCategory.PLAYER);
      String s = SwingMode.All.name();
      Stream stream = Arrays.stream(SwingMode.values());
      Function function = refArg -> ((Enum) refArg).name();
      this.swingSide = new ModeSetting("SwingSide", "挥手模式", s, (String[])stream.map(function).toArray(String[]::new));
      this.clickSwing = new BooleanSetting("ClickSwing", "点击挥手", false);
      this.swapBack = new BooleanSetting("SwapBack", "秒挖切回", false);
      this.airEnd = new BooleanSetting("AirEnd", "方块掉了才算结束", false);
      this.resetMine = new BooleanSetting("ResetMine", "没挖掉重置挖掘", new BooleanVisibility(this.airEnd, true), false);
      this.rMDelay = new NumberSetting("RMDelay", "", new BooleanVisibility(this.resetMine, true), 0, 0, 20);
      this.stopTimes = new NumberSetting("StopTimes", "stop包次数", new BooleanVisibility(this.resetMine, true), 3, 1, 20);
      this.grimV3 = new BooleanSetting("GrimV3", "grimV3挖掘", false);
      this.pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时停止", false);
      this.onlyMainHand = new BooleanSetting("OnlyMainHand", "只有主手吃东西时才暂停", new BooleanVisibility(this.pauseOnUse, true), true);
      this.pauseBind = new BindSetting("PauseBind", "按键暂停", KeyBind.createDefault().getValue());
      this.autoMineDown = new GroupSetting("AutoMineDown", "自动下挖", new BooleanVisibility(this.doubleBreak, true));
      this.mineDownEnable = new BooleanSetting("MineDownEnable", "Enable", "连续下挖触发双挖下挖", new GroupExpandedVisibility(this.autoMineDown), false);
      GroupExpandedVisibility groupExpandedVisibility = new GroupExpandedVisibility(this.autoMineDown);
      String s2 = PacketMineMode.Auto.name();
      Stream stream2 = Arrays.stream(PacketMineMode.values()).map(Enum::name);
      IntFunction intFunction = String[]::new;
      this.mineDownMode = new ModeSetting("MineDownMode", "下挖模式", groupExpandedVisibility, s2, (String[])stream2.toArray(intFunction));
      this.downTimes = new NumberSetting("DownTimes", "连续下挖多少次触发双挖下挖", new ModeVisibility(this.mineDownMode, PacketMineMode.Auto.name()), 2, 0, 20);
      this.mineDownBind = new BindSetting("MineDownBind", "下挖绑定", new ModeVisibility(this.mineDownMode, PacketMineMode.Bind.name()), KeyBind.createDefault().getValue());
      this.enderChestBreaker = new GroupSetting("EnderChestBreaker", "末影箱挖掘,在秒挖位置放置末影箱用于获得黑曜石");
      this.mineEnderChest = new BindSetting("MineEnderChest", "挖掘末影箱", new GroupExpandedVisibility(this.enderChestBreaker), KeyBind.createDefault().getValue());
      this.invSwap = new BooleanSetting("InvSwap", "背包鬼手", new GroupExpandedVisibility(this.enderChestBreaker), true);
      this.placeRange = new NumberSetting("PlaceRange", "放置距离.", new GroupExpandedVisibility(this.enderChestBreaker), 6.0F, 1.0F, 6.0F);
      this.render = new GroupSetting("Render", "Contains all of the settings relating to target rendering.");
      this.enable = new BooleanSetting("Enable", "开启渲染", new GroupExpandedVisibility(this.render), false);
      this.rebreakRender = new BooleanSetting("RebreakRender", "渲染秒挖方块", new GroupExpandedVisibility(this.render), false);
      this.fade = new BooleanSetting("Fade", "挖掘残影", new GroupExpandedVisibility(this.render), true);
      this.text = new BooleanSetting("Text", "渲染字体显示顺序", new GroupExpandedVisibility(this.render), true);
      this.scale = new NumberSetting("Scale", "比例", new BooleanVisibility(this.text, true), 30, 10, 100);
      this.textColor = new ColorSetting("TextColor", "字体颜色", new BooleanVisibility(this.text, true), ColorUtil.getLightBlue40());
      this.fillColor = new ColorSetting("FillColor", "面渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue40());
      this.outlineColor = new ColorSetting("OutlineColor", "线条渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue120());
      this.lastBreakSpeed = -1.0;
      this.savedSlot = -1;
      this.switchPending = false;
      this.restoringSlot = false;
      this.stopwatches = new HashMap();
      this.stopwatch = new Stopwatch();
      this.mineTimer = new Stopwatch();
      this.needStartPacket = false;
      this.needStopPacket = false;
      this.needSwitchBack = false;
      this.pos = null;
      this.mineDownTicks = 0;
      this.setDescription("发包挖掘");
   }

   public void scanMineDownTarget() {
      if (this.packetMineTask == null) {
         if (this.secondaryTask == null) {
            int i = 1;

            do {
               List list2 = unmineableBlocks;
               ClientWorld world = mc.world;
               BlockPos pos = mc.player.getBlockPos().down(i);
               if (!list2.contains(world.getBlockState(pos).getBlock())) {
                  Direction direction = PlayerUtils.getClosestFacing(mc.player.getBlockPos().down(i));
                  BlockPos pos2 = mc.player.getBlockPos().down(i);
                  this.handleMineDown(pos2, direction);
               }
            } while (++i < 3);
         } else {
            for (int i2 = 1; i2 < 3; i2++) {
               if (!unmineableBlocks.contains(mc.world.getBlockState(mc.player.getBlockPos().down(i2)).getBlock())
                  && !this.secondaryTask.pos.equals(mc.player.getBlockPos().down(i2))) {
                  this.handleMineDown(mc.player.getBlockPos().down(i2), PlayerUtils.getClosestFacing(mc.player.getBlockPos().down(i2)));
                  break;
               }
            }
         }
      } else if (this.secondaryTask == null) {
         for (int j = 1; j < 3; j++) {
            List list3 = unmineableBlocks;
            ClientWorld world2 = mc.world;
            BlockPos pos3 = mc.player.getBlockPos().down(j);
            if (!list3.contains(world2.getBlockState(pos3).getBlock()) && !this.packetMineTask.pos.equals(mc.player.getBlockPos().down(j))) {
               this.handleMineDown(mc.player.getBlockPos().down(j), PlayerUtils.getClosestFacing(mc.player.getBlockPos().down(j)));
               break;
            }
         }
      } else if (!this.packetMineTask.pos.equals(mc.player.getBlockPos().down(1))
         && !this.packetMineTask.pos.equals(mc.player.getBlockPos().down(2))) {
         for (int k = 1; k < 3; k++) {
            if (!unmineableBlocks.contains(mc.world.getBlockState(mc.player.getBlockPos().down(k)).getBlock())
               && !this.secondaryTask.pos.equals(mc.player.getBlockPos().down(k))) {
               this.handleMineDown(mc.player.getBlockPos().down(k), PlayerUtils.getClosestFacing(mc.player.getBlockPos().down(k)));
               break;
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.savedSlot != -1
            && this.savedSlot != mc.player.getInventory().selectedSlot
            && !this.swapSync.getValue()
            && !this.restoringSlot
            && this.swapMode.getValue().equals("Silent")) {
            InventoryUtils.selectHotbarSlot(this.savedSlot);
            this.savedSlot = -1;
            this.restoringSlot = false;
         }
      }
   }

   @Override
   public void onEnable() {
      this.savedSlot = -1;
      this.packetMineTask = null;
      rebreakTask = null;
      this.secondaryTask = null;
      this.stopwatches.clear();
      this.stopwatch.reset();
      this.lastBreakSpeed = -1.0;
      this.needStartPacket = false;
      this.needStopPacket = false;
      this.needSwitchBack = false;
      this.pos = null;
      this.mineDownTicks = 0;
      this.restoringSlot = false;
      AutoMine.pos = null;
      AutoMine.miningPaused = false;
      AutoMine.hasActiveTarget = false;
   }
}
