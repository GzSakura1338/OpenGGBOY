package me.ggboy.modules.combat;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.MovementPrediction;
import me.ggboy.utils.player.RotationCalculator;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class SelfFill extends Module {
   public ModeSetting switchMode = new ModeSetting(
      "Switch", "The mode that will be used for automatically switching to necessary items.", "Silent", HotbarUtils.SWITCH_MODES
   );
   public ModeSetting jumpMode = new ModeSetting("JumpMode", "The mode that will be used for jumping.", "Normal", new String[]{"Normal", "Packet"});
   public ModeSetting burrow = new ModeSetting(
      "Burrow", "Teleports you inside of the block that was placed.", new ModeVisibility(this.jumpMode, "Packet"), "None", new String[]{"None", "Bypass"}
   );
   public BooleanSetting obsidianOnly = new BooleanSetting("ObsidianOnly", "Only places using obsidian.", false);
   public BooleanSetting rotate = new BooleanSetting("Rotate", "Whether or not to rotate when placing the block.", true);
   public BooleanSetting strictDirection = new BooleanSetting("StrictDirection", "Only places using directions that face you.", false);
   public BooleanSetting crystalDestruction = new BooleanSetting("CrystalDestruction", "Whether or not to destroy crystals that obstruct the block's placement.", true);
   public BooleanSetting render = new BooleanSetting("Render", "Whether or not to render the place position.", true);
   private BlockPos pos = null;
   private boolean jumped = false;
   private boolean placed = false;
   private int delayTicks;

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.pos == null) {
         this.setEnabled(false);
      } else {
         if (Objects.equals("Normal".toUpperCase(), this.jumpMode.getValue().toUpperCase())) {
            if (!this.jumped) {
               mc.player.jump();
               this.jumped = true;
               this.delayTicks = 0;
               return;
            }

            if (this.delayTicks++ < 3) {
               return;
            }
         }

         Direction direction = WorldUtils.findPlaceDirectionVisible(this.pos, this.strictDirection.getValue());
         if (direction == null) {
            this.setEnabled(false);
         } else {
            if (Objects.equals("Packet".toUpperCase(), this.jumpMode.getValue().toUpperCase())
               && Objects.equals("Bypass".toUpperCase(), this.burrow.getValue().toUpperCase())) {
               if (!this.placed) {
                  GGBoyClient.rotationManager.submitModuleRotationArray(RotationCalculator.rotationTo(WorldUtils.getFaceCenter(this.pos, direction)), this);
                  this.placed = true;
                  this.delayTicks = 0;
                  return;
               }

               if (this.delayTicks++ < 3) {
                  return;
               }
            }

            if (!Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase())
               || mc.player.getMainHandStack().getItem() instanceof BlockItem
                  && (!this.obsidianOnly.getValue() || mc.player.getMainHandStack().getItem() == Items.OBSIDIAN)) {
               if (mc.world.getBlockState(this.pos).isReplaceable()) {
                  if (mc.world
                     .getOtherEntities(
                        null,
                        new Box(this.pos),
                        arg -> arg != mc.player
                           && !(arg instanceof ExperienceOrbEntity)
                           && !(arg instanceof ItemEntity)
                           && !(arg instanceof EndCrystalEntity)
                     )
                     .isEmpty()) {
                     String value = this.switchMode.getValue();
                     int i = HotbarUtils.findHardestBlockSlot(
                        0, !Objects.equals("AltSwap".toUpperCase(), value.toUpperCase()) && !Objects.equals("AltPickup".toUpperCase(), this.switchMode.getValue().toUpperCase()) ? 8 : 35
                     );
                     int i2 = mc.player.getInventory().selectedSlot;
                     if (this.obsidianOnly.getValue()) {
                        Item item;
                        byte b;
                        label100: {
                           item = Items.OBSIDIAN;
                           if (!Objects.equals("AltSwap".toUpperCase(), this.switchMode.getValue().toUpperCase())) {
                              String value2 = this.switchMode.getValue();
                              if (!Objects.equals("AltPickup".toUpperCase(), value2.toUpperCase())) {
                                 b = 8;
                                 break label100;
                              }
                           }

                           b = 35;
                        }

                        i = HotbarUtils.findLastItemSlotInRange(item, 0, b);
                     }

                     if (!Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase()) && i == -1) {
                        GGBoyClient.chatManager
                           .addTaggedMessage(
                              "There are currently no " + (this.obsidianOnly.getValue() ? "valid " : "") + "blocks in your hotbar.", this.getName()
                           );
                        this.setEnabled(false);
                     } else {
                        if (this.jumpMode.getValue().equals("Packet")) {
                           mc.player
                              .networkHandler
                              .sendPacket(
                                 new PositionAndOnGround(
                                    mc.player.getX(), mc.player.getY() + 0.4, mc.player.getZ(), false, mc.player.horizontalCollision
                                 )
                              );
                           mc.player
                              .networkHandler
                              .sendPacket(
                                 new PositionAndOnGround(
                                    mc.player.getX(), mc.player.getY() + 0.75, mc.player.getZ(), false, mc.player.horizontalCollision
                                 )
                              );
                           mc.player
                              .networkHandler
                              .sendPacket(
                                 new PositionAndOnGround(
                                    mc.player.getX(), mc.player.getY() + 1.01, mc.player.getZ(), false, mc.player.horizontalCollision
                                 )
                              );
                           ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                           double d = mc.player.getX();
                           double d2 = mc.player.getY();
                           String value3 = this.jumpMode.getValue();
                           networkHandler.sendPacket(
                              new PositionAndOnGround(
                                 d,
                                 d2
                                    + (
                                       Objects.equals("Packet".toUpperCase(), value3.toUpperCase()) && Objects.equals("Bypass".toUpperCase(), this.burrow.getValue().toUpperCase())
                                          ? 0.99999992
                                          : 1.15
                                    ),
                                 mc.player.getZ(),
                                 false,
                                 mc.player.horizontalCollision
                              )
                           );
                        }

                        HotbarUtils.selectSlot(this.switchMode.getValue(), i, i2);
                        BlockPos pos = this.pos;
                        Hand MAIN_HAND = Hand.MAIN_HAND;
                        String value4 = this.jumpMode.getValue();
                        WorldUtils.interactBlockWithHand(
                           pos,
                           direction,
                           MAIN_HAND,
                           (!Objects.equals("Packet".toUpperCase(), value4.toUpperCase()) || !Objects.equals("Bypass".toUpperCase(), this.burrow.getValue().toUpperCase())) && this.rotate.getValue(),
                           this.crystalDestruction.getValue(),
                           this.render.getValue()
                        );
                        HotbarUtils.restoreSlot(this.switchMode.getValue(), i, i2);
                        if (Objects.equals("Packet", this.jumpMode.getValue())
                           && Objects.equals("Bypass".toUpperCase(), this.burrow.getValue().toUpperCase())) {
                           ClientPlayNetworkHandler networkHandler2 = mc.player.networkHandler;
                           PositionAndOnGround positionAndOnGround = new PositionAndOnGround(
                              mc.player.getX(),
                              mc.player.getY() + 1.15,
                              mc.player.getZ(),
                              mc.player.isOnGround(),
                              mc.player.horizontalCollision
                           );
                           networkHandler2.sendPacket(positionAndOnGround);
                           ClientPlayNetworkHandler networkHandler3 = mc.player.networkHandler;
                           Full full = new Full(
                              mc.player.getX(),
                              mc.player.getY(),
                              mc.player.getZ(),
                              mc.player.getYaw(),
                              mc.player.getPitch(),
                              mc.player.isOnGround(),
                              mc.player.horizontalCollision
                           );
                           networkHandler3.sendPacket(full);
                           mc.player.setPos(mc.player.getX(), mc.player.getY(), mc.player.getZ());
                        }

                        this.setEnabled(false);
                        this.jumped = false;
                        this.placed = false;
                     }
                  }
               }
            } else {
               GGBoyClient.chatManager
                  .addTaggedMessage("You are currently not holding any " + (this.obsidianOnly.getValue() ? "valid " : "") + "blocks.", this.getName());
               this.setEnabled(false);
            }
         }
      }
   }

   @Override
   public void onEnable() {
      if (mc.player == null || mc.world == null) {
         this.setEnabled(false);
      } else if (!mc.player.isOnGround()) {
         GGBoyClient.chatManager.addTaggedMessage("You are currently in the air.", this.getName());
         this.setEnabled(false);
      } else {
         this.pos = MovementPrediction.getFeetBlockPos(mc.player);
      }
   }

   public SelfFill() {
      super("SelfFill", "Automatically places a block in the spot that you were previously in.", ModuleCategory.COMBAT);
   }
}
