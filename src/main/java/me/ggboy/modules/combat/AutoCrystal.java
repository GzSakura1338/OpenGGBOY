package me.ggboy.modules.combat;

import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Field;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientRenderEvent;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.events.impl.GameJoinEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.PlayerTickablesEvent;
import me.ggboy.events.impl.SpeedMineBreakEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.player.SpeedMine;
import me.ggboy.modules.player.ThrowXP;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.math.RateCounter;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.MovementPrediction;
import me.ggboy.utils.player.RotationCalculator;
import me.ggboy.utils.world.CrystalPlacementCandidate;
import me.ggboy.utils.world.ExplosionDamage;
import me.ggboy.utils.world.WorldUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
public class AutoCrystal extends Module {
   public GroupSetting attack = new GroupSetting("Attack", "The category for settings related to attacking crystals.");
   public BooleanSetting attack2 = new BooleanSetting("Attack", "Enabled", "Automatically attacks crystals that are deemed safe.", new GroupExpandedVisibility(this.attack), true);
   public NumberSetting attackSpeed = new NumberSetting(
      "AttackSpeed", "Speed", "The speed at which crystals will be attacked.", new GroupExpandedVisibility(this.attack), 20.0F, 0.1F, 20.0F
   );
   public NumberSetting attackRange = new NumberSetting(
      "AttackRange", "Range", "The maximum distance at which crystals will be attacked.", new GroupExpandedVisibility(this.attack), 4.5, 0.0, 8.0
   );
   public NumberSetting attackWallsRange = new NumberSetting(
      "AttackWallsRange", "WallsRange", "The maximum distance at which crystals will be attacked through walls.", new GroupExpandedVisibility(this.attack), 4.5, 0.0, 8.0
   );
   public ModeSetting antiWeakness = new ModeSetting(
      "AntiWeakness", "Allows you to attack crystals when weaknessed.", new GroupExpandedVisibility(this.attack), "None", new String[]{"None", "Normal", "Silent"}
   );
   public BooleanSetting instant = new BooleanSetting("Instant", "Instantly attacks crystals once they spawn.", new GroupExpandedVisibility(this.attack), true);
   public BooleanSetting inhibit = new BooleanSetting(
      "Inhibit", "Prevents excessive attacks on crystals by blacklisting crystals when attacking them.", new GroupExpandedVisibility(this.attack), true
   );
   public GroupSetting place = new GroupSetting("Place", "The category for settings related to placing crystals.");
   public BooleanSetting place2 = new BooleanSetting(
      "Place", "Enabled", "Automatically places crystals on positions that are deemed safe and lethal enough.", new GroupExpandedVisibility(this.place), true
   );
   public NumberSetting placeSpeed = new NumberSetting(
      "PlaceSpeed", "Speed", "The speed at which crystals will be placed.", new GroupExpandedVisibility(this.place), 20.0F, 0.1F, 20.0F
   );
   public NumberSetting placeRange = new NumberSetting(
      "PlaceRange", "Range", "The maximum distance at which positions will be placed on.", new GroupExpandedVisibility(this.place), 4.5, 0.0, 8.0
   );
   public NumberSetting placeWallsRange = new NumberSetting(
      "PlaceWallsRange", "WallsRange", "The maximum distance at which positions will be placed on through walls.", new GroupExpandedVisibility(this.place), 4.5, 0.0, 8.0
   );
   public ModeSetting placements = new ModeSetting(
      "Placements",
      "The version of the game that will be used for crystal placement calculations.",
      new GroupExpandedVisibility(this.place),
      "Native",
      new String[]{"Native", "Protocol"}
   );
   public BooleanSetting blockDestruction = new BooleanSetting(
      "BlockDestruction", "Places crystals on top of mined blocks in order to damage opponents.", new GroupExpandedVisibility(this.place), true
   );
   public ModeSetting switchMode = new ModeSetting(
      "Switch",
      "Automatically switches to a crystal if you aren't currently holding one.",
      new GroupExpandedVisibility(this.place),
      "None",
      new String[]{"None", "Normal", "Silent", "AltSwap"}
   );
   public GroupSetting miscellaneous = new GroupSetting("Miscellaneous", "The category for all miscellaneous settings.");
   public ModeSetting sequential = new ModeSetting(
      "Sequential",
      "The sequence that the module's processes will be run in.",
      new GroupExpandedVisibility(this.miscellaneous),
      "Strong",
      new String[]{"None", "Strict", "Strong"}
   );
   public ModeSetting rotate = new ModeSetting(
      "Rotate",
      "Automatically rotates to the crystal whenever attacking or placing.",
      new GroupExpandedVisibility(this.miscellaneous),
      "Normal",
      new String[]{"None", "Normal", "Packet"}
   );
   public ModeSetting swing = new ModeSetting(
      "Swing",
      "The hand that will be used for swinging.",
      new GroupExpandedVisibility(this.miscellaneous),
      "Default",
      new String[]{"Default", "None", "Packet", "Mainhand", "Offhand", "Both"}
   );
   public BooleanSetting yawStep = new BooleanSetting("YawStep", "Performs your rotations over multiple ticks.", new GroupExpandedVisibility(this.miscellaneous), false);
   public NumberSetting yawStepThreshold = new NumberSetting(
      "YawStepThreshold", "Threshold", "The threshold in order for yaw to be modified.", new BooleanVisibility(this.yawStep, true), 75, 1, 180
   );
   public BooleanSetting raytrace = new BooleanSetting("Raytrace", "Avoids attacking or placing any crystals through walls.", new GroupExpandedVisibility(this.miscellaneous), false);
   public NumberSetting extrapolation = new NumberSetting(
      "Extrapolation", "Extrapolates the target's position to calculate positions ahead of time.", new GroupExpandedVisibility(this.miscellaneous), 0, 0, 20
   );
   public NumberSetting enemyRange = new NumberSetting(
      "EnemyRange", "The maximum distance at which enemies can be at.", new GroupExpandedVisibility(this.miscellaneous), 10.0, 0.0, 24.0
   );
   public BooleanSetting chestBreak = new BooleanSetting(
      "ChestBreak", "Prevents other players from getting obsidian from ender chests by destroying the dropped items.", new GroupExpandedVisibility(this.miscellaneous), false
   );
   public BooleanSetting asynchronous = new BooleanSetting("Asynchronous", "Performs calculations on separate threads.", new GroupExpandedVisibility(this.miscellaneous), true);
   public BooleanSetting gameLoop = new BooleanSetting("GameLoop", "Runs the module on loop instead of ticks.", new GroupExpandedVisibility(this.miscellaneous), false);
   public NumberSetting loopDelay = new NumberSetting(
      "LoopDelay", "The delay that has to be waited out before running the module again.", new BooleanVisibility(this.gameLoop, true), 50, 0, 1000
   );
   public ModeSetting whileEating = new ModeSetting(
      "WhileEating",
      "Places and attacks crystal while eating or using items.",
      new GroupExpandedVisibility(this.miscellaneous),
      "Both",
      new String[]{"None", "Attack", "Place", "Both"}
   );
   public GroupSetting prediction = new GroupSetting("Prediction", "The category for settings related to attack prediction.");
   public BooleanSetting godSync = new BooleanSetting("GodSync", "Makes the attacking way faster by predicting entity IDs.", new GroupExpandedVisibility(this.prediction), false);
   public NumberSetting predictions = new NumberSetting(
      "Predictions", "The amount of predictions that will be done after placing.", new GroupExpandedVisibility(this.prediction), 10, 1, 20
   );
   public NumberSetting offset = new NumberSetting("Offset", "The amount that the last entity ID should be offset by.", new GroupExpandedVisibility(this.prediction), 0, 0, 2);
   public ModeSetting godSwing = new ModeSetting(
      "GodSwing",
      "Swing",
      "The swinging that will be done for each predicted attack.",
      new GroupExpandedVisibility(this.prediction),
      "Normal",
      new String[]{"None", "Normal", "Strict"}
   );
   public BooleanSetting fast = new BooleanSetting(
      "Fast", "Improves the speed of the prediction calculations at the cost of stability.", new GroupExpandedVisibility(this.prediction), false
   );
   public BooleanSetting antiKick = new BooleanSetting(
      "AntiKick", "Prevents you from getting kicked by attacking invalid entity IDs.", new GroupExpandedVisibility(this.prediction), false
   );
   public NumberSetting kickThreshold = new NumberSetting(
      "KickThreshold", "Threshold", "The tick threshold for the kick prevention.", new BooleanVisibility(this.antiKick, true), 5, 1, 10
   );
   public GroupSetting faceplace = new GroupSetting("Faceplace", "The category for settings relating to faceplacing.");
   public ModeSetting faceplaceMode = new ModeSetting(
      "FaceplaceMode",
      "Mode",
      "The checks that will be done in order to faceplace.",
      new GroupExpandedVisibility(this.faceplace),
      "Dynamic",
      new String[]{"None", "Dynamic", "Always"}
   );
   public ModeSetting faceplaceSpeed = new ModeSetting(
      "FaceplaceSpeed", "Speed", "The speed that players will be faceplaced at.", new GroupExpandedVisibility(this.faceplace), "Normal", new String[]{"Normal", "Custom"}
   );
   public NumberSetting faceplaceDelay = new NumberSetting(
      "FaceplaceDelay", "Delay", "The ticks that have to be waited for before faceplacing again.", new ModeVisibility(this.faceplaceSpeed, "Custom"), 11, 0, 20
   );
   public BooleanSetting healthPlace = new BooleanSetting(
      "HealthPlace", "Whether or not to faceplace when the target's health is low.", new ModeVisibility(this.faceplaceMode, "Dynamic"), true
   );
   public NumberSetting health = new NumberSetting(
      "Health",
      "The health that the target needs to be at in order for the module to start faceplacing.",
      new BooleanVisibility(this.healthPlace, true),
      8.0F,
      0.0F,
      36.0F
   );
   public BooleanSetting armorPlace = new BooleanSetting(
      "ArmorPlace", "Whether or not to faceplace when the target's armor is low on durability.", new ModeVisibility(this.faceplaceMode, "Dynamic"), true
   );
   public NumberSetting percentage = new NumberSetting(
      "Percentage",
      "The percentage that one of the target's armor pieces need to be at in order to start faceplacing.",
      new BooleanVisibility(this.armorPlace, true),
      10,
      1,
      100
   );
   public GroupSetting damage = new GroupSetting("Damage", "The category for settings related to damage calculations.");
   public NumberSetting minimumDamage = new NumberSetting(
      "MinimumDamage", "Minimum", "The minimum damage that has to be dealt to enemies.", new GroupExpandedVisibility(this.damage), 6.0, 0.0, 36.0
   );
   public NumberSetting maximumSelfDamage = new NumberSetting(
      "MaximumSelfDamage", "MaximumSelf", "The maximum damage that can be dealt to you by crystals.", new GroupExpandedVisibility(this.damage), 10.0, 0.0, 36.0
   );
   public NumberSetting lethalMultiplier = new NumberSetting(
      "LethalMultiplier",
      "The amount of crystals that the target has to be killed by in order to ignore minimum damage.",
      new GroupExpandedVisibility(this.damage),
      1.5F,
      0.0F,
      4.0F
   );
   public BooleanSetting antiSuicide = new BooleanSetting(
      "AntiSuicide", "Prevents crystals from accidentally killing you when you're low on health.", new GroupExpandedVisibility(this.damage), true
   );
   public BooleanSetting ignoreTerrain = new BooleanSetting(
      "IgnoreTerrain", "Ignores terrain that can be destroyed when calculating damage.", new GroupExpandedVisibility(this.damage), true
   );
   public GroupSetting render = new GroupSetting("Render", "Contains all of the settings relating to position rendering.");
   public ModeSetting animation = new ModeSetting(
      "Animation", "The animation that will be applied to the rendering.", new GroupExpandedVisibility(this.render), "Static", new String[]{"Static", "Slide"}
   );
   public ModeSetting mode = new ModeSetting("Mode", "The mode for the auto crystal render.", new GroupExpandedVisibility(this.render), "Fade", new String[]{"Fade", "Shrink"});
   public NumberSetting duration = new NumberSetting("Duration", "The duration for the place render.", new GroupExpandedVisibility(this.render), 300, 0, 1000);
   public NumberSetting smoothness = new NumberSetting(
      "Smoothness", "The smoothness for the slide while place position is changing.", new GroupExpandedVisibility(this.render), 1, 0, 20
   );
   public ModeSetting renderMode = new ModeSetting(
      "RenderMode",
      "The rendering that will be applied to the target position.",
      new GroupExpandedVisibility(this.render),
      "Both",
      new String[]{"None", "Fill", "Outline", "Both"}
   );
   public ColorSetting fillColorUp = new ColorSetting(
      "FillColorUp",
      "The color that will be used for the fill gradiant upper part rendering.",
      new ModeVisibility(this.renderMode, "Fill", "Both"),
      ColorUtil.getLightBlue40()
   );
   public ColorSetting fillColorDown = new ColorSetting(
      "FillColorDown",
      "The color that will be used for the fill gradiant lower part rendering.",
      new ModeVisibility(this.renderMode, "Fill", "Both"),
      ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColorUp = new ColorSetting(
      "OutlineColorUp",
      "The color that will be used for the outline gradiant upper part rendering.",
      new ModeVisibility(this.renderMode, "Outline", "Both"),
      ColorUtil.getLightBlue120()
   );
   public ColorSetting outlineColorDown = new ColorSetting(
      "OutlineColorDown",
      "The color that will be used for the outline gradiant lower part rendering.",
      new ModeVisibility(this.renderMode, "Outline", "Both"),
      ColorUtil.getLightBlue120()
   );
   public BooleanSetting renderDamage = new BooleanSetting(
      "RenderDamage", "Damage", "Renders the damage that the position will do to the opponent.", new GroupExpandedVisibility(this.render), false
   );
   public BooleanSetting icon = new BooleanSetting("Icon", "Renders a customizable crystal icon on the rendered position.", new GroupExpandedVisibility(this.render), false);
   public NumberSetting iconScale = new NumberSetting(
      "IconScale", "The scaling that will be applied to the crystal icon rendering.", new BooleanVisibility(this.icon, true), 3, 1, 5
   );
   public NumberSetting iconRadius = new NumberSetting(
      "IconRadius", "The difference between the outer circle and the inner circle.", new BooleanVisibility(this.icon, true), 2.0F, 0.0F, 5.0F
   );
   public ColorSetting iconColor = new ColorSetting(
      "IconColor", "The color that will be used for the crystal icon rendering.", new BooleanVisibility(this.icon, true), ColorUtil.getLightBlue()
   );
   private final ExecutorService executor = Executors.newSingleThreadExecutor();
   private Runnable task = null;
   private Runnable pendingPlaceTask = null;
   private final Map map = new ConcurrentHashMap();
   private final Map attackedCrystalPositions = new ConcurrentHashMap();
   private final Map placedCrystalPositions = new ConcurrentHashMap();
   private final MillisTimer millisTimer = new MillisTimer();
   private final MillisTimer placeTimer = new MillisTimer();
   private final MillisTimer faceplaceTimer = new MillisTimer();
   private final MillisTimer loopTimer = new MillisTimer();
   private boolean attackedThisCycle = false;
   private boolean placedThisCycle = true;
   private boolean waitingAfterAttack = false;
   private boolean switchingForPlace = false;
   private PlayerEntity player = null;
   private EndCrystalEntity crystal = null;
   private CrystalPlacementCandidate crystalPlacementCandidate = null;
   private CrystalPlacementCandidate pendingCandidate = null;
   private String calcTimeText = "0.00ms";
   private int lastDamageValue = 0;
   private String lastDamageText = "0.00";
   private final RateCounter rateCounter = new RateCounter();
   private int crystalsPerSec = 0;
   private int highestEntityId = -100000;
   private int antiKickTicks = 0;

   private void handleAntiWeakness(Object obj) {
      label14: {
         int i = mc.player.getInventory().selectedSlot;
         if (!Objects.equals("None".toUpperCase(), this.antiWeakness.getValue().toUpperCase()) && mc.player.hasStatusEffect(StatusEffects.WEAKNESS)) {
            int i2 = HotbarUtils.findBestUtilityItemSlot(0, 8);
            if (i2 != -1) {
               HotbarUtils.selectSlot(this.antiWeakness.getValue(), i2, i);
               mc.getNetworkHandler().sendPacket(PlayerInteractEntityC2SPacket.attack((EndCrystalEntity)obj, mc.player.isSneaking()));
               mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
               HotbarUtils.restoreSlot(this.antiWeakness.getValue(), 0, i);
               break label14;
            }
         }

         mc.getNetworkHandler().sendPacket(PlayerInteractEntityC2SPacket.attack((EndCrystalEntity)obj, mc.player.isSneaking()));
         mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }

      this.map.put(((EndCrystalEntity)obj).getId(), System.currentTimeMillis());
      this.millisTimer.reset();
   }

   private float[] computeSteppedRotation(Object obj) {
      float[] floats = RotationCalculator.rotationTo((Vec3d)obj);
      if (this.yawStep.getValue()) {
         float f2 = GGBoyClient.rotationManager.getServerYaw() - floats[0];
         if (Math.abs(f2) > 180.0F) {
            f2 += f2 > 0.0F ? -360.0F : 360.0F;
         }

         float f3 = (f2 > 0.0F ? -1 : 1) * this.yawStepThreshold.getValue().floatValue();
         float f4;
         if (Math.abs(f2) > this.yawStepThreshold.getValue().floatValue()) {
            f4 = GGBoyClient.rotationManager.getServerYaw() + f3;
         } else {
            f4 = floats[0];
         }

         floats[0] = f4;
      }

      return floats;
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (mc.player != null && mc.world != null) {
         if (event.getPacket() instanceof EntitySpawnS2CPacket entitySpawnS2CPacket) {
            if (entitySpawnS2CPacket.getEntityId() > this.highestEntityId) {
               this.highestEntityId = entitySpawnS2CPacket.getEntityId();
            }

            BlockPos pos = BlockPos.ofFloored(entitySpawnS2CPacket.getX(), entitySpawnS2CPacket.getY(), entitySpawnS2CPacket.getZ()).add(0, -1, 0);
            if (this.placedCrystalPositions.containsKey(pos)) {
               if (this.faceplaceTimer.hasElapsed(this.faceplaceDelay.getValue().longValue() * 50L)) {
                  this.faceplaceTimer.reset();
               }

               this.placedCrystalPositions.remove(pos);
               this.rateCounter.record();
               this.crystalsPerSec = this.rateCounter.getCount();
            }
         }

         if (event.getPacket() instanceof ExperienceOrbSpawnS2CPacket arg && arg.getEntityId() > this.highestEntityId) {
            this.highestEntityId = arg.getEntityId();
         }
      }
   }

   private void sendPlacePacket(Object obj) {
      Hand MAIN_HAND = mc.player.getOffHandStack().getItem() == Items.END_CRYSTAL ? Hand.OFF_HAND : Hand.MAIN_HAND;
      Direction direction = WorldUtils.getMineDirection((BlockPos)obj, true);
      mc.getNetworkHandler()
         .sendPacket(new PlayerInteractBlockC2SPacket(MAIN_HAND, new BlockHitResult(WorldUtils.getFaceCenter((BlockPos)obj, direction), direction, (BlockPos)obj, false), 0));
      String value = this.swing.getValue();
      switch (value) {
         case "Packet":
               mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(MAIN_HAND));
            
            break;
         case "Default":
               mc.player.swingHand(MAIN_HAND);
            
            break;
         case "Both":
               mc.player.swingHand(Hand.MAIN_HAND);
               mc.player.swingHand(Hand.OFF_HAND);
            
            break;
         case "Mainhand":
               mc.player.swingHand(Hand.MAIN_HAND);
            
            break;
         case "Offhand":
               mc.player.swingHand(Hand.OFF_HAND);
            
      }

      this.attackedCrystalPositions.put((BlockPos)obj, System.currentTimeMillis());
      Map placedCrystalPositions = this.placedCrystalPositions;
      BlockPos pos = (BlockPos)obj;
      Long currentTimeMillis = System.currentTimeMillis();
      BlockPos pos2 = pos;
      placedCrystalPositions.put(pos2, currentTimeMillis);
      this.placeTimer.reset();
   }

    private void attackCandidateCrystal() {
        EndCrystalEntity crystal = null;
        Label_0261: {
            Label_0257: {
                EndCrystalEntity endCrystalEntity = null;
                Label_0248: {
                    if (this.crystalPlacementCandidate != null && this.crystalPlacementCandidate.entities != null && !this.crystalPlacementCandidate.entities.isEmpty()) {
                        for (final Entity entity : this.crystalPlacementCandidate.entities) {
                            if (entity instanceof final EndCrystalEntity endCrystalEntity5) {
                                endCrystalEntity = endCrystalEntity5;
                                if (!endCrystalEntity.isAlive()) {
                                    continue;
                                }
                                if (this.inhibit.getValue() && this.map.containsKey(entity.getId())) {
                                    continue;
                                }
                                if (endCrystalEntity.getBoundingBox().squaredMagnitude(AutoCrystal.mc.player.getEyePos()) > MathHelper.square(this.attackRange.getValue().doubleValue())) {
                                    continue;
                                }
                                if (!AutoCrystal.mc.world.getWorldBorder().contains(endCrystalEntity.getBlockPos())) {
                                    continue;
                                }
                                if (WorldUtils.isEntityVisible(endCrystalEntity)) {
                                    break Label_0248;
                                }
                                if (this.raytrace.getValue()) {
                                    continue;
                                }
                                if (endCrystalEntity.getBoundingBox().squaredMagnitude(AutoCrystal.mc.player.getEyePos()) > MathHelper.square(this.attackWallsRange.getValue().doubleValue())) {
                                    continue;
                                }
                                break Label_0248;
                            }
                        }
                        break Label_0257;
                    }
                    for (final Entity entity2 : AutoCrystal.mc.world.getEntities()) {
                        if (entity2 instanceof final EndCrystalEntity endCrystalEntity6) {
                            endCrystalEntity = endCrystalEntity6;
                            if (!endCrystalEntity.isAlive()) {
                                continue;
                            }
                            if (this.inhibit.getValue() && this.map.containsKey(entity2.getId())) {
                                continue;
                            }
                            if (!this.attackedCrystalPositions.containsKey(endCrystalEntity.getBlockPos().down())) {
                                continue;
                            }
                            if (endCrystalEntity.getBoundingBox().squaredMagnitude(AutoCrystal.mc.player.getEyePos()) > MathHelper.square(this.attackRange.getValue().doubleValue())) {
                                continue;
                            }
                            if (!AutoCrystal.mc.world.getWorldBorder().contains(endCrystalEntity.getBlockPos())) {
                                continue;
                            }
                            if (WorldUtils.isEntityVisible(endCrystalEntity)) {
                                break Label_0248;
                            }
                            if (this.raytrace.getValue()) {
                                continue;
                            }
                            if (endCrystalEntity.getBoundingBox().squaredMagnitude(AutoCrystal.mc.player.getEyePos()) > MathHelper.square(this.attackWallsRange.getValue().doubleValue())) {
                                continue;
                            }
                            break Label_0248;
                        }
                    }
                    break Label_0257;
                }
                final EndCrystalEntity endCrystalEntity2 = endCrystalEntity;
                if (endCrystalEntity2 != null) {
                    crystal = endCrystalEntity2;
                    break Label_0261;
                }
            }
            crystal = this.crystal;
        }
        final EndCrystalEntity endCrystalEntity3 = crystal;
        if (endCrystalEntity3 == null) {
            return;
        }
        if (Objects.equals("Normal".toUpperCase(), this.rotate.getValue().toUpperCase())) {
            GGBoyClient.rotationManager.submitPriorityRotationArray(this.computeSteppedRotation(Vec3d.ofCenter(endCrystalEntity3.getBlockPos(), 0.0)), GGBoyClient.rotationManager.getModulePriority(this));
        }
        if (!this.millisTimer.hasElapsed(1000.0f - this.attackSpeed.getValue().floatValue() * 50.0f) || this.waitingAfterAttack) {
            if (this.waitingAfterAttack) {
                this.waitingAfterAttack = false;
            }
            return;
        }
        final Entity entityById = AutoCrystal.mc.world.getEntityById(endCrystalEntity3.getId());
        if (entityById == null) {
            return;
        }
        if (!(entityById instanceof EndCrystalEntity)) {
            return;
        }
        final EndCrystalEntity endCrystalEntity4 = (EndCrystalEntity)entityById;
        if (!endCrystalEntity4.isAlive()) {
            return;
        }
        if (this.inhibit.getValue() && this.map.containsKey(entityById.getId())) {
            return;
        }
        if (endCrystalEntity4.getBoundingBox().squaredMagnitude(AutoCrystal.mc.player.getEyePos()) > MathHelper.square(this.attackRange.getValue().doubleValue())) {
            return;
        }
        if (!AutoCrystal.mc.world.getWorldBorder().contains(endCrystalEntity4.getBlockPos())) {
            return;
        }
        if (!WorldUtils.isEntityVisible(endCrystalEntity4) && (this.raytrace.getValue() || endCrystalEntity4.getBoundingBox().squaredMagnitude(AutoCrystal.mc.player.getEyePos()) > MathHelper.square(this.attackWallsRange.getValue().doubleValue()))) {
            return;
        }
        this.task = (() -> {
            if (Objects.equals("Packet".toUpperCase(), this.rotate.getValue().toUpperCase())) {
                GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.rotationTo(Vec3d.ofCenter(endCrystalEntity4.getBlockPos(), 0.0)));
            }
            this.handleAntiWeakness(endCrystalEntity4);
        });
    }

   @Override
   public String getSuffix() {
      return this.calcTimeText + ", " + this.lastDamageValue + ", " + this.lastDamageText + ", " + this.crystalsPerSec;
   }

   private void placeCrystal(boolean flag) {
      if (this.crystalPlacementCandidate != null) {
         CrystalPlacementCandidate copy = this.crystalPlacementCandidate.copy();
         if (copy != null && copy.getPos() != null) {
            int i = HotbarUtils.findLastHotbarItemSlot(Items.END_CRYSTAL);
            int i2 = mc.player.getInventory().selectedSlot;
            if (!Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase())
               && i == -1
               && mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL
               && mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL) {
               return;
            }

            BlockPos pos = copy.getPos();
            GGBoyClient.fadingBoxRenderer.onBreakPos(pos);
            if (mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) > MathHelper.square(this.placeRange.getValue().doubleValue())) {
               return;
            }

            if (!mc.world.getWorldBorder().contains(pos)) {
               return;
            }

            if (mc.world.getBlockState(pos).getBlock() != Blocks.OBSIDIAN && mc.world.getBlockState(pos).getBlock() != Blocks.BEDROCK) {
               return;
            }

            ClientWorld world = mc.world;
            BlockPos pos2 = pos.add(0, 1, 0);
            if (world.getBlockState(pos2).isAir()
               && (
                  !Objects.equals("Protocol".toUpperCase(), this.placements.getValue().toUpperCase())
                     || mc.world.getBlockState(pos.add(0, 2, 0)).isAir()
               )) {
               if (WorldUtils.isBlockPosVisible(pos)
                  || !this.raytrace.getValue()
                     && !(
                        mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos))
                           > MathHelper.square(this.placeWallsRange.getValue().doubleValue())
                     )) {
                  if (mc.world
                     .getOtherEntities(null, new Box(pos.add(0, 1, 0)))
                     .stream()
                     .anyMatch(arg -> arg.isAlive() && !(arg instanceof ExperienceOrbEntity) && !(arg instanceof EndCrystalEntity))) {
                     return;
                  }

                  if (Objects.equals("Normal".toUpperCase(), this.rotate.getValue().toUpperCase())) {
                     GGBoyClient.rotationManager.submitPriorityRotationArray(this.computeSteppedRotation(Vec3d.ofCenter(pos, 1.0)), GGBoyClient.rotationManager.getModulePriority(this));
                  }

                  if (!this.placeTimer.hasElapsed(1000.0F - this.placeSpeed.getValue().floatValue() * 50.0F)) {
                     return;
                  }

                  if (!flag && this.switchingForPlace) {
                     this.switchingForPlace = false;
                     return;
                  }

                  this.pendingPlaceTask = () -> {
                     if (Objects.equals("Packet".toUpperCase(), this.rotate.getValue().toUpperCase())) {
                        GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.rotationTo(Vec3d.ofCenter(pos, 1.0)));
                     }

                     if (mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL && mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL) {
                        HotbarUtils.selectSlot(this.switchMode.getValue(), i, i2);
                        this.sendPlacePacket(pos);
                        HotbarUtils.restoreSlot(this.switchMode.getValue(), i, i2);
                     } else {
                        this.sendPlacePacket(pos);
                     }

                     if (this.godSync.getValue()) {
                        label99: {
                           label119: {
                              if (this.antiKick.getValue()) {
                                 if (mc.player.getMainHandStack().getItem() instanceof ExperienceBottleItem
                                    || mc.player.getOffHandStack().getItem() instanceof ExperienceBottleItem) {
                                    break label119;
                                 }

                                 Class<ThrowXP> classValue = ThrowXP.class;
                                 if (((ThrowXP)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
                                    break label119;
                                 }
                              }

                              if (this.antiKick.getValue() && this.antiKickTicks <= this.kickThreshold.getValue().intValue()) {
                                 break label99;
                              }

                              if (!this.fast.getValue()) {
                                 for (Entity entity3 : mc.world.getEntities()) {
                                    if (entity3.getId() > this.highestEntityId) {
                                       this.highestEntityId = entity3.getId();
                                    }
                                 }
                              }

                              for (int i3 = 1 - this.offset.getValue().intValue(); i3 < this.predictions.getValue().intValue(); i3++) {
                                 Entity entity4 = mc.world.getEntityById(this.highestEntityId);
                                 if (entity4 == null || entity4 instanceof EndCrystalEntity) {
                                    int i4 = this.highestEntityId + i3;
                                    PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(mc.player, mc.player.isSneaking());
                                    Class<PlayerInteractEntityC2SPacket> classValue2 = PlayerInteractEntityC2SPacket.class;

                                    label114: {
                                       boolean flag2;
                                       try {
                                          flag2 = FabricLoader.getInstance().isDevelopmentEnvironment();
                                       } catch (Exception e) {
                                          break label114;
                                       }

                                       String s2;
                                       if (flag2) {
                                          try {
                                             s2 = "entityId";
                                          } catch (Exception e2) {
                                             break label114;
                                          }
                                       } else {
                                          try {
                                             s2 = "field_12870";
                                          } catch (Exception e3) {
                                             break label114;
                                          }
                                       }

                                       try {
                                          Field reflectField = classValue2.getDeclaredField(s2);
                                          reflectField.setAccessible(true);
                                          reflectField.setInt(playerInteractEntityC2SPacket, i4);
                                       } catch (Exception e4) {
                                       }
                                    }

                                    mc.getNetworkHandler().sendPacket(playerInteractEntityC2SPacket);
                                    if (Objects.equals("Strict", this.godSwing.getValue())) {
                                       mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                                    }

                                    Map map = this.map;
                                    Integer integer = i4;
                                    Long currentTimeMillis = System.currentTimeMillis();
                                    Integer integer2 = integer;
                                    map.put(integer2, currentTimeMillis);
                                 }
                              }

                              if (this.godSwing.getValue().equals("Normal")) {
                                 ClientPlayNetworkHandler networkHandler = mc.getNetworkHandler();
                                 HandSwingC2SPacket handSwingC2SPacket = new HandSwingC2SPacket(Hand.MAIN_HAND);
                                 networkHandler.sendPacket(handSwingC2SPacket);
                              }
                              break label99;
                           }

                           if (this.antiKick.getValue() && this.antiKickTicks > this.kickThreshold.getValue().intValue()) {
                           }
                        }

                        this.antiKickTicks++;
                     }
                  };
                  if (flag) {
                     this.pendingPlaceTask.run();
                     this.pendingPlaceTask = null;
                     this.switchingForPlace = true;
                  }

                  return;
               }

               return;
            }

            return;
         }
      }

      GGBoyClient.fadingBoxRenderer.onBreakPos(null);
   }

   @Generated
   public String getLastDamageText() {
      return this.lastDamageText;
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      this.antiKickTicks = 0;
   }

   private EndCrystalEntity findBestCrystal() {
      if (!this.attack2.getValue()) {
         return null;
      } else if (this.shouldPauseForEating("Attack")) {
         return null;
      } else {
         List collectTargets2 = this.collectTargets();
         if (collectTargets2.isEmpty()) {
            return null;
         } else {
            EndCrystalEntity endCrystalEntity7 = null;
            float f2 = 0.0F;

            for (Entity entity3 : mc.world.getEntities()) {
               if (entity3 instanceof EndCrystalEntity arg
                  && arg.isAlive()
                  && (!this.inhibit.getValue() || !this.map.containsKey(entity3.getId()))
                  && !(arg.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(this.attackRange.getValue().doubleValue()))
                  && mc.world.getWorldBorder().contains(arg.getBlockPos())) {
                  if (!WorldUtils.isEntityVisible(arg)) {
                     if (this.raytrace.getValue()) {
                        continue;
                     }

                     Box boundingBox = arg.getBoundingBox();
                     Vec3d eyePos = mc.player.getEyePos();
                     if (boundingBox.squaredMagnitude(eyePos) > MathHelper.square(this.attackWallsRange.getValue().doubleValue())) {
                        continue;
                     }
                  }

                  if (!((Suicide)GGBoyClient.moduleManager.getModule(Suicide.class)).isEnabled()) {
                     float f3 = ExplosionDamage.getCrystalDamage(mc.player, null, arg, this.ignoreTerrain.getValue());
                     if (f3 > this.maximumSelfDamage.getValue().floatValue()
                        || this.antiSuicide.getValue() && f3 > mc.player.getHealth() + mc.player.getAbsorptionAmount()) {
                        continue;
                     }
                  }

                  for (PlayerEntity player : (Iterable<PlayerEntity>) (collectTargets2)) {
                     float f4 = ExplosionDamage.getCrystalDamage(
                        player, MovementPrediction.predictBoundingBox(player, this.extrapolation.getValue().intValue()), arg, this.ignoreTerrain.getValue()
                     );
                     float f5 = this.minimumDamage.getValue().floatValue();
                     if ((
                           !(f4 < this.adjustDamageForChestBreak(player, f5))
                              || !(f4 < player.getHealth() + player.getAbsorptionAmount())
                              || f4 * (1.0F + this.lethalMultiplier.getValue().floatValue()) >= player.getHealth() + player.getAbsorptionAmount()
                        )
                        && (f4 > f2 || f4 > player.getHealth() + player.getAbsorptionAmount())) {
                        endCrystalEntity7 = arg;
                        f2 = f4;
                        if (f4 > player.getHealth() + player.getAbsorptionAmount()) {
                           return arg;
                        }
                     }
                  }
               }
            }

            return endCrystalEntity7;
         }
      }
   }

   public AutoCrystal() {
      super("AutoCrystal", "Automatically places and attacks crystals to annihilate your opponents.", ModuleCategory.COMBAT);
   }

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }

   private void resetPlacementTasks() {
      this.task = null;
      this.pendingPlaceTask = null;
      if (Objects.equals("None".toUpperCase(), this.sequential.getValue().toUpperCase())) {
         if (this.attackedThisCycle) {
            this.attackedThisCycle = false;
            this.placedThisCycle = true;
            this.attackCandidateCrystal();
            return;
         }

         if (this.placedThisCycle) {
            this.attackedThisCycle = true;
            this.placedThisCycle = false;
            this.placeCrystal(false);
         }
      } else {
         if (this.attack2.getValue()) {
            this.attackCandidateCrystal();
         }

         if (this.place2.getValue()) {
            this.placeCrystal(false);
         }
      }
   }

   @EventHandler
   public void onEntityAdd(EntityAddEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.attack2.getValue() && this.instant.getValue()) {
            if (this.millisTimer.hasElapsed(1000.0F - this.attackSpeed.getValue().floatValue() * 50.0F)) {
               if (event.getEntity() instanceof EndCrystalEntity endCrystalEntity7) {
                  if (!this.inhibit.getValue() || !this.map.containsKey(endCrystalEntity7.getId())) {
                     if (this.attackedCrystalPositions.containsKey(endCrystalEntity7.getBlockPos().down())) {
                        if (!(
                           endCrystalEntity7.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(this.attackRange.getValue().doubleValue())
                        )) {
                           if (mc.world.getWorldBorder().contains(endCrystalEntity7.getBlockPos())) {
                              if (WorldUtils.isEntityVisible(endCrystalEntity7)
                                 || !this.raytrace.getValue()
                                    && !(
                                       endCrystalEntity7.getBoundingBox().squaredMagnitude(mc.player.getEyePos())
                                          > MathHelper.square(this.attackWallsRange.getValue().doubleValue())
                                    )) {
                                 if (Objects.equals("Packet".toUpperCase(), this.rotate.getValue().toUpperCase())) {
                                    GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.rotationTo(Vec3d.ofCenter(endCrystalEntity7.getBlockPos(), 0.0)));
                                 }

                                 if (Objects.equals("Normal".toUpperCase(), this.rotate.getValue().toUpperCase())) {
                                    GGBoyClient.rotationManager
                                       .submitPriorityRotationArray(this.computeSteppedRotation(Vec3d.ofCenter(endCrystalEntity7.getBlockPos(), 0.0)), GGBoyClient.rotationManager.getModulePriority(this));
                                 }

                                 this.handleAntiWeakness(endCrystalEntity7);
                                 this.waitingAfterAttack = true;
                                 if (Objects.equals("Strong".toUpperCase(), this.sequential.getValue().toUpperCase())) {
                                    this.placeCrystal(true);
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

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null && mc.world != null) {
         this.map.entrySet().removeIf(arg -> System.currentTimeMillis() - (Long)((Entry) arg).getValue() > GGBoyClient.serverTracker.getPing() * 2L);
         this.attackedCrystalPositions
            .entrySet()
            .removeIf(
               arg2 -> (float)(System.currentTimeMillis() - (Long)((Entry) arg2).getValue())
                  > (float)(GGBoyClient.serverTracker.getPing() * 2L) + (20.0F - this.attackSpeed.getValue().floatValue()) * 50.0F
            );
         this.placedCrystalPositions.entrySet().removeIf(arg -> System.currentTimeMillis() - (Long)((Entry) arg).getValue() > GGBoyClient.serverTracker.getPing() * 2L);
         this.crystalsPerSec = this.rateCounter.getCount();
         Runnable task = () -> {
            long l = System.nanoTime();
            this.crystal = this.findBestCrystal();
            this.crystalPlacementCandidate = this.findBestPlacement(null);
            this.calcTimeText = new DecimalFormat("0.00").format((System.nanoTime() - l) / 1000000.0) + "ms";
            this.lastDamageValue = this.crystalPlacementCandidate == null ? 0 : this.crystalPlacementCandidate.getCount();
            this.lastDamageText = this.crystalPlacementCandidate == null ? "0.00" : new DecimalFormat("0.00").format(this.crystalPlacementCandidate.getDamage());
            this.player = this.crystalPlacementCandidate == null ? null : this.crystalPlacementCandidate.getPlayer();
            if (this.blockDestruction.getValue() && this.asynchronous.getValue()) {
               Class<SpeedMine> classValue = SpeedMine.class;
               SpeedMine speedMine = (SpeedMine)GGBoyClient.moduleManager.getModule(classValue);
               if (speedMine.getSpeedMineTask() != null && speedMine.getSpeedMineTask().isActive()) {
                  BlockPos pos = speedMine.getSpeedMineTask().getPos();
                  if (pos != null) {
                     this.pendingCandidate = this.findBestPlacement(pos);
                  }
               }
            }
         };
         if (this.asynchronous.getValue()) {
            this.executor.submit(task);
         } else {
            task.run();
         }

         if (!this.gameLoop.getValue()) {
            this.resetPlacementTasks();
         }
      }
   }

   @EventHandler
   public void onClientRender(ClientRenderEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.gameLoop.getValue()) {
            if (this.loopTimer.hasElapsed(this.loopDelay.getValue().longValue())) {
               this.loopTimer.reset();
               this.resetPlacementTasks();
               if (this.task != null) {
                  this.task.run();
                  this.task = null;
               }

               if (this.pendingPlaceTask != null) {
                  this.pendingPlaceTask.run();
                  this.pendingPlaceTask = null;
               }
            }
         }
      }
   }

   @EventHandler
    public void onSpeedMineBreak(SpeedMineBreakEvent event) {
        String string;
        int n;
        int n2;
        block19: {
            BlockPos blockPos;
            block20: {
                block18: {
                    block17: {
                        Object object;
                        CrystalPlacementCandidate crystalPlacementCandidate;
                        if (AutoCrystal.mc.player == null) return;
                        if (AutoCrystal.mc.world == null) {
                            return;
                        }
                        this.antiKickTicks = 0;
                        if (!this.blockDestruction.getValue()) {
                            return;
                        }
                        float f = 1000.0f - this.placeSpeed.getValue().floatValue() * 50.0f;
                        if (!this.placeTimer.hasElapsed(f)) {
                            return;
                        }
                        BlockPos blockPos2 = event.getPos();
                        if (blockPos2 == null) {
                            return;
                        }
                        n2 = HotbarUtils.findLastHotbarItemSlot(Items.END_CRYSTAL);
                        n = AutoCrystal.mc.player.getInventory().selectedSlot;
                        if (!Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase()) && n2 == -1 && AutoCrystal.mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL && AutoCrystal.mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL) {
                            return;
                        }
                        if (this.pendingCandidate == null || (crystalPlacementCandidate = this.pendingCandidate.copy()) == null || crystalPlacementCandidate.getPos() != null && !blockPos2.equals(crystalPlacementCandidate.getAnchorPos())) {
                            crystalPlacementCandidate = this.findBestPlacement(blockPos2);
                        }
                        if (crystalPlacementCandidate == null || crystalPlacementCandidate.getPos() == null) {
                            GGBoyClient.fadingBoxRenderer.onBreakPos(null);
                            return;
                        }
                        blockPos = crystalPlacementCandidate.getPos();
                        GGBoyClient.fadingBoxRenderer.onBreakPos(blockPos);
                        if (AutoCrystal.mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockPos)) > MathHelper.square(this.placeRange.getValue().doubleValue())) {
                            return;
                        }
                        if (!WorldUtils.isBlockPosVisible(blockPos)) {
                            if (this.raytrace.getValue()) return;
                            if (AutoCrystal.mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockPos)) > MathHelper.square(this.placeWallsRange.getValue().doubleValue())) {
                                return;
                            }
                        }
                        if (Objects.equals("Normal".toUpperCase(), this.rotate.getValue().toUpperCase())) {
                            Vec3d vec3d = Vec3d.ofCenter(blockPos, 1.0);
                            GGBoyClient.rotationManager.submitRotationArray(this.computeSteppedRotation(vec3d), this, GGBoyClient.rotationManager.getModulePriority(this) + 1);
                        }
                        if (!Objects.equals("None".toUpperCase(), this.rotate.getValue().toUpperCase())) {
                            GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.rotationTo(Vec3d.ofCenter(blockPos, 1.0)));
                        }
                        if (((Iterator<?>) (object = AutoCrystal.mc.world.getOtherEntities(null, new Box(blockPos.up())).stream().filter(entity -> entity instanceof EndCrystalEntity).toList().iterator())).hasNext()) {
                            Entity entity2 = (Entity) ((Iterator<?>) object).next();
                            if (!Objects.equals("None".toUpperCase(), this.rotate.getValue().toUpperCase())) {
                                GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.getEntityCenterRotation(entity2));
                            }
                            AutoCrystal.mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity2, AutoCrystal.mc.player.isSneaking()));
                            AutoCrystal.mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                        }
                        object = (SpeedMine)GGBoyClient.moduleManager.getModule(SpeedMine.class);
                        if (!((SpeedMine)object).switchReset.getValue() || !Objects.equals("Normal".toUpperCase(), ((SpeedMine)object).switchMode.getValue().toUpperCase()) && !Objects.equals("AltSwap".toUpperCase(), ((SpeedMine)object).switchMode.getValue().toUpperCase()) && !Objects.equals("AltPickup".toUpperCase(), ((SpeedMine)object).switchMode.getValue().toUpperCase())) break block17;
                        if (Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase()) || AutoCrystal.mc.player.getMainHandStack().getItem() == Items.END_CRYSTAL || AutoCrystal.mc.player.getOffHandStack().getItem() == Items.END_CRYSTAL) break block18;
                        HotbarUtils.selectSlot("AltSwap", n2, n);
                        this.sendPlacePacket(blockPos);
                        string = "AltSwap";
                        break block19;
                    }
                    if (!Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase()) && AutoCrystal.mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL && AutoCrystal.mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL) break block20;
                }
                this.sendPlacePacket(blockPos);
                return;
            }
            HotbarUtils.selectSlot(this.switchMode.getValue(), n2, n);
            this.sendPlacePacket(blockPos);
            string = this.switchMode.getValue();
        }
        HotbarUtils.restoreSlot(string, n2, n);
    }

   @EventHandler
   public void onPlayerTickables(PlayerTickablesEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.task != null) {
            this.task.run();
         }

         if (this.pendingPlaceTask != null) {
            this.pendingPlaceTask.run();
         }
      }
   }

   @EventHandler
   public void onGameJoin(GameJoinEvent event) {
      this.highestEntityId = -100000;
   }

   private CrystalPlacementCandidate findBestPlacement(Object obj) {
      if (!this.place2.getValue()) {
         return null;
      } else {
         if (!this.shouldPauseForEating("Place")) {
            String value = this.switchMode.getValue();
            if (!Objects.equals("None".toUpperCase(), value.toUpperCase()) && HotbarUtils.findLastHotbarItemSlot(Items.END_CRYSTAL) != -1
               || mc.player.getMainHandStack().getItem() == Items.END_CRYSTAL
               || mc.player.getOffHandStack().getItem() == Items.END_CRYSTAL) {
               List collectTargets2 = this.collectTargets();
               if (collectTargets2.isEmpty()) {
                  return null;
               }

               ArrayList list = new ArrayList();
               int i = 0;

               for (int i2 = 0;
                  i2 < GGBoyClient.playerTracker.lookupReach(Math.max(this.placeRange.getValue().doubleValue(), this.placeWallsRange.getValue().doubleValue()));
                  i2++
               ) {
                  BlockPos pos = mc.player.getBlockPos().add(GGBoyClient.playerTracker.getOffsetVector(i2));
                  if (!(mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) > MathHelper.square(this.placeRange.getValue().doubleValue()))
                     && mc.world.getWorldBorder().contains(pos)
                     && (mc.world.getBlockState(pos).getBlock() == Blocks.OBSIDIAN || mc.world.getBlockState(pos).getBlock() == Blocks.BEDROCK)
                     && mc.world.getBlockState(pos.add(0, 1, 0)).isAir()) {
                     if (Objects.equals("Protocol".toUpperCase(), this.placements.getValue().toUpperCase())) {
                        ClientWorld world = mc.world;
                        BlockPos pos2 = pos.add(0, 2, 0);
                        if (!world.getBlockState(pos2).isAir()) {
                           continue;
                        }
                     }

                     if ((
                           WorldUtils.isBlockPosVisible(pos)
                              || !this.raytrace.getValue()
                                 && !(
                                    mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos))
                                       > MathHelper.square(this.placeWallsRange.getValue().doubleValue())
                                 )
                        )
                        && !mc.world
                           .getOtherEntities(null, new Box(pos.add(0, 1, 0)))
                           .stream()
                           .anyMatch(arg -> arg.isAlive() && !(arg instanceof ExperienceOrbEntity) && !(arg instanceof EndCrystalEntity))) {
                        List list2 = mc.world
                           .getOtherEntities(null, new Box(pos.add(0, 1, 0)))
                           .stream()
                           .filter(arg2 -> arg2 instanceof EndCrystalEntity arg3 && arg3.age >= 20 - this.attackSpeed.getValue().intValue() + 15)
                           .toList();
                        Class<Suicide> classValue = Suicide.class;
                        if (!((Suicide)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
                           float f2 = ExplosionDamage.getCrystalDamage(mc.player, null, pos, (BlockPos)obj, this.ignoreTerrain.getValue());
                           if (f2 > this.maximumSelfDamage.getValue().floatValue()
                              || this.antiSuicide.getValue() && f2 > mc.player.getHealth() + mc.player.getAbsorptionAmount()) {
                              continue;
                           }
                        }

                        Iterator iterator = collectTargets2.iterator();

                        while (iterator.hasNext()) {
                           PlayerEntity player = (PlayerEntity)iterator.next();
                           i++;
                           float f3 = ExplosionDamage.getCrystalDamage(
                              player,
                              MovementPrediction.predictBoundingBox(player, this.extrapolation.getValue().intValue()),
                              pos,
                              (BlockPos)obj,
                              this.ignoreTerrain.getValue()
                           );
                           if (!(f3 < this.adjustDamageForChestBreak(player, this.minimumDamage.getValue().floatValue()))
                              || !(f3 < player.getHealth() + player.getAbsorptionAmount())
                              || f3 * (1.0F + this.lethalMultiplier.getValue().floatValue()) >= player.getHealth() + player.getAbsorptionAmount()) {
                              if ((BlockPos)obj == null && !list2.isEmpty()) {
                                 list.add((Entity)list2.getFirst());
                                 break;
                              }

                              if (f3 > 0.0F || f3 > player.getHealth() + player.getAbsorptionAmount()) {
                                 BlockPos pos3;
                                 PlayerEntity player2;
                                 float f4;
                                 outerLoop:
                                 while (true) {
                                    pos3 = pos;
                                    player2 = player;
                                    f4 = f3;
                                    if (f3 > player.getHealth() + player.getAbsorptionAmount()) {
                                       break;
                                    }

                                    while (true) {
                                       if (iterator.hasNext()) {
                                          player = (PlayerEntity)iterator.next();
                                          i++;
                                          f3 = ExplosionDamage.getCrystalDamage(
                                             player,
                                             MovementPrediction.predictBoundingBox(player, this.extrapolation.getValue().intValue()),
                                             pos,
                                             (BlockPos)obj,
                                             this.ignoreTerrain.getValue()
                                          );
                                          if (f3 < this.adjustDamageForChestBreak(player, this.minimumDamage.getValue().floatValue())
                                             && f3 < player.getHealth() + player.getAbsorptionAmount()
                                             && !(
                                                f3 * (1.0F + this.lethalMultiplier.getValue().floatValue())
                                                   >= player.getHealth() + player.getAbsorptionAmount()
                                             )) {
                                             continue;
                                          }

                                          if ((BlockPos)obj != null || list2.isEmpty()) {
                                             if (f3 > f4 || f3 > player.getHealth() + player.getAbsorptionAmount()) {
                                                break;
                                             }
                                             continue;
                                          }

                                          list.add((Entity)list2.getFirst());
                                       }

                                       while (true) {
                                          if (++i2
                                             >= GGBoyClient.playerTracker
                                                .lookupReach(
                                                   Math.max(this.placeRange.getValue().doubleValue(), this.placeWallsRange.getValue().doubleValue())
                                                )) {
                                             break outerLoop;
                                          }

                                          pos = mc.player.getBlockPos().add(GGBoyClient.playerTracker.getOffsetVector(i2));
                                          if (!(
                                                mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos))
                                                   > MathHelper.square(this.placeRange.getValue().doubleValue())
                                             )
                                             && mc.world.getWorldBorder().contains(pos)
                                             && (
                                                mc.world.getBlockState(pos).getBlock() == Blocks.OBSIDIAN
                                                   || mc.world.getBlockState(pos).getBlock() == Blocks.BEDROCK
                                             )
                                             && mc.world.getBlockState(pos.add(0, 1, 0)).isAir()) {
                                             if (Objects.equals("Protocol".toUpperCase(), this.placements.getValue().toUpperCase())) {
                                                ClientWorld world2 = mc.world;
                                                BlockPos pos4 = pos.add(0, 2, 0);
                                                if (!world2.getBlockState(pos4).isAir()) {
                                                   continue;
                                                }
                                             }

                                             if ((
                                                   WorldUtils.isBlockPosVisible(pos)
                                                      || !this.raytrace.getValue()
                                                         && !(
                                                            mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos))
                                                               > MathHelper.square(this.placeWallsRange.getValue().doubleValue())
                                                         )
                                                )
                                                && !mc.world
                                                   .getOtherEntities(null, new Box(pos.add(0, 1, 0)))
                                                   .stream()
                                                   .anyMatch(
                                                      arg -> arg.isAlive() && !(arg instanceof ExperienceOrbEntity) && !(arg instanceof EndCrystalEntity)
                                                   )) {
                                                list2 = mc.world
                                                   .getOtherEntities(null, new Box(pos.add(0, 1, 0)))
                                                   .stream()
                                                   .filter(
                                                      arg2 -> arg2 instanceof EndCrystalEntity arg3
                                                         && arg3.age >= 20 - this.attackSpeed.getValue().intValue() + 15
                                                   )
                                                   .toList();
                                                Class<Suicide> classValue2 = Suicide.class;
                                                if (!((Suicide)GGBoyClient.moduleManager.getModule(classValue2)).isEnabled()) {
                                                   float f5 = ExplosionDamage.getCrystalDamage(
                                                      mc.player, null, pos, (BlockPos)obj, this.ignoreTerrain.getValue()
                                                   );
                                                   if (f5 > this.maximumSelfDamage.getValue().floatValue()
                                                      || this.antiSuicide.getValue()
                                                         && f5 > mc.player.getHealth() + mc.player.getAbsorptionAmount()) {
                                                      continue;
                                                   }
                                                }

                                                iterator = collectTargets2.iterator();
                                                break;
                                             }
                                          }
                                       }
                                    }
                                 }

                                 if (pos3 != null) {
                                    return new CrystalPlacementCandidate(pos3, player2, list, (BlockPos)obj, f4, i);
                                 }

                                 return new CrystalPlacementCandidate(null, null, list, null, 0.0F, i);
                              }
                           }
                        }
                     }
                  }
               }

               return new CrystalPlacementCandidate(null, null, list, null, 0.0F, i);
            }
         }

         return null;
      }
   }

   @Override
   public void onDisable() {
      this.task = null;
      this.pendingPlaceTask = null;
      GGBoyClient.fadingBoxRenderer.onBreakPos(null);
      this.map.clear();
      this.attackedCrystalPositions.clear();
      this.placedCrystalPositions.clear();
      this.waitingAfterAttack = false;
      this.switchingForPlace = false;
      this.player = null;
      this.crystalPlacementCandidate = null;
      this.pendingCandidate = null;
      this.calcTimeText = "0.00ms";
      this.lastDamageValue = 0;
      this.lastDamageText = "0.00";
      this.rateCounter.clear();
      this.highestEntityId = -100000;
   }

   private List collectTargets() {
      ArrayList list = new ArrayList();
      if (((Suicide)GGBoyClient.moduleManager.getModule(Suicide.class)).isEnabled()) {
         list.add(mc.player);
         return list;
      } else {
         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
               && player.isAlive()
               && !(mc.player.squaredDistanceTo(player) > MathHelper.square(this.enemyRange.getValue().doubleValue()))
               && !GGBoyClient.friendManager.isFriend(player.getName().getString())) {
               list.add(player);
            }
         }

         return list;
      }
   }

   private float adjustDamageForChestBreak(Object obj, float f2) {
      if ((PlayerEntity)obj == null) {
         return f2;
      } else if (this.chestBreak.getValue()
         && mc.world
            .getOtherEntities(null, (new Box(((PlayerEntity)obj).getBlockPos())).expand(1.0))
            .stream()
            .anyMatch(
               arg -> arg instanceof ItemEntity arg2
                  && arg2.getStack().getItem() == Items.OBSIDIAN
                  && arg2.getStack().getCount() >= 8
                  && arg2.age <= 2 + GGBoyClient.serverTracker.getPingTicks() + (20 - this.placeSpeed.getValue().intValue())
            )
         && !mc.world
            .getOtherEntities(null, new Box(mc.player.getBlockPos()).expand(1.0))
            .stream()
            .anyMatch(
               arg -> arg instanceof ItemEntity arg2
                  && arg2.getStack().getItem() == Items.OBSIDIAN
                  && arg2.getStack().getCount() >= 8
                  && arg2.age <= 2 + GGBoyClient.serverTracker.getPingTicks() + (20 - this.placeSpeed.getValue().intValue())
            )) {
         return 2.0F;
      } else if (Objects.equals("None".toUpperCase(), this.faceplaceMode.getValue().toUpperCase())) {
         return f2;
      } else {
         if (Objects.equals("Normal".toUpperCase(), this.faceplaceSpeed.getValue().toUpperCase())
            || this.faceplaceTimer.hasElapsed(this.faceplaceDelay.getValue().longValue() * 50L)) {
            if (Objects.equals("Always".toUpperCase(), this.faceplaceMode.getValue().toUpperCase())) {
               return Math.min(f2, 2.0F);
            }

            if (Objects.equals("Dynamic".toUpperCase(), this.faceplaceMode.getValue().toUpperCase())
               && this.healthPlace.getValue()
               && ((PlayerEntity)obj).getHealth() + ((PlayerEntity)obj).getAbsorptionAmount() <= this.health.getValue().floatValue()) {
               return Math.min(f2, 2.0F);
            }

            if (Objects.equals("Dynamic".toUpperCase(), this.faceplaceMode.getValue().toUpperCase()) && this.armorPlace.getValue()) {
               for (ItemStack stack : ((PlayerEntity)obj).getArmorItems()) {
                  if (stack != null
                     && stack.getItem() instanceof ArmorItem
                     && Math.round((stack.getMaxDamage() - stack.getDamage()) * 100.0 / stack.getMaxDamage()) <= this.percentage.getValue().intValue()) {
                     return Math.min(f2, 2.0F);
                  }
               }
            }
         }

         return f2;
      }
   }

   private boolean shouldPauseForEating(Object obj) {
      return (
            Objects.equals("None".toUpperCase(), this.whileEating.getValue().toUpperCase())
               || Objects.equals("Attack".toUpperCase(), ((String)obj).toUpperCase())
                  && Objects.equals("Place".toUpperCase(), this.whileEating.getValue().toUpperCase())
               || Objects.equals("Place".toUpperCase(), ((String)obj).toUpperCase())
                  && Objects.equals("Attack".toUpperCase(), this.whileEating.getValue().toUpperCase())
         )
         && mc.player.isUsingItem();
   }
}
