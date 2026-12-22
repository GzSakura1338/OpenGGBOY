package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SupplyMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class AntiSupply extends Module {
   public NumberSetting range = new NumberSetting("range", "放置距离", 4.0F, 0.0F, 8.0F);
   public BooleanSetting grimV3 = new BooleanSetting("GrimV3", "修改挖掘方式", false);
   public NumberSetting wait = new NumberSetting("Wait", "挖掘tick", new BooleanVisibility(this.grimV3, true), 4, 0, 20);
   public BooleanSetting resetMine = new BooleanSetting("ResetMine", "", new BooleanVisibility(this.grimV3, true), false);
   public NumberSetting reMineDelay = new NumberSetting("ReMineDelay", "多久没挖掉开始重新挖", new BooleanVisibility(this.grimV3, true), 0, 0, 20);
   public ModeSetting swapMode;
   public GroupSetting render;
   public BooleanSetting enable;
   public ColorSetting fillColor;
   public ColorSetting outlineColor;
   public BlockPos pos;
   public boolean mineStarted;
   public int savedSlot;
   public int waitTicks;
   public Stopwatch stopwatch;

   public void mineSupplyPos(BlockPos pos) {
      if (this.pos == null) {
         this.pos = pos;
      } else if (this.pos != pos) {
         this.pos = pos;
      }

      int i = PlayerUtils.findFastestToolSlot(mc.world.getBlockState(pos));
      int i2 = mc.player.getInventory().selectedSlot;
      if (i != -1 && i != i2) {
         label29: {
            if (mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
               String value = this.swapMode.getValue();
               if (!Objects.equals(SupplyMode.SILENT.name(), value)) {
                  break label29;
               }
            }

            this.savedSlot = i2;
         }

         InventoryUtils.selectHotbarSlot(i);
      }

      if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
         ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).abortPrimaryTask();
      }

      if (this.grimV3.getValue()) {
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
         mc.player.swingHand(Hand.MAIN_HAND);
         mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, PlayerUtils.getClosestFacing(pos)));
         this.mineStarted = false;
         this.waitTicks = 0;
      } else {
         mc.player.swingHand(Hand.MAIN_HAND);
         mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.UP));
         mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, Direction.UP));
         mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.UP));
      }
   }

   public AntiSupply() {
      super("AntiSupply", "反补给", ModuleCategory.COMBAT);
      String s = SupplyMode.NORMAL.name();
      Stream stream = Arrays.stream(SupplyMode.values()).map(Enum::name);
      IntFunction intFunction = String[]::new;
      this.swapMode = new ModeSetting("SwapMode", "交换方式", s, (String[])stream.toArray(intFunction));
      this.render = new GroupSetting("Render", "Contains all of the settings relating to target rendering.");
      this.enable = new BooleanSetting("Enable", "开启渲染", new GroupExpandedVisibility(this.render), false);
      this.fillColor = new ColorSetting("FillColor", "面渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue40());
      this.outlineColor = new ColorSetting("OutlineColor", "线条渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue120());
      this.pos = null;
      this.mineStarted = false;
      this.savedSlot = -1;
      this.waitTicks = 0;
      this.stopwatch = new Stopwatch();
      String s2 = "反补给";
      this.setDescription(s2);
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.enable.getValue() && this.pos != null) {
         RenderUtils.queueFilledBox(event.getMatrices(), new Box(this.pos), this.fillColor.getColor());
         RenderUtils.queueBoxOutline(event.getMatrices(), new Box(this.pos), this.outlineColor.getColor());
      }
   }

   @Override
   public void onEnable() {
      if (this.isInWorld()) {
         this.resetTarget();
      }
   }

   @Override
   public void onDisable() {
      this.resetTarget();
      this.stopwatch.reset();
   }

   @EventHandler(priority = -2)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         Class<ShulkerSupply> classValue = ShulkerSupply.class;
         if (!((ShulkerSupply)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
            if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
               if (this.savedSlot != -1 && this.savedSlot != mc.player.getInventory().selectedSlot) {
                  InventoryUtils.selectHotbarSlot(this.savedSlot);
               }

               this.savedSlot = -1;
               if (this.stopwatch.hasElapsedMillis(this.reMineDelay.getValue().floatValue() * 100.0F)) {
                  if (this.pos != null
                     && (
                        PlayerUtils.eyeDistanceTo(this.pos) > this.range.getValue().floatValue()
                           || !(mc.world.getBlockState(this.pos).getBlock() instanceof ShulkerBoxBlock)
                     )) {
                     this.pos = null;
                  }

                  if (this.pos != null && mc.world.getBlockState(this.pos).getBlock() instanceof ShulkerBoxBlock) {
                     int i = PlayerUtils.findFastestToolSlot(mc.world.getBlockState(this.pos));
                     int i2 = mc.player.getInventory().selectedSlot;
                     if (i != -1 && i != i2) {
                        if (mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING
                           || this.swapMode.getValue().equals(SupplyMode.SILENT.name())) {
                           this.savedSlot = i2;
                        }

                        InventoryUtils.selectHotbarSlot(i);
                     }

                     Hand MAIN_HAND = Hand.MAIN_HAND;
                     mc.player.swingHand(MAIN_HAND);
                     if (this.grimV3.getValue() && this.waitTicks < this.wait.getValue().intValue()) {
                        this.waitTicks++;
                     } else if (this.grimV3.getValue() && !this.mineStarted) {
                        this.mineStarted = true;
                        mc.player
                           .networkHandler
                           .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos, PlayerUtils.getClosestFacing(this.pos)));
                     } else {
                        if (this.grimV3.getValue()) {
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

                        mc.player
                           .networkHandler
                           .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, PlayerUtils.getClosestFacing(this.pos)));
                        if (this.grimV3.getValue() && this.resetMine.getValue()) {
                           mc.player
                              .networkHandler
                              .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos, PlayerUtils.getClosestFacing(this.pos)));
                           this.pos = null;
                           this.stopwatch.reset();
                        }
                     }

                     if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
                        ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).abortPrimaryTask();
                     }
                  } else {
                     ArrayList list = MiningUtils.getBlocksInRange(this.range.getValue().floatValue());

                     for (BlockPos pos : (Iterable<BlockPos>) (list)) {
                        if (mc.world.getBlockState(pos).getBlock() instanceof ShulkerBoxBlock) {
                           this.mineSupplyPos(pos);
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void resetTarget() {
      this.pos = null;
      this.savedSlot = -1;
      this.mineStarted = false;
   }
}
