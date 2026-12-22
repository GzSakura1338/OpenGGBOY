package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.mixins.accessors.PlayerMoveC2SPacketAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.CriticalsMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.Phase;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.CobwebBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class Criticals extends Module {
   public final ModeSetting mode;
   public final BooleanSetting onlyGround;
   private final BooleanSetting setNoGround;
   private final BooleanSetting blockCheck;
   private final BooleanSetting autoJump;
   private final BooleanSetting mini;
   private final NumberSetting motionY;
   private final BooleanSetting autoDisable;
   private final BooleanSetting crawlingDisable;
   private final BooleanSetting flight;
   private final BooleanSetting grimV3;
   public boolean airborne;

   public BlockPos getPlayerBasePos() {
      return mc.player.getPose() == EntityPose.SWIMMING ? mc.player.getBlockPos().up() : mc.player.getBlockPos().up().up();
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
         if (this.grimV3.getValue() && this.isInWorld() && mc.world.getBlockState(this.getPlayerBasePos()).getBlock().asItem() == Items.AIR) {
            if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).packetMineTask != null
               || ((ShulkerSupply)GGBoyClient.moduleManager.getModule(ShulkerSupply.class)).isEnabled()) {
               return;
            }

            if (((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).isEnabled()) {
               Class<AntiSupply> classValue = AntiSupply.class;
               if (((AntiSupply)GGBoyClient.moduleManager.getModule(classValue)).pos != null) {
                  return;
               }
            }

            if (((ShulkerSupply)GGBoyClient.moduleManager.getModule(ShulkerSupply.class)).isEnabled()) {
               return;
            }

            if (((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).isEnabled()
               && ((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).pos != null) {
               return;
            }

            if (((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
               && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).pos2 != null) {
               return;
            }
         }

         String value = this.mode.getValue();
         if (Objects.equals(CriticalsMode.Ground.name(), value)) {
            if (this.crawlingDisable.getValue() && mc.player.isCrawling()) {
               this.setEnabled(false);
            } else if (PlayerUtils.isMoving() && this.autoDisable.getValue()) {
               this.setEnabled(false);
            } else if (this.flight.getValue() && mc.player.fallDistance > 0.0F) {
               PlayerUtils.setMotionY(0.0);
               PlayerUtils.setMotionXZ(0.0, 0.0);
               this.airborne = false;
            } else if (this.blockCheck.getValue() && !PlacementUtils.hasBlockCollision(mc.player, new Box(getPlayerBlockPos(true).up(2)))) {
               this.airborne = true;
            } else if (mc.player.isOnGround() && this.autoJump.getValue() && (this.flight.getValue() || this.airborne)) {
               this.performCritJump();
               this.airborne = false;
            }
         }
      }
   }

   public static Entity getTargetEntity(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return mc.world == null ? null : mc.world.getEntityById(playerInteractEntityC2SPacket.entityId);
   }

   public static InteractType getInteractType(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return playerInteractEntityC2SPacket.type.getType();
   }

   @Override
   public void onEnable() {
      if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
         if (this.grimV3.getValue() && this.isInWorld()) {
            ClientWorld world = mc.world;
            BlockPos playerBasePos = this.getPlayerBasePos();
            if (world.getBlockState(playerBasePos).getBlock().asItem() == Items.AIR) {
               if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).packetMineTask != null
                  || ((ShulkerSupply)GGBoyClient.moduleManager.getModule(ShulkerSupply.class)).isEnabled()
                  || ((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).isEnabled()
                     && ((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).pos != null) {
                  return;
               }

               if (((ShulkerSupply)GGBoyClient.moduleManager.getModule(ShulkerSupply.class)).isEnabled()) {
                  return;
               }

               if (((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).isEnabled()
                  && ((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).pos != null) {
                  return;
               }

               if (((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
                  && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).pos2 != null) {
                  return;
               }
            }
         }

         this.airborne = true;
         if (this.mode.getValue().equals(CriticalsMode.Ground.name())) {
            if (!this.isInWorld()) {
               if (this.autoDisable.getValue()) {
                  this.setEnabled(false);
               }
            } else if ((PlayerUtils.isMoving() || this.getIntersectingCobwebs().size() > 0) && this.autoDisable.getValue()) {
               this.setEnabled(false);
            } else if (this.crawlingDisable.getValue() && mc.player.isCrawling()) {
               this.setEnabled(false);
            } else if (mc.player.isOnGround()
               && this.autoJump.getValue()
               && (!this.blockCheck.getValue() || PlacementUtils.hasBlockCollision(mc.player, new Box(getPlayerBlockPos(true).up(2))))) {
               this.performCritJump();
            }
         }
      }
   }

   public Criticals() {
      super("Criticals", "Makes every one of your hits a critical.", ModuleCategory.COMBAT);
      String s = CriticalsMode.Ground.name();
      Stream stream = Arrays.stream(CriticalsMode.values());
      Function function = refArg -> ((Enum) refArg).name();
      this.mode = new ModeSetting("Mode", "模式", s, (String[])stream.map(function).toArray(String[]::new));
      this.onlyGround = new BooleanSetting(
         "OnlyGround",
         "",
         new ModeVisibility(this.mode, (String[])Arrays.stream(CriticalsMode.values()).filter(arg -> arg != CriticalsMode.Ground).map(Enum::name).toArray(String[]::new)),
         true
      );
      this.setNoGround = new BooleanSetting("SetNoGround", "", new ModeVisibility(this.mode, CriticalsMode.Ground.name()), false);
      this.blockCheck = new BooleanSetting("BlockCheck", "", new ModeVisibility(this.mode, CriticalsMode.Ground.name()), true);
      this.autoJump = new BooleanSetting("AutoJump", "", new ModeVisibility(this.mode, CriticalsMode.Ground.name()), true);
      this.mini = new BooleanSetting("Mini", "", new BooleanVisibility(this.autoJump, true), true);
      this.motionY = new NumberSetting("MotionY", "", new BooleanVisibility(this.mini, true), 0.05F, 0.0F, 1.0F);
      this.autoDisable = new BooleanSetting("AutoDisable", "", new ModeVisibility(this.mode, CriticalsMode.Ground.name()), true);
      this.crawlingDisable = new BooleanSetting("CrawlingDisable", "", new ModeVisibility(this.mode, CriticalsMode.Ground.name()), true);
      this.flight = new BooleanSetting("Flight", "", new ModeVisibility(this.mode, CriticalsMode.Ground.name()), false);
      this.grimV3 = new BooleanSetting("GrimV3", "", new ModeVisibility(this.mode, CriticalsMode.Ground.name()), false);
      this.airborne = false;
      this.setDescription("刀爆");
   }

   public List getIntersectingCobwebs() {
      ArrayList list = new ArrayList();

      for (int i = 2; i > -2; i--) {
         for (int j = 2; j > -2; j--) {
            for (int k = 2; k > -2; k--) {
               BlockPos pos = mc.player.getBlockPos().add(i, j, k);
               if (mc.world.getBlockState(pos).getBlock() instanceof CobwebBlock && mc.player.getBoundingBox().intersects(new Box(pos))) {
                  list.add(pos);
               }
            }
         }
      }

      return list;
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (!event.isCancelled()) {
         if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            if (this.grimV3.getValue() && this.isInWorld() && mc.world.getBlockState(this.getPlayerBasePos()).getBlock().asItem() == Items.AIR) {
               if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).packetMineTask != null
                  || ((ShulkerSupply)GGBoyClient.moduleManager.getModule(ShulkerSupply.class)).isEnabled()
                  || ((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).isEnabled()
                     && ((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).pos != null) {
                  return;
               }

               if (((ShulkerSupply)GGBoyClient.moduleManager.getModule(ShulkerSupply.class)).isEnabled()) {
                  return;
               }

               Class<AntiSupply> classValue = AntiSupply.class;
               if (((AntiSupply)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()
                  && ((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).pos != null) {
                  return;
               }

               if (((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
                  && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).pos2 != null) {
                  return;
               }
            }

            if (this.mode.getValue().equals(CriticalsMode.Ground.name())) {
               if (!((Phase)GGBoyClient.moduleManager.getModule(Phase.class)).isEnabled()) {
                  if (this.setNoGround.getValue()) {
                     if (event.getPacket() instanceof PlayerMoveC2SPacket) {
                        ((PlayerMoveC2SPacketAccessor)event.getPacket()).setOnGround(false);
                     }
                  }
               }
            } else {
               Entity entity;
               if (event.getPacket() instanceof PlayerInteractEntityC2SPacket arg
                  && arg.type.getType() == InteractType.ATTACK
                  && !((entity = getTargetEntity(arg)) instanceof EndCrystalEntity)
                  && (!this.onlyGround.getValue() || mc.player.isOnGround() || mc.player.getAbilities().flying)
                  && !mc.player.isInLava()
                  && !mc.player.isTouchingWater()
                  && entity != null) {
                  this.sendCriticalPackets(entity);
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.mode.getValue().equals(CriticalsMode.Ground.name()) && this.autoDisable.getValue()) {
         this.setEnabled(false);
      }
   }

   public void performCritJump() {
      if (this.mini.getValue()) {
         PlayerUtils.setMotionY(this.motionY.getValue().doubleValue());
      } else {
         mc.player.jump();
      }
   }

   public void sendCriticalPackets(Entity entity) {
      String value = this.mode.getValue();
      switch (value) {
         case "OldNCP":
               mc.player.addCritParticles(entity);
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 1.058293536E-5, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 9.16580235E-6, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               PositionAndOnGround positionAndOnGround = new PositionAndOnGround(
                  mc.player.getX(), mc.player.getY() + 1.0371854E-7, mc.player.getZ(), false, mc.player.horizontalCollision
               );
               mc.getNetworkHandler().sendPacket(positionAndOnGround);
            
            break;
         case "Packet":
               mc.player.addCritParticles(entity);
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 5.0E-4, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               PositionAndOnGround positionAndOnGround2 = new PositionAndOnGround(
                  mc.player.getX(), mc.player.getY() + 1.0E-4, mc.player.getZ(), false, mc.player.horizontalCollision
               );
               mc.getNetworkHandler().sendPacket(positionAndOnGround2);
            
            break;
         case "Strict":
               mc.player.addCritParticles(entity);
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 0.062600301692775, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 0.07260029960661, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               PositionAndOnGround positionAndOnGround3 = new PositionAndOnGround(
                  mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, mc.player.horizontalCollision
               );
               mc.getNetworkHandler().sendPacket(positionAndOnGround3);
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, mc.player.horizontalCollision)
                  );
            
            break;
         case "NCP":
               mc.player.addCritParticles(entity);
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 0.0625, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, mc.player.horizontalCollision)
                  );
            
            break;
         case "BBTT":
            if (!PlayerUtils.isMoving() && PlayerUtils.isStationary()) {
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), true, mc.player.horizontalCollision)
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 0.0625, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 0.045, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               break;
            }

            return;
         case "Hypixel2K22":
               mc.player.addCritParticles(entity);
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 0.0045, mc.player.getZ(), true, mc.player.horizontalCollision
                     )
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 1.52121E-4, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 0.3, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 0.025, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
            
            break;
         case "UpdatedNCP":
               mc.player.addCritParticles(entity);
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + 2.71875E-7, mc.player.getZ(), false, mc.player.horizontalCollision
                     )
                  );
               mc.getNetworkHandler()
                  .sendPacket(
                     new PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, mc.player.horizontalCollision)
                  );
            
      }
   }

   @Override
   public String getSuffix() {
      return this.mode.getValue();
   }
}
