package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.managers.RotationPacketSender;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.FeetPlaceMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
public class FeetPlace extends Module {
   public GroupSetting place = new GroupSetting("Place", "围剿加强放置");
   public BooleanSetting pEnable = new BooleanSetting("pEnable", "围剿加强", new GroupExpandedVisibility(this.place), false);
   public BindSetting placeBind = new BindSetting("PlaceBind", "围剿加强按键", new GroupExpandedVisibility(this.place), 0);
   public ModeSetting pType = new ModeSetting(
      "PType",
      "围剿加强类型",
      new GroupExpandedVisibility(this.place),
      FeetPlaceMode.Normal.getValue(),
      new String[]{FeetPlaceMode.Normal.getValue(), FeetPlaceMode.Super.getValue(), FeetPlaceMode.SuperPlus.getValue()}
   );
   public NumberSetting delay = new NumberSetting("delay", "围剿加强延迟", new GroupExpandedVisibility(this.place), 50, 0, 500);
   public NumberSetting placeNums = new NumberSetting("placeNums", "一次放置数量", new GroupExpandedVisibility(this.place), 1, 1, 8);
   public BooleanSetting bottomFirst = new BooleanSetting("bottomFirst", "优先放置脚下", new GroupExpandedVisibility(this.place), false);
   public BooleanSetting top = new BooleanSetting("Top", "头顶放置", new GroupExpandedVisibility(this.place), false);
   public BooleanSetting topOnly = new BooleanSetting("TopOnly", "只放置头顶", new BooleanVisibility(this.top, true), false);
   public GroupSetting groupSetting = new GroupSetting("Break", "围剿加强水晶敲击");
   public BooleanSetting bEnable = new BooleanSetting("bEnable", "围剿加强水晶敲击开关", new GroupExpandedVisibility(this.groupSetting), false);
   public BindSetting breakBind = new BindSetting("BreakBind", "围剿加强水晶敲击开关按键绑定", new GroupExpandedVisibility(this.groupSetting), 0);
   public NumberSetting delay2 = new NumberSetting("delay", "围剿加强水晶敲击延迟", new GroupExpandedVisibility(this.groupSetting), 50, 0, 500);
   public NumberSetting waitTicks = new NumberSetting("waitTicks", "围剿加强水晶敲击延迟", new GroupExpandedVisibility(this.groupSetting), 4, 0, 6);
   public ModeSetting bType = new ModeSetting(
      "BType",
      "围剿加强水晶敲击类型",
      new GroupExpandedVisibility(this.groupSetting),
      FeetPlaceMode.Normal.getValue(),
      new String[]{FeetPlaceMode.Normal.getValue(), FeetPlaceMode.Super.getValue(), FeetPlaceMode.SuperPlus.getValue()}
   );
   public GroupSetting toggle = new GroupSetting("toggle", "自动关闭");
   public BooleanSetting flying = new BooleanSetting("flying", "飞行时关闭", new GroupExpandedVisibility(this.toggle), false);
   public BooleanSetting closeByChorus = new BooleanSetting("closeByChorus", "吃了紫菘果后关闭", new GroupExpandedVisibility(this.toggle), false);
   private final List<BlockPos> positions = new ArrayList<>();
   private List<BlockPos> blockedPositions = new ArrayList<>();
   private Stopwatch stopwatch = new Stopwatch();
   private Stopwatch placeDelayTimer = new Stopwatch();
   public boolean noticeShown = false;
   private boolean pausedByChorus = false;

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof PlayerPositionLookS2CPacket && this.closeByChorus.getValue() && this.pausedByChorus && this.pEnable.getValue()) {
         this.pEnable.setValue(false);
         this.sendInfoMessage("used chorus!!!--surround turn off");
      }
   }

   private void tryAddPosition(Object obj, Object obj2) {
      if (!this.positions.contains((BlockPos)obj)
         && mc.world.getBlockState((BlockPos)obj).isReplaceable()
         && mc.world.canPlace(((Block)obj2).getDefaultState(), (BlockPos)obj, ShapeContext.absent())
         && PlacementUtils.hasPlaceDirection((BlockPos)obj, true)) {
         if ((Objects.equals(FeetPlaceMode.SuperPlus.getValue(), this.pType.getValue()) || this.pType.getValue().equals(FeetPlaceMode.Super.getValue()))
            && mc.world.getBlockState(((BlockPos)obj).add(0, -1, 0)).getBlock().getName().getString().equals("空气")) {
            return;
         }

         this.positions.add((BlockPos)obj);
      }
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.breakBind.getKey() != KeyBind.createDefault().getValue() || this.placeBind.getKey() != KeyBind.createDefault().getValue()) {
         if (event.getKey() == this.breakBind.getKey() && KeyAction.fromId(event.getAction()) == KeyAction.Press) {
            String s = "Surround--break crystal：" + (!this.bEnable.getValue() ? "on" : "off");
            this.sendInfoMessage(s);
            this.blockedPositions.clear();
            this.bEnable.setValue(!this.bEnable.getValue());
         }

         if (event.getKey() == this.placeBind.getKey() && KeyAction.fromId(event.getAction()) == KeyAction.Press) {
            this.sendInfoMessage("Surround--Feetplace：" + (!this.pEnable.getValue() ? "on" : "off"));
            this.pEnable.setValue(!this.pEnable.getValue());
         }
      }
   }

   @Override
   public void onEnable() {
      if (!this.positions.isEmpty()) {
         this.positions.clear();
      }

      this.stopwatch.reset();
      this.placeDelayTimer.reset();
      this.pausedByChorus = false;
   }

   private void collectSurroundPositions(Object obj) {
      this.positions.clear();
      BlockPos blockPos = mc.player.getBlockPos();
      if (this.pEnable.getValue()) {
         if (this.top.getValue()) {
            BlockPos pos = blockPos.add(0, 2, 0);
            Block block = (Block)obj;
            BlockPos pos2 = pos;
            this.tryAddPosition(pos2, block);
            this.tryAddPosition(blockPos.add(1, 2, 0), (Block)obj);
            byte b = 0;
            byte b2 = 2;
            byte b3 = -1;
            this.tryAddPosition(blockPos.add(b3, b2, b), (Block)obj);
            this.tryAddPosition(blockPos.add(0, 2, 1), (Block)obj);
            pos = blockPos.add(0, 2, -1);
            Block block2 = (Block)obj;
            BlockPos pos3 = pos;
            this.tryAddPosition(pos3, block2);
         }

         if (!this.topOnly.getValue()) {
            String value = this.pType.getValue();
            switch (value) {
               case "Normal":
                     byte b4 = 0;
                     byte b5 = 0;
                     byte b6 = 1;
                     this.tryAddPosition(blockPos.add(b6, b5, b4), (Block)obj);
                     this.tryAddPosition(blockPos.add(-1, 0, 0), (Block)obj);
                     byte b7 = 1;
                     byte b8 = 0;
                     byte b9 = 0;
                     this.tryAddPosition(blockPos.add(b9, b8, b7), (Block)obj);
                     this.tryAddPosition(blockPos.add(0, 0, -1), (Block)obj);
                  
                  break;
               case "Super":
                     this.tryAddPosition(blockPos.add(1, 0, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(1, 0, 1), (Block)obj);
                     this.tryAddPosition(blockPos.add(-1, 0, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(-1, 0, 1), (Block)obj);
                     BlockPos pos4 = blockPos.add(0, 0, 1);
                     Block block3 = (Block)obj;
                     BlockPos pos5 = pos4;
                     this.tryAddPosition(pos5, block3);
                     this.tryAddPosition(blockPos.add(1, 0, -1), (Block)obj);
                     this.tryAddPosition(blockPos.add(0, 0, -1), (Block)obj);
                     pos4 = blockPos.add(-1, 0, -1);
                     Block block4 = (Block)obj;
                     BlockPos pos6 = pos4;
                     this.tryAddPosition(pos6, block4);
                     byte b10 = 0;
                     byte b11 = 0;
                     byte b12 = 2;
                     this.tryAddPosition(blockPos.add(b12, b11, b10), (Block)obj);
                     byte b13 = 0;
                     byte b14 = 0;
                     byte b15 = -2;
                     this.tryAddPosition(blockPos.add(b15, b14, b13), (Block)obj);
                     this.tryAddPosition(blockPos.add(0, 0, 2), (Block)obj);
                     byte b16 = -2;
                     byte b17 = 0;
                     byte b18 = 0;
                     this.tryAddPosition(blockPos.add(b18, b17, b16), (Block)obj);
                  
                  break;
               case "SuperPlus":
                     this.tryAddPosition(blockPos.add(1, 0, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(1, 0, 1), (Block)obj);
                     this.tryAddPosition(blockPos.add(-1, 0, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(-1, 0, 1), (Block)obj);
                     BlockPos pos7 = blockPos.add(0, 0, 1);
                     Block block5 = (Block)obj;
                     BlockPos pos8 = pos7;
                     this.tryAddPosition(pos8, block5);
                     this.tryAddPosition(blockPos.add(1, 0, -1), (Block)obj);
                     byte b19 = -1;
                     byte b20 = 0;
                     byte b21 = 0;
                     pos7 = blockPos.add(b21, b20, b19);
                     Block block6 = (Block)obj;
                     BlockPos pos9 = pos7;
                     this.tryAddPosition(pos9, block6);
                     this.tryAddPosition(blockPos.add(-1, 0, -1), (Block)obj);
                     this.tryAddPosition(blockPos.add(2, 0, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(-2, 0, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(0, 0, 2), (Block)obj);
                     this.tryAddPosition(blockPos.add(0, 0, -2), (Block)obj);
                     this.tryAddPosition(blockPos.add(1, 1, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(-1, 1, 0), (Block)obj);
                     pos7 = blockPos.add(0, 1, 1);
                     Block block7 = (Block)obj;
                     BlockPos pos10 = pos7;
                     this.tryAddPosition(pos10, block7);
                     this.tryAddPosition(blockPos.add(0, 1, -1), (Block)obj);
                     this.tryAddPosition(blockPos.add(2, 1, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(-2, 1, 0), (Block)obj);
                     this.tryAddPosition(blockPos.add(0, 1, 2), (Block)obj);
                     this.tryAddPosition(blockPos.add(0, 1, -2), (Block)obj);
                     this.tryAddPosition(blockPos.add(-1, 1, 1), (Block)obj);
                     pos7 = blockPos.add(1, 1, -1);
                     Block block8 = (Block)obj;
                     BlockPos pos11 = pos7;
                     this.tryAddPosition(pos11, block8);
                     byte b22 = 1;
                     byte b23 = 1;
                     byte b24 = 1;
                     this.tryAddPosition(blockPos.add(b24, b23, b22), (Block)obj);
                     this.tryAddPosition(blockPos.add(-1, 1, -1), (Block)obj);
                  
            }
         }

         BlockPos pos12 = blockPos.add(0, -1, 0);
         Block block9 = (Block)obj;
         BlockPos pos13 = pos12;
         this.tryAddPosition(pos13, block9);
      }

      if (this.bEnable.getValue()) {
         if (this.flying.getValue() && (mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA || mc.player.isGliding())) {
            return;
         }

         Iterator iterator = mc.world.getEntities().iterator();
         int i = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
         if (i == -1) {
            return;
         }

         while (iterator.hasNext()) {
            Entity entity = (Entity)iterator.next();
            if (entity instanceof EndCrystalEntity && PlayerUtils.distanceTo(entity) <= 5.0) {
               if (this.bType.getValue().equals(FeetPlaceMode.Normal.getValue())) {
                  BlockPos blockPos2 = entity.getBlockPos();
                  byte b25 = 0;
                  byte b26 = 0;
                  byte b27 = -1;
                  if ((
                        blockPos2.equals(blockPos.add(b27, b26, b25))
                           || entity.getBlockPos().equals(blockPos.add(1, 0, 0))
                           || entity.getBlockPos().equals(blockPos.add(0, 0, 1))
                           || entity.getBlockPos().equals(blockPos.add(0, 0, -1))
                     )
                     && this.placeDelayTimer.hasPassed(this.delay2.getValue().intValue())) {
                     BlockPos blockPos3 = entity.getBlockPos();
                     GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(blockPos3), (float)AngleUtils.getPitchTo(blockPos3)).setPriority(10));
                     mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
                     mc.player.resetLastAttackedTicks();
                     PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                     GGBoyClient.rotationPacketSender.syncRotation();
                     this.placeDelayTimer.reset();
                     if (!this.blockedPositions.contains(entity.getBlockPos())) {
                        this.blockedPositions.add(entity.getBlockPos());
                     }
                  }
               }

               String value2 = this.bType.getValue();
               label160:
               if (Objects.equals(FeetPlaceMode.Super.getValue(), value2)) {
                  BlockPos blockPos4 = entity.getBlockPos();
                  BlockPos pos14 = blockPos.add(2, 0, 0);
                  if (!blockPos4.equals(pos14) && !entity.getBlockPos().equals(blockPos.add(-2, 0, 0))) {
                     BlockPos blockPos5 = entity.getBlockPos();
                     byte b28 = 2;
                     byte b29 = 0;
                     byte b30 = 0;
                     if (!blockPos5.equals(blockPos.add(b30, b29, b28))) {
                        BlockPos blockPos6 = entity.getBlockPos();
                        BlockPos pos15 = blockPos.add(0, 0, -2);
                        if (!blockPos6.equals(pos15)
                           && !entity.getBlockPos().equals(blockPos.add(1, 0, 1))
                           && !entity.getBlockPos().equals(blockPos.add(-1, 0, 1))
                           && !entity.getBlockPos().equals(blockPos.add(1, 0, -1))) {
                           BlockPos blockPos7 = entity.getBlockPos();
                           byte b31 = 0;
                           byte b32 = 0;
                           byte b33 = -1;
                           if (!blockPos7.equals(blockPos.add(b33, b32, b31))
                              && !entity.getBlockPos().equals(blockPos.add(1, 0, 0))
                              && !entity.getBlockPos().equals(blockPos.add(0, 0, 1))
                              && !entity.getBlockPos().equals(blockPos.add(0, 0, -1))) {
                              break label160;
                           }
                        }
                     }
                  }

                  if (this.placeDelayTimer.hasPassed(this.delay2.getValue().intValue())) {
                     BlockPos blockPos8 = entity.getBlockPos();
                     RotationPacketSender rotationPacketSender = GGBoyClient.rotationPacketSender;
                     Rotation rotation = new Rotation((float)AngleUtils.getYawTo(blockPos8), (float)AngleUtils.getPitchTo(blockPos8));
                     byte b34 = 10;
                     rotationPacketSender.sendRotation(rotation.setPriority(b34));
                     mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
                     mc.player.resetLastAttackedTicks();
                     PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                     GGBoyClient.rotationPacketSender.syncRotation();
                     this.placeDelayTimer.reset();
                     List blockedPositions = this.blockedPositions;
                     BlockPos blockPos9 = entity.getBlockPos();
                     if (!blockedPositions.contains(blockPos9)) {
                        this.blockedPositions.add(entity.getBlockPos());
                     }
                  }
               }

               if (this.bType.getValue().equals(FeetPlaceMode.SuperPlus.getValue())) {
                  BlockPos blockPos10 = entity.getBlockPos();
                  BlockPos pos16 = blockPos.add(2, 0, 0);
                  if (!blockPos10.equals(pos16)) {
                     BlockPos blockPos11 = entity.getBlockPos();
                     BlockPos pos17 = blockPos.add(-2, 0, 0);
                     if (!blockPos11.equals(pos17)) {
                        BlockPos blockPos12 = entity.getBlockPos();
                        BlockPos pos18 = blockPos.add(0, 0, 2);
                        if (!blockPos12.equals(pos18)
                           && !entity.getBlockPos().equals(blockPos.add(0, 0, -2))
                           && !entity.getBlockPos().equals(blockPos.add(1, 0, 1))
                           && !entity.getBlockPos().equals(blockPos.add(-1, 0, 1))
                           && !entity.getBlockPos().equals(blockPos.add(1, 0, -1))
                           && !entity.getBlockPos().equals(blockPos.add(-1, 0, 0))) {
                           BlockPos blockPos13 = entity.getBlockPos();
                           byte b35 = 0;
                           byte b36 = 0;
                           byte b37 = 1;
                           if (!blockPos13.equals(blockPos.add(b37, b36, b35)) && !entity.getBlockPos().equals(blockPos.add(0, 0, 1))) {
                              BlockPos blockPos14 = entity.getBlockPos();
                              BlockPos pos19 = blockPos.add(0, 0, -1);
                              if (!blockPos14.equals(pos19)
                                 && !entity.getBlockPos().equals(blockPos.add(-1, 0, -1))
                                 && !entity.getBlockPos().equals(blockPos.add(-1, 1, 0))
                                 && !entity.getBlockPos().equals(blockPos.add(1, 1, 0))) {
                                 BlockPos blockPos15 = entity.getBlockPos();
                                 byte b38 = 1;
                                 byte b39 = 1;
                                 byte b40 = 0;
                                 if (!blockPos15.equals(blockPos.add(b40, b39, b38))
                                    && !entity.getBlockPos().equals(blockPos.add(0, 1, -1))
                                    && !entity.getBlockPos().equals(blockPos.add(-2, 1, 0))
                                    && !entity.getBlockPos().equals(blockPos.add(2, 1, 0))) {
                                    BlockPos blockPos16 = entity.getBlockPos();
                                    byte b41 = 2;
                                    byte b42 = 1;
                                    byte b43 = 0;
                                    if (!blockPos16.equals(blockPos.add(b43, b42, b41)) && !entity.getBlockPos().equals(blockPos.add(0, 1, -2))) {
                                       BlockPos blockPos17 = entity.getBlockPos();
                                       BlockPos pos20 = blockPos.add(1, 1, -1);
                                       if (!blockPos17.equals(pos20)
                                          && !entity.getBlockPos().equals(blockPos.add(1, 1, 1))
                                          && !entity.getBlockPos().equals(blockPos.add(-1, 1, -1))
                                          && !entity.getBlockPos().equals(blockPos.add(-1, 1, 1))) {
                                          BlockPos blockPos18 = entity.getBlockPos();
                                          byte b44 = 0;
                                          byte b45 = 2;
                                          byte b46 = -1;
                                          if (!blockPos18.equals(blockPos.add(b46, b45, b44))
                                             && !entity.getBlockPos().equals(blockPos.add(1, 2, 0))
                                             && !entity.getBlockPos().equals(blockPos.add(0, 2, 1))) {
                                             BlockPos blockPos19 = entity.getBlockPos();
                                             BlockPos pos21 = blockPos.add(0, 2, -1);
                                             if (!blockPos19.equals(pos21)
                                                && !entity.getBlockPos().equals(blockPos.add(0, 3, 0))
                                                && !entity.getBlockPos().equals(blockPos.add(0, -1, 1))
                                                && !entity.getBlockPos().equals(blockPos.add(0, -1, -1))
                                                && !entity.getBlockPos().equals(blockPos.add(1, -1, 0))
                                                && !entity.getBlockPos().equals(blockPos.add(-1, -1, 0))) {
                                                continue;
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (this.placeDelayTimer.hasPassed(this.delay2.getValue().intValue())) {
                     if (entity.age > this.waitTicks.getValue().intValue()) {
                        BlockPos blockPos20 = entity.getBlockPos();
                        GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(blockPos20), (float)AngleUtils.getPitchTo(blockPos20)).setPriority(10));
                        mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
                        PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                        GGBoyClient.rotationPacketSender.syncRotation();
                        this.placeDelayTimer.reset();
                     }

                     if (!this.blockedPositions.contains(entity.getBlockPos())) {
                        this.blockedPositions.add(entity.getBlockPos());
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            Class<HoleSnap> classValue = HoleSnap.class;
            if (!((HoleSnap)GGBoyClient.moduleManager.getModule(classValue)).isEnabled() || PlayerUtils.isSurrounded(mc.player)) {
               if (this.closeByChorus.getValue()) {
                  if (mc.player.getActiveItem().getItem() == Items.CHORUS_FRUIT) {
                     this.pausedByChorus = true;
                  } else {
                     this.pausedByChorus = false;
                  }
               }

               if (!this.noticeShown) {
                  this.sendInfoMessage("Surround on");
                  this.noticeShown = true;
               }

               if (this.pEnable.getValue()
                  && (mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA || mc.player.isGliding())
                  && this.flying.getValue()) {
                  this.pEnable.setValue(false);
                  this.sendInfoMessage("dont use elytra during surround -- surround turn off!!!");
               }

               int i = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
               int i2 = mc.player.getInventory().selectedSlot;
               if (i == -1) {
                  this.positions.clear();
               } else {
                  this.collectSurroundPositions(Blocks.OBSIDIAN);
                  if (this.positions.contains(mc.player.getBlockPos().down()) && this.bottomFirst.getValue()) {
                     InventoryUtils.selectHotbarAndSave(i, true);
                     PlacementUtils.canPlaceAt(mc.player.getBlockPos().down(), true, true);
                     InventoryUtils.restoreHotbarSlot();
                  }

                  if (this.stopwatch.hasPassed(this.delay.getValue().intValue()) && this.positions.size() > 0) {
                     int i3 = Math.min(this.placeNums.getValue().intValue(), this.positions.size());

                     for (int i4 = 0; i4 < i3; i4++) {
                        InventoryUtils.selectHotbarAndSave(i, true);
                        PlacementUtils.canPlaceAt((BlockPos)this.positions.get(i4), true, true);
                        InventoryUtils.restoreHotbarSlot();
                     }

                     this.stopwatch.reset();
                  }

                  if (this.blockedPositions.size() > 0 && this.stopwatch.hasPassed(this.delay.getValue().intValue()) && i != -1) {
                     this.blockedPositions = (List<BlockPos>)this.blockedPositions
                        .stream()
                        .filter(
                           arg -> mc.world.getBlockState(arg).getBlock().asItem() == Items.AIR
                              && PlacementUtils.hasPlaceDirection(arg, true)
                              && PlayerUtils.distanceTo(arg) <= 4.0
                        )
                        .collect(Collectors.toList());
                     int i5 = Math.min(this.placeNums.getValue().intValue(), this.blockedPositions.size());

                     for (int j = 0; j < i5; j++) {
                        if (mc.world.getBlockState((BlockPos)this.blockedPositions.get(j)).isReplaceable()
                           && mc.world.canPlace(Blocks.OBSIDIAN.getDefaultState(), (BlockPos)this.blockedPositions.get(j), ShapeContext.absent())) {
                           if (mc.world.getBlockState(((BlockPos)this.blockedPositions.get(j)).add(0, -1, 0)).getBlock().getName().getString().equals("空气")
                              && mc.world.getBlockState(((BlockPos)this.blockedPositions.get(j)).add(1, 0, 0)).getBlock().getName().getString().equals("空气")
                              && mc.world
                                 .getBlockState(((BlockPos)this.blockedPositions.get(j)).add(-1, 0, 0))
                                 .getBlock()
                                 .getName()
                                 .getString()
                                 .equals("空气")
                              && mc.world.getBlockState(((BlockPos)this.blockedPositions.get(j)).add(0, 0, 1)).getBlock().getName().getString().equals("空气")
                              )
                            {
                              String s = mc.world
                                 .getBlockState(((BlockPos)this.blockedPositions.get(j)).add(0, 0, -1))
                                 .getBlock()
                                 .getName()
                                 .getString();
                              if (Objects.equals("空气", s)) {
                                 continue;
                              }
                           }

                           int i6 = mc.player.getInventory().selectedSlot;
                           InventoryUtils.selectHotbarAndSave(i, true);
                           PlacementUtils.canPlaceAt((BlockPos)this.blockedPositions.get(j), true, true);
                           InventoryUtils.restoreHotbarSlot();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public String getSuffix() {
      String s = "";
      if (this.pEnable.getValue()) {
         s = "" + "place";
         if (this.bEnable.getValue()) {
            s = s + ",break";
         }
      } else if (this.bEnable.getValue()) {
         s = "" + "break";
      }

      return s;
   }

   public FeetPlace() {
      super("FeetPlace", "围脚加强", ModuleCategory.COMBAT);
      this.setDescription("围脚加强");
   }
}
