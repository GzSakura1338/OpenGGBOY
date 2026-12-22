package me.ggboy.modules.movement;

import java.util.Iterator;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.events.impl.SlotFixEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerPart;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.state.State;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class Phase extends Module {
   public BooleanSetting rotationBack = new BooleanSetting("RotationBack", "丢完珍珠回到上次转头", false);
   public BooleanSetting attack = new BooleanSetting("Attack", "敲击会导致会导致穿墙失效的实体 展示框之类", false);
   public BooleanSetting place = new BooleanSetting("Place", "防止穿墙后趴下", false);
   public BooleanSetting antiTrapDoor = new BooleanSetting("AntiTrapDoor", "反活版门", false);
   public BooleanSetting burrowCheck = new BooleanSetting("BurrowCheck", "burrow检测", true);
   public BooleanSetting strict = new BooleanSetting("Strict", "珍珠检测", true);
   private float savedYaw;
   private float savedPitch;
   private boolean pendingPacket = false;
   private Item item = null;

    public void updatePhaseState() {
        BlockPos blockPos;
        BlockPos blockPos2;
        float f;
        int n;
        int n2;
        block19: {
            if (Phase.mc.world.getBlockState(Phase.mc.player.getBlockPos()).isFullCube(Phase.mc.world, Phase.mc.player.getBlockPos()) && this.burrowCheck.getValue()) {
                this.setEnabled(false);
                return;
            }
            if (this.pendingPacket) {
                this.setEnabled(false);
                return;
            }
            if (!this.isInWorld()) {
                this.setEnabled(false);
                return;
            }
            n2 = InventoryUtils.indexOfItem(Items.ENDER_PEARL);
            n = Phase.mc.player.getInventory().selectedSlot;
            if (n2 == -1) {
                this.sendInfoMessage("Pearl not found");
                this.setEnabled(false);
                return;
            }
            f = Phase.mc.player.getYaw();
            float f2 = Phase.mc.player.getPitch();
            Direction direction = Phase.mc.player.getHorizontalFacing();
            blockPos2 = Phase.mc.player.getBlockPos().offset(direction);
            if (!Phase.mc.options.forwardKey.isPressed() && Phase.mc.options.backKey.isPressed()) {
                f += 180.0f;
                blockPos2 = Phase.mc.player.getBlockPos().offset(Phase.mc.player.getHorizontalFacing().getOpposite());
            }
            if (!this.attack.getValue()) break block19;
            Iterable<Entity> iterable = Phase.mc.world.getEntities();
            for (Entity entity : iterable) {
                Entity entity2;
                block20: {
                    block21: {
                        if (!(entity instanceof ItemFrameEntity) || !(PlayerUtils.distanceTo(entity) < 3.0)) break block20;
                        if (entity.getBlockPos().equals(Phase.mc.player.getBlockPos())) break block21;
                        BlockPos blockPos3 = Phase.mc.player.getBlockPos().up();
                        if (!entity.getBlockPos().equals(blockPos3)) break block20;
                    }
                    GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(entity), (float)AngleUtils.getTargetY(entity, PlayerPart.Body)).setPriority(10));
                    entity2 = (ItemFrameEntity)entity;
                    if (!((ItemFrameEntity)entity2).getHeldItemStack().isEmpty()) {
                        Entity entity3 = entity;
                        ClientPlayerEntity clientPlayerEntity = Phase.mc.player;
                        Phase.mc.interactionManager.attackEntity(clientPlayerEntity, entity3);
                    }
                    Phase.mc.interactionManager.attackEntity(Phase.mc.player, entity);
                    Phase.mc.player.swingHand(Hand.MAIN_HAND);
                    GGBoyClient.rotationPacketSender.syncRotation();
                }
                if (entity instanceof PaintingEntity && entity.getBoundingBox().intersects(new Box(Phase.mc.player.getBlockPos()))) {
                    Phase.mc.interactionManager.attackEntity(Phase.mc.player, entity);
                    Phase.mc.player.swingHand(Hand.MAIN_HAND);
                }
                if (!(entity instanceof EndCrystalEntity)) continue;
                entity2 = (EndCrystalEntity)entity;
                if (!(PlayerUtils.distanceTo(entity) < 3.0) || !entity2.getBoundingBox().intersects(new Box(blockPos2))) continue;
                GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(entity2), (float)AngleUtils.getTargetY(entity2, PlayerPart.Body)).setPriority(10));
                Entity entity4 = entity2;
                ClientPlayerEntity clientPlayerEntity = Phase.mc.player;
                Phase.mc.interactionManager.attackEntity(clientPlayerEntity, entity4);
                Phase.mc.player.swingHand(Hand.MAIN_HAND);
                GGBoyClient.rotationPacketSender.syncRotation();
            }
        }
        int n3 = InventoryUtils.findItemsInHandOrHotbar(Items.OBSIDIAN).slot();
        if (this.place.getValue() && PlacementUtils.hasPlaceDirection(blockPos2, true) && MiningUtils.canPlaceObsidian(blockPos2) && Phase.mc.world.getBlockState(blockPos2).isReplaceable() && Phase.mc.world.getBlockState(blockPos = blockPos2.up()).getBlock().asItem() != Items.AIR && n3 != -1) {
            InventoryUtils.selectHotbarSlot(n3);
            PlacementUtils.canPlaceAt(blockPos2);
            InventoryUtils.selectHotbarSlot(n);
        }
        if (Phase.mc.player.isUsingItem()) {
            Phase.mc.player.consumeItem();
        }
        float f3 = f;
        GGBoyClient.rotationPacketSender.sendRotation(new Rotation(f, 82.0f).setPriority(15));
        if (!PlayerUtils.isUsingConsumable()) {
            SlotFixEvent event = new SlotFixEvent(HotbarUtils.snapshotInventory());
            GGBoyClient.EVENT_BUS.post(event);
        }
        if (n2 > 35 && n != n2) {
            InventoryUtils.selectHotbarSlot(n2 - 36);
        } else {
            InventoryUtils.swapWithSelectedSlot(n2);
        }
        Phase.sendSequencedPacket(arg_0 -> Phase.buildPearlLookPacket(f3, 82.0f, arg_0));
        if (n2 > 35 && n != n2) {
            InventoryUtils.selectHotbarSlot(n);
        } else {
            InventoryUtils.swapWithSelectedSlot(n2);
        }
        GGBoyClient.rotationPacketSender.syncRotation();
        if (!this.strict.getValue()) {
            this.pendingPacket = true;
        }
    }

   @Override
   public void onDisable() {
      this.pendingPacket = false;
      this.item = null;
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.pendingPacket
         && !mc.player.getInventory().getMainHandStack().getItem().equals(this.item)
         && this.item != null
         && this.item != Items.AIR) {
         int i = InventoryUtils.findItemsInHandOrHotbar(this.item).slot();
         if (i != -1) {
            InventoryUtils.selectHotbarSlot(i);
         } else {
            i = InventoryUtils.findMainSlot(this.item);
            if (i != -1) {
               InventoryUtils.swapWithSelectedSlot(i);
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.pendingPacket = false;
      if (this.isInWorld()) {
         this.savedYaw = mc.player.getYaw();
         this.savedPitch = mc.player.getPitch();
         this.item = mc.player.getInventory().getMainHandStack().getItem();
      }
   }

   @EventHandler
   public void onEntityAdd(EntityAddEvent event) {
      if (this.strict.getValue() && event.getEntity() instanceof EnderPearlEntity arg && arg.getOwner() == mc.player) {
         this.pendingPacket = true;
      }
   }

   public Direction getOppositeHorizontal(Direction direction2) {
      switch (direction2) {
         case NORTH:
            return Direction.SOUTH;
         case SOUTH:
            return Direction.NORTH;
         case EAST:
            return Direction.WEST;
         case WEST:
            return Direction.EAST;
         default:
            return direction2;
      }
   }

   public Phase() {
      super("Phase", "Phases you inside of a block using pearls.", ModuleCategory.MOVEMENT);
      this.setDescription("珍珠穿墙");
   }

   @EventHandler(priority = 10)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.pendingPacket) {
            if (this.rotationBack.getValue()) {
               float f4 = this.savedYaw;
               mc.player.setYaw(f4);
               mc.player.setPitch(this.savedPitch);
               mc.getNetworkHandler()
                  .sendPacket(new LookAndOnGround(this.savedYaw, this.savedPitch, mc.player.isOnGround(), mc.player.horizontalCollision));
            }

            this.pendingPacket = false;
            this.setEnabled(false);
         } else {
            if (this.attack.getValue()) {
               if (mc.world.getBlockState(mc.player.getBlockPos()).getBlock() == Blocks.SCAFFOLDING
                  && mc.player.getPose() != EntityPose.SWIMMING) {
                  MiningUtils.tryBreakBlock(mc.player.getBlockPos(), true);
               }

               for (Entity entity5 : mc.world.getEntities()) {
                  if (entity5 instanceof ItemFrameEntity) {
                     BlockPos blockPos4 = entity5.getBlockPos();
                     BlockPos blockPos5 = mc.player.getBlockPos();
                     if (blockPos4.equals(blockPos5)
                        && (
                           this.getOppositeHorizontal(entity5.getMovementDirection()) == mc.player.getMovementDirection()
                              || entity5.getMovementDirection() == Direction.UP
                        )) {
                        mc.interactionManager.attackEntity(mc.player, entity5);
                        mc.player.swingHand(Hand.MAIN_HAND);
                     }
                  }

                  if (entity5 instanceof PaintingEntity && entity5.getBoundingBox().intersects(new Box(mc.player.getBlockPos()))) {
                     mc.interactionManager.attackEntity(mc.player, entity5);
                     mc.player.swingHand(Hand.MAIN_HAND);
                  }
               }
            }

            if (this.antiTrapDoor.getValue()) {
               ClientWorld world = mc.world;
               BlockPos blockPos6 = mc.player.getBlockPos();
               BlockState state = world.getBlockState(blockPos6);
               if (state.getBlock() instanceof TrapdoorBlock && state.getBlock() != Blocks.IRON_TRAPDOOR) {
                  boolean flag = (Boolean)state.get(Properties.OPEN);
                  BlockHalf blockHalf = state.get(Properties.BLOCK_HALF);
                  if (!flag && blockHalf == BlockHalf.TOP) {
                     PlacementUtils.interactBlock(mc.player.getBlockPos(), Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
                     return;
                  }
               }
            }

            this.updatePhaseState();
         }
      }
   }

        private static /* synthetic */ Packet buildPearlLookPacket(float f, float f2, int n) {
        return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, n, f, f2);
    }
}
