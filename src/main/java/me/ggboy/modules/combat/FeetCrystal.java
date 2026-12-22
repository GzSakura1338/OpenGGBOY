package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PacketSentEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.FeetCrystalBlock;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Blocks;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class FeetCrystal extends Module {
   public ModeSetting blockMode = new ModeSetting(
      "BlockMode", "赛脚方块", FeetCrystalBlock.GLASS.name(), (String[])Arrays.stream(FeetCrystalBlock.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting range = new NumberSetting("Range", "放置范围", 4.5F, 1.0F, 6.0F);
   public NumberSetting breakDelay = new NumberSetting("BreakDelay", "破坏延迟", 1.0F, 0.0F, 10.0F);
   public NumberSetting placeDelay = new NumberSetting("PlaceDelay", "放置延迟", 1.0F, 0.0F, 10.0F);
   public BooleanSetting fwCheck = new BooleanSetting("fwCheck", "烟花检测", true);
   public BooleanSetting pauseOnUse = new BooleanSetting("pauseOnUse", "使用时暂停", true);
   public BooleanSetting onlyMainHand = new BooleanSetting("onlyMainHand", "只有主手使用时暂停", new BooleanVisibility(this.pauseOnUse, true), true);
   public List list = new ArrayList();
   public List list2 = new ArrayList();
   public ConcurrentHashMap<Object, Stopwatch> stopwatches = new ConcurrentHashMap<>();
   public Stopwatch stopwatch = new Stopwatch();

   @Override
   public void onEnable() {
      this.list.clear();
      this.list2.clear();
      this.stopwatches.clear();
      this.stopwatch.reset();
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerActionC2SPacket arg
         && arg.getAction().equals(Action.START_DESTROY_BLOCK)
         && this.stopwatches.containsKey(arg.getPos())) {
         this.stopwatches.remove(arg.getPos());
      }

      if (event.getPacket() instanceof PlayerActionC2SPacket arg2 && arg2.getAction().equals(Action.STOP_DESTROY_BLOCK)) {
         if (this.pauseOnUse.getValue() && !this.onlyMainHand.getValue()) {
            if (mc.player.isUsingItem()
               || mc.options.useKey.isPressed() && mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) != null) {
               return;
            }

            ComponentMap components = mc.player.getOffHandStack().getItem().getComponents();
            ComponentType FOOD = DataComponentTypes.FOOD;
            if (components.get(FOOD) != null) {
               return;
            }
         }

         if (this.pauseOnUse.getValue()
            && this.onlyMainHand.getValue()
            && mc.player.isUsingItem()
            && mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
            return;
         }

         this.list.clear();

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (PlayerUtils.distanceTo(player) < 10.0 && player != mc.player && !GGBoyClient.friendManager.isFriend(player.getName().getString())) {
               this.list.add(player);
            }
         }

         if (this.list.isEmpty()) {
            return;
         }

         if (this.isValidCrystalPos(this.list, arg2.getPos())) {
            if (mc.world.getBlockState(arg2.getPos()).getBlock().asItem().equals(FeetCrystalBlock.valueOf(this.blockMode.getValue()).getItem())) {
               if (this.fwCheck.getValue()
                  && !mc.world
                     .getEntitiesByClass(FireworkRocketEntity.class, new Box(arg2.getPos()), arg3 -> arg3 instanceof FireworkRocketEntity)
                     .isEmpty()) {
                  event.setCancelled(true);
               }

               if (this.stopwatches.containsKey(arg2.getPos())) {
                  if (!((Stopwatch)this.stopwatches.get(arg2.getPos())).hasElapsedMillis(this.breakDelay.getValue().floatValue() * 100.0F)) {
                     event.setCancelled(true);
                  }
               } else {
                  this.stopwatches.put(arg2.getPos(), new Stopwatch());
               }
            } else if (this.stopwatches.containsKey(arg2.getPos())) {
               ((Stopwatch)this.stopwatches.get(arg2.getPos())).reset();
            } else {
               this.stopwatches.put(arg2.getPos(), new Stopwatch());
            }
         }
      }
   }

   public boolean isValidCrystalPos(List list, BlockPos pos) {
      if (PlayerUtils.eyeDistanceTo(pos) > this.range.getValue().floatValue()) {
         return false;
      } else if (mc.world.getBlockState(pos.down()).getBlock() != Blocks.BEDROCK
         && mc.world.getBlockState(pos.down()).getBlock() != Blocks.OBSIDIAN) {
         return false;
      } else {
         for (PlayerEntity player : (Iterable<PlayerEntity>) (list)) {
            if (PlayerUtils.getSurroundPositions(player).contains(pos)) {
               return true;
            }
         }

         return false;
      }
   }

   public void placeCrystalAt(BlockPos pos) {
      if (pos != null) {
         Direction direction = PlayerUtils.getClosestFacing(pos);
         int i = mc.player.getInventory().selectedSlot;
         int i2 = InventoryUtils.findItemsInHandOrHotbar(Items.END_CRYSTAL).slot();
         if (i2 == -1) {
            i2 = InventoryUtils.findInMainInventory(Items.END_CRYSTAL).slot();
         }

         if (i2 != -1) {
            if (i2 < 9) {
               InventoryUtils.selectHotbarSlot(i2);
            } else {
               InventoryUtils.swapWithSelectedSlot(i2);
            }

            PlacementUtils.interactBlock(pos, direction, true, Hand.MAIN_HAND, SwingMode.All);
            if (i2 < 9) {
               InventoryUtils.selectHotbarSlot(i);
            } else {
               InventoryUtils.swapWithSelectedSlot(i2);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.list.clear();
      this.list2.clear();
      this.stopwatches.clear();
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.stopwatches.isEmpty()) {
            this.stopwatches.keySet().removeIf(arg -> PlayerUtils.eyeDistanceTo(((BlockPos) arg)) > this.range.getValue().floatValue());
         }
      }
   }

   public FeetCrystal() {
      super("FeetCrystal", "赛脚水晶", ModuleCategory.COMBAT);
      this.setDescription("赛脚水晶");
   }

   @EventHandler
   public void onPacketSent(PacketSentEvent event) {
      if (event.getPacket() instanceof PlayerActionC2SPacket arg && arg.getAction().equals(Action.STOP_DESTROY_BLOCK)) {
         if (this.pauseOnUse.getValue()
            && !this.onlyMainHand.getValue()
            && (
               mc.player.isUsingItem()
                  || mc.options.useKey.isPressed() && mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) != null
                  || mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) != null
            )) {
            return;
         }

         if (this.pauseOnUse.getValue() && this.onlyMainHand.getValue() && mc.player.isUsingItem()) {
            Hand activeHand = mc.player.getActiveHand();
            Hand MAIN_HAND = Hand.MAIN_HAND;
            if (activeHand.equals(MAIN_HAND)) {
               return;
            }
         }

         this.list2.clear();
         Iterator iterator = mc.world.getPlayers().iterator();

         while (iterator.hasNext()) {
            PlayerEntity player = (PlayerEntity)iterator.next();
            if (PlayerUtils.distanceTo(player) < 10.0 && player != mc.player && !GGBoyClient.friendManager.isFriend(player.getName().getString())) {
               this.list2.add(player);
            }
         }

         if (this.list2.isEmpty()) {
            return;
         }

         if (this.isValidCrystalPos(this.list2, arg.getPos())) {
            if (mc.world.getBlockState(arg.getPos()).getBlock().asItem().equals(FeetCrystalBlock.valueOf(this.blockMode.getValue()).getItem())) {
               this.placeCrystalAt(arg.getPos().down());
               if (this.stopwatches.containsKey(arg.getPos())) {
                  ((Stopwatch)this.stopwatches.get(arg.getPos())).reset();
               }
            } else if (this.stopwatches.containsKey(arg.getPos()) && this.stopwatch.hasElapsedMillis(100.0F * this.placeDelay.getValue().floatValue())) {
               this.placeSurroundBlock(arg.getPos());
               this.stopwatch.reset();
            }
         }
      }
   }

   public void placeSurroundBlock(BlockPos pos) {
      int i = mc.player.getInventory().selectedSlot;
      int i2 = InventoryUtils.findItemsInHandOrHotbar(FeetCrystalBlock.valueOf(this.blockMode.getValue()).getItem()).slot();
      if (i2 == -1) {
         i2 = InventoryUtils.findInMainInventory(FeetCrystalBlock.valueOf(this.blockMode.getValue()).getItem()).slot();
      }

      if (i2 != -1) {
         if (i2 < 9) {
            InventoryUtils.selectHotbarSlot(i2);
         } else {
            InventoryUtils.swapWithSelectedSlot(i2);
         }

         PlacementUtils.canPlaceAt(pos);
         if (i2 < 9) {
            InventoryUtils.selectHotbarSlot(i);
         } else {
            InventoryUtils.swapWithSelectedSlot(i2);
         }
      }
   }
}
