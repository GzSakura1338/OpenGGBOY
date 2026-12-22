package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerAddEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.events.impl.PlayerRemoveEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.RotationPacketSender;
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
import me.ggboy.utils.world.PreciseBlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class GrimSurround extends Module {
   public BooleanSetting onlyObsidian = new BooleanSetting("OnlyObsidian", "只使用黑曜石围脚", false);
   public BooleanSetting invSwap = new BooleanSetting("InvSwap", "背包鬼手", false);
   public NumberSetting delay = new NumberSetting("delay", "放置延迟.", 0, 0, 20);
   public NumberSetting placeNums = new NumberSetting("placeNums", "放置数量.", 4, 1, 8);
   public BooleanSetting attack = new BooleanSetting("attack", "敲击阻碍围脚的水晶", true);
   public BooleanSetting advance = new BooleanSetting("Advance", "", false);
   public BooleanSetting protect = new BooleanSetting("Protect", "", false);
   public BooleanSetting bottom = new BooleanSetting("bottom", "围脚是否包含脚底位置", true);
   public BooleanSetting mineIgnore = new BooleanSetting("MineIgnore", "挖掘忽视", true);
   public BooleanSetting useFW = new BooleanSetting("useFW", "使用烟花防水晶", false);
   public BooleanSetting pauseOnPhase = new BooleanSetting("PauseOnPhase", "穿墙进基岩时停止围脚", false);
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
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.isInWorld()) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket && this.chorus.getValue() && this.pausedByChorus) {
            this.sendInfoMessage("吃了紫菘果，围脚关闭");
            this.setEnabled(false);
         }

         if (event.getPacket() instanceof ExplosionS2CPacket arg && this.protect.getValue()) {
            if (arg.center().distanceTo(mc.player.getPos()) > 5.0) {
               return;
            }

            PreciseBlockPos preciseBlockPos = new PreciseBlockPos(arg.center());
            PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
            if (mc.world.getBlockState(new PreciseBlockPos(arg.center())).getBlock() == Blocks.RESPAWN_ANCHOR) {
               if (this.mineIgnore.getValue()
                  && packetMine.isEnabled()
                  && (
                     packetMine.packetMineTask != null && packetMine.packetMineTask.pos.equals(preciseBlockPos) || PacketMine.rebreakTask != null && PacketMine.rebreakTask.pos.equals(preciseBlockPos)
                  )) {
                  return;
               }

               if (this.positions.contains(preciseBlockPos)) {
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

                  PlacementUtils.canPlaceAt(preciseBlockPos, true, true);
                  if (!this.map.containsKey(preciseBlockPos)) {
                     this.map.put(preciseBlockPos, System.currentTimeMillis());
                  }

                  if (i < 9) {
                     InventoryUtils.selectHotbarSlot(i2);
                  } else {
                     InventoryUtils.swapWithSelectedSlot(i);
                  }
               }
            }
         }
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

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (event.getPlayer() == mc.player && this.death.getValue()) {
         this.sendInfoMessage("玩家死亡，围脚关闭");
         this.setEnabled(false);
      }
   }

   @EventHandler
   public void onEntityAdd(EntityAddEvent event) {
      if (this.advance.getValue()) {
         if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            if (!this.pauseOnUse.getValue()
               || !mc.player.isUsingItem()
                  && (!mc.options.useKey.isPressed() || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null)
                  && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
               if (!this.pauseOnPhase.getValue()
                  || !this.isPlayerCentered()
                  || mc.world.getBlockState(mc.player.getBlockPos()).getBlock() != Blocks.BEDROCK
                  || !mc.player.isCrawling()
                     && mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock() != Blocks.BEDROCK
                     && mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock() != Blocks.OBSIDIAN
                     && !this.isHeadProtected()) {
                  if (event.getEntity() instanceof ItemEntity arg && PlayerUtils.distanceTo(arg) < 3.0) {
                     List positions = this.positions;
                     int i = mc.player.getInventory().selectedSlot;
                     Iterator iterator = positions.iterator();

                     BlockPos pos;
                     while (true) {
                        if (!iterator.hasNext()) {
                           return;
                        }

                        pos = (BlockPos)iterator.next();
                        if (arg.getBoundingBox().intersects(new Box(pos))) {
                           if (this.useFW.getValue()
                              && mc.world
                                 .getEntitiesByClass(FireworkRocketEntity.class, new Box(pos), arg2 -> arg2 instanceof FireworkRocketEntity)
                                 .isEmpty()
                              && mc.world.getBlockState(pos.up()).isSolid()) {
                              if (mc.player.getMainHandStack().get(DataComponentTypes.FOOD) == null) {
                              }

                              if (mc.player.getMainHandStack().getItem() == Items.FIREWORK_ROCKET) {
                                 PlacementUtils.placeAtPos(pos, true, true);
                              } else {
                                 int i2;
                                 if ((i2 = InventoryUtils.findItemsInHandOrHotbar(Items.FIREWORK_ROCKET).slot()) != -1) {
                                    InventoryUtils.selectHotbarSlot(i2);
                                    PlacementUtils.placeAtPos(pos, true, true);
                                    InventoryUtils.selectHotbarSlot(i);
                                 } else if ((i2 = InventoryUtils.findInMainInventory(Items.FIREWORK_ROCKET).slot()) != -1) {
                                    InventoryUtils.swapWithSelectedSlot(i2);
                                    PlacementUtils.placeAtPos(pos, true, true);
                                    InventoryUtils.swapWithSelectedSlot(i2);
                                 }
                              }
                           }

                           if (!this.mineIgnore.getValue()) {
                              break;
                           }

                           PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
                           if (!packetMine.isEnabled()
                              || (packetMine.packetMineTask == null || !packetMine.packetMineTask.pos.equals(pos))
                                 && (PacketMine.rebreakTask == null || !PacketMine.rebreakTask.pos.equals(pos))) {
                              break;
                           }
                        }
                     }

                     int i3 = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
                     if (i3 == -1 && this.invSwap.getValue()) {
                        i3 = HotbarUtils.findLastStorageItemSlot(Items.OBSIDIAN);
                     }

                     if (i3 == -1) {
                        if (this.onlyObsidian.getValue()) {
                           return;
                        }

                        i3 = HotbarUtils.findLastHotbarItemSlot(Items.ENDER_CHEST);
                        if (i3 == -1 && this.invSwap.getValue()) {
                           i3 = HotbarUtils.findLastStorageItemSlot(Items.ENDER_CHEST);
                        }

                        if (i3 == -1) {
                           return;
                        }
                     }

                     if (i3 < 9) {
                        InventoryUtils.selectHotbarSlot(i3);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i3);
                     }

                     PlacementUtils.canPlaceAt(pos, true, true);
                     if (!this.map.containsKey(pos)) {
                        this.map.put(pos, System.currentTimeMillis());
                     }

                     if (i3 < 9) {
                        InventoryUtils.selectHotbarSlot(i);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i3);
                     }
                  }
               }
            }
         }
      }
   }

   public List getSurroundPositions() {
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();
      BlockPos pos = new BlockPos(mc.player.getBlockX(), (int)Math.round(mc.player.getY()), mc.player.getBlockZ());
      list2.add(pos);

      for (Direction direction : Direction.values()) {
         if (direction != Direction.UP && direction != Direction.DOWN) {
            BlockPos pos2 = pos.offset(direction);
            if (mc.player.getBoundingBox().intersects(new Box(pos2)) && !list2.contains(pos2)) {
               list2.add(pos2);

               for (Direction direction2 : Direction.values()) {
                  if (direction2 != Direction.UP && direction2 != Direction.DOWN) {
                     Box boundingBox = mc.player.getBoundingBox();
                     Box box = new Box(pos2.offset(direction2));
                     if (boundingBox.intersects(box) && !list2.contains(pos2.offset(direction2))) {
                        list2.add(pos2.offset(direction2));
                     }
                  }
               }
            }
         }
      }

      for (int i = 0; i < list2.size(); i++) {
         for (Direction direction3 : Direction.values()) {
            if (direction3 != Direction.UP && direction3 != Direction.DOWN) {
               BlockPos pos3 = ((BlockPos)list2.get(i)).offset(direction3);
               if (!mc.player.getBoundingBox().intersects(new Box(pos3)) && !list.contains(pos3)) {
                  ((List)list).add(pos3);
               }
            }
         }
      }

      if (this.bottom.getValue()) {
         for (BlockPos pos4 : (Iterable<BlockPos>) (list2)) {
            list.add(0, pos4.down());
         }
      }

      return list;
   }

   public GrimSurround() {
      super("GrimSurround", "Grim围脚", ModuleCategory.COMBAT);
      String s = "Grim围脚";
      this.setDescription(s);
   }

   public boolean isHeadProtected() {
      BlockPos pos = mc.player.getBlockPos().up();
      if (mc.world.getBlockState(pos.north()).getBlock() != Blocks.BEDROCK) {
         ClientWorld world = mc.world;
         BlockPos north = pos.north();
         if (world.getBlockState(north).getBlock() != Blocks.OBSIDIAN) {
            return false;
         }
      }

      if ((mc.world.getBlockState(pos.south()).getBlock() == Blocks.BEDROCK || mc.world.getBlockState(pos.south()).getBlock() == Blocks.OBSIDIAN)
         && (mc.world.getBlockState(pos.east()).getBlock() == Blocks.BEDROCK || mc.world.getBlockState(pos.east()).getBlock() == Blocks.OBSIDIAN)
         )
       {
         if (mc.world.getBlockState(pos.west()).getBlock() == Blocks.BEDROCK) {
            return true;
         }

         ClientWorld world2 = mc.world;
         BlockPos west = pos.west();
         if (world2.getBlockState(west).getBlock() == Blocks.OBSIDIAN) {
            return true;
         }
      }

      return false;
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
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerInteractItemC2SPacket arg
         && this.pearl.getValue()
         && mc.player.getMainHandStack().getItem() == Items.ENDER_PEARL) {
         this.sendInfoMessage("使用了末影珍珠，围脚关闭");
         this.setEnabled(false);
      }
   }

   @EventHandler(priority = 10)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (mc.player.isGliding() && this.flying.getValue()) {
            this.sendInfoMessage("飞行中，围脚关闭");
            this.setEnabled(false);
         } else if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            if (this.pauseOnUse.getValue()) {
               if (mc.player.isUsingItem()
                  || mc.options.useKey.isPressed() && mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) != null) {
                  return;
               }

               ComponentMap components = mc.player.getOffHandStack().getItem().getComponents();
               ComponentType FOOD = DataComponentTypes.FOOD;
               if (components.get(FOOD) != null) {
                  return;
               }
            }

            if (this.yChange.getValue()) {
               if (this.startY == -1000) {
                  this.startY = mc.player.getBlockPos().getY();
               }

               if (mc.player.getBlockPos().getY() != this.startY) {
                  this.sendInfoMessage("Y值发生变化，围脚关闭");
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
               this.sendInfoMessage("玩家死亡，围脚关闭");
               this.setEnabled(false);
            } else if (!this.pauseOnPhase.getValue()
               || !this.isPlayerCentered()
               || mc.world.getBlockState(mc.player.getBlockPos()).getBlock() != Blocks.BEDROCK
               || !mc.player.isCrawling()
                  && mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock() != Blocks.BEDROCK
                  && mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock() != Blocks.OBSIDIAN
                  && !this.isHeadProtected()) {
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
                  List surroundPositions = this.getSurroundPositions();
                  this.positions = surroundPositions;
                  ArrayList list = new ArrayList();
                  surroundPositions = (List)surroundPositions.stream()
                     .filter(
                        arg -> {
                           if (MiningUtils.canPlaceObsidianStrict(((BlockPos) arg), !this.attack.getValue())
                              && !mc.world.getBlockState(((BlockPos) arg)).isFullCube(mc.world, ((BlockPos) arg))
                              && PlacementUtils.hasPlaceDirection(((BlockPos) arg), !this.getCardinalOffsets().contains(arg))) {
                              return true;
                           } else {
                              if (mc.world.getBlockState(((BlockPos) arg)).getBlock().asItem() == Items.AIR && mc.world.getBlockState(((BlockPos) arg)).isReplaceable()) {
                                 list.add(arg);
                              }

                              return false;
                           }
                        }
                     )
                     .collect(Collectors.toList());

                  for (BlockPos pos : (Iterable<BlockPos>) (list)) {
                     BlockPos down = pos.down();
                     if (PlacementUtils.hasPlaceDirection(down, true) && !surroundPositions.contains(down)) {
                        surroundPositions.add(0, down);
                     }
                  }

                  int i2 = surroundPositions.size();
                  int i3 = Math.min(i2, this.placeNums.getValue().intValue());
                  int i4 = mc.player.getInventory().selectedSlot;
                  PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
                  int i5 = 0;

                  outerLoop:
                  for (int i6 = 0; i5 < i2 && i6 < i3; i5++) {
                     if (this.mineIgnore.getValue() && packetMine.isEnabled()) {
                        if (packetMine.packetMineTask != null) {
                           BlockPos pos2 = packetMine.packetMineTask.pos;
                           Object obj = surroundPositions.get(i5);
                           if (pos2.equals(obj)) {
                              continue;
                           }
                        }

                        if (PacketMine.rebreakTask != null && PacketMine.rebreakTask.pos.equals(surroundPositions.get(i5))) {
                           continue;
                        }
                     }

                     for (Entity entity : mc.world.getEntities()) {
                        if (entity instanceof EndCrystalEntity arg2
                           && PlayerUtils.distanceTo(entity) < 3.0
                           && this.attack.getValue()
                           && entity.getBoundingBox().intersects(new Box((BlockPos)surroundPositions.get(i5)))) {
                           BlockPos blockPos = arg2.getBlockPos();
                           RotationPacketSender rotationPacketSender = GGBoyClient.rotationPacketSender;
                           Rotation rotation = (new Rotation((float)AngleUtils.getYawTo(blockPos), (float)AngleUtils.getPitchTo(blockPos))).setPriority(10);
                           rotationPacketSender.sendRotation(rotation);
                           mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(arg2, mc.player.isSneaking()));
                           PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                           GGBoyClient.rotationPacketSender.syncRotation();
                        }

                        if (entity instanceof PlayerEntity
                           && PlayerUtils.distanceTo(entity) < 5.0
                           && entity.getBoundingBox().intersects(new Box((BlockPos)surroundPositions.get(i5)))) {
                           continue outerLoop;
                        }
                     }

                     if (i < 9) {
                        InventoryUtils.selectHotbarSlot(i);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i);
                     }

                     PlacementUtils.canPlaceAt((BlockPos)surroundPositions.get(i5), !this.getCardinalOffsets().contains(surroundPositions.get(i5)), true);
                     if (!this.map.containsKey(surroundPositions.get(i5))) {
                        this.map.put((BlockPos)surroundPositions.get(i5), System.currentTimeMillis());
                     }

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

   @EventHandler
   public void onKey(KeyEvent event) {
      if (event.getKey() == this.getBindKey()
         && KeyAction.fromId(event.getAction()).equals(KeyAction.Release)
         && mc.currentScreen != null
         && this.isInWorld()
         && mc.currentScreen instanceof GenericContainerScreen
         && !this.toggleOnRelese.getValue()) {
         mc.player.closeHandledScreen();
         this.setEnabled(false);
      }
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

   public boolean isPlayerCentered() {
      Box boundingBox = mc.player.getBoundingBox();
      Box box = new Box(mc.player.getBlockPos());
      return boundingBox.minX >= box.minX && boundingBox.minZ >= box.minZ && boundingBox.maxX <= box.maxX && boundingBox.maxZ <= box.maxZ;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.enable.getValue() && this.map.size() > 0) {
         KeySetView keySet = this.map.keySet();
         Iterator iterator = ((Set)keySet).iterator();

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

   public List getCardinalOffsets() {
      ArrayList list = new ArrayList();
      BlockPos blockPos = mc.player.getBlockPos();
      BlockPos north = blockPos.north();
      ((List)list).add(north);
      list.add(blockPos.south());
      list.add(blockPos.east());
      list.add(blockPos.west());
      return list;
   }
}
