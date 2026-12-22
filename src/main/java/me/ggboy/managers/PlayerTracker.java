package me.ggboy.managers;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityMoveEvent;
import me.ggboy.events.impl.OpenScreenEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.events.impl.TotemPopEvent;
import me.ggboy.modules.combat.Criticals;
import me.ggboy.modules.core.AntiCheat;
import me.ggboy.modules.misc.BaritoneHelper;
import me.ggboy.modules.player.BoxReplenish;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.render.RenderUtils;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.client.gui.screen.ingame.BlastFurnaceScreen;
import net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
import net.minecraft.client.gui.screen.ingame.CartographyTableScreen;
import net.minecraft.client.gui.screen.ingame.CrafterScreen;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;
import net.minecraft.client.gui.screen.ingame.EnchantmentScreen;
import net.minecraft.client.gui.screen.ingame.FurnaceScreen;
import net.minecraft.client.gui.screen.ingame.Generic3x3ContainerScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.GrindstoneScreen;
import net.minecraft.client.gui.screen.ingame.HopperScreen;
import net.minecraft.client.gui.screen.ingame.LecternScreen;
import net.minecraft.client.gui.screen.ingame.LoomScreen;
import net.minecraft.client.gui.screen.ingame.SmithingScreen;
import net.minecraft.client.gui.screen.ingame.SmokerScreen;
import net.minecraft.client.gui.screen.ingame.StonecutterScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.BlastFurnaceScreenHandler;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.CartographyTableScreenHandler;
import net.minecraft.screen.CrafterScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.LecternScreenHandler;
import net.minecraft.screen.LoomScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.screen.SmokerScreenHandler;
import net.minecraft.screen.StonecutterScreenHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
public class PlayerTracker implements MinecraftAccess {
   private static final Vec3i[] vectors = new Vec3i[4187707];
   private static final int[] reachLookup = new int[101];
   private final Map<Object, Integer> map = new ConcurrentHashMap<>();
   private final List list = new ArrayList();
   private float timerSpeed = 1.0F;
   private final Stopwatch stopwatch = new Stopwatch();
   public static boolean sneakPacketSent = false;
   public static boolean sneakReleased = true;
   public static int sneakHoldTicks = 0;
   public static int sneakStartTick = -999;
   public boolean stepActive = false;
   public int tickCounter = 0;
   public Stopwatch sneakTimer = new Stopwatch();
   public double lastX = 0.0;
   public double lastY = 0.0;
   public double lastZ = 0.0;
   public HashMap<Vec3d, Stopwatch> stopwatches = new HashMap<>();
   public List<Double> speedSamples = new ArrayList<>();

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.world != null && mc.player != null && !this.stopwatches.isEmpty()) {
         HashMap map = new HashMap();
         map.putAll(this.stopwatches);

         for (Vec3d vec : (Iterable<Vec3d>) (map.keySet())) {
            if (((Stopwatch)this.stopwatches.get(vec)).hasPassed(1000L)) {
               this.stopwatches.remove(vec);
            }
         }

         for (Vec3d vec2 : this.stopwatches.keySet()) {
            Box box = new Box(vec2.x, vec2.y, vec2.z, vec2.x + 0.01, vec2.y + 0.01, vec2.z + 0.01);
            RenderUtils.queueBoxOutline(event.getMatrices(), box, Color.YELLOW);
         }
      }
   }

   public boolean isBlockedContainerScreen(Screen screen) {
      return ((BoxReplenish)GGBoyClient.moduleManager.getModule(BoxReplenish.class)).isEnabled() && screen instanceof GenericContainerScreen
         ? false
         : screen instanceof AnvilScreen
            || screen instanceof CraftingScreen
            || screen instanceof CrafterScreen
            || screen instanceof CartographyTableScreen
            || screen instanceof GrindstoneScreen
            || screen instanceof SmithingScreen
            || screen instanceof LoomScreen
            || screen instanceof StonecutterScreen
            || screen instanceof EnchantmentScreen
            || screen instanceof FurnaceScreen
            || screen instanceof BlastFurnaceScreen
            || screen instanceof SmokerScreen
            || screen instanceof BrewingStandScreen
            || screen instanceof GenericContainerScreen
            || screen instanceof HopperScreen
            || screen instanceof Generic3x3ContainerScreen
            || screen instanceof BeaconScreen
            || screen instanceof LecternScreen;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.world != null) {
         for (UUID uUID : (Iterable<UUID>) (new ArrayList(this.map.keySet()))) {
            if (mc.world.getPlayers().stream().noneMatch(arg -> arg.getUuid().equals(uUID))) {
               this.map.remove(uUID);
            }
         }

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player.deathTime <= 0 && player.getHealth() > 0.0F) {
               this.list.remove(player.getUuid());
            } else if (!this.list.contains(player.getUuid())) {
               GGBoyClient.EVENT_BUS.post(new PlayerDeathEvent(player));
               this.list.add(player.getUuid());
               this.map.remove(player.getUuid());
            }
         }
      }
   }

   @Generated
   public Stopwatch getStopwatch() {
      return this.stopwatch;
   }

   @EventHandler(priority = Integer.MAX_VALUE)
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (mc.world != null && mc.player != null) {
         this.stepActive = false;
         if (sneakPacketSent) {
            if (sneakHoldTicks <= ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).sneakTick.getValue().intValue()) {
               sneakHoldTicks++;
               return;
            }

            if (!sneakReleased) {
               sneakReleased = true;
               return;
            }

            if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).sneakPlace.getValue().equals("Packet")) {
               mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
            } else if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).sneakPlace.getValue().equals("Truth")) {
               mc.options.sneakKey.setPressed(false);
            }

            sneakPacketSent = false;
            sneakHoldTicks = 0;
            sneakStartTick = -999;
         }
      }
   }

   public void setSneakPacketState(boolean flag) {
      if (flag) {
         if (sneakStartTick == -999) {
            sneakStartTick = this.tickCounter;
         }

         if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).sneakPlace.getValue().equals("Packet")) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.PRESS_SHIFT_KEY));
         } else if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).sneakPlace.getValue().equals("Truth")) {
            mc.options.sneakKey.setPressed(true);
         }

         if (!((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).sneakPlace.getValue().equals("None")) {
            sneakPacketSent = true;
            sneakReleased = false;
            sneakHoldTicks = 0;
         }
      }
   }

   public PlayerTracker() {
      GGBoyClient.EVENT_BUS.subscribe(this);
      BlockPos ORIGIN = BlockPos.ORIGIN;
      TreeSet treeSet = new TreeSet(
         (arg, arg2) -> {
            if (((BlockPos) arg).equals(((BlockPos) arg2))) {
               return 0;
            } else {
               int i = Double.compare(ORIGIN.getSquaredDistance(((BlockPos) arg)), ORIGIN.getSquaredDistance(((BlockPos) arg2)));
               if (i == 0) {
                  i = Integer.compare(
                     Math.abs(((BlockPos) arg).getX()) + Math.abs(((BlockPos) arg).getY()) + Math.abs(((BlockPos) arg).getZ()),
                     Math.abs(((BlockPos) arg2).getX()) + Math.abs(((BlockPos) arg2).getY()) + Math.abs(((BlockPos) arg2).getZ())
                  );
               }

               return i == 0 ? 1 : i;
            }
         }
      );

      for (int i2 = ORIGIN.getX() - 100; i2 <= ORIGIN.getX() + 100; i2++) {
         for (int j = ORIGIN.getZ() - 100; j <= ORIGIN.getZ() + 100; j++) {
            for (int k = ORIGIN.getY() - 100; k < ORIGIN.getY() + 100; k++) {
               double d = (ORIGIN.getX() - i2) * (ORIGIN.getX() - i2)
                  + (ORIGIN.getZ() - j) * (ORIGIN.getZ() - j)
                  + (ORIGIN.getY() - k) * (ORIGIN.getY() - k);
               if (d < MathHelper.square(100)) {
                  treeSet.add(new BlockPos(i2, k, j));
               }
            }
         }
      }

      int i3 = 0;
      int i4 = 0;

      for (BlockPos pos : (Iterable<BlockPos>) (treeSet)) {
         if (Math.sqrt(ORIGIN.getSquaredDistance(pos)) > i4) {
            reachLookup[i4++] = i3;
         }

         vectors[i3++] = pos;
      }
   }

   public double getAverageSpeed() {
      if (this.speedSamples.size() == 0) {
         return PlayerUtils.getCurrentSpeed();
      } else {
         double d = 0.0;

         for (Double doubleValue : this.speedSamples) {
            d += doubleValue;
         }

         return d / this.speedSamples.size();
      }
   }

   @EventHandler(priority = Integer.MAX_VALUE)
   public void onPacketSend(PacketSendEvent event) {
      if (mc.world != null && mc.player != null) {
         if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).limitStopPacket.getValue()
            && !mc.player.isGliding()
            && !((Criticals)GGBoyClient.moduleManager.getModule(Criticals.class)).isEnabled()
            && event.getPacket() instanceof PlayerActionC2SPacket arg
            && arg.getAction() == Action.STOP_DESTROY_BLOCK) {
            BlockPos pos = arg.getPos();
            PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
            if (!packetMine.isEnabled()
               || (packetMine.secondaryTask == null || !packetMine.secondaryTask.pos.equals(pos))
                  && (packetMine.packetMineTask == null || !packetMine.packetMineTask.pos.equals(pos))
                  && (PacketMine.rebreakTask == null || !PacketMine.rebreakTask.pos.equals(pos))) {
               if (this.stepActive && (pos.equals(mc.player.getBlockPos().down()) || pos.equals(mc.player.getBlockPos()))) {
                  event.setCancelled(true);
               }
            } else {
               this.stepActive = true;
            }

            if (!this.stepActive) {
               this.stepActive = true;
            }
         }

         if (event.getPacket() instanceof ClientCommandC2SPacket arg2 && arg2.getMode() == Mode.RELEASE_SHIFT_KEY) {
            sneakPacketSent = false;
            sneakHoldTicks = 0;
            sneakStartTick = -999;
         }
      }
   }

   @Generated
   public float getTimerSpeed() {
      return this.timerSpeed;
   }

   @EventHandler
   public void onEntityMove(EntityMoveEvent event) {
      if (mc.player != null && mc.world != null) {
         this.lastX = mc.player.getX();
         this.lastY = mc.player.getY();
         this.lastZ = mc.player.getZ();
      }
   }

   @Generated
   public void setTimerSpeed(float f) {
      this.timerSpeed = f;
   }

   public int lookupReach(double d) {
      return reachLookup[MathHelper.clamp((int)Math.ceil(d), 0, reachLookup.length)];
   }

   @Generated
   public Map getMap() {
      return this.map;
   }

   public Vec3i getOffsetVector(int i) {
      return vectors[i];
   }

   @EventHandler
   public void onOpenScreen(OpenScreenEvent event) {
      if (mc.player != null && mc.world != null) {
         sneakPacketSent = false;
         sneakHoldTicks = 0;
         sneakStartTick = -999;
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (mc.world != null) {
         if (event.getPacket() instanceof EntityStatusS2CPacket arg && arg.getStatus() == 35) {
            if (!(arg.getEntity(mc.world) instanceof PlayerEntity player)) {
               return;
            }

            int i = (Integer)this.map.getOrDefault(player.getUuid(), 0);
            this.map.put(player.getUuid(), ++i);
            GGBoyClient.EVENT_BUS.post(new TotemPopEvent(player, i));
         }

         if (event.getPacket() instanceof OpenScreenS2CPacket arg2
            && !this.isBlockedContainerScreen(mc.currentScreen)
            && !((BaritoneHelper)GGBoyClient.moduleManager.getModule(BaritoneHelper.class)).isEnabled()) {
            ScreenHandler screenHandler = arg2.getScreenHandlerType().create(arg2.getSyncId(), mc.player.getInventory());
            if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).noPlaceScreenEnable.getValue()
               && !this.sneakTimer.hasElapsedMillis(((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).noOpenTime.getValue().floatValue() * 100.0F)
               && this.isBlockedContainerHandler(screenHandler)) {
               mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(arg2.getSyncId()));
               screenHandler.onClosed(mc.player);
               event.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(priority = Integer.MAX_VALUE)
   public void onTickCounterUpdate(ClientTickEvent event) {
      if (this.tickCounter == 10000) {
         this.tickCounter = 0;
      } else {
         this.tickCounter++;
      }

      if (mc.player != null) {
         if (this.speedSamples.size() == 5) {
            this.speedSamples.remove(0);
         }

         double d = PlayerUtils.getCurrentSpeed();
         if (d != 0.0) {
            this.speedSamples.add(d);
         }
      }
   }

   public boolean isBlockedContainerHandler(ScreenHandler screenHandler) {
      return ((BoxReplenish)GGBoyClient.moduleManager.getModule(BoxReplenish.class)).isEnabled() && screenHandler instanceof GenericContainerScreenHandler
         ? false
         : screenHandler instanceof AnvilScreenHandler
            || screenHandler instanceof CraftingScreenHandler
            || screenHandler instanceof CrafterScreenHandler
            || screenHandler instanceof CartographyTableScreenHandler
            || screenHandler instanceof GrindstoneScreenHandler
            || screenHandler instanceof SmithingScreenHandler
            || screenHandler instanceof LoomScreenHandler
            || screenHandler instanceof StonecutterScreenHandler
            || screenHandler instanceof EnchantmentScreenHandler
            || screenHandler instanceof FurnaceScreenHandler
            || screenHandler instanceof BlastFurnaceScreenHandler
            || screenHandler instanceof SmokerScreenHandler
            || screenHandler instanceof BrewingStandScreenHandler
            || screenHandler instanceof GenericContainerScreenHandler
            || screenHandler instanceof HopperScreenHandler
            || screenHandler instanceof Generic3x3ContainerScreenHandler
            || screenHandler instanceof BeaconScreenHandler
            || screenHandler instanceof LecternScreenHandler;
   }
}
