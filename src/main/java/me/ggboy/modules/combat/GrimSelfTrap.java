package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerAddEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.events.impl.PlayerRemoveEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class GrimSelfTrap extends Module {
   public BooleanSetting onlyObsidian = new BooleanSetting("OnlyObsidian", "只使用黑曜石围脚", false);
   public BooleanSetting invSwap = new BooleanSetting("InvSwap", "背包鬼手", false);
   public NumberSetting delay = new NumberSetting("delay", "放置延迟.", 0, 0, 20);
   public NumberSetting placeNums = new NumberSetting("placeNums", "放置数量.", 4, 1, 16);
   public BooleanSetting attack = new BooleanSetting("attack", "敲击阻碍围脚的水晶", true);
   public BooleanSetting protect = new BooleanSetting("protect", "protect", false);
   public BooleanSetting top = new BooleanSetting("top", "围脚是否包含脚底位置", true);
   public BooleanSetting antiPistonCrystal = new BooleanSetting("AntiPistonCrystal", "反活塞水晶", true);
   public BooleanSetting mineIgnore = new BooleanSetting("MineIgnore", "挖掘忽视", true);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西停止", false);
   public GroupSetting toggle = new GroupSetting("toggle", "何时自动关闭");
   public BooleanSetting yChange = new BooleanSetting("yChange", "y值发生改变自动关闭", new GroupExpandedVisibility(this.toggle), false);
   public BooleanSetting chorus = new BooleanSetting("chorus", "吃过紫菘果自动关闭围脚", new GroupExpandedVisibility(this.toggle), false);
   public BooleanSetting pearl = new BooleanSetting("pearl", "使用珍珠自动关闭围脚", new GroupExpandedVisibility(this.toggle), false);
   public BooleanSetting flying = new BooleanSetting("flying", "飞行状态关闭围脚", new GroupExpandedVisibility(this.toggle), false);
   public BooleanSetting death = new BooleanSetting("death", "死亡后关闭围脚", new GroupExpandedVisibility(this.toggle), false);
   public GroupSetting render = new GroupSetting("Render", "Contains all of the settings relating to target rendering.");
   public BooleanSetting enable = new BooleanSetting("enable", "开启渲染", new GroupExpandedVisibility(this.render), false);
   public ColorSetting fillColor = new ColorSetting("FillColor", "面渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue40());
   public ColorSetting outlineColor = new ColorSetting("OutlineColor", "线条渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue120());
   private int delayTicks = 0;
   private int startY = -1000;
   private boolean pausedByChorus = false;
   private Thread thread = null;
   private ConcurrentHashMap<BlockPos, Long> map = new ConcurrentHashMap<>();
   public List<BlockPos> positions = new ArrayList<>();

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerInteractItemC2SPacket arg
         && this.pearl.getValue()
         && mc.player.getMainHandStack().getItem() == Items.ENDER_PEARL) {
         this.sendInfoMessage("使用了末影珍珠，selfTrap关闭");
         this.setEnabled(false);
      }
   }

   @EventHandler
   public void onPlayerRemove(PlayerRemoveEvent event) {
      if (!this.isOutOfWorld()) {
         PlayerEntity player = mc.world.getPlayerByUuid(event.getUuid());
         if (player != null && mc.player == player) {
            this.setEnabled(false);
         }
      }
   }

   @Override
   public void onEnable() {
      this.delayTicks = 20;
      this.startY = -1000;
      this.pausedByChorus = false;
      this.thread = null;
      this.map.clear();
      this.positions.clear();
   }

   @EventHandler
   public void onPlayerAdd(PlayerAddEvent event) {
      if (!this.isOutOfWorld()) {
         PlayerEntity player = mc.world.getPlayerByUuid(event.getUuid());
         if (player != null && mc.player == player) {
            this.setEnabled(false);
         }
      }
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (event.getKey() == this.getBindKey()
         && KeyAction.fromId(event.getAction()).equals(KeyAction.Release)
         && mc.currentScreen != null
         && this.isInWorld()
         && mc.currentScreen instanceof GenericContainerScreen
         && !this.toggleOnRelese.getValue()) {
         mc.player.closeHandledScreen();
         boolean flag = false;
         this.setEnabled(flag);
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.isInWorld()) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket && this.chorus.getValue() && this.pausedByChorus) {
            this.sendInfoMessage("吃了紫菘果，selfTrap关闭");
            this.setEnabled(false);
         }

         if (event.getPacket() instanceof BlockUpdateS2CPacket arg && this.protect.getValue() && !mc.player.isCrawling() && !this.positions.isEmpty()) {
            BlockPos pos = arg.getPos();
            if (this.positions.contains(pos)
               && (arg.getState().getBlock() == Blocks.OBSIDIAN || arg.getState().getBlock() == Blocks.ENDER_CHEST)
               && pos.getY() == mc.player.getBlockY()
               && mc.world.getBlockState(pos.up()).getBlock().asItem() == Items.AIR
               && mc.world.getBlockState(pos.up()).isReplaceable()) {
               int i = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
               int i2 = mc.player.getInventory().selectedSlot;
               if (i == -1 && this.invSwap.getValue()) {
                  i = HotbarUtils.findLastStorageItemSlot(Items.OBSIDIAN);
               }

               if (i == -1) {
                  if (this.onlyObsidian.getValue()) {
                     return;
                  }

                  i = HotbarUtils.findLastHotbarItemSlot(Items.ENDER_CHEST);
                  if (i == -1 && this.invSwap.getValue()) {
                     i = HotbarUtils.findLastStorageItemSlot(Items.ENDER_CHEST);
                  }

                  if (i == -1) {
                     return;
                  }
               }

               if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }

               if (!this.map.containsKey(pos)) {
                  this.map.put(pos, System.currentTimeMillis());
               }

               PlacementUtils.canPlaceAt(pos, true, true);
               if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i2);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (mc.player.isGliding() && this.flying.getValue()) {
            this.sendInfoMessage("飞行中，selfTrap关闭");
            this.setEnabled(false);
         } else if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            if (!this.pauseOnUse.getValue()
               || !mc.player.isUsingItem()
                  && (!mc.options.useKey.isPressed() || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null)
                  && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
               if (this.yChange.getValue()) {
                  if (this.startY == -1000) {
                     this.startY = mc.player.getBlockPos().getY();
                  }

                  if (mc.player.getBlockPos().getY() != this.startY) {
                     this.sendInfoMessage("Y值发生变化，selfTrap关闭");
                     this.setEnabled(false);
                     return;
                  }
               }

               if (this.chorus.getValue()) {
                  if (mc.player.getActiveItem().getItem() == Items.CHORUS_FRUIT) {
                     this.pausedByChorus = true;
                  } else {
                     this.pausedByChorus = false;
                  }
               }

               if (this.death.getValue() && mc.player.isDead()) {
                  this.sendInfoMessage("玩家死亡，selfTrap关闭");
                  this.setEnabled(false);
               } else if (this.isInWorld()) {
                  int i = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
                  if (i == -1 && this.invSwap.getValue()) {
                     i = HotbarUtils.findLastStorageItemSlot(Items.OBSIDIAN);
                  }

                  if (i == -1) {
                     if (this.onlyObsidian.getValue()) {
                        return;
                     }

                     i = HotbarUtils.findLastHotbarItemSlot(Items.ENDER_CHEST);
                     if (i == -1 && this.invSwap.getValue()) {
                        i = HotbarUtils.findLastStorageItemSlot(Items.ENDER_CHEST);
                     }

                     if (i == -1) {
                        return;
                     }
                  }

                  if (this.delayTicks < this.delay.getValue().intValue()) {
                     this.delayTicks++;
                  } else {
                     this.delayTicks = 0;
                     this.positions.clear();
                     this.positions = this.getSelfTrapPositions();
                     ArrayList list = new ArrayList();
                     this.positions = (List<BlockPos>)this.positions
                        .stream()
                        .filter(
                           arg -> {
                              if (MiningUtils.canPlaceObsidianStrict(arg, !this.attack.getValue())) {
                                 BlockState state = mc.world.getBlockState(arg);
                                 ClientWorld world = mc.world;
                                 if (!state.isFullCube(world, arg) && PlacementUtils.hasPlaceDirection(arg, true)) {
                                    return true;
                                 }
                              }

                              if (mc.world.getBlockState(arg).getBlock().asItem() == Items.AIR
                                 && arg.getY() == mc.player.getBlockPos().getY()
                                 && mc.world.getBlockState(arg).isReplaceable()) {
                                 list.add(arg);
                              }

                              return false;
                           }
                        )
                        .collect(Collectors.toList());

                     for (BlockPos pos : (Iterable<BlockPos>) (list)) {
                        BlockPos down = pos.down();
                        if (PlacementUtils.hasPlaceDirection(down, true) && !this.positions.contains(down)) {
                           this.positions.add(0, down);
                        }
                     }

                     if (this.top.getValue() && mc.player.isOnGround()) {
                        BlockPos pos2 = mc.player.isCrawling() ? mc.player.getBlockPos().up() : mc.player.getBlockPos().up().up();
                        if (this.isSideExposed(pos2)
                           && mc.world
                              .getBlockState(mc.player.isCrawling() ? mc.player.getBlockPos().up() : mc.player.getBlockPos().up().up())
                              .isReplaceable()
                           && !this.positions
                              .contains(mc.player.isCrawling() ? mc.player.getBlockPos().up() : mc.player.getBlockPos().up().up())) {
                           List positions = this.positions;
                           BlockPos pos3 = mc.player.isCrawling() ? mc.player.getBlockPos().up() : mc.player.getBlockPos().up().up();
                           positions.add(0, pos3);
                        }
                     }

                     int i2 = this.positions.size();
                     int i3 = Math.min(i2, this.placeNums.getValue().intValue());
                     int i4 = mc.player.getInventory().selectedSlot;
                     PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
                     int i5 = 0;

                     outerLoop:
                     for (int i6 = 0; i5 < i2 && i6 < i3; i5++) {
                        if (!this.mineIgnore.getValue()
                           || !packetMine.isEnabled()
                           || (packetMine.packetMineTask == null || !packetMine.packetMineTask.pos.equals(this.positions.get(i5)))
                              && (PacketMine.rebreakTask == null || !PacketMine.rebreakTask.pos.equals(this.positions.get(i5)))) {
                           for (Entity entity : mc.world.getEntities()) {
                              if (entity instanceof EndCrystalEntity arg2
                                 && PlayerUtils.distanceTo(entity) < 3.0
                                 && this.attack.getValue()
                                 && entity.getBoundingBox().intersects(new Box((BlockPos)this.positions.get(i5)))) {
                                 BlockPos blockPos = arg2.getBlockPos();
                                 GGBoyClient.rotationPacketSender
                                    .sendRotation(new Rotation((float)AngleUtils.getYawTo(blockPos), (float)AngleUtils.getPitchTo(blockPos)).setPriority(10));
                                 mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(arg2, mc.player.isSneaking()));
                                 PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                                 GGBoyClient.rotationPacketSender.syncRotation();
                              }

                              if (entity instanceof PlayerEntity
                                 && PlayerUtils.distanceTo(entity) < 5.0
                                 && entity.getBoundingBox().intersects(new Box((BlockPos)this.positions.get(i5)))) {
                                 continue outerLoop;
                              }
                           }

                           if (this.top.getValue()
                              && ((BlockPos)this.positions.get(i5))
                                 .equals(mc.player.isCrawling() ? mc.player.getBlockPos().up() : mc.player.getBlockPos().up().up())) {
                              if (i < 9) {
                                 InventoryUtils.selectHotbarSlot(i);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i);
                              }

                              if (!this.map.containsKey(this.positions.get(i5))) {
                                 this.map.put((BlockPos)this.positions.get(i5), System.currentTimeMillis());
                              }

                              PlacementUtils.canPlaceAt((BlockPos)this.positions.get(i5), false, true);
                              if (i < 9) {
                                 InventoryUtils.selectHotbarSlot(i4);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i);
                              }

                              i6++;
                           } else {
                              if (i < 9) {
                                 InventoryUtils.selectHotbarSlot(i);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i);
                              }

                              if (!this.map.containsKey(this.positions.get(i5))) {
                                 this.map.put((BlockPos)this.positions.get(i5), System.currentTimeMillis());
                              }

                              PlacementUtils.canPlaceAt((BlockPos)this.positions.get(i5), true, true);
                              if (i < 9) {
                                 InventoryUtils.selectHotbarSlot(i4);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i);
                              }

                              i6++;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.enable.getValue() && this.map.size() > 0) {
         KeySetView keySet = this.map.keySet();
         Iterator iterator = keySet.iterator();

         while (iterator.hasNext()) {
            BlockPos pos = (BlockPos)iterator.next();
            long l = System.currentTimeMillis() - (Long)this.map.get(pos);
            if (l <= 500L) {
               java.awt.Color color = new java.awt.Color(
                  this.outlineColor.getColor().getRed(),
                  this.outlineColor.getColor().getGreen(),
                  this.outlineColor.getColor().getBlue(),
                  (int)(this.outlineColor.getColor().getAlpha() * (1.0F - (float)l / 500.0F))
               );
               java.awt.Color color2 = new java.awt.Color(
                  this.fillColor.getColor().getRed(),
                  this.fillColor.getColor().getGreen(),
                  this.fillColor.getColor().getBlue(),
                  (int)(this.fillColor.getColor().getAlpha() * (1.0F - (float)l / 500.0F))
               );
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos), color);
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos), color2);
            } else {
               this.map.remove(pos);
            }
         }
      }
   }

   public List getSelfTrapPositions() {
      BlockPos pos = new BlockPos(mc.player.getBlockX(), (int)Math.round(mc.player.getY()), mc.player.getBlockZ());
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();
      list2.add(pos);

      for (Direction direction : Direction.values()) {
         if (direction != Direction.DOWN && direction != Direction.UP) {
            BlockPos pos2 = pos.offset(direction);
            if (mc.player.getBoundingBox().intersects(new Box(pos2))) {
               list2.add(pos2);

               for (Direction direction2 : Direction.values()) {
                  if (direction2 != Direction.DOWN && direction2 != Direction.UP) {
                     BlockPos pos3 = pos2.offset(direction2);
                     if (mc.player.getBoundingBox().intersects(new Box(pos3)) && !list2.contains(pos3)) {
                        list2.add(pos3);
                     }
                  }
               }
            }
         }
      }

      Iterator iterator = list2.iterator();

      while (iterator.hasNext()) {
         BlockPos pos4 = (BlockPos)iterator.next();

         for (Direction direction3 : Direction.values()) {
            if (direction3 != Direction.DOWN && direction3 != Direction.UP) {
               BlockPos pos5 = pos4.offset(direction3);
               if (!mc.player.getBoundingBox().intersects(new Box(pos5)) && !((List)list).contains(pos5)) {
                  ((List)list).add(pos5);
                  list.add(pos5.up());
                  if (this.antiPistonCrystal.getValue() && mc.player.getPose() == EntityPose.STANDING) {
                     list.add(pos5.up(2));
                  }
               }
            }
         }

         if (this.top.getValue()) {
            list.add(mc.player.getPose() == EntityPose.SWIMMING ? pos4.up() : pos4.up(2));
         }

         list.add(pos4.down());
      }

      list.sort(Comparator.comparingDouble(arg -> ((BlockPos) arg).getSquaredDistance(pos)));
      return list;
   }

   public GrimSelfTrap() {
      super("GrimSelfTrap", "GrimSelfTrap", ModuleCategory.COMBAT);
      this.setDescription("Grim围住自己");
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (event.getPlayer() == mc.player && this.death.getValue()) {
         this.sendInfoMessage("玩家死亡，围脚关闭");
         this.setEnabled(false);
      }
   }

   public boolean isSideExposed(BlockPos pos) {
      if (!mc.world.getBlockState(pos.add(1, 0, 0)).isFullCube(mc.world, pos.add(1, 0, 0))) {
         BlockState state = mc.world.getBlockState(pos.add(-1, 0, 0));
         byte b = 0;
         byte b2 = 0;
         byte b3 = -1;
         if (!state.isFullCube(mc.world, pos.add(b3, b2, b))
            && !mc.world.getBlockState(pos.add(0, 0, 1)).isFullCube(mc.world, pos.add(0, 0, 1))) {
            state = mc.world.getBlockState(pos.add(0, 0, -1));
            ClientWorld world = mc.world;
            BlockPos pos2 = pos.add(0, 0, -1);
            ClientWorld clientWorld = world;
            if (!state.isFullCube(clientWorld, pos2)) {
               state = mc.world.getBlockState(pos.add(0, 1, 0));
               world = mc.world;
               byte b4 = 0;
               byte b5 = 1;
               byte b6 = 0;
               BlockPos pos3 = pos.add(b6, b5, b4);
               ClientWorld clientWorld2 = world;
               if (!state.isFullCube(clientWorld2, pos3)) {
                  state = mc.world.getBlockState(pos.add(0, -1, 0));
                  byte b7 = 0;
                  byte b8 = -1;
                  byte b9 = 0;
                  if (!state.isFullCube(mc.world, pos.add(b9, b8, b7))) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
   }
}
