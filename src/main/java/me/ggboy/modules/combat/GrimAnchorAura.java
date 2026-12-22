package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.movement.FlyTrack;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.DamageUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class GrimAnchorAura extends Module {
   public NumberSetting targetRange = new NumberSetting("targetRange", "目标距离", 16.0F, 0.0F, 16.0F);
   public NumberSetting placeRange = new NumberSetting("placeRange", "放置距离", 4.0F, 1.0F, 6.0F);
   public NumberSetting placeDelay = new NumberSetting("placeDelay", "放置延迟", 0, 0, 1000);
   public NumberSetting breakDelay = new NumberSetting("breakDelay", "激活延迟", 0, 0, 1000);
   public NumberSetting interactDelay = new NumberSetting("interactDelay", "交互延迟", 0, 0, 1000);
   public BooleanSetting inhibit = new BooleanSetting("Inhibit", "防止频繁交互", false);
   public BooleanSetting aD = new BooleanSetting("AD", "多重计算", false);
   public BooleanSetting invSwap = new BooleanSetting("invSwap", "背包鬼手", false);
   public NumberSetting minDamage = new NumberSetting("minDamage", "对目标最小伤害", 10, 1, 20);
   public NumberSetting maxSelfDamage = new NumberSetting("maxSelfDamage", "对自己最大伤害", 10, 1, 20);
   public BooleanSetting ignoreResistance = new BooleanSetting("IgnoreResistance", "忽略神龟药水伤害计算", true);
   public BooleanSetting damageSync = new BooleanSetting("DamageSync", "伤害同步,确保每个激活的锚都能造成伤害", false);
   public NumberSetting syncTick = new NumberSetting("SyncTick", "", new BooleanVisibility(this.damageSync, true), 1, 1, 20);
   public BooleanSetting pauseOnUse = new BooleanSetting("pauseOnUse", "使用时暂停", true);
   public BooleanSetting onlyMainHand = new BooleanSetting("onlyMainHand", "只有主手使用时暂停", new BooleanVisibility(this.pauseOnUse, true), true);
   public BooleanSetting antiSuicide = new BooleanSetting("antiSuicide", "防止自杀", true);
   public NumberSetting health = new NumberSetting("health", "如果敲击/放置锚造成的伤害会使你血量低于设定值 就不会敲击/放置.", new BooleanVisibility(this.antiSuicide, true), 5, 0.0F, 20);
   public BooleanSetting mineIngnore = new BooleanSetting("MineIngnore", "不挖锚", true);
   public BooleanSetting strict = new BooleanSetting("Strict", "不挖锚", new BooleanVisibility(this.mineIngnore, true), true);
   public BooleanSetting render = new BooleanSetting("Render", "开启渲染", true);
   public NumberSetting renderSpeed = new NumberSetting("renderSpeed", "渲染速度", new BooleanVisibility(this.render, true), 3.0F, 1.0F, 8.0F);
   public NumberSetting renderHeight = new NumberSetting("renderHeight", "渲染高度", new BooleanVisibility(this.render, true), 10, 0, 100);
   public ColorSetting outLineColor = new ColorSetting("outLineColor", "边框颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting bottomColor = new ColorSetting("bottomColor", "渐变底部颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting topColor = new ColorSetting("topColor", "渐变顶部颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting dynamicSideColor1 = new ColorSetting("dynamicSideColor1", "动态颜色1", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting dynamicSideColor2 = new ColorSetting("dynamicSideColor2", "动态颜色2", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public List<PlayerEntity> players = new ArrayList<>();
   public Stopwatch stopwatch = new Stopwatch();
   public Stopwatch stopwatch2 = new Stopwatch();
   public Stopwatch stopwatch3 = new Stopwatch();
   public Stopwatch stopwatch4 = new Stopwatch();
   public List<BlockPos> positions = new ArrayList<>();
   private ConcurrentHashMap<BlockPos, Long> map = new ConcurrentHashMap<>();
   public boolean actionDone = false;
   public BlockPos pos = null;
   public PlayerEntity player = null;

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         label23:
         if (this.player != null && this.pos != null) {
            if (!this.map.containsKey(this.pos)) {
               this.map.put(this.pos, System.currentTimeMillis());
            }

            int i = mc.player.getInventory().selectedSlot;
            if (mc.player.getInventory().getMainHandStack().getItem().equals(Items.GLOWSTONE)) {
               int i2 = HotbarUtils.findFirstDifferentSlot(Items.GLOWSTONE);
               if (i2 != -1) {
                  InventoryUtils.selectHotbarSlot(i2);
                  PlacementUtils.interactBlock(this.pos, this.getClosestFace(this.pos), true, Hand.MAIN_HAND, SwingMode.All);
                  this.stopwatch.reset();
                  InventoryUtils.selectHotbarSlot(i);
                  break label23;
               }
            }

            PlacementUtils.interactBlock(this.pos, this.getClosestFace(this.pos), true, Hand.MAIN_HAND, SwingMode.All);
            this.stopwatch.reset();
         }

         this.player = null;
         this.pos = null;
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue() && this.map.size() > 0) {
         for (BlockPos pos : this.map.keySet()) {
            long l = System.currentTimeMillis() - (Long)this.map.get(pos);
            if (l <= 300L) {
               double d = pos.getX() + (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
               double d2 = pos.getY()
                  + (double)l / (100.0F * this.renderSpeed.getValue().floatValue())
                  - 0.01 * this.renderHeight.getValue().intValue();
               double d3 = pos.getZ() + (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
               double d4 = pos.getX() + 1 - (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
               double d5 = pos.getY() + (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
               double d6 = pos.getZ() + 1 - (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.dynamicSideColor1.getColor());
               double d7 = pos.getX();
               double d8 = pos.getY() + (1.0 - 0.01 * this.renderHeight.getValue().intValue() - l / 300.0);
               double d9 = pos.getZ();
               double d10 = pos.getX() + 1;
               double d11 = pos.getY() + (1.0 - l / 300.0);
               double d12 = pos.getZ() + 1;
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.dynamicSideColor2.getColor());
               double d13 = pos.getX();
               double d14 = pos.getY();
               double d15 = pos.getZ();
               double d16 = pos.getX() + 1;
               double d17 = pos.getY() + 1;
               double d18 = pos.getZ() + 1;
               RenderUtils.queueFilledBox(
                  event.getMatrices(), new Box(d13, d14, d15, d16, d17, d18), this.topColor.getColor(), this.bottomColor.getColor()
               );
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d13, d14, d15, d16, d17, d18), this.outLineColor.getColor());
            } else {
               this.map.remove(pos);
            }
         }
      }
   }

   public boolean isAnchorCharged(BlockPos pos) {
      Block block = mc.world.getBlockState(pos).getBlock();
      if (block != Blocks.RESPAWN_ANCHOR) {
         return false;
      } else {
         RespawnAnchorBlock respawnAnchorBlock = (RespawnAnchorBlock)block;
         return (Integer)mc.world.getBlockState(pos).get(RespawnAnchorBlock.CHARGES) > 0;
      }
   }

   public Direction getClosestFace(BlockPos pos) {
      Direction direction = null;
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (i2 < i) {
         Direction direction2 = values[i2];
         Vec3d toCenterPos = pos.offset(direction2).toCenterPos();
         double d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;
            direction = direction2;

            while (++i2 < i) {
               direction2 = values[i2];
               toCenterPos = pos.offset(direction2).toCenterPos();
               d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
               if (doubleValue == null) {
                  continue outerLoop;
               }

               if (d < doubleValue) {
                  doubleValue = d;
                  direction = direction2;
               }
            }

            return direction;
         }
      } else {
         return direction;
      }
   }

   @Override
   public void onEnable() {
      this.stopwatch.setElapsedMillis(1500L);
      this.stopwatch2.setElapsedMillis(1500L);
      this.stopwatch3.setElapsedMillis(1500L);
      this.map.clear();
      this.actionDone = false;
      this.stopwatch4.reset();
      this.positions.clear();
   }

   public GrimAnchorAura() {
      super("GrimAnchorAura", "Grim锚光环", ModuleCategory.COMBAT);
      this.setDescription("Grim锚光环");
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.isInWorld() && !this.players.isEmpty()) {
         if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            if (!WorldUtils.isInNether()) {
               if (this.aD.getValue() && this.stopwatch4.hasPassed(4500L)) {
                  PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);

                  for (PlayerEntity player : this.players) {
                     if (!this.damageSync.getValue() || player.hurtTime < this.syncTick.getValue().intValue()) {
                        List list = PlayerUtils.getSurroundPositions(player);
                        list.add(player.getBlockPos().down());
                        int i = mc.player.getInventory().selectedSlot;

                        for (BlockPos pos : (Iterable<BlockPos>) (list)) {
                           if (packetMine.isEnabled() && PacketMine.rebreakTask != null && pos.equals(PacketMine.rebreakTask.pos)) {
                              int i2 = InventoryUtils.findItems(Items.RESPAWN_ANCHOR).slot();
                              if (i2 == -1 && this.invSwap.getValue()) {
                                 i2 = InventoryUtils.findInMainInventory(Items.RESPAWN_ANCHOR).slot();
                              }

                              if (i2 == -1) {
                                 return;
                              }

                              if (i2 < 9) {
                                 InventoryUtils.selectHotbarSlot(i2);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i2);
                              }

                              PlacementUtils.canPlaceAt(pos, true, true);
                              this.stopwatch4.reset();
                              if (i2 < 9) {
                                 InventoryUtils.selectHotbarSlot(i);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i2);
                              }

                              return;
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
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerActionC2SPacket arg
         && (arg.getAction() == Action.START_DESTROY_BLOCK || arg.getAction() == Action.ABORT_DESTROY_BLOCK || arg.getAction() == Action.STOP_DESTROY_BLOCK)
         )
       {
         if (WorldUtils.isInNether()) {
            return;
         }

         BlockPos pos = arg.getPos();
         int i = HotbarUtils.findLastItemSlot(Items.RESPAWN_ANCHOR);
         int i2 = HotbarUtils.findLastItemSlot(Items.GLOWSTONE);
         if (this.mineIngnore.getValue()
            && mc.world.getBlockState(pos).getBlock() == Blocks.RESPAWN_ANCHOR
            && i != -1
            && i2 != -1
            && !this.isPlayerInAnchorRange(pos, mc.player)
            && !this.players.isEmpty()) {
            if (!this.strict.getValue()) {
               event.setCancelled(true);
            } else {
               for (PlayerEntity player : this.players) {
                  if (player.getBoundingBox().intersects(new Box(pos))) {
                     event.setCancelled(true);
                     return;
                  }

                  List list = PlayerUtils.getSurroundPositions(player);
                  List list2 = PlayerUtils.getOccupiedPositions(player);
                  if (player.isCrawling()) {
                     if (list.contains(pos)) {
                        event.setCancelled(true);
                        return;
                     }

                     for (BlockPos pos2 : (Iterable<BlockPos>) (list2)) {
                        if (pos2.up().equals(pos) || pos2.down().equals(pos)) {
                           event.setCancelled(true);
                           return;
                        }
                     }
                  } else {
                     if (list.contains(pos)) {
                        event.setCancelled(true);
                        return;
                     }

                     for (BlockPos pos3 : (Iterable<BlockPos>) (list)) {
                        if (pos3.up().equals(pos) || pos3.equals(pos)) {
                           event.setCancelled(true);
                           return;
                        }
                     }

                     for (BlockPos pos4 : (Iterable<BlockPos>) (list2)) {
                        if (pos4.up().up().equals(pos) || pos4.down().equals(pos)) {
                           event.setCancelled(true);
                           return;
                        }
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
         if (WorldUtils.isInNether()) {
            if (!this.actionDone) {
               this.actionDone = true;
               this.sendInfoMessage("当前维度不能使用重生锚");
            }
         } else {
            this.actionDone = false;
            if (!((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()
               || !mc.options.backKey.isPressed()
               || !mc.player.isGliding()) {
               if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
                  if (!((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                     || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
                     || !PlayerUtils.isInSolidBlock(mc.player)) {
                     if (!mc.player.isDead()) {
                        if (!this.pauseOnUse.getValue()
                           || this.onlyMainHand.getValue()
                           || !mc.player.isUsingItem()
                              && (
                                 !mc.options.useKey.isPressed()
                                    || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                              )
                              && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
                           if (!this.pauseOnUse.getValue()
                              || !this.onlyMainHand.getValue()
                              || !mc.player.isUsingItem()
                              || !mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
                              if (this.inhibit.getValue() && !this.positions.isEmpty()) {
                                 this.positions.removeIf(arg -> PlayerUtils.distanceTo(arg) > this.placeRange.getValue().floatValue());
                              }

                              this.players.clear();

                              for (PlayerEntity player : mc.world.getPlayers()) {
                                 if (player.distanceTo(mc.player) < this.targetRange.getValue().floatValue()
                                    && !mc.player.equals(player)
                                    && !GGBoyClient.friendManager.isFriend(player.getName().getString())
                                    && !player.isDead()
                                    && (!this.damageSync.getValue() || player.hurtTime < this.syncTick.getValue().intValue())) {
                                    this.players.add(player);
                                 }
                              }

                              if (!this.players.isEmpty()) {
                                 this.players = (List<PlayerEntity>)this.players
                                    .stream()
                                    .sorted(Comparator.comparingDouble(arg2 -> arg2.distanceTo(mc.player)))
                                    .collect(Collectors.toList());
                                 if (this.stopwatch.hasPassed(this.breakDelay.getValue().intValue())) {
                                    new ArrayList();
                                    List list = (List)MiningUtils.getBlocksInRange(this.placeRange.getValue().floatValue())
                                       .stream()
                                       .filter(arg -> mc.world.getBlockState(((BlockPos) arg)).getBlock() == Blocks.RESPAWN_ANCHOR && this.isAnchorCharged(((BlockPos) arg)))
                                       .collect(Collectors.toList());
                                    float f = 0.0F;
                                    float f2 = mc.player.getHealth();
                                    Iterator iterator = list.iterator();

                                    outerLoop2:
                                    while (iterator.hasNext()) {
                                       BlockPos pos = (BlockPos)iterator.next();

                                       Iterator iterator2 = this.players.iterator();
                                       while (iterator2.hasNext()) {
                                          PlayerEntity player2 = (PlayerEntity)iterator2.next();
                                          float f3 = DamageUtils.getCrystalDamage(player2, pos.toCenterPos(), this.ignoreResistance.getValue());
                                          float f4 = DamageUtils.getCrystalDamage(mc.player, pos.toCenterPos(), this.ignoreResistance.getValue());
                                          if ((f3 > this.minDamage.getValue().floatValue() || player2.getBoundingBox().intersects(new Box(pos)))
                                             && f4 < this.maxSelfDamage.getValue().floatValue()
                                             && f3 > f
                                             && (!this.antiSuicide.getValue() || !(f4 >= f2) && !(f2 - f4 <= this.health.getValue().floatValue()))
                                             )
                                           {
                                             while (true) {
                                                f = f3;
                                                BlockPos pos2 = pos;

                                                do {
                                                   while (!iterator2.hasNext()) {
                                                      if (!iterator.hasNext()) {
                                                         if (pos2 != null) {
                                                            float f5 = DamageUtils.getCrystalDamage(
                                                               mc.player, pos2.toCenterPos(), this.ignoreResistance.getValue()
                                                            );
                                                            if (!this.antiSuicide.getValue()
                                                               || !(f5 >= f2) && !(f2 - f5 <= this.health.getValue().floatValue())) {
                                                               if (!this.map.containsKey(pos2)) {
                                                                  this.map.put(pos2, System.currentTimeMillis());
                                                               }

                                                               int i = mc.player.getInventory().selectedSlot;
                                                               if (mc.player.getInventory().getMainHandStack().getItem().equals(Items.GLOWSTONE)) {
                                                                  int i2 = HotbarUtils.findFirstDifferentSlot(Items.GLOWSTONE);
                                                                  if (i2 != -1) {
                                                                     InventoryUtils.selectHotbarSlot(i2);
                                                                     PlacementUtils.interactBlock(pos2, this.getClosestFace(pos2), true, Hand.MAIN_HAND, SwingMode.All);
                                                                     this.stopwatch.reset();
                                                                     InventoryUtils.selectHotbarSlot(i);
                                                                     return;
                                                                  }
                                                               }

                                                               PlacementUtils.interactBlock(pos2, this.getClosestFace(pos2), true, Hand.MAIN_HAND, SwingMode.All);
                                                               this.stopwatch.reset();
                                                               return;
                                                            }

                                                            return;
                                                         }
                                                         break outerLoop2;
                                                      }

                                                      pos = (BlockPos)iterator.next();
                                                      iterator2 = this.players.iterator();
                                                   }

                                                   player2 = (PlayerEntity)iterator2.next();
                                                   f3 = DamageUtils.getCrystalDamage(player2, pos.toCenterPos(), this.ignoreResistance.getValue());
                                                   f4 = DamageUtils.getCrystalDamage(mc.player, pos.toCenterPos(), this.ignoreResistance.getValue());
                                                } while (
                                                   !(f3 > this.minDamage.getValue().floatValue()) && !player2.getBoundingBox().intersects(new Box(pos))
                                                      || !(f4 < this.maxSelfDamage.getValue().floatValue())
                                                      || !(f3 > f)
                                                      || this.antiSuicide.getValue()
                                                         && (f4 >= f2 || f2 - f4 <= this.health.getValue().floatValue())
                                                );
                                             }
                                          }
                                       }
                                    }
                                 }

                                 int i3 = HotbarUtils.findLastHotbarItemSlot(Items.GLOWSTONE);
                                 if (this.stopwatch3.hasPassed(this.interactDelay.getValue().intValue())) {
                                    new ArrayList();
                                    List list2 = (List)MiningUtils.getBlocksInRange(this.placeRange.getValue().floatValue())
                                       .stream()
                                       .filter(arg -> mc.world.getBlockState(((BlockPos) arg)).getBlock() == Blocks.RESPAWN_ANCHOR && !this.isAnchorCharged(((BlockPos) arg)))
                                       .filter(arg -> {
                                          if (!this.inhibit.getValue() || this.positions.isEmpty()) {
                                             return true;
                                          } else if (this.positions.contains(arg)) {
                                             this.positions.remove(arg);
                                             return false;
                                          } else {
                                             return true;
                                          }
                                       })
                                       .collect(Collectors.toList());
                                    float f6 = 0.0F;
                                    float f7 = mc.player.getHealth();
                                    Iterator iterator3 = list2.iterator();

                                    outerLoop3:
                                    while (true) {
                                       if (!iterator3.hasNext()) {
                                          int i4 = mc.player.getInventory().selectedSlot;
                                          break;
                                       }

                                       BlockPos pos3 = (BlockPos)iterator3.next();

                                       Iterator iterator4 = this.players.iterator();
                                       while (iterator4.hasNext()) {
                                          PlayerEntity player3 = (PlayerEntity)iterator4.next();
                                          float f8 = DamageUtils.getCrystalDamage(player3, pos3.toCenterPos(), this.ignoreResistance.getValue());
                                          float f9 = DamageUtils.getCrystalDamage(mc.player, pos3.toCenterPos(), this.ignoreResistance.getValue());
                                          if ((f8 > this.minDamage.getValue().floatValue() || player3.getBoundingBox().intersects(new Box(pos3)))
                                             && f8 > f6
                                             && f9 < this.maxSelfDamage.getValue().floatValue()
                                             && (!this.antiSuicide.getValue() || !(f9 >= f7) && !(f7 - f9 <= this.health.getValue().floatValue()))
                                             )
                                           {
                                             while (true) {
                                                f6 = f8;
                                                BlockPos pos4 = pos3;

                                                do {
                                                   while (!iterator4.hasNext()) {
                                                      if (!iterator3.hasNext()) {
                                                         int i5 = mc.player.getInventory().selectedSlot;
                                                         if (pos4 != null) {
                                                            if (i3 == -1 && this.invSwap.getValue()) {
                                                               i3 = InventoryUtils.findInMainInventory(Items.GLOWSTONE).slot();
                                                            }

                                                            if (i3 != -1) {
                                                               if (i3 < 9) {
                                                                  InventoryUtils.selectHotbarSlot(i3);
                                                               } else {
                                                                  InventoryUtils.swapWithSelectedSlot(i3);
                                                               }

                                                               PlacementUtils.interactBlock(pos4, this.getClosestFace(pos4), true, Hand.MAIN_HAND, SwingMode.All);
                                                               if (!this.positions.contains(pos4)) {
                                                                  this.positions.add(pos4);
                                                               }

                                                               this.stopwatch3.reset();
                                                               if (i3 < 9) {
                                                                  InventoryUtils.selectHotbarSlot(i5);
                                                               } else {
                                                                  InventoryUtils.swapWithSelectedSlot(i3);
                                                               }

                                                               this.pos = pos4;
                                                               this.player = player3;
                                                               return;
                                                            }
                                                         }
                                                         break outerLoop3;
                                                      }

                                                      pos3 = (BlockPos)iterator3.next();
                                                      iterator4 = this.players.iterator();
                                                   }

                                                   player3 = (PlayerEntity)iterator4.next();
                                                   f8 = DamageUtils.getCrystalDamage(player3, pos3.toCenterPos(), this.ignoreResistance.getValue());
                                                   f9 = DamageUtils.getCrystalDamage(mc.player, pos3.toCenterPos(), this.ignoreResistance.getValue());
                                                } while (
                                                   !(f8 > this.minDamage.getValue().floatValue()) && !player3.getBoundingBox().intersects(new Box(pos3))
                                                      || !(f8 > f6)
                                                      || !(f9 < this.maxSelfDamage.getValue().floatValue())
                                                      || this.antiSuicide.getValue()
                                                         && (f9 >= f7 || f7 - f9 <= this.health.getValue().floatValue())
                                                );
                                             }
                                          }
                                       }
                                    }
                                 }

                                 if (this.stopwatch2.hasPassed(this.placeDelay.getValue().intValue())) {
                                    int i6 = HotbarUtils.findLastHotbarItemSlot(Items.RESPAWN_ANCHOR);
                                    if (i3 == -1 && this.invSwap.getValue()) {
                                       i3 = InventoryUtils.findInMainInventory(Items.GLOWSTONE).slot();
                                       if (i3 == -1) {
                                          return;
                                       }
                                    }

                                    if (i6 == -1 && this.invSwap.getValue()) {
                                       i6 = InventoryUtils.findInMainInventory(Items.RESPAWN_ANCHOR).slot();
                                       if (i6 == -1) {
                                          return;
                                       }
                                    }

                                    if (i6 == -1 || i3 == -1) {
                                       return;
                                    }

                                    new ArrayList();
                                    List list3 = (List)MiningUtils.getBlocksInRange(this.placeRange.getValue().floatValue())
                                       .stream()
                                       .filter(
                                          arg2 -> mc.world.getBlockState(((BlockPos) arg2)).getBlock().asItem() == Items.AIR
                                             && PlacementUtils.hasPlaceDirection(((BlockPos) arg2), true)
                                             && MiningUtils.canPlaceObsidian(((BlockPos) arg2))
                                       )
                                       .collect(Collectors.toList());
                                    float f10 = 0.0F;
                                    float f11 = mc.player.getHealth();
                                    Iterator iterator5 = list3.iterator();

                                    while (iterator5.hasNext()) {
                                       BlockPos pos5 = (BlockPos)iterator5.next();

                                       Iterator iterator6 = this.players.iterator();
                                       while (iterator6.hasNext()) {
                                          PlayerEntity player4 = (PlayerEntity)iterator6.next();
                                          float f12 = DamageUtils.getCrystalDamage(player4, pos5.toCenterPos(), this.ignoreResistance.getValue());
                                          float f13 = DamageUtils.getCrystalDamage(mc.player, pos5.toCenterPos(), this.ignoreResistance.getValue());
                                          if (f12 >= this.minDamage.getValue().floatValue()
                                             && f13 <= this.maxSelfDamage.getValue().floatValue()
                                             && f12 > f10
                                             && (
                                                !this.antiSuicide.getValue() || !(f13 >= f11) && !(f11 - f13 <= this.health.getValue().floatValue())
                                             )) {
                                             while (true) {
                                                f10 = f12;
                                                BlockPos pos6 = pos5;

                                                do {
                                                   while (!iterator6.hasNext()) {
                                                      if (!iterator5.hasNext()) {
                                                         if (pos6 != null) {
                                                            int i7 = mc.player.getInventory().selectedSlot;
                                                            if (i6 < 9) {
                                                               InventoryUtils.selectHotbarSlot(i6);
                                                            } else {
                                                               InventoryUtils.swapWithSelectedSlot(i6);
                                                            }

                                                            PlacementUtils.canPlaceAt(pos6);
                                                            this.stopwatch2.reset();
                                                            if (i6 < 9) {
                                                               InventoryUtils.selectHotbarSlot(i7);
                                                            } else {
                                                               InventoryUtils.swapWithSelectedSlot(i6);
                                                            }

                                                            return;
                                                         }

                                                         return;
                                                      }

                                                      pos5 = (BlockPos)iterator5.next();
                                                      iterator6 = this.players.iterator();
                                                   }

                                                   player4 = (PlayerEntity)iterator6.next();
                                                   f12 = DamageUtils.getCrystalDamage(player4, pos5.toCenterPos(), this.ignoreResistance.getValue());
                                                   f13 = DamageUtils.getCrystalDamage(mc.player, pos5.toCenterPos(), this.ignoreResistance.getValue());
                                                } while (
                                                   !(f12 >= this.minDamage.getValue().floatValue())
                                                      || !(f13 <= this.maxSelfDamage.getValue().floatValue())
                                                      || !(f12 > f10)
                                                      || this.antiSuicide.getValue()
                                                         && (f13 >= f11 || f11 - f13 <= this.health.getValue().floatValue())
                                                );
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
               }
            }
         }
      }
   }

   public boolean isPlayerInAnchorRange(BlockPos pos, PlayerEntity player) {
      if (player != null && pos != null) {
         BlockPos blockPos = player.getBlockPos();
         return blockPos.equals(pos)
            || blockPos.equals(pos.up())
            || blockPos.equals(player.getPose() == EntityPose.SWIMMING ? pos.down() : pos.down().down())
            || blockPos.equals(pos.north())
            || blockPos.equals(pos.south())
            || blockPos.equals(pos.west())
            || blockPos.equals(pos.east())
            || blockPos.equals(pos.north().down())
            || blockPos.equals(pos.south().down())
            || blockPos.equals(pos.west().down())
            || blockPos.equals(pos.east().down())
            || player.getBoundingBox().intersects(new Box(pos));
      } else {
         return false;
      }
   }
}
