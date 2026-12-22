package me.ggboy.modules.combat;

import java.util.Iterator;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.managers.AsyncRunner;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.network.PacketUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.MovementPrediction;
import me.ggboy.utils.player.RotationCalculator;
import me.ggboy.utils.world.BlockFace;
import me.ggboy.utils.world.HoleUtils;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BedItem;
import net.minecraft.item.Item;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class AutoBed extends Module {
   public BooleanSetting asynchronous = new BooleanSetting("Asynchronous", "Performs calculations on separate threads.", true);
   public BooleanSetting damageSync = new BooleanSetting("DamageSync", "Syncs the placing of the beds with the targets invincibility frames.", false);
   public NumberSetting placeSpeed = new NumberSetting(
      "PlaceSpeed", "The speed at which beds will be placed.", new BooleanVisibility(this.damageSync, false), 10.0F, 0.1F, 10.0F
   );
   public NumberSetting hotbarSlot = new NumberSetting("HotbarSlot", "The slot to use for bed refilling.", 7, 0, 8);
   public NumberSetting range = new NumberSetting("Range", "The maximum distance at which beds will be placed at.", 5.0, 0.0, 12.0);
   public NumberSetting enemyRange = new NumberSetting("EnemyRange", "The maximum distance at which targets will be considered.", 8.0, 0.0, 16.0);
   public BooleanSetting rotate = new BooleanSetting("Rotate", "Rotates to the block you are placing the bed in.", true);
   public BooleanSetting airPlace = new BooleanSetting("AirPlace", "Lets you place beds on air.", false);
   public BooleanSetting strictDirection = new BooleanSetting("StrictDirection", "Only places using directions that face you.", false);
   public BooleanSetting holeCheck = new BooleanSetting("HoleCheck", "Checks if the target is in a hole or not before placing.", true);
   public BooleanSetting render = new BooleanSetting("Render", "Whether or not to render the place position.", true);
   private final MillisTimer millisTimer = new MillisTimer();
   private PlayerEntity player = null;
   private BlockFace blockFace = null;

   private BlockFace findBestBedPlacement(Object obj) {
      BlockFace blockFace = null;
      BlockPos pos = MovementPrediction.getFeetBlockPos((PlayerEntity)obj).up();
      Direction[] values = Direction.values();
      int i = values.length;

      for (int i2 = 0; i2 < i; i2++) {
         Direction direction = values[i2];
         if (!direction.getAxis().isVertical()) {
            BlockPos pos2 = pos.offset(direction);
            if ((mc.world.getBlockState(pos2).getBlock() != Blocks.AIR || this.airPlace.getValue())
               && mc.world.getBlockState(pos2.up()).isReplaceable()
               && !(mc.player.squaredDistanceTo(pos2.toCenterPos()) > MathHelper.square(this.range.getValue().doubleValue()))) {
               outerLoop:
               while (true) {
                  blockFace = new BlockFace(pos2.up(), direction.getOpposite());

                  while (++i2 < i) {
                     direction = values[i2];
                     if (!direction.getAxis().isVertical()) {
                        pos2 = pos.offset(direction);
                        if ((mc.world.getBlockState(pos2).getBlock() != Blocks.AIR || this.airPlace.getValue())
                           && mc.world.getBlockState(pos2.up()).isReplaceable()
                           && !(mc.player.squaredDistanceTo(pos2.toCenterPos()) > MathHelper.square(this.range.getValue().doubleValue()))) {
                           if (blockFace == null) {
                              continue outerLoop;
                           }

                           if (mc.player.squaredDistanceTo(pos2.toCenterPos()) < mc.player.squaredDistanceTo(blockFace.pos().toCenterPos())) {
                              blockFace = new BlockFace(pos2.up(), direction.getOpposite());
                           }
                        }
                     }
                  }

                  return blockFace;
               }
            }
         }
      }

      return blockFace;
   }

   private PlayerEntity findTargetPlayer() {
      PlayerEntity player = null;
      Iterator iterator = mc.world.getPlayers().iterator();

      while (iterator.hasNext()) {
         PlayerEntity player2 = (PlayerEntity)iterator.next();
         if (player2 != mc.player
            && player2.isAlive()
            && !(player2.getHealth() <= 0.0F)
            && !(mc.player.squaredDistanceTo(player2) > MathHelper.square(this.enemyRange.getValue().doubleValue()))
            && !GGBoyClient.friendManager.isFriend(player2.getName().getString())
            && (!this.holeCheck.getValue() || HoleUtils.isInHole(player2))
            && mc.world.getBlockState(MovementPrediction.getFeetBlockPos(player2).up().up()).getBlock() == Blocks.AIR) {
            outerLoop2:
            while (true) {
               player = player2;

               while (iterator.hasNext()) {
                  player2 = (PlayerEntity)iterator.next();
                  if (player2 != mc.player
                     && player2.isAlive()
                     && !(player2.getHealth() <= 0.0F)
                     && !(mc.player.squaredDistanceTo(player2) > MathHelper.square(this.enemyRange.getValue().doubleValue()))
                     && !GGBoyClient.friendManager.isFriend(player2.getName().getString())
                     && (!this.holeCheck.getValue() || HoleUtils.isInHole(player2))
                     && mc.world.getBlockState(MovementPrediction.getFeetBlockPos(player2).up().up()).getBlock() == Blocks.AIR) {
                     if (player == null) {
                        continue outerLoop2;
                     }

                     if (mc.player.squaredDistanceTo(player2) < mc.player.squaredDistanceTo(player)) {
                        player = player2;
                     }
                  }
               }

               return player;
            }
         }
      }

      return player;
   }

   public AutoBed() {
      super("AutoBed", "Automatically places and breaks beds at enemies head.", ModuleCategory.COMBAT);
      this.setDescription("床光环");
   }

   private int findBedSlot() {
      int i = 0;
      if (mc.player.getInventory().getStack(i).isEmpty()) {
         i++;
      } else {
         Item item = mc.player.getInventory().getStack(i).getItem();
         if (item instanceof BedItem) {
            return i;
         }

         if (++i >= 36) {
            return -1;
         }
      }

      do {
         if (!mc.player.getInventory().getStack(i).isEmpty()) {
            Item item2 = mc.player.getInventory().getStack(i).getItem();
            if (item2 instanceof BedItem) {
               return i;
            }
         }
      } while (++i < 36);

      return -1;
   }

    private void placeBedAt(Object object, Object object2, Object object3) {
        if (this.rotate.getValue()) {
            GGBoyClient.rotationManager.submitModuleRotationArray(RotationCalculator.rotationTo(((BlockPos)object).toCenterPos()), this);
        }
        GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.getDirectionRotation((Direction)object3));
        WorldUtils.interactBlockWithHand((BlockPos)object, (Direction)object2, Hand.MAIN_HAND, false, false, this.render.getValue());
        PacketUtils.sendSequencedPacket(arg_0 -> AutoBed.buildBedInteractPacket((BlockPos)object, arg_0));
        mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (!this.isOutOfWorld() && !mc.world.getDimension().bedWorks()) {
         Runnable task = () -> {
            this.player = this.findTargetPlayer();
            if (this.player != null) {
               this.blockFace = this.findBestBedPlacement(this.player);
               if (this.blockFace != null) {
                  if (this.damageSync.getValue() || this.millisTimer.hasElapsed(1000.0F - this.placeSpeed.getValue().floatValue() * 50.0F)) {
                     if (!this.damageSync.getValue() || this.player.hurtTime <= 0) {
                        int i = this.findBedSlot();
                        boolean flag = mc.player.getInventory().getStack(this.hotbarSlot.getValue().intValue()).getItem() instanceof BedItem;
                        if (i != -1 || flag) {
                           Direction direction = WorldUtils.findPlaceDirectionVisible(this.blockFace.pos(), this.strictDirection.getValue());
                           if (direction == null && !this.airPlace.getValue()) {
                              return;
                           }

                           if (!flag) {
                              HotbarUtils.swapSlots("Pickup", i, this.hotbarSlot.getValue().intValue());
                           }

                           HotbarUtils.selectSlot("Normal", this.hotbarSlot.getValue().intValue(), this.hotbarSlot.getValue().intValue());
                           Direction direction2 = this.blockFace.direction();
                           BlockPos pos = this.blockFace.pos();
                           this.placeBedAt(pos, direction, direction2);
                           this.millisTimer.reset();
                        }
                     }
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
   public String getSuffix() {
      return this.player == null ? "None" : this.player.getName().getString();
   }

        private static /* synthetic */ Packet buildBedInteractPacket(BlockPos blockPos, int n) {
        return new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(blockPos, 1.0), Direction.DOWN, blockPos, false), n);
    }
}
