package me.ggboy.modules.movement;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.ElytraFlyEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerMoveEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.PlayerTravelEvent;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.mixins.accessors.LivingEntityAccessor;
import me.ggboy.mixins.accessors.PlayerMoveC2SPacketAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.ElytraFlyMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.player.ArmorSlot;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.MovementUtils;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public class ElytraFly extends Module {
   public ModeSetting mode;
   public NumberSetting elyPitch;
   public BooleanSetting lockYaw;
   public NumberSetting elyYaw;
   public BooleanSetting setPose;
   public BooleanSetting autoWalk;
   public BooleanSetting autoReplish;
   public NumberSetting elyDamage;
   public NumberSetting horizontal;
   public NumberSetting vertical;
   public BooleanSetting moveVertically;
   public BooleanSetting infiniteDurability;
   public BooleanSetting stopOnGround;
   public ModeSetting nCPStrict;
   private float targetPitch;
   public boolean glidingActive;
   public float savedBouncePitch;
   public float savedYaw;
   public float savedPitch;
   public float savedBounceYaw;
   public boolean restorePitchPending;

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent event) {
      if (mc.player != null && mc.world != null) {
         if (Objects.equals("Packet".toUpperCase(), this.mode.getValue().toUpperCase())) {
            mc.player.getAbilities().flying = false;
            PlayerAbilities abilities = mc.player.getAbilities();
            float f = 0.05F;
            abilities.setFlySpeed(f);
            if ((
                  !mc.world
                        .getBlockCollisions(mc.player, mc.player.getBoundingBox().expand(-0.25, 0.0, -0.25).offset(0.0, -0.3, 0.0))
                        .iterator()
                        .hasNext()
                     || !this.stopOnGround.getValue()
               )
               && mc.player.getInventory().getStack(38).getItem() == Items.ELYTRA) {
               mc.player.getAbilities().flying = true;
               mc.player.getAbilities().setFlySpeed(this.horizontal.getValue().floatValue() / 15.0F);
               event.setCancelled(true);
               if (Math.abs(event.getX()) < 0.05) {
                  event.setX(0.0);
               }

               if (Math.abs(event.getZ()) < 0.05) {
                  event.setZ(0.0);
               }

               event.setY(
                  this.moveVertically.getValue()
                     ? (
                        mc.options.jumpKey.isPressed()
                           ? this.vertical.getValue().doubleValue()
                           : (mc.options.sneakKey.isPressed() ? -this.vertical.getValue().doubleValue() : 0.0)
                     )
                     : 0.0
               );
               String toLowerCase = this.nCPStrict.getValue().toLowerCase();
               switch (toLowerCase) {
                  case "motion":
                        event.setY(-4.0003556E-12F);
                     
                     break;
                  case "new":
                        event.setY(-1.0000889E-12F);
                     
                     break;
                  case "old":
                        event.setY(2.0E-4 - (mc.player.age % 2 == 0 ? 0.0 : 1.0E-6) + MathUtils.randomBetween(9.0E-7, 0.0));
                     
               }

               if (mc.player.horizontalCollision
                  && (
                     Objects.equals("New".toUpperCase(), this.nCPStrict.getValue().toUpperCase())
                        || Objects.equals("Motion".toUpperCase(), this.nCPStrict.getValue().toUpperCase())
                  )
                  && mc.player.age % 2 == 0) {
                  event.setY(-0.07840000152587923);
               }

               if ((this.infiniteDurability.getValue() || Objects.equals("Motion".toUpperCase(), this.nCPStrict.getValue().toUpperCase()))
                  && !MovementUtils.isMoving()
                  && Math.abs(event.getX()) < 0.121) {
                  float f2 = (float)Math.toRadians(4.5 * (mc.player.age % 80));
                  double d = Math.sin(f2) * 0.12;
                  event.setX(d);
                  event.setZ(Math.cos(f2) * 0.12);
               }
            }
         }
      }
   }

   @EventHandler
   public void onElytraFly(ElytraFlyEvent event) {
      if (mc.player != null && mc.world != null) {
         String value = this.mode.getValue();
         if (Objects.equals("Packet".toUpperCase(), value.toUpperCase())) {
            ClientWorld world = mc.world;
            ClientPlayerEntity player = mc.player;
            Box box = mc.player.getBoundingBox().expand(-0.25, 0.0, -0.25).offset(0.0, -0.3, 0.0);
            ClientPlayerEntity player2 = player;
            if ((!world.getBlockCollisions(player2, box).iterator().hasNext() || !this.stopOnGround.getValue())
               && mc.player.getInventory().getStack(38).getItem() == Items.ELYTRA) {
               if (this.infiniteDurability.getValue() || !mc.player.isGliding()) {
                  mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
               }

               if (mc.player.age % 3 != 0 && Objects.equals("Motion".toUpperCase(), this.nCPStrict.getValue().toUpperCase())) {
                  event.setCancelled(true);
               }
            }
         }
      }
   }

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (event.getSetting() == this.mode
         && this.mode.getValue().equals(ElytraFlyMode.Bounce.name())
         && ((Sprint)GGBoyClient.moduleManager.getModule(Sprint.class)).isEnabled()) {
         this.glidingActive = true;
         ((Sprint)GGBoyClient.moduleManager.getModule(Sprint.class)).setEnabled(false);
      }
   }

   public int findElytraSlot() {
      int i = -1;
      int i2 = 0;
      ItemStack stack = mc.player.getInventory().getStack(i2);
      Item item = stack.getItem();
      if (item == Items.ELYTRA) {
         i = i2;
         int i3 = stack.getDamage();
         stack = mc.player.getInventory().getStack(++i2);
         item = stack.getItem();
         if (item == Items.ELYTRA && i3 < stack.getDamage()) {
            i = i2;
            i3 = stack.getDamage();
         }

         do {
            if (++i2 >= 36) {
               return i;
            }

            stack = mc.player.getInventory().getStack(i2);
            item = stack.getItem();
         } while (item != Items.ELYTRA || i3 >= stack.getDamage());
      } else {
         do {
            if (++i2 >= 36) {
               return i;
            }

            stack = mc.player.getInventory().getStack(i2);
            item = stack.getItem();
         } while (item != Items.ELYTRA);

         i = i2;
         int i4 = stack.getDamage();
         if (++i2 >= 36) {
            return i;
         }

         while (true) {
            stack = mc.player.getInventory().getStack(i2);
            item = stack.getItem();
            if (item == Items.ELYTRA) {
               if (i == -1) {
                  i = i2;
                  i4 = stack.getDamage();
               } else if (i4 < stack.getDamage()) {
                  break;
               }
            }

            if (++i2 >= 36) {
               return i;
            }
         }
      }

      outerLoop:
      while (true) {
         i = i2;
         int i5 = stack.getDamage();

         while (++i2 < 36) {
            stack = mc.player.getInventory().getStack(i2);
            item = stack.getItem();
            if (item == Items.ELYTRA) {
               if (i == -1) {
                  i = i2;
                  i5 = stack.getDamage();
               } else if (i5 < stack.getDamage()) {
                  continue outerLoop;
               }
            }
         }

         return i;
      }
   }

   @EventHandler
   public void onPlayerTravel(PlayerTravelEvent event) {
      if (mc.player != null && mc.world != null && mc.player.isGliding()) {
         if (this.mode.getValue().equals(ElytraFlyMode.Bounce.name()) && this.savedBouncePitch != -999.0F) {
            mc.player.setPitch(this.savedBouncePitch);
            this.savedBouncePitch = -999.0F;
         }
      }
   }

   @Override
   public void onEnable() {
      this.restorePitchPending = false;
      this.glidingActive = false;
      Class<Sprint> classValue = Sprint.class;
      if (((Sprint)GGBoyClient.moduleManager.getModule(classValue)).isEnabled() && this.mode.getValue().equals(ElytraFlyMode.Bounce.name())) {
         ((Sprint)GGBoyClient.moduleManager.getModule(Sprint.class)).setEnabled(false);
         this.glidingActive = true;
      }

      if (this.isInWorld() && mc.player.getInventory().getArmorStack(2).getItem() != Items.ELYTRA) {
         int i = this.findElytraSlot();
         if (i == -1) {
            this.setEnabled(false);
            this.sendInfoMessage("没有找到鞘翅");
            return;
         }

         if (this.autoReplish.getValue()
            && mc.player.getInventory().getStack(i).getMaxDamage() - mc.player.getInventory().getStack(i).getDamage()
               <= this.elyDamage.getValue().intValue()) {
            this.setEnabled(false);
            this.sendInfoMessage("鞘翅耐久度过低！");
         } else {
            HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, true);
         }
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.mode.getValue().equals(ElytraFlyMode.Bounce.name())) {
            if (this.restorePitchPending) {
               if (this.savedPitch != -999.0F) {
                  mc.player.setPitch(this.savedPitch);
                  this.savedPitch = -999.0F;
               }

               if (this.savedBounceYaw != -999.0F) {
                  mc.player.setYaw(this.savedBounceYaw);
                  this.savedYaw = -999.0F;
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         mc.options.jumpKey.setPressed(false);
         mc.options.forwardKey.setPressed(false);
         mc.player.getAbilities().flying = false;
         mc.player.getAbilities().setFlySpeed(0.05F);
         this.restorePitchPending = false;
         if (this.glidingActive) {
            ((Sprint)GGBoyClient.moduleManager.getModule(Sprint.class)).setEnabled(true);
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.mode.getValue().equals(ElytraFlyMode.Bounce.name()) && mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA) {
            if (this.autoReplish.getValue()
               && mc.player.getInventory().getArmorStack(2).getMaxDamage() - mc.player.getInventory().getArmorStack(2).getDamage()
                  <= this.elyDamage.getValue().intValue()) {
               int i = this.findElytraSlot();
               if (i != -1
                  && mc.player.getInventory().getStack(i).getMaxDamage() - mc.player.getInventory().getStack(i).getDamage()
                     > this.elyDamage.getValue().intValue()) {
                  HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, true);
               }
            }

            this.savedBounceYaw = mc.player.getYaw();
            if (this.lockYaw.getValue()) {
               mc.player.setYaw(this.elyYaw.getValue().floatValue());
            }

            this.savedPitch = mc.player.getPitch();
            mc.player.setPitch(this.elyPitch.getValue().floatValue());
            if (mc.player.isGliding()) {
               this.restorePitchPending = true;
            }

            if (!this.restorePitchPending) {
               if (mc.player.isOnGround()) {
                  mc.player.setPose(EntityPose.STANDING);
                  mc.player.jump();
                  mc.player.setPose(EntityPose.STANDING);
               }

               if (mc.player.fallDistance > 0.0F) {
                  mc.player.jump();
                  mc.player.setPose(EntityPose.STANDING);
                  mc.player.startGliding();
                  mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                  mc.player.setPose(EntityPose.STANDING);
               }
            } else {
               if (this.autoWalk.getValue()) {
                  mc.options.forwardKey.setPressed(true);
               }

               mc.options.jumpKey.setPressed(true);
               if (this.setPose.getValue()) {
                  mc.player.setPose(EntityPose.STANDING);
               }

               if (hasEquippedElytra(mc.player) && !mc.player.isSprinting()) {
                  mc.player.setSprinting(true);
               }
            }
         }
      }
   }

   public static boolean tryStartGliding(ClientPlayerEntity player) {
      if (hasEquippedElytra(player) && canStartGliding(player)) {
         mc.player.startGliding();
         ClientPlayNetworkHandler networkHandler = player.networkHandler;
         ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(player, Mode.START_FALL_FLYING);
         networkHandler.sendPacket(clientCommandC2SPacket);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public String getSuffix() {
      return this.mode.getValue();
   }

   private static boolean canStartGliding(Object obj) {
      if (!((ClientPlayerEntity)obj).isTouchingWater()) {
         ClientPlayerEntity player = (ClientPlayerEntity)obj;
         RegistryEntry LEVITATION = StatusEffects.LEVITATION;
         if (!player.hasStatusEffect(LEVITATION)) {
            ItemStack stack = ((ClientPlayerEntity)obj).getEquippedStack(EquipmentSlot.CHEST);
            if (stack.isOf(Items.ELYTRA)) {
               ((ClientPlayerEntity)obj).startGliding();
               return true;
            }

            return false;
         }
      }

      return false;
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (this.isInWorld()) {
         ;
      }
   }

   @EventHandler
   public void onElytraGlideTravel(PlayerTravelEvent event) {
      if (mc.player != null && mc.world != null && mc.player.isGliding()) {
         if (Objects.equals("Control".toUpperCase(), this.mode.getValue().toUpperCase())) {
            event.setCancelled(true);
            if (mc.player.input.movementForward == 0.0F && mc.player.input.movementSideways == 0.0F) {
               mc.player.setVelocity(new Vec3d(0.0, mc.player.getVelocity().getY(), 0.0));
            } else {
               this.targetPitch = 12.0F;
               double d = Math.cos(Math.toRadians(mc.player.getYaw() + 90.0F));
               double d2 = Math.sin(Math.toRadians(mc.player.getYaw() + 90.0F));
               mc.player
                  .setVelocity(
                     new Vec3d(
                        mc.player.input.movementForward * this.horizontal.getValue().doubleValue() * d
                           + mc.player.input.movementSideways * this.horizontal.getValue().doubleValue() * d2,
                        mc.player.getVelocity().getY(),
                        mc.player.input.movementForward * this.horizontal.getValue().doubleValue() * d2
                           - mc.player.input.movementSideways * this.horizontal.getValue().doubleValue() * d
                     )
                  );
            }

            mc.player.setVelocity(new Vec3d(mc.player.getVelocity().getX(), 0.0, mc.player.getVelocity().getZ()));
            if (this.moveVertically.getValue()) {
               if (mc.options.jumpKey.isPressed()) {
                  mc.player
                     .setVelocity(
                        new Vec3d(mc.player.getVelocity().getX(), this.vertical.getValue().doubleValue(), mc.player.getVelocity().getZ())
                     );
                  this.targetPitch = -51.0F;
               } else if (mc.options.sneakKey.isPressed()) {
                  mc.player
                     .setVelocity(
                        new Vec3d(mc.player.getVelocity().getX(), -this.vertical.getValue().doubleValue(), mc.player.getVelocity().getZ())
                     );
                  this.targetPitch = 0.0F;
               }
            }
         }

         if (this.mode.getValue().equals(ElytraFlyMode.Bounce.name())) {
            this.savedBouncePitch = mc.player.getPitch();
            ClientPlayerEntity player = mc.player;
            float f = this.elyPitch.getValue().floatValue();
            player.setPitch(f);
         }
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (mc.player != null && mc.world != null) {
         if (Objects.equals("Packet".toUpperCase(), this.mode.getValue().toUpperCase())
            && event.getPacket() instanceof EntityTrackerUpdateS2CPacket arg
            && arg.id() == mc.player.getId()) {
            List trackedValues = arg.trackedValues();
            if (trackedValues.isEmpty()) {
               return;
            }

            for (SerializedEntry serializedEntry : (Iterable<SerializedEntry>) (trackedValues)) {
               if (!serializedEntry.value().toString().equals("FALL_FLYING")) {
                  if (serializedEntry.id() != 0) {
                     continue;
                  }

                  if (!Objects.equals("-120", serializedEntry.value().toString())) {
                     String s = serializedEntry.value().toString();
                     if (!Objects.equals("-128", s)) {
                        s = serializedEntry.value().toString();
                        if (!Objects.equals("-126", s)) {
                           continue;
                        }
                     }
                  }
               }

               event.setCancelled(true);
            }
         }

         if (Objects.equals("Control".toUpperCase(), this.mode.getValue().toUpperCase())
            && event.getPacket() instanceof PlayerMoveC2SPacket arg2
            && arg2.changesLook()
            && mc.player.isGliding()) {
            if (Objects.equals("Control".toUpperCase(), this.mode.getValue().toUpperCase())) {
               if (mc.options.leftKey.isPressed()) {
                  ((PlayerMoveC2SPacketAccessor)arg2).setYaw(arg2.getYaw(0.0F) - 90.0F);
               }

               if (mc.options.rightKey.isPressed()) {
                  ((PlayerMoveC2SPacketAccessor)arg2).setYaw(arg2.getYaw(0.0F) + 90.0F);
               }
            }

            ((PlayerMoveC2SPacketAccessor)arg2).setPitch(this.targetPitch);
         }

         if (Objects.equals(ElytraFlyMode.Bounce.name(), this.mode.getValue())
            && mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA
            && event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            mc.player.stopGliding();
            this.restorePitchPending = false;
         }
      }
   }

   public static boolean hasEquippedElytra(ClientPlayerEntity player) {
      ItemStack stack = player.getEquippedStack(EquipmentSlot.CHEST);
      if (!player.getAbilities().flying && !player.hasVehicle() && !player.isClimbing()) {
         Item ELYTRA = Items.ELYTRA;
         if (stack.isOf(ELYTRA)) {
            return true;
         }
      }

      return false;
   }

   public ElytraFly() {
      super("ElytraFly", "Allows you to fly using an elytra without fireworks.", ModuleCategory.MOVEMENT);
      String s = ElytraFlyMode.Packet.name();
      Stream stream = Arrays.stream(ElytraFlyMode.values());
      Function function = refArg -> ((Enum) refArg).name();
      this.mode = new ModeSetting("Mode", "The mode that will be used for elytra flying.", s, (String[])stream.map(function).toArray(String[]::new));
      this.elyPitch = new NumberSetting("ElyPitch", "The pitch of the elytra.", new ModeVisibility(this.mode, ElytraFlyMode.Bounce.name()), 0.0F, 0.0F, 90.0F);
      this.lockYaw = new BooleanSetting("LockYaw", "Locks the yaw of the elytra.", new ModeVisibility(this.mode, ElytraFlyMode.Bounce.name()), true);
      this.elyYaw = new NumberSetting("ElyYaw", "The yaw of the elytra.", new BooleanVisibility(this.lockYaw, true), 0.0F, 0.0F, 360.0F);
      this.setPose = new BooleanSetting("SetPose", "", new ModeVisibility(this.mode, ElytraFlyMode.Bounce.name()), true);
      this.autoWalk = new BooleanSetting("AutoWalk", ".", new ModeVisibility(this.mode, ElytraFlyMode.Bounce.name()), true);
      this.autoReplish = new BooleanSetting("AutoReplish", "自动切换鞘翅.", new ModeVisibility(this.mode, ElytraFlyMode.Bounce.name()), true);
      this.elyDamage = new NumberSetting("ElyDamage", "鞘翅耐久度低于着这个值进行切换", new BooleanVisibility(this.autoReplish, true), 10, 0, 100);
      this.horizontal = new NumberSetting(
         "Horizontal", "The speed at which you will be flying horizontally.", new ModeVisibility(this.mode, "Packet", "Control"), 2.0F, 0.0F, 10.0F
      );
      this.vertical = new NumberSetting(
         "Vertical", "The speed at which you will be flying vertically.", new ModeVisibility(this.mode, "Packet", "Control"), 1.0F, 0.0F, 10.0F
      );
      this.moveVertically = new BooleanSetting(
         "MoveVertically", "Whether or not to allow for vertical movement.", new ModeVisibility(this.mode, "Packet", "Control"), true
      );
      this.infiniteDurability = new BooleanSetting(
         "InfiniteDurability", "Prevents your elytra from having any durability used up.", new ModeVisibility(this.mode, "Packet"), false
      );
      this.stopOnGround = new BooleanSetting("StopOnGround", "Stops flying when you hit the ground.", new ModeVisibility(this.mode, "Packet"), true);
      this.nCPStrict = new ModeSetting(
         "NCPStrict",
         "Makes use of special bypasses for the NoCheatPlus anticheat.",
         new ModeVisibility(this.mode, "Packet", "Control"),
         "None",
         new String[]{"None", "Old", "New", "Motion"}
      );
      this.glidingActive = false;
      this.savedBouncePitch = -999.0F;
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
      this.savedBounceYaw = -999.0F;
      this.restorePitchPending = false;
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.restorePitchPending) {
         if (this.mode.getValue().equals(ElytraFlyMode.Bounce.name())) {
            ((LivingEntityAccessor)mc.player).setLastJumpCooldown(0);
         }
      }
   }
}
