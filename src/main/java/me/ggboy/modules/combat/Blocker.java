package me.ggboy.modules.combat;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class Blocker extends Module {
   public NumberSetting placeDelay = new NumberSetting("PlaceDelay", "放置延迟.", 0, 0, 500);
   public NumberSetting placeNum = new NumberSetting("PlaceNum", "放置数量.", 4, 1, 8);
   public BooleanSetting attack = new BooleanSetting("attack", "敲击阻碍放置的水晶", true);
   private Stopwatch stopwatch = new Stopwatch();
   public CopyOnWriteArrayList<BlockPos> positions = new CopyOnWriteArrayList<>();

   public Entity getPlayerById(int i) {
      if (mc.world == null) {
         return null;
      } else {
         Entity entity = mc.world.getEntityById(i);
         return entity instanceof PlayerEntity ? entity : null;
      }
   }

   public boolean canBlockAround(BlockPos pos) {
      for (Direction direction : Direction.values()) {
         if (direction != Direction.DOWN
            && direction != Direction.UP
            && !mc.player.getBoundingBox().intersects(new Box(pos.offset(direction)))
            && mc.world.getBlockState(pos.offset(direction)).isReplaceable()
            && PlacementUtils.hasPlaceDirection(pos.offset(direction), true)) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.stopwatch.hasPassed(this.placeDelay.getValue().intValue())) {
            CopyOnWriteArrayList positions = this.positions;
            Predicate predicate = arg -> !PlayerUtils.getSurroundPositions(mc.player).contains(arg) || !this.canBlockAround(((BlockPos) arg));
            positions.removeIf(predicate);
            if (!this.positions.isEmpty()) {
               int i = 0;

               for (BlockPos pos : this.positions) {
                  for (Direction direction : Direction.values()) {
                     if (direction != Direction.UP && direction != Direction.DOWN) {
                        Box boundingBox = mc.player.getBoundingBox();
                        Box box = new Box(pos.offset(direction));
                        if (!boundingBox.intersects(box)) {
                           int i2 = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
                           if (i2 != -1 && PlacementUtils.hasPlaceDirection(pos.offset(direction), true) && mc.world.getBlockState(pos.offset(direction)).isReplaceable()) {
                              if (i >= this.placeNum.getValue().intValue()) {
                                 return;
                              }

                              if (this.attack.getValue()) {
                                 for (Entity entity : mc.world.getEntities()) {
                                    if (entity instanceof EndCrystalEntity arg2 && PlayerUtils.distanceTo(entity) < 4.0) {
                                       Box boundingBox2 = entity.getBoundingBox();
                                       Box box2 = new Box(pos.offset(direction));
                                       if (boundingBox2.intersects(box2)) {
                                          BlockPos blockPos = arg2.getBlockPos();
                                          GGBoyClient.rotationPacketSender
                                             .sendRotation(new Rotation((float)AngleUtils.getYawTo(blockPos), (float)AngleUtils.getPitchTo(blockPos)).setPriority(10));
                                          mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(arg2, mc.player.isSneaking()));
                                          PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                                          GGBoyClient.rotationPacketSender.syncRotation();
                                       }
                                    }
                                 }
                              }

                              int i3 = mc.player.getInventory().selectedSlot;
                              InventoryUtils.selectHotbarSlot(i2);
                              PlacementUtils.canPlaceAt(pos.offset(direction), true, true);
                              InventoryUtils.selectHotbarSlot(i3);
                              this.stopwatch.reset();
                              i++;
                           }
                        }
                     }
                  }
               }

               if (i > 0) {
                  this.stopwatch.reset();
               }
            }
         }
      }
   }

   public Blocker() {
      super("Blocker", "Blocker", ModuleCategory.COMBAT);
      String s = "blocker防炸脚";
      this.setDescription(s);
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.isInWorld()) {
         if (event.getPacket() instanceof BlockBreakingProgressS2CPacket blockBreakingProgressS2CPacket) {
            if (blockBreakingProgressS2CPacket.getPos() == null || this.getPlayerById(blockBreakingProgressS2CPacket.getEntityId()) == null) {
               return;
            }

            BlockPos pos = blockBreakingProgressS2CPacket.getPos();
            List list = PlayerUtils.getSurroundPositions(mc.player);
            if (list.contains(pos)) {
               this.positions.add(pos);
            }
         }
      }
   }
}
