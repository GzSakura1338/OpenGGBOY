package me.ggboy.modules.player;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.AttackBlockEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketSentEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.SlotSwitch;
import me.ggboy.utils.world.BreakPosition;
import me.ggboy.utils.world.HoleUtils;
import me.ggboy.utils.world.MineTarget;
import me.ggboy.utils.world.SpeedMineTask;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.GameMode;
public class SpeedMine extends Module {
   public ModeSetting switchMode = new ModeSetting(
      "Switch", "The mode that will be used for automatically switching to the fastest item.", "Silent", HotbarUtils.SWITCH_MODES
   );
   public NumberSetting range = new NumberSetting("Range", "The maximum distance at which blocks will be mined.", 6.0, 0.0, 8.0);
   public NumberSetting speed = new NumberSetting("Speed", "The speed at which the module will mine blocks.", 1.0, 0.7, 1.0);
   public ModeSetting rotate = new ModeSetting("Rotate", "Automatically rotates to the block when mining it.", "Packet", new String[]{"None", "Normal", "Packet"});
   public BooleanSetting auto = new BooleanSetting("Auto", "Automatically mines blocks deemed optimal for defeating your opponents.", false);
   public BooleanSetting cityOnly = new BooleanSetting("CityOnly", "Only mines the target's city positions.", new BooleanVisibility(this.auto, true), false);
   public BooleanSetting holeCheck = new BooleanSetting("HoleCheck", "Only mine the player in hole.", new BooleanVisibility(this.auto, true), false);
   public BooleanSetting switchReset = new BooleanSetting(
      "SwitchReset", "Resets the mining when switching slots.", new ModeVisibility(this.switchMode, "None", "AltSwap", "AltPickup"), true
   );
   public BooleanSetting booleanSetting = new BooleanSetting("Double", "Allows the mining of 2 blocks at the same time.", false);
   public ModeSetting sequence = new ModeSetting(
      "Sequence", "Sequence of mining for double mine", new BooleanVisibility(this.booleanSetting, true), "Surround", new String[]{"Surround", "Phase"}
   );
   public BooleanSetting instant = new BooleanSetting("Instant", "Instantly mines blocks once they have been replaced.", false);
   public NumberSetting instantDelay = new NumberSetting(
      "InstantDelay", "The amount of time that has to pass before instantly mining blocks.", new BooleanVisibility(this.instant, true), 0, 0, 20
   );
   public NumberSetting instantTimeout = new NumberSetting(
      "InstantTimeout", "The amount of time that cancel instantly mine while no block to mine.", new BooleanVisibility(this.instant, true), 60, 0, 100
   );
   public BooleanSetting grim = new BooleanSetting("Grim", "Adds a bypass catered to the Grim anticheat.", false);
   public BooleanSetting strict = new BooleanSetting("Strict", "Waits for the server to tick you before switching back.", false);
   public BooleanSetting whileEating = new BooleanSetting("WhileEating", "Mines blocks while eating.", true);
   public RegistryListSetting whitelist = new RegistryListSetting(
      "Whitelist", "Mines only the blocks that are on this list. If empty, every block will be mined.", RegistryKind.BLOCKS
   );
   public GroupSetting render = new GroupSetting("Render", "The category containing all settings related to rendering.");
   public ModeSetting render2 = new ModeSetting(
      "Render",
      "Mode",
      "The rendering that will be applied to the blocks highlighted.",
      new GroupExpandedVisibility(this.render),
      "Both",
      new String[]{"None", "Fill", "Outline", "Both"}
   );
   public ModeSetting animation = new ModeSetting(
      "Animation",
      "The animation that will be used when rendering the block mining progress.",
      new ModeVisibility(this.render2, "Fill", "Outline", "Both"),
      "Expand",
      new String[]{"None", "Expand", "Rise"}
   );
   public ModeSetting color = new ModeSetting(
      "Color",
      "The color that will be used when rendering the block mining.",
      new ModeVisibility(this.render2, "Fill", "Outline", "Both"),
      "Smooth",
      new String[]{"Static", "Smooth", "Custom"}
   );
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color used for the fill rendering.", new ModeVisibility(this.render2, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color used for the outline rendering.", new ModeVisibility(this.render2, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   public ModeSetting instantRender = new ModeSetting(
      "InstantRender",
      "Instant",
      "The color that will be used for rendering instantly mined blocks.",
      new GroupExpandedVisibility(this.render),
      "None",
      new String[]{"None", "Default", "Custom"}
   );
   public ColorSetting instantColor = new ColorSetting(
      "InstantColor",
      "The custom color used for instantly mined blocks.",
      new ModeVisibility(this.instantRender, "Custom"),
      new ColorValue(new java.awt.Color(148, 0, 211), false, false)
   );
   private SpeedMineTask speedMineTask = null;
   private SpeedMineTask secondaryTask = null;
   public SlotSwitch slotSwitch = null;
   public final MillisTimer millisTimer = new MillisTimer();
   public final MillisTimer mineDelayTimer = new MillisTimer();

   public boolean isOutOfRange(BlockPos pos) {
      return mc.player.getEyePos().squaredDistanceTo(pos.toCenterPos()) > MathHelper.square(this.range.getValue().doubleValue());
   }

   private MineTarget findMineTarget() {
      MineTarget mineTarget = null;
      Iterator iterator = mc.world.getPlayers().iterator();

      while (iterator.hasNext()) {
         PlayerEntity player2 = (PlayerEntity)iterator.next();
         if (player2 != mc.player
            && player2.isAlive()
            && !(player2.getHealth() <= 0.0F)
            && !(mc.player.squaredDistanceTo(player2) > MathHelper.square(this.range.getValue().doubleValue() + 2.0))
            && !GGBoyClient.friendManager.isFriend(player2.getName().getString())) {
            List list2 = this.collectBreakPositions(player2);
            BlockPos pos = this.selectBestBreakPos(list2);
            if (this.booleanSetting.getValue() || !list2.isEmpty() && pos != null) {
               outerLoop:
               while (true) {
                  mineTarget = new MineTarget(player2, list2, pos);

                  while (iterator.hasNext()) {
                     player2 = (PlayerEntity)iterator.next();
                     if (player2 != mc.player
                        && player2.isAlive()
                        && !(player2.getHealth() <= 0.0F)
                        && !(mc.player.squaredDistanceTo(player2) > MathHelper.square(this.range.getValue().doubleValue() + 2.0))
                        && !GGBoyClient.friendManager.isFriend(player2.getName().getString())) {
                        list2 = this.collectBreakPositions(player2);
                        pos = this.selectBestBreakPos(list2);
                        if (this.booleanSetting.getValue() || !list2.isEmpty() && pos != null) {
                           if (mineTarget == null) {
                              continue outerLoop;
                           }

                           double d = mc.player.squaredDistanceTo(player2);
                           ClientPlayerEntity player3 = mc.player;
                           PlayerEntity player4 = mineTarget.player();
                           if (d < player3.squaredDistanceTo(player4)) {
                              mineTarget = new MineTarget(player2, list2, pos);
                           }
                        }
                     }
                  }

                  return mineTarget;
               }
            }
         }
      }

      return mineTarget;
   }

   @EventHandler(priority = Integer.MAX_VALUE)
   public void onClientTick(ClientTickEvent event) {
      if (this.slotSwitch != null) {
         if (System.currentTimeMillis() - this.slotSwitch.time() >= 100L) {
            if (mc.player != null && mc.world != null && this.slotSwitch.slot() != -1 && this.slotSwitch.previousSlot() != -1) {
               HotbarUtils.restoreSlot(this.switchMode.getValue(), this.slotSwitch.slot(), this.slotSwitch.previousSlot());
            }

            this.slotSwitch = null;
         }
      }
   }

   @EventHandler
   public void onPacketSent(PacketSentEvent event) {
      if (mc.player != null && mc.world != null) {
         if (event.getPacket() instanceof UpdateSelectedSlotC2SPacket
            && this.switchReset.getValue()
            && (
               Objects.equals("AltSwap".toUpperCase(), this.switchMode.getValue().toUpperCase())
                  || Objects.equals("AltPickup".toUpperCase(), this.switchMode.getValue().toUpperCase())
            )) {
            if (this.secondaryTask != null) {
               this.secondaryTask.abort();
               this.secondaryTask.sendFinishPackets();
            }

            if (this.speedMineTask != null) {
               this.speedMineTask.abort();
               this.speedMineTask.sendFinishPackets();
            }
         }
      }
   }

   private boolean isSameMineTarget(Object obj) {
      if ((BlockPos)obj == null) {
         return true;
      } else {
         return this.speedMineTask != null && this.speedMineTask.getPos().equals((BlockPos)obj)
            ? true
            : this.secondaryTask != null && this.secondaryTask.getPos().equals((BlockPos)obj);
      }
   }

   @Generated
   public SpeedMineTask getSpeedMineTask() {
      return this.speedMineTask;
   }

   private boolean isMineableTarget(Object obj) {
      if (!this.isOutOfRangeBlock((BlockPos)obj)) {
         return true;
      } else {
         BlockPos pos = (BlockPos)obj;
         return this.isSameMineTarget(pos);
      }
   }

   public SpeedMine() {
      super("SpeedMine", "Automatically mines blocks at a faster speed using packets.", ModuleCategory.PLAYER);
   }

   private BlockPos selectBestBreakPos(Object obj) {
      BlockPos pos = null;
      double d = 0.0;

      for (BreakPosition breakPosition : (Iterable<BreakPosition>) ((List)obj)) {
         if ((!this.booleanSetting.getValue() && !this.cityOnly.getValue() || breakPosition.feetPosition())
            && this.isMineablePos(breakPosition.position())
            && (!HoleUtils.isInHole(mc.player) || !HoleUtils.getFootBlockPositions(mc.player, true, false, true).contains(breakPosition.position()))) {
            double d2;
            if (breakPosition.feetPosition()) {
               d2 = 0.05;
               if (mc.world.getBlockState(breakPosition.position()).getBlock() == Blocks.ENDER_CHEST) {
                  d2 = 1.0;
               } else if (WorldUtils.canPlaceIgnoringCrystals(breakPosition.position().add(0, 1, 0))) {
                  d2 = 0.39999999999999997;
               }

               if (this.isAdjacentBreakable(breakPosition.position())) {
                  d2 += 0.6;
               }
            } else {
               ClientWorld world = mc.world;
               BlockPos position = breakPosition.position();
               if (world.getBlockState(position).getBlock() == Blocks.ENDER_CHEST) {
                  d2 = -2.0;
               } else if (WorldUtils.canPlaceIgnoringCrystals(breakPosition.position().add(0, 1, 0))) {
                  d2 = 0.75;
               } else {
                  d2 = -2.0;
               }
            }

            if (d2 >= d) {
               pos = breakPosition.position();
               d = d2;
            }
         }
      }

      return pos;
   }

   private boolean isOutOfRangeBlock(Object obj) {
      if ((BlockPos)obj == null) {
         return false;
      } else {
         BlockPos pos = (BlockPos)obj;
         return mc.world.getBlockState(pos).getBlock().getHardness() == -1.0F
            ? false
            : !mc.world.getBlockState((BlockPos)obj).getBlock().equals(Blocks.COBWEB);
      }
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.booleanSetting.getValue() && this.secondaryTask != null && this.secondaryTask.tick()) {
            this.secondaryTask = null;
         }

         if (this.speedMineTask != null && this.speedMineTask.tick()) {
            this.speedMineTask = null;
         }

         if (this.auto.getValue()) {
            if ((this.speedMineTask == null || this.speedMineTask.getMineDuration() <= 0 || WorldUtils.areAllReplaceable(this.speedMineTask.getPos()))
               && (this.secondaryTask == null || this.secondaryTask.getMineDuration() <= 0 || WorldUtils.areAllReplaceable(this.secondaryTask.getPos()))) {
               MineTarget findMineTarget2 = this.findMineTarget();
               if (this.booleanSetting.getValue()) {
                  if (!this.mineDelayTimer.hasElapsed(350L)) {
                     return;
                  }

                  if (mc.player.isCrawling()) {
                     BlockPos blockPos = mc.player.getBlockPos();
                     BlockPos pos;
                     if (!WorldUtils.areAllBreakable(blockPos.down())
                        || WorldUtils.areAllReplaceable(blockPos.down())
                        || WorldUtils.areAllReplaceable(blockPos.down(2)) && HoleUtils.checkHole(blockPos.down(2), 1.0, false) == null) {
                        pos = blockPos.up();
                     } else {
                        pos = blockPos.down();
                     }

                     if (this.isOutOfRangeBlock(pos) && !this.isOutOfRange(pos)) {
                        if (!this.isMineableTarget(pos)) {
                           this.isBlockInWhitelist(pos, 0);
                        }

                        return;
                     }
                  }

                  if (this.speedMineTask != null
                        && this.speedMineTask.isInstantMode()
                        && !this.millisTimer.hasElapsed(this.instantTimeout.getValue().longValue() * 50L)
                        && this.speedMineTask.getRetryCount() != 0
                     || this.secondaryTask != null) {
                     return;
                  }

                  if (findMineTarget2 != null) {
                     Runnable task = () -> {
                        for (BlockPos pos2 : (Iterable<BlockPos>) (HoleUtils.findCandidateHolePositions(findMineTarget2.player())
                           .stream()
                           .filter(arg -> !mc.world.getBlockState(((BlockPos) arg)).isReplaceable())
                           .toList())) {
                           if (this.speedMineTask != null && this.secondaryTask != null) {
                              break;
                           }

                           if (!this.isMineableTarget(pos2) && !this.isOutOfRange(pos2)) {
                              this.isBlockInWhitelist(pos2, 0);
                           }
                        }
                     };
                     Runnable task2 = () -> {
                        List pos2 = HoleUtils.getFootBlockPositions(findMineTarget2.player(), true, false, true)
                           .stream()
                           .filter(arg -> !mc.world.getBlockState(((BlockPos) arg)).isReplaceable())
                           .toList();
                        if (HoleUtils.isInHole(findMineTarget2.player()) || !this.holeCheck.getValue()) {
                           Iterator iterator = pos2.iterator();

                           while (iterator.hasNext()) {
                              BlockPos pos3 = (BlockPos)iterator.next();
                              if (this.speedMineTask != null && this.secondaryTask != null) {
                                 break;
                              }

                              if (!this.isSameMineTarget(pos3) && !this.isMineableTarget(pos3) && !this.isOutOfRange(pos3)) {
                                 this.isBlockInWhitelist(pos3, 0);
                              }
                           }
                        }
                     };
                     String value = this.sequence.getValue();
                     if (Objects.equals("Surround", value)) {
                        task2.run();
                        task.run();
                     } else if (this.sequence.getValue().equals("Phase")) {
                        task.run();
                        task2.run();
                     }
                  }
               } else {
                  if (findMineTarget2 == null) {
                     return;
                  }

                  BlockPos pos4;
                  if (!WorldUtils.areAllReplaceable(findMineTarget2.player().getBlockPos()) && !WorldUtils.getBlock(findMineTarget2.player().getBlockPos()).equals(Blocks.COBWEB)) {
                     pos4 = findMineTarget2.player().getBlockPos();
                  } else {
                     if (!HoleUtils.isInHole(findMineTarget2.player()) && this.holeCheck.getValue()) {
                        return;
                     }

                     pos4 = findMineTarget2.position();
                  }

                  if (pos4 != null) {
                     if (this.speedMineTask != null && pos4.equals(this.speedMineTask.getPos())) {
                        return;
                     }

                     this.isBlockInWhitelist(pos4, 0);
                     return;
                  }

                  return;
               }
            }
         }
      }
   }

   @Generated
   public SpeedMineTask getSecondaryTask() {
      return this.secondaryTask;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.booleanSetting.getValue() && this.secondaryTask != null) {
            this.secondaryTask.render(event.getMatrices());
         }

         if (this.speedMineTask != null) {
            this.speedMineTask.render(event.getMatrices());
         }
      }
   }

   @EventHandler
   public void onAttackBlock(AttackBlockEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.isBlockInWhitelist(event.getPos(), 1)) {
            event.setCancelled(true);
         }
      }
   }

   private boolean isOutOfRange(Object obj) {
      return (BlockPos)obj == null
         ? true
         : mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter((BlockPos)obj)) > MathHelper.square(this.range.getValue().doubleValue());
   }

   private boolean isAdjacentBreakable(Object obj) {
      Vec3i[] vectors = new Vec3i[]{new Vec3i(1, 0, 0), new Vec3i(-1, 0, 0), new Vec3i(0, 0, 1), new Vec3i(0, 0, -1)};

      for (Vec3i vec : vectors) {
         BlockPos pos = ((BlockPos)obj).add(vec);
         if (WorldUtils.canPlaceAt(pos)) {
            return true;
         }
      }

      return false;
   }

   private List collectBreakPositions(Object obj) {
      ArrayList list2 = new ArrayList();

      for (BlockPos pos : (Iterable<BlockPos>) (HoleUtils.getFootBlockPositions((PlayerEntity)obj, true, false, true))) {
         list2.add(new BreakPosition(pos, true));
         if (!this.booleanSetting.getValue()) {
            list2.add(new BreakPosition(pos.add(0, 1, 0), false));
         }
      }

      if (!this.booleanSetting.getValue()) {
         list2.add(new BreakPosition(((PlayerEntity)obj).getBlockPos().add(0, 2, 0), false));
      }

      return list2;
   }

   @Override
   public String getSuffix() {
      String s2 = this.speedMineTask == null ? "0.0" : new DecimalFormat("0.0").format(this.speedMineTask.getProgress() / this.speedMineTask.getRequiredProgress());
      String s3 = this.secondaryTask != null && this.booleanSetting.getValue()
         ? ", " + new DecimalFormat("0.0").format(this.secondaryTask.getProgress() / this.secondaryTask.getRequiredProgress())
         : "";
      return s2 + s3;
   }

   private boolean isMineablePos(Object obj) {
      if (mc.world.getBlockState((BlockPos)obj).isReplaceable()) {
         return false;
      } else {
         BlockPos pos = (BlockPos)obj;
         return mc.world.getBlockState(pos).getBlock().getHardness() == -1.0F ? false : !this.isOutOfRange((BlockPos)obj);
      }
   }

   private boolean isBlockInWhitelist(Object obj, int i) {
      if (mc.interactionManager.getCurrentGameMode() == GameMode.CREATIVE || mc.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR) {
         return false;
      } else if (mc.world.getBlockState((BlockPos)obj).getBlock().getHardness() == -1.0F) {
         return false;
      } else if (!this.whitelist.getEntries().isEmpty() && !this.whitelist.contains(mc.world.getBlockState((BlockPos)obj).getBlock())) {
         return false;
      } else if (mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter((BlockPos)obj)) > MathHelper.square(this.range.getValue().doubleValue())) {
         return false;
      } else if (this.speedMineTask == null || !this.speedMineTask.getPos().equals((BlockPos)obj)) {
         if (this.secondaryTask != null) {
            BlockPos pos = this.secondaryTask.getPos();
            BlockPos pos2 = (BlockPos)obj;
            if (pos.equals(pos2)) {
               return true;
            }
         }

         if (this.booleanSetting.getValue()) {
            if (this.secondaryTask != null) {
               this.speedMineTask = new SpeedMineTask(this, (BlockPos)obj, i);
            } else if (this.speedMineTask != null) {
               if (!this.speedMineTask.isInstantMode()) {
                  this.secondaryTask = this.speedMineTask;
               }

               this.speedMineTask = new SpeedMineTask(this, (BlockPos)obj, i);
            } else {
               this.speedMineTask = new SpeedMineTask(this, (BlockPos)obj, i);
            }
         } else {
            if (this.speedMineTask != null) {
               this.speedMineTask.abort();
            }

            this.speedMineTask = new SpeedMineTask(this, (BlockPos)obj, i);
         }

         return true;
      } else {
         return true;
      }
   }
}
