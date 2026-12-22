package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.GrimHoleFillMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class GrimHoleFill extends Module {
   public ModeSetting mode;
   public NumberSetting targetRange;
   public NumberSetting placeRange;
   public NumberSetting holeRange;
   public BooleanSetting pauseOnUse;
   public BooleanSetting onlyMainHand;
   public NumberSetting placeDelay;
   public NumberSetting placeNums;
   public BooleanSetting pauseOnFly;
   public BooleanSetting mineIgnore;
   public BooleanSetting onlyObsdian;
   public BooleanSetting holeCheck;
   public BooleanSetting render;
   public ColorSetting fillColor;
   public ColorSetting outlineColor;
   public List<PlayerEntity> players;
   public List<BlockPos> positions;
   public Stopwatch stopwatch;

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.pauseOnFly.getValue()
            || !mc.player.isGliding()
               && (
                  !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                     || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
               )) {
            if (!((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).isEnabled() || PlayerUtils.isSurrounded(mc.player)) {
               if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
                  if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()) {
                     Class<FlyOnFirstTime> classValue = FlyOnFirstTime.class;
                     if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue)).armorFly.getValue() && PlayerUtils.isInSolidBlock(mc.player)) {
                        return;
                     }
                  }

                  if (!this.pauseOnUse.getValue()
                     || this.onlyMainHand.getValue()
                     || !mc.player.isUsingItem()
                        && (
                           !mc.options.useKey.isPressed()
                              || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                        )
                        && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
                     if (!this.pauseOnUse.getValue()
                        || !this.onlyMainHand.getValue()
                        || !mc.player.isUsingItem()
                        || !mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
                        this.players.clear();
                        Iterator iterator = mc.world.getEntities().iterator();

                        while (iterator.hasNext()) {
                           Entity entity = (Entity)iterator.next();
                           if (entity instanceof PlayerEntity
                              && entity != mc.player
                              && entity.getPos().distanceTo(mc.player.getPos()) <= this.targetRange.getValue().floatValue()
                              && !GGBoyClient.friendManager.isFriend(entity.getName().getString())
                              && entity.getPose() != EntityPose.SWIMMING
                              && !mc.world.getBlockState(entity.getBlockPos()).isFullCube(mc.world, entity.getBlockPos())) {
                              this.players.add((PlayerEntity)entity);
                           }
                        }

                        if (this.players.size() != 0) {
                           if (this.stopwatch.hasPassed(this.placeDelay.getValue().intValue())) {
                              this.positions.clear();
                              iterator = this.players.iterator();

                              while (iterator.hasNext()) {
                                 PlayerEntity player = (PlayerEntity)iterator.next();
                                 if (this.mode.getValue().equals(GrimHoleFillMode.HOLE.name())) {
                                    ArrayList list = MiningUtils.getBlocksInRadius(this.holeRange.getValue().floatValue(), player.getBlockPos().toCenterPos());

                                    for (BlockPos pos : (Iterable<BlockPos>) (list)) {
                                       if (MiningUtils.isSurroundOrBedrock(pos, this.holeCheck.getValue())) {
                                          if (PlacementUtils.hasPlaceDirection(pos.up().up(), true)
                                             && !this.positions.contains(pos.up().up())
                                             && mc.world.getBlockState(pos.up().up()).isReplaceable()) {
                                             this.positions.add(pos.up().up());
                                          } else if (PlacementUtils.hasPlaceDirection(pos, true)
                                             && !this.positions.contains(pos)
                                             && mc.world.getBlockState(pos).isReplaceable()) {
                                             this.positions.add(pos);
                                          }
                                       }
                                    }
                                 }

                                 if (this.mode.getValue().equals(GrimHoleFillMode.FOOT.name())) {
                                    double d = player.getPos().x - player.prevX;
                                    double d2 = player.getPos().z - player.prevZ;
                                    BlockPos down = player.getBlockPos().down();
                                    if (PlacementUtils.hasPlaceDirection(down, true) && !this.positions.contains(down) && mc.world.getBlockState(down).isReplaceable()
                                       )
                                     {
                                       this.positions.add(down);
                                    }

                                    if (d2 < 0.0
                                       && PlacementUtils.hasPlaceDirection(down.north(), true)
                                       && !this.positions.contains(down.north())
                                       && mc.world.getBlockState(down.north()).isReplaceable()) {
                                       this.positions.add(down.north());
                                    }

                                    if (d2 > 0.0
                                       && PlacementUtils.hasPlaceDirection(down.south(), true)
                                       && !this.positions.contains(down.south())
                                       && mc.world.getBlockState(down.south()).isReplaceable()) {
                                       this.positions.add(down.south());
                                    }

                                    if (d < 0.0
                                       && PlacementUtils.hasPlaceDirection(down.west(), true)
                                       && !this.positions.contains(down.west())
                                       && mc.world.getBlockState(down.west()).isReplaceable()) {
                                       this.positions.add(down.west());
                                    }

                                    if (d > 0.0
                                       && PlacementUtils.hasPlaceDirection(down.east(), true)
                                       && !this.positions.contains(down.east())
                                       && mc.world.getBlockState(down.east()).isReplaceable()) {
                                       List positions = this.positions;
                                       BlockPos east = down.east();
                                       positions.add(east);
                                    }

                                    if (d < 0.0
                                       && d2 < 0.0
                                       && PlacementUtils.hasPlaceDirection(down.north().west(), true)
                                       && !this.positions.contains(down.north().west())) {
                                       ClientWorld world = mc.world;
                                       BlockPos west = down.north().west();
                                       if (world.getBlockState(west).isReplaceable()) {
                                          this.positions.add(down.north().west());
                                       }
                                    }

                                    if (d < 0.0
                                       && d2 > 0.0
                                       && PlacementUtils.hasPlaceDirection(down.west().south(), true)
                                       && !this.positions.contains(down.west().south())
                                       && mc.world.getBlockState(down.west().south()).isReplaceable()) {
                                       this.positions.add(down.west().south());
                                    }

                                    if (d > 0.0
                                       && d2 < 0.0
                                       && PlacementUtils.hasPlaceDirection(down.east().north(), true)
                                       && !this.positions.contains(down.east().north())) {
                                       ClientWorld world2 = mc.world;
                                       BlockPos north = down.east().north();
                                       if (world2.getBlockState(north).isReplaceable()) {
                                          this.positions.add(down.east().north());
                                       }
                                    }

                                    if (d > 0.0
                                       && d2 > 0.0
                                       && PlacementUtils.hasPlaceDirection(down.east().south(), true)
                                       && !this.positions.contains(down.east().south())
                                       && mc.world.getBlockState(down.east().south()).isReplaceable()) {
                                       List positions2 = this.positions;
                                       BlockPos south = down.east().south();
                                       positions2.add(south);
                                    }
                                 }
                              }

                              if (this.positions.size() != 0) {
                                 Stream stream = this.positions.stream();
                                 Predicate predicate = arg -> PlayerUtils.distanceTo(((BlockPos) arg).toCenterPos()) <= this.placeRange.getValue().floatValue();
                                 this.positions = (List<BlockPos>)stream.filter(predicate).collect(Collectors.toList());
                                 int i = Math.min(this.positions.size(), this.placeNums.getValue().intValue());
                                 int i2 = mc.player.getInventory().selectedSlot;
                                 PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);

                                 for (int i3 = 0; i3 < i; i3++) {
                                    if (this.mineIgnore.getValue() && packetMine.isEnabled()) {
                                       if (packetMine.packetMineTask != null && packetMine.packetMineTask.pos.equals(this.positions.get(i3))) {
                                          continue;
                                       }

                                       if (PacketMine.rebreakTask != null) {
                                          BlockPos pos2 = PacketMine.rebreakTask.pos;
                                          Object obj = this.positions.get(i3);
                                          if (pos2.equals(obj)) {
                                             continue;
                                          }
                                       }
                                    }

                                    int i4 = InventoryUtils.findItemsInHandOrHotbar(Items.OBSIDIAN).slot();
                                    if (i4 == -1) {
                                       if (this.onlyObsdian.getValue()) {
                                          return;
                                       }

                                       i4 = InventoryUtils.findItemsInHandOrHotbar(Items.ENDER_CHEST).slot();
                                       if (i4 == -1) {
                                          return;
                                       }
                                    }

                                    InventoryUtils.selectHotbarSlot(i4);
                                    PlacementUtils.canPlaceAt((BlockPos)this.positions.get(i3));
                                    InventoryUtils.selectHotbarSlot(i2);
                                    this.stopwatch.reset();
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
   public void onRender3D(Render3DEvent event) {
      if (this.isInWorld()) {
         if (this.render.getValue() && this.positions.size() > 0) {
            List positions = this.positions;

            for (BlockPos pos : (Iterable<BlockPos>) (positions)) {
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos), this.fillColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos), this.outlineColor.getColor());
            }
         }
      }
   }

   public GrimHoleFill() {
      super("GrimHoleFill", "Grim洞口填充", ModuleCategory.COMBAT);
      String s = GrimHoleFillMode.FOOT.name();
      Stream stream = Arrays.stream(GrimHoleFillMode.values());
      Function function = refArg -> ((Enum) refArg).name();
      this.mode = new ModeSetting("Mode", "模式", s, (String[])((List)stream.map(function).collect(Collectors.toList())).toArray(new String[0]));
      this.targetRange = new NumberSetting("TargetRange", "目标距离.", 16.0F, 0.1F, 20.0F);
      this.placeRange = new NumberSetting("PlaceRange", "放置距离.", 4.0F, 0.1F, 6.0F);
      this.holeRange = new NumberSetting("HoleRange", "洞口距离敌人距离.", new ModeVisibility(this.mode, GrimHoleFillMode.HOLE.name()), 4.0F, 0, 6.0F);
      this.pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时暂停", true);
      this.onlyMainHand = new BooleanSetting("OnlyMainHand", "只有主手吃东西时才暂停", new BooleanVisibility(this.pauseOnUse, true), false);
      this.placeDelay = new NumberSetting("PlaceDelay", "放置延迟", 0, 0, 500);
      this.placeNums = new NumberSetting("PlaceNums", "放置数量", 1, 1, 10);
      this.pauseOnFly = new BooleanSetting("PauseOnFly", "飞行时停止", true);
      this.mineIgnore = new BooleanSetting("MineIgnore", "挖掘忽视", true);
      this.onlyObsdian = new BooleanSetting("OnlyObsdian", "只放黑曜石", true);
      this.holeCheck = new BooleanSetting("HoleCheck", "只有由黑曜石或者基岩组成的洞才算洞口", new ModeVisibility(this.mode, GrimHoleFillMode.HOLE.name()), false);
      this.render = new BooleanSetting("Render", "渲染", true);
      this.fillColor = new ColorSetting("FillColor", "面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
      this.outlineColor = new ColorSetting("OutlineColor", "方框颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue120());
      this.players = new ArrayList();
      this.positions = new ArrayList();
      this.stopwatch = new Stopwatch();
      this.setDescription("Grim洞口填充");
   }
}
