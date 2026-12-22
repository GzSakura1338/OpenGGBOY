package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.managers.AsyncRunner;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.world.HoleUtils;
import me.ggboy.utils.world.TrapTarget;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
public class AutoTrap extends Module {
   public ModeSetting switchMode = new ModeSetting(
      "Switch", "The mode that will be used for automatically switching to necessary items.", "Silent", HotbarUtils.SWITCH_MODES
   );
   public ModeSetting mode = new ModeSetting("Mode", "The offsets that will be used when trapping.", "Full", new String[]{"Partial", "Full"});
   public BooleanSetting head = new BooleanSetting("Head", "Whether or not to cover the block on the players head.", new ModeVisibility(this.mode, "Full"), true);
   public BooleanSetting asynchronous = new BooleanSetting("Asynchronous", "Performs calculations on separate threads.", true);
   public NumberSetting limit = new NumberSetting("Limit", "The number of blocks that can be placed per tick.", 4, 1, 20);
   public NumberSetting delay = new NumberSetting("Delay", "The amount of ticks that have to be waited for between placements.", 0, 0, 20);
   public NumberSetting range = new NumberSetting("Range", "The maximum range at which the blocks will be placed at.", 5.0, 0.0, 12.0);
   public NumberSetting enemyRange = new NumberSetting("EnemyRange", "The maximum distance at which the target should be at.", 8.0F, 0.0F, 16.0F);
   public BooleanSetting await = new BooleanSetting("Await", "Waits for blocks to be registered by the client before placing on them.", false);
   public BooleanSetting rotate = new BooleanSetting("Rotate", "Sends a packet rotation whenever placing a block.", true);
   public BooleanSetting strictDirection = new BooleanSetting("StrictDirection", "Only places using directions that face you.", false);
   public BooleanSetting crystalDestruction = new BooleanSetting("CrystalDestruction", "Destroys any crystals that interfere with block placement.", true);
   public BooleanSetting holeCheck = new BooleanSetting("HoleCheck", "Checks if the target is in a hole or not before placing.", true);
   public BooleanSetting antiStep = new BooleanSetting("AntiStep", "Adds additional blocks that prevent the player from stepping out of the hole.", false);
   public BooleanSetting whileEating = new BooleanSetting("WhileEating", "Places blocks normally while eating.", true);
   public BooleanSetting selfDisable = new BooleanSetting("SelfDisable", "Toggles off the module once it is finished with placing.", false);
   public BooleanSetting itemDisable = new BooleanSetting("ItemDisable", "Toggles off the module whenever you run out of items to place with.", true);
   public BooleanSetting render = new BooleanSetting("Render", "Whether or not to render the place position.", true);
   private List<BlockPos> positions = new ArrayList<>();
   private int delayTicks = 0;
   private int placedCount = 0;

   @Override
   public String getSuffix() {
      return String.valueOf(this.positions.size());
   }

   private TrapTarget findTrapTarget(Object obj) {
      TrapTarget trapTarget = null;
      Iterator iterator = ((List)obj).iterator();

      while (iterator.hasNext()) {
         PlayerEntity player2 = (PlayerEntity)iterator.next();
         if (player2 != mc.player
            && player2.isAlive()
            && !(player2.getHealth() <= 0.0F)
            && !(mc.player.squaredDistanceTo(player2) > MathHelper.square(this.enemyRange.getValue().doubleValue()))
            && !GGBoyClient.friendManager.isFriend(player2.getName().getString())
            && (!this.holeCheck.getValue() || HoleUtils.isInHole(player2))) {
            Stream stream = HoleUtils.getSurroundPositions(
                  player2,
                  Objects.equals("Partial".toUpperCase(), this.mode.getValue().toUpperCase()),
                  this.head.getValue(),
                  this.antiStep.getValue(),
                  false,
                  this.strictDirection.getValue()
               )
               .stream();
            Predicate predicate = arg -> mc.player.squaredDistanceTo(Vec3d.ofCenter(((Vec3i) arg))) <= MathHelper.square(this.range.getValue().doubleValue());
            List list = stream.filter(predicate).filter(refArg -> WorldUtils.canPlaceAt((BlockPos) refArg)).toList();
            if (!list.isEmpty()) {
               outerLoop:
               while (true) {
                  trapTarget = new TrapTarget(player2, list);

                  while (iterator.hasNext()) {
                     player2 = (PlayerEntity)iterator.next();
                     if (player2 != mc.player
                        && player2.isAlive()
                        && !(player2.getHealth() <= 0.0F)
                        && !(mc.player.squaredDistanceTo(player2) > MathHelper.square(this.enemyRange.getValue().doubleValue()))
                        && !GGBoyClient.friendManager.isFriend(player2.getName().getString())
                        && (!this.holeCheck.getValue() || HoleUtils.isInHole(player2))) {
                        stream = HoleUtils.getSurroundPositions(
                              player2,
                              Objects.equals("Partial".toUpperCase(), this.mode.getValue().toUpperCase()),
                              this.head.getValue(),
                              this.antiStep.getValue(),
                              false,
                              this.strictDirection.getValue()
                           )
                           .stream();
                        Predicate predicate2 = arg -> mc.player.squaredDistanceTo(Vec3d.ofCenter(((Vec3i) arg)))
                           <= MathHelper.square(this.range.getValue().doubleValue());
                        list = stream.filter(predicate2).filter(refArg -> WorldUtils.canPlaceAt((BlockPos) refArg)).toList();
                        if (!list.isEmpty()) {
                           if (trapTarget == null) {
                              continue outerLoop;
                           }

                           double d = mc.player.squaredDistanceTo(player2);
                           ClientPlayerEntity player3 = mc.player;
                           PlayerEntity player4 = trapTarget.player();
                           if (d < player3.squaredDistanceTo(player4)) {
                              trapTarget = new TrapTarget(player2, list);
                           }
                        }
                     }
                  }

                  return trapTarget;
               }
            }
         }
      }

      return trapTarget;
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.whileEating.getValue() || !mc.player.isUsingItem()) {
         List players2 = mc.world.getPlayers();
         Runnable task = () -> {
            this.placedCount = 0;
            if (this.delayTicks < this.delay.getValue().intValue()) {
               this.delayTicks++;
            } else if (Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase())
               && !(mc.player.getMainHandStack().getItem() instanceof BlockItem)) {
               if (this.itemDisable.getValue()) {
                  GGBoyClient.chatManager.addTaggedMessage("You are currently not holding any blocks.", this.getName());
                  this.setEnabled(false);
               }

               this.positions = new ArrayList();
            } else {
               int i = HotbarUtils.findHardestBlockSlot(
                  0,
                  !Objects.equals("AltSwap".toUpperCase(), this.switchMode.getValue().toUpperCase())
                        && !Objects.equals("AltPickup".toUpperCase(), this.switchMode.getValue().toUpperCase())
                     ? 8
                     : 35
               );
               int i2 = mc.player.getInventory().selectedSlot;
               if (i == -1) {
                  if (this.itemDisable.getValue()) {
                     GGBoyClient.chatManager.addTaggedMessage("No blocks could be found in your hotbar.", this.getName());
                     this.setEnabled(false);
                  }

                  this.positions = new ArrayList();
               } else {
                  TrapTarget trapTarget = this.findTrapTarget(players2);
                  if (trapTarget == null) {
                     if (this.selfDisable.getValue()) {
                        this.setEnabled(false);
                     }

                     this.positions = new ArrayList();
                  } else {
                     this.positions = trapTarget.positions();
                     HotbarUtils.selectSlot(this.switchMode.getValue(), i, i2);
                     ArrayList list = new ArrayList();

                     for (BlockPos pos : this.positions) {
                        if (this.placedCount >= this.limit.getValue().intValue()) {
                           break;
                        }

                        Direction direction = WorldUtils.findPlaceDirection(pos, list, this.strictDirection.getValue());
                        if (direction == null) {
                           BlockPos pos2 = pos.add(0, pos.getY() - trapTarget.player().getBlockY() == 1 ? 1 : -1, 0);
                           if (!WorldUtils.canPlaceAt(pos2)) {
                              continue;
                           }

                           Direction direction2 = WorldUtils.findPlaceDirection(pos2, list, this.strictDirection.getValue());
                           if (direction2 == null) {
                              continue;
                           }

                           WorldUtils.interactBlockWithHand(
                              pos2, direction2, Hand.MAIN_HAND, this.rotate.getValue(), this.crystalDestruction.getValue(), this.render.getValue()
                           );
                           list.add(pos2);
                           this.placedCount++;
                           if (this.placedCount >= this.limit.getValue().intValue()) {
                              break;
                           }

                           if (this.await.getValue()) {
                              continue;
                           }

                           direction = WorldUtils.findPlaceDirection(pos, list, this.strictDirection.getValue());
                           if (direction == null) {
                              continue;
                           }
                        }

                        WorldUtils.interactBlockWithHand(pos, direction, Hand.MAIN_HAND, this.rotate.getValue(), this.crystalDestruction.getValue(), this.render.getValue());
                        list.add(pos);
                        this.placedCount++;
                     }

                     HotbarUtils.restoreSlot(this.switchMode.getValue(), i, i2);
                     this.delayTicks = 0;
                  }
               }
            }
         };
         if (this.asynchronous.getValue()) {
            AsyncRunner.runAsync(task);
         } else {
            task.run();
         }
      }
   }

   @Override
   public void onDisable() {
      this.positions = new ArrayList();
   }

   @Override
   public void onEnable() {
      if (mc.player == null || mc.world == null) {
         this.setEnabled(false);
      }
   }

   public AutoTrap() {
      super("AutoTrap", "Automatically places blocks around you to prevent other people from getting inside your hole.", ModuleCategory.COMBAT);
   }
}
