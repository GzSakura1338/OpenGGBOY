package me.ggboy.utils.world;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.combat.AutoMine;
import me.ggboy.modules.combat.HeadFucker;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.block.BlockState;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class PacketMineTask {
   public BlockPos pos;
   public Direction direction;
   public boolean started;
   public double progress;
   public double prevProgress;
   public BlockState state;
   public boolean completed;
   public boolean aborted;
   public Stopwatch stopwatch;
   public boolean failed;
   public int retryCount;
   public float initialSpeed;
   public final PacketMine owner;

   public PacketMineTask(PacketMine packetMine, BlockPos pos, Direction direction) {
      this.owner = packetMine;
      this.started = false;
      this.completed = false;
      this.aborted = false;
      this.stopwatch = null;
      this.failed = false;
      this.retryCount = 0;
      this.pos = pos;
      this.direction = direction;
      this.started = false;
      this.progress = 0.0;
      this.state = MinecraftAccess.mc.world.getBlockState(pos);
      this.initialSpeed = packetMine.estimateBreakDuration(pos);
   }

   public void updateProgress() {
      int i = this.owner.findFastestToolSlot(this.state);
      if (this.progress
         <= 1.0F * (!this.owner.grimV3.getValue() && this.equals(this.owner.secondaryTask) ? 1.0F : this.owner.speed.getValue().floatValue())) {
         this.prevProgress = this.progress;
         this.progress = this.progress + MiningUtils.getDestroyDelta(i != -1 ? i : MinecraftAccess.mc.player.getInventory().selectedSlot, this.state);
      } else {
         if (i != -1 && i != MinecraftAccess.mc.player.getInventory().selectedSlot) {
            if (this.owner.swapMode.getValue().equals("Silent") && this.owner.savedSlot == -1) {
               this.owner.savedSlot = MinecraftAccess.mc.player.getInventory().selectedSlot;
            }

            if (i != -1) {
               InventoryUtils.selectHotbarSlot(i);
            }
         }

         PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(this.owner.swingSide.getValue()));
         Class<AutoMine> classValue = AutoMine.class;
         if (((AutoMine)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
            AutoMine.switchTimer.reset();
         }

         if (((HeadFucker)GGBoyClient.moduleManager.getModule(HeadFucker.class)).isEnabled()) {
            HeadFucker.stopwatch.reset();
         }

         this.started = true;
         this.stopwatch = new Stopwatch();
         this.progress = 1.0;
      }
   }
}
