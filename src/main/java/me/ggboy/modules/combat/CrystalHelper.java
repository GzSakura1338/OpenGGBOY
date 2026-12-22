package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityRemoveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.modes.SwitchMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.BreakStage;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class CrystalHelper extends Module {
   public final List list = Arrays.asList(Blocks.OBSIDIAN, Blocks.BEDROCK);
   public BooleanSetting burrowCheck = new BooleanSetting("burrowCheck", "检测burrow", true);
   public NumberSetting placeDelay = new NumberSetting("placeDelay", "放置延迟", 0, 0, 500);
   public NumberSetting placeTimes = new NumberSetting("placeTimes", "放置次数", 1, 1, 20);
   public BooleanSetting autobreak = new BooleanSetting("Autobreak", "敲击赛脚水晶", true);
   public BooleanSetting placeAfterBreak = new BooleanSetting("PlaceAfterBreak", "水晶爆炸后放置", false);
   public BooleanSetting breakOther = new BooleanSetting("breakOther", "敲击其他水晶", true);
   public BooleanSetting antiBlocker = new BooleanSetting("antiBlocker", "反blocker", true);
   public ModeSetting placeMode = new ModeSetting("placeMode", "模式", BreakStage.Breaked.getDisplayName(), new String[]{"Breaked", "StartBreak"});
   public NumberSetting range = new NumberSetting("range", "距离", 4.0F, 0.0F, 8.0F);
   private Stopwatch stopwatch = new Stopwatch();
   private BlockPos pos = null;
   private PlayerEntity player = null;

   @EventHandler
   public void onEntityRemove(EntityRemoveEvent event) {
      if (this.isInWorld()) {
         if (this.placeAfterBreak.getValue()) {
            if (((GrimCrystalAura)GGBoyClient.moduleManager.getModule(GrimCrystalAura.class)).isEnabled()) {
               if (event.getEntity() instanceof EndCrystalEntity endCrystalEntity) {
                  if (PlayerUtils.distanceTo(endCrystalEntity.getBlockPos()) > this.range.getValue().floatValue()) {
                     return;
                  }

                  if (this.hasCrystalNear(endCrystalEntity.getBlockPos())) {
                     this.placeCrystalAt(endCrystalEntity.getBlockPos());
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerActionC2SPacket arg
         && this.list.contains(mc.world.getBlockState(arg.getPos().down()).getBlock())
         && this.placeMode.getValue().equals(BreakStage.StartBreak.getDisplayName())) {
         BlockPos pos = arg.getPos();
         if (mc.world.getBlockState(pos).getBlock() == Blocks.BEDROCK) {
            return;
         }

         BlockState state = mc.world.getBlockState(pos.down());
         if (!this.list.contains(state.getBlock())) {
            return;
         }

         if (!this.hasCrystalNear(arg.getPos())) {
            return;
         }

         if (arg.getPos().getSquaredDistance(mc.player.getPos()) > this.range.getValue().floatValue() * this.range.getValue().floatValue()) {
            return;
         }

         BlockPos pos2 = arg.getPos();
         this.breakCrystalAt(pos2);
         if (MiningUtils.canPlaceObsidian(arg.getPos())) {
            BlockPos pos3 = arg.getPos();

            for (int i = 0; i < this.placeTimes.getValue().intValue(); i++) {
               this.placeCrystalAt(pos3);
               this.breakCrystalAt(pos3);
            }
         }
      }

      if (event.getPacket() instanceof PlayerActionC2SPacket arg2
         && (arg2.getAction() == Action.START_DESTROY_BLOCK || arg2.getAction() == Action.ABORT_DESTROY_BLOCK || arg2.getAction() == Action.STOP_DESTROY_BLOCK)
         && this.placeMode.getValue().equals(BreakStage.Breaked.getDisplayName())) {
         BlockPos pos4 = arg2.getPos();
         if (mc.world.getBlockState(pos4).getBlock() == Blocks.BEDROCK) {
            return;
         }

         BlockState state2 = mc.world.getBlockState(pos4.down());
         if (!this.list.contains(state2.getBlock())) {
            return;
         }

         if (arg2.getPos().equals(this.pos)
            || mc.player.getBoundingBox().intersects(new Box(arg2.getPos()))
            || mc.player.getBoundingBox().intersects(new Box(arg2.getPos().up()))) {
            return;
         }

         this.pos = arg2.getPos();
      }
   }

   public void breakCrystalAt(BlockPos pos) {
      if (this.autobreak.getValue()) {
         if (this.player != null && !this.player.isDead()) {
            EndCrystalEntity endCrystalEntity = this.findCrystalAt(pos);
            if (endCrystalEntity != null) {
               int i = mc.player.getInventory().selectedSlot;
               int i2 = HotbarUtils.findLastHotbarItemSlot(Items.END_CRYSTAL);
               BlockPos blockPos = endCrystalEntity.getBlockPos();
               GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(blockPos), (float)AngleUtils.getPitchTo(blockPos)).setPriority(10));
               mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(endCrystalEntity, mc.player.isSneaking()));
               PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
               if (i2 != -1) {
                  HotbarUtils.selectSlot(SwitchMode.Silent.getValue(), i2, i);
                  PlacementUtils.interactBlock(pos.down(), Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
                  HotbarUtils.restoreSlot(SwitchMode.Silent.getValue(), i2, i);
               }

               GGBoyClient.rotationPacketSender.syncRotation();
            }
         }
      }
   }

   public void placeCrystalAt(BlockPos pos) {
      if (this.player != null && !this.player.isDead()) {
         BlockPos down = pos.down();
         Direction direction = MiningUtils.findClosestPlaceSide(down);
         Vec3d vec = down.toCenterPos().add(direction.getVector().getX() * 0.5, direction.getVector().getY() * 0.5, direction.getVector().getZ() * 0.5);
         if (direction != Direction.UP && direction != Direction.DOWN) {
            vec = vec.add(0.0, 0.45, 0.0);
         }

         if (this.list.contains(mc.world.getBlockState(down).getBlock()) && this.stopwatch.hasPassed(this.placeDelay.getValue().intValue())) {
            int i = HotbarUtils.findLastHotbarItemSlot(Items.END_CRYSTAL);
            int i2 = mc.player.getInventory().selectedSlot;
            if (i == -1) {
               return;
            }

            if (i2 != i) {
               InventoryUtils.selectHotbarSlot(i);
            }

            PlacementUtils.interactBlock(down, direction, true, Hand.MAIN_HAND, SwingMode.All);
            if (i2 != i) {
               InventoryUtils.selectHotbarSlot(i2);
            }

            mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            this.stopwatch.reset();
         }
      }
   }

   public boolean hasCrystalNear(BlockPos pos) {
      Box box = new Box(pos);
      Box box2 = new Box(pos.north());
      Box box3 = new Box(pos.south());
      Box box4 = new Box(pos.west());
      Box box5 = new Box(pos.east());

      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof PlayerEntity
            && (
               entity.getBoundingBox().intersects(box2)
                  || entity.getBoundingBox().intersects(box3)
                  || entity.getBoundingBox().intersects(box4)
                  || entity.getBoundingBox().intersects(box5)
                  || entity.getBoundingBox().intersects(box)
            )
            && !entity.equals(mc.player)
            && !GGBoyClient.friendManager.isFriend(entity.getName().getString())) {
            if (!this.burrowCheck.getValue()) {
               this.player = (PlayerEntity)entity;
               return true;
            }

            if (this.burrowCheck.getValue()) {
               ClientWorld world = mc.world;
               BlockPos blockPos = entity.getBlockPos();
               if (world.getBlockState(blockPos).isAir()) {
                  this.player = (PlayerEntity)entity;
                  return true;
               }
            }

            if (this.antiBlocker.getValue() && mc.world.getBlockState(entity.getBlockPos()).getBlock() != Blocks.BEDROCK) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean isTargetSurrounded(PlayerEntity player) {
      if (player != null) {
         BlockPos blockPos = player.getBlockPos();
         ArrayList list = new ArrayList();
         list.add(blockPos.offset(Direction.NORTH));
         list.add(blockPos.offset(Direction.SOUTH));
         list.add(blockPos.offset(Direction.EAST));
         Direction WEST = Direction.WEST;
         list.add(blockPos.offset(WEST));

         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EndCrystalEntity && list.contains(entity.getBlockPos()) && PlayerUtils.distanceTo(entity) < this.range.getValue().floatValue()) {
               GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(entity), (float)AngleUtils.getBodyCenterY(entity)).setPriority(10));
               mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
               PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
               GGBoyClient.rotationPacketSender.syncRotation();
               return true;
            }
         }
      }

      return false;
   }

   @EventHandler(priority = 150)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (((GrimCrystalAura)GGBoyClient.moduleManager.getModule(GrimCrystalAura.class)).isEnabled()) {
            if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
               if (!((HeadFucker)GGBoyClient.moduleManager.getModule(HeadFucker.class)).isEnabled()) {
                  PistonCrystal pistonCrystal = (PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class);
                  if (!pistonCrystal.isEnabled() || pistonCrystal.pos == null && pistonCrystal.pistonBasePos == null && pistonCrystal.pistonPos == null) {
                     if (this.placeMode.getValue().equals(BreakStage.Breaked.getDisplayName()) && this.pos != null) {
                        if (!this.hasCrystalNear(this.pos)) {
                           return;
                        }

                        if (this.pos.getSquaredDistance(mc.player.getPos())
                           > this.range.getValue().floatValue() * this.range.getValue().floatValue()) {
                           return;
                        }

                        if (this.breakOther.getValue()) {
                           this.isTargetSurrounded(this.player);
                        }

                        this.breakCrystalAt(this.pos);
                        if (mc.world.getBlockState(this.pos).isAir() && MiningUtils.canPlaceObsidian(this.pos)) {
                           for (int i = 0; i < this.placeTimes.getValue().intValue(); i++) {
                              this.placeCrystalAt(this.pos);
                              BlockPos pos = this.pos;
                              this.breakCrystalAt(pos);
                           }
                        }

                        if (this.antiBlocker.getValue() && !mc.world.getBlockState(this.pos).isAir()) {
                           for (Direction direction : Direction.values()) {
                              if (direction != Direction.UP && direction != Direction.DOWN) {
                                 BlockPos pos2 = this.pos.offset(direction);
                                 if (mc.world.getBlockState(pos2).isAir() && !PlacementUtils.hasAnyEntityAt(pos2)) {
                                    this.placeCrystalAt(pos2);
                                    this.breakCrystalAt(pos2);
                                    break;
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

   public EndCrystalEntity findCrystalAt(BlockPos pos) {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof EndCrystalEntity && entity.getBlockPos().equals(pos)) {
            return (EndCrystalEntity)entity;
         }
      }

      return null;
   }

   public CrystalHelper() {
      super("CrystalHelper", "水晶助手", ModuleCategory.COMBAT);
      this.setDescription("水晶助手");
   }

   @Override
   public void onEnable() {
      this.stopwatch.reset();
      this.pos = null;
      this.player = null;
   }

   public Entity getPlayerById(int i) {
      if (mc.world == null) {
         return null;
      } else {
         Entity entity = mc.world.getEntityById(i);
         return entity instanceof PlayerEntity ? entity : null;
      }
   }
}
