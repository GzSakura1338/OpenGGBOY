package me.ggboy.modules.player;

import baritone.api.BaritoneAPI;
import java.util.ArrayList;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.AutoMineSandItem;
import me.ggboy.modules.modes.AutoMineSandStep;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.MiningUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class AutoMineSand extends Module {
   private AutoMineSandStep autoMineSandStep = AutoMineSandStep.FindSupplyBox;
   private boolean needDepositSand = false;
   private boolean checkedSupply = false;
   private boolean supplyReady = false;
   private ArrayList<BlockPos> positions = new ArrayList<>();
   private ArrayList<BlockPos> nearbyShulkers = new ArrayList<>();
   private ArrayList<BlockPos> sandPositions = new ArrayList<>();
   private ArrayList<BlockPos> cachedSandPositions = new ArrayList<>();
   private BlockPos pos = null;
   public BooleanSetting dropGarbage = new BooleanSetting("dropGarbage", "自动丢垃圾", true);
   public NumberSetting shulckerRange = new NumberSetting("Shulcker_range", "检索潜影盒范围", 3.0F, 3.0F, 30.0F);
   public BooleanSetting autoSupply = new BooleanSetting("autoSupply", "自动补给", true);
   public StringSetting supplyBoxName = new StringSetting("supply_box_name", "补给箱名称", new BooleanVisibility(this.autoSupply, true), "123");
   public NumberSetting totemNums = new NumberSetting("totem_nums", "图腾数量低于这个值开始补给", new BooleanVisibility(this.autoSupply, true), 2, 1, 10);
   public NumberSetting shovelDemage = new NumberSetting("shovel_demage", "铲子耐久度低于这个值开始补给", new BooleanVisibility(this.autoSupply, true), 20, 20, 100);
   public NumberSetting footCounts = new NumberSetting("foot_counts", "食物数量低于这个值开始补给", new BooleanVisibility(this.autoSupply, true), 10, 1, 64);
   public BooleanSetting autoLog = new BooleanSetting("AutoLog", "挖完自动退出游戏", false);
   public BooleanSetting withNuker = new BooleanSetting("WithNuker", "自动开/关 nuker", true);
   public BooleanSetting render = new BooleanSetting("render", "渲染", true);
   public ColorSetting sideColor = new ColorSetting("sideColor", "装沙潜影盒面颜色", ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("lineColor", "装沙潜影盒边框线颜色", ColorUtil.getLightBlue());
   public ColorSetting supplySideColor = new ColorSetting("supplySideColor", "补给潜影盒面颜色", ColorUtil.getLightBlue());
   public ColorSetting supplylineColor = new ColorSetting("supplylineColor", "补给潜影盒边框线颜色", ColorUtil.getLightBlue());
   private boolean boxOpened = false;
   private AutoMineSandItem autoMineSandItem = AutoMineSandItem.Shovel;
   private static boolean sandTaskActive = false;
   private int transferStage = 1;
   private int sourceSlot = -1;
   private int targetSlot = -1;

   public AutoMineSand() {
      super("AutoMineSand", "自动挖沙", ModuleCategory.PLAYER);
      this.setDescription("自动挖沙");
   }

   public AutoMineSandItem getNeededSupplyItem() {
      int i = 0;
      int i2 = 0;

      do {
         if (mc.player.getInventory().getStack(i2).getItem() == Items.BREAD
            || mc.player.getInventory().getStack(i2).getItem() == Items.GOLDEN_CARROT) {
            i += mc.player.getInventory().getStack(i2).getCount();
         }
      } while (++i2 < 36);

      if (i < this.footCounts.getValue().intValue()) {
         return AutoMineSandItem.Food;
      } else if (!this.hasAnyShovel()) {
         return AutoMineSandItem.Shovel;
      } else {
         boolean flag = true;
         int i3 = 0;

         do {
            if (mc.player.getInventory().getStack(i3).getItem() instanceof ShovelItem
               && mc.player.getInventory().getStack(i3).getMaxDamage() - mc.player.getInventory().getStack(i3).getDamage()
                  > this.shovelDemage.getValue().intValue()) {
               flag = false;
            }
         } while (++i3 < 36);

         if (flag) {
            return AutoMineSandItem.Shovel;
         } else {
            return InventoryUtils.findItems(Items.TOTEM_OF_UNDYING).count() < this.totemNums.getValue().intValue() ? AutoMineSandItem.Totem : null;
         }
      }
   }

   public void resetToSupply() {
      PathManagerProvider.getPathManager().cancelPathing();
      BaritoneAPI.getSettings().blocksToDisallowBreaking.reset();
      this.autoMineSandStep = AutoMineSandStep.FindSupplyBox;
      this.needDepositSand = false;
      this.checkedSupply = false;
      this.supplyReady = false;
      this.positions = new ArrayList();
      this.nearbyShulkers = new ArrayList();
      this.sandPositions = new ArrayList();
      this.cachedSandPositions = new ArrayList();
      this.pos = null;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue()) {
         if (this.positions.size() > 0) {
            for (int i = 0; i < this.positions.size(); i++) {
               double d = ((BlockPos)this.positions.get(i)).getX();
               double d2 = ((BlockPos)this.positions.get(i)).getY();
               double d3 = ((BlockPos)this.positions.get(i)).getZ();
               double d4 = ((BlockPos)this.positions.get(i)).getX() + 1;
               double d5 = ((BlockPos)this.positions.get(i)).getY() + 1;
               double d6 = ((BlockPos)this.positions.get(i)).getZ() + 1;
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.lineColor.getColor());
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.sideColor.getColor());
            }
         }

         if (this.sandPositions.size() > 0) {
            for (int j = 0; j < this.sandPositions.size(); j++) {
               double d7 = ((BlockPos)this.sandPositions.get(j)).getX();
               double d8 = ((BlockPos)this.sandPositions.get(j)).getY();
               double d9 = ((BlockPos)this.sandPositions.get(j)).getZ();
               double d10 = ((BlockPos)this.sandPositions.get(j)).getX() + 1;
               double d11 = ((BlockPos)this.sandPositions.get(j)).getY() + 1;
               double d12 = ((BlockPos)this.sandPositions.get(j)).getZ() + 1;
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.supplylineColor.getColor());
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.supplySideColor.getColor());
            }
         }
      }
   }

   private boolean hasPartialSandStack() {
      int i = 0;
      if (!mc.player.getInventory().getStack(i).isEmpty()) {
         if (mc.player.getInventory().getStack(i).getItem() == Items.SAND) {
            if (mc.player.getInventory().getStack(i).getCount() < 64) {
               return true;
            }

            i++;
         } else if (++i >= 36) {
            return false;
         }

         do {
            if (mc.player.getInventory().getStack(i).isEmpty()
               || mc.player.getInventory().getStack(i).getItem() == Items.SAND && mc.player.getInventory().getStack(i).getCount() < 64) {
               return true;
            }
         } while (++i < 36);

         return false;
      } else {
         return true;
      }
   }

   public boolean hasEnoughSupply(AutoMineSandItem autoMineSandItem, int i) {
      int i2 = 0;
      if (autoMineSandItem != AutoMineSandItem.Food) {
         if (autoMineSandItem != AutoMineSandItem.Totem) {
            return false;
         }

         if (InventoryUtils.findItems(Items.TOTEM_OF_UNDYING).count() >= i) {
            return true;
         }
      } else {
         label55: {
            int i3 = 0;
            if (mc.player.getInventory().getStack(i3).getItem() != Items.BREAD
               && mc.player.getInventory().getStack(i3).getItem() != Items.GOLDEN_CARROT) {
               i3++;
            } else {
               i2 += mc.player.getInventory().getStack(i3).getCount();
               if (++i3 >= 36) {
                  break label55;
               }
            }

            do {
               if (mc.player.getInventory().getStack(i3).getItem() == Items.BREAD
                  || mc.player.getInventory().getStack(i3).getItem() == Items.GOLDEN_CARROT) {
                  i2 += mc.player.getInventory().getStack(i3).getCount();
               }
            } while (++i3 < 36);
         }

         if (i2 >= i) {
            return true;
         }
      }

      return false;
   }

   public boolean canMergeContainerSand() {
      int i = 27;
      if (mc.player.currentScreenHandler.slots.get(i).getStack().getItem() == Items.SAND) {
         int i2 = 0;

         do {
            Item item = mc.player.currentScreenHandler.slots.get(i2).getStack().getItem();
            if (item == Items.AIR || item == Items.SAND && mc.player.currentScreenHandler.slots.get(i2).getStack().getCount() < 64) {
               return true;
            }
         } while (++i2 < 27);
      }

      i++;

      do {
         if (mc.player.currentScreenHandler.slots.get(i).getStack().getItem() == Items.SAND) {
            for (int i3 = 0; i3 < 27; i3++) {
               Item item2 = mc.player.currentScreenHandler.slots.get(i3).getStack().getItem();
               if (item2 == Items.AIR || item2 == Items.SAND && mc.player.currentScreenHandler.slots.get(i3).getStack().getCount() < 64) {
                  return true;
               }
            }
         }
      } while (++i < 63);

      return false;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      ArrayList<BlockPos> positions = null;
      AutoMineSand autoMineSand = null;
      AutoMineSandItem autoMineSandItem = null;
      label720: {
         label821: {
            label709:
            if (this.boxOpened) {
               if (this.autoMineSandItem == AutoMineSandItem.Food) {
                  ClientPlayerEntity player = mc.player;
                  SlotActionType QUICK_MOVE = SlotActionType.QUICK_MOVE;
                  int i = this.sourceSlot;
                  int i2 = mc.player.currentScreenHandler.syncId;
                  mc.interactionManager.clickSlot(i2, i, 0, QUICK_MOVE, player);
                  break label720;
               }

               int i3;
               int i4;
               ClientPlayerInteractionManager clientPlayerInteractionManager;
               label724: {
                  if (this.autoMineSandItem == AutoMineSandItem.Totem) {
                     if (this.transferStage == 1) {
                        break label821;
                     }

                     if (this.transferStage == 2) {
                        i3 = this.targetSlot;
                        i4 = mc.player.currentScreenHandler.syncId;
                        clientPlayerInteractionManager = mc.interactionManager;
                        break label724;
                     }
                  }

                  if (this.autoMineSandItem != AutoMineSandItem.Shovel) {
                     break label709;
                  }

                  if (this.transferStage == 1) {
                     break label821;
                  }

                  if (this.transferStage == 2) {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, this.targetSlot, 0, SlotActionType.PICKUP, mc.player);
                     this.transferStage = 3;
                     return;
                  }

                  if (this.transferStage != 3) {
                     break label709;
                  }

                  i3 = this.sourceSlot;
                  i4 = mc.player.currentScreenHandler.syncId;
                  clientPlayerInteractionManager = mc.interactionManager;
               }

               clientPlayerInteractionManager.clickSlot(i4, i3, 0, SlotActionType.PICKUP, mc.player);
               this.transferStage = 1;
               break label720;
            }

            BlockPos blockPos = mc.player.getBlockPos();
            if (!this.supplyReady) {
               this.positions = MiningUtils.findBlocksInRange(Blocks.SHULKER_BOX, this.shulckerRange.getValue().floatValue());
               this.nearbyShulkers = MiningUtils.findBlocksInRange(Blocks.SHULKER_BOX, this.shulckerRange.getValue().floatValue());
               if (this.positions.size() == 0) {
                  this.sendInfoMessage("当前范围内没有找到潜影盒");
                  this.setEnabled(false);
                  return;
               }

               this.pos = (BlockPos)this.positions.get(0);
               this.supplyReady = true;
            }

            if (!this.withNuker.getValue() && ((Nuker)GGBoyClient.moduleManager.getModule(Nuker.class)).isEnabled()) {
               ((Nuker)GGBoyClient.moduleManager.getModule(Nuker.class)).setEnabled(true);
            }

            label692:
            if (this.dropGarbage.getValue()) {
               int i5 = 0;
               Item item = mc.player.getInventory().getStack(i5).getItem();
               if (item != Items.STICK
                  && item != Items.SANDSTONE
                  && item != Items.ARROW
                  && item != Items.BOW
                  && item != Items.ROTTEN_FLESH
                  && item != Items.CACTUS
                  && item != Items.STRING
                  && item != Items.SPIDER_EYE
                  && item != Items.FEATHER
                  && item != Items.CHICKEN
                  && item != Items.COOKED_CHICKEN
                  && item != Items.REDSTONE
                  && item != Items.GLOWSTONE_DUST
                  && item != Items.GUNPOWDER
                  && item != Items.BONE
                  && item != Items.DIRT
                  && item != Items.COBBLESTONE
                  && item != Items.STONE
                  && item != Items.BAKED_POTATO
                  && item != Items.CARROT
                  && item != Items.POTATO
                  && item != Items.POISONOUS_POTATO
                  && item != Items.SUGAR
                  && item != Items.COOKED_RABBIT
                  && item != Items.RABBIT
                  && item != Items.RABBIT_FOOT
                  && item != Items.GOLDEN_LEGGINGS
                  && item != Items.GOLDEN_HELMET
                  && item != Items.GOLDEN_CHESTPLATE
                  && item != Items.GOLDEN_BOOTS
                  && item != Items.LEATHER_LEGGINGS
                  && item != Items.LEATHER_HELMET
                  && item != Items.LEATHER_CHESTPLATE
                  && item != Items.LEATHER_BOOTS
                  && item != Items.CHAINMAIL_LEGGINGS
                  && item != Items.CHAINMAIL_HELMET
                  && item != Items.CHAINMAIL_CHESTPLATE
                  && item != Items.CHAINMAIL_BOOTS
                  && item != Items.RABBIT_HIDE) {
                  i5++;
               } else {
                  InventoryUtils.throwClick().quickClickSlot(i5);
                  if (++i5 >= 36) {
                     break label692;
                  }
               }

               do {
                  item = mc.player.getInventory().getStack(i5).getItem();
                  if (item == Items.STICK
                     || item == Items.SANDSTONE
                     || item == Items.ARROW
                     || item == Items.BOW
                     || item == Items.ROTTEN_FLESH
                     || item == Items.CACTUS
                     || item == Items.STRING
                     || item == Items.SPIDER_EYE
                     || item == Items.FEATHER
                     || item == Items.CHICKEN
                     || item == Items.COOKED_CHICKEN
                     || item == Items.REDSTONE
                     || item == Items.GLOWSTONE_DUST
                     || item == Items.GUNPOWDER
                     || item == Items.BONE
                     || item == Items.DIRT
                     || item == Items.COBBLESTONE
                     || item == Items.STONE
                     || item == Items.BAKED_POTATO
                     || item == Items.CARROT
                     || item == Items.POTATO
                     || item == Items.POISONOUS_POTATO
                     || item == Items.SUGAR
                     || item == Items.COOKED_RABBIT
                     || item == Items.RABBIT
                     || item == Items.RABBIT_FOOT
                     || item == Items.GOLDEN_LEGGINGS
                     || item == Items.GOLDEN_HELMET
                     || item == Items.GOLDEN_CHESTPLATE
                     || item == Items.GOLDEN_BOOTS
                     || item == Items.LEATHER_LEGGINGS
                     || item == Items.LEATHER_HELMET
                     || item == Items.LEATHER_CHESTPLATE
                     || item == Items.LEATHER_BOOTS
                     || item == Items.CHAINMAIL_LEGGINGS
                     || item == Items.CHAINMAIL_HELMET
                     || item == Items.CHAINMAIL_CHESTPLATE
                     || item == Items.CHAINMAIL_BOOTS
                     || item == Items.RABBIT_HIDE) {
                     InventoryUtils.throwClick().quickClickSlot(i5);
                  }
               } while (++i5 < 36);
            }

            label822: {
               label823: {
                  ClientPlayerEntity player2;
                  BlockHitResult hitResult;
                  Hand hand;
                  ClientPlayerInteractionManager clientPlayerInteractionManager2;
                  label824: {
                     label825: {
                        label597: {
                           AutoMineSand autoMineSand2;
                           String s;
                           switch (this.autoMineSandStep) {
                              case FindSupplyBox:
                                 if (mc.currentScreen instanceof ShulkerBoxScreen) {
                                    mc.currentScreen.close();
                                 }

                                 if (this.nearbyShulkers.size() != 0 && this.autoSupply.getValue()) {
                                    if (!this.checkedSupply) {
                                       PathManagerProvider.getPathManager().pathTo((BlockPos)this.nearbyShulkers.get(0));
                                       this.checkedSupply = true;
                                    }

                                    BlockPos blockPos2 = mc.player.getBlockPos();
                                    if (Math.abs(((BlockPos)this.nearbyShulkers.get(0)).getX() - blockPos2.getX()) == 1
                                          && ((BlockPos)this.nearbyShulkers.get(0)).getZ() - blockPos2.getZ() == 0
                                       || ((BlockPos)this.nearbyShulkers.get(0)).getX() - blockPos2.getX() == 0
                                          && Math.abs(((BlockPos)this.nearbyShulkers.get(0)).getZ() - blockPos2.getZ()) == 1
                                       || Math.abs(((BlockPos)this.nearbyShulkers.get(0)).getX() - blockPos2.getX()) == 0
                                          && Math.abs(((BlockPos)this.nearbyShulkers.get(0)).getZ() - blockPos2.getZ()) == 0) {
                                       this.checkedSupply = false;
                                       this.autoMineSandStep = AutoMineSandStep.SetSupplyPos;
                                    }

                                    return;
                                 }
                                 break label597;
                              case mineSand:
                                 sandTaskActive = false;
                                 this.boxOpened = false;
                                 if (mc.currentScreen instanceof ShulkerBoxScreen) {
                                    mc.currentScreen.close();
                                 }

                                 if (this.withNuker.getValue() && !((Nuker)GGBoyClient.moduleManager.getModule(Nuker.class)).isEnabled()) {
                                    ((Nuker)GGBoyClient.moduleManager.getModule(Nuker.class)).setEnabled(true);
                                 }

                                 if (this.getNeededSupplyItem() != null && this.autoSupply.getValue()) {
                                    PathManagerProvider.getPathManager().cancelPathing();
                                    this.autoMineSandStep = AutoMineSandStep.SupplyMove;
                                    this.needDepositSand = false;
                                    this.checkedSupply = false;
                                    this.cachedSandPositions = new ArrayList(this.sandPositions);
                                    Class<Nuker> classValue = Nuker.class;
                                    if (!((Nuker)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
                                       return;
                                    }
                                 } else {
                                    if (this.hasPartialSandStack() && !this.needDepositSand) {
                                       this.needDepositSand = true;
                                       this.ensureHealthyShovel();
                                       PathManagerProvider.getPathManager().mine(Blocks.SAND);
                                       return;
                                    }

                                    AutoMineSand autoMineSand3;
                                    AutoMineSandStep autoMineSandStep;
                                    if (!this.hasPartialSandStack() && this.positions.size() != 0) {
                                       this.needDepositSand = false;
                                       PathManagerProvider.getPathManager().cancelPathing();
                                       autoMineSandStep = AutoMineSandStep.closeShulcker;
                                       autoMineSand3 = this;
                                    } else {
                                       if (this.hasPartialSandStack()) {
                                          return;
                                       }

                                       PathManagerProvider.getPathManager().cancelPathing();
                                       this.needDepositSand = false;
                                       autoMineSandStep = AutoMineSandStep.Finish;
                                       autoMineSand3 = this;
                                    }

                                    autoMineSand3.autoMineSandStep = autoMineSandStep;
                                    if (!((Nuker)GGBoyClient.moduleManager.getModule(Nuker.class)).isEnabled()) {
                                       return;
                                    }
                                 }

                                 ((Nuker)GGBoyClient.moduleManager.getModule(Nuker.class)).setEnabled(true);
                                 return;
                              case closeShulcker:
                                 if (mc.currentScreen instanceof ShulkerBoxScreen) {
                                    mc.currentScreen.close();
                                 }

                                 if (this.positions.size() != 0) {
                                    if (!this.checkedSupply) {
                                       PathManagerProvider.getPathManager().pathTo((BlockPos)this.positions.get(0));
                                       this.checkedSupply = true;
                                    }

                                    BlockPos blockPos3 = mc.player.getBlockPos();
                                    if (Math.abs(((BlockPos)this.positions.get(0)).getX() - blockPos3.getX()) == 1
                                          && ((BlockPos)this.positions.get(0)).getZ() - blockPos3.getZ() == 0
                                       || ((BlockPos)this.positions.get(0)).getX() - blockPos3.getX() == 0
                                          && Math.abs(((BlockPos)this.positions.get(0)).getZ() - blockPos3.getZ()) == 1
                                       || Math.abs(((BlockPos)this.positions.get(0)).getX() - blockPos3.getX()) == 0
                                          && Math.abs(((BlockPos)this.positions.get(0)).getZ() - blockPos3.getZ()) == 0) {
                                       this.checkedSupply = false;
                                       this.autoMineSandStep = AutoMineSandStep.collectSandToShulcker;
                                    }

                                    return;
                                 }
                                 break label597;
                              case collectSandToShulcker:
                                 if (mc.currentScreen instanceof ShulkerBoxScreen shulkerBoxScreen) {
                                    if (this.canMergeContainerSand()) {
                                       int i6 = 27;
                                       if (mc.player.currentScreenHandler.slots.get(i6).getStack().getItem() == Items.SAND) {
                                          InventoryUtils.quickMoveClick().click(i6);
                                       }

                                       i6++;

                                       do {
                                          if (mc.player.currentScreenHandler.slots.get(i6).getStack().getItem() == Items.SAND) {
                                             InventoryUtils.quickMoveClick().click(i6);
                                          }
                                       } while (++i6 < 63);

                                       return;
                                    }

                                    if (InventoryUtils.findItems(Items.SAND).isFound()) {
                                       this.positions.remove(0);
                                       shulkerBoxScreen.close();
                                       this.autoMineSandStep = AutoMineSandStep.closeShulcker;
                                       return;
                                    }

                                    shulkerBoxScreen.close();
                                    break label597;
                                 }

                                 if (this.positions.size() > 0) {
                                    if (mc.world.getBlockState((BlockPos)this.positions.get(0)).getBlock() == Blocks.SHULKER_BOX) {
                                       GGBoyClient.rotationPacketSender
                                          .sendRotation(
                                             new Rotation(
                                                   (float)AngleUtils.getYawTo((BlockPos)this.positions.get(0)),
                                                   (float)AngleUtils.getPitchTo((BlockPos)this.positions.get(0))
                                                )
                                                .setPriority(10)
                                          );
                                       ClientPlayerInteractionManager interactionManager = mc.interactionManager;
                                       ClientPlayerEntity player3 = mc.player;
                                       Hand MAIN_HAND = Hand.MAIN_HAND;
                                       hitResult = new BlockHitResult(
                                          new Vec3d(
                                             ((BlockPos)this.positions.get(0)).getX() + 0.5,
                                             ((BlockPos)this.positions.get(0)).getY() + 0.5,
                                             ((BlockPos)this.positions.get(0)).getZ() + 0.5
                                          ),
                                          Direction.UP,
                                          (BlockPos)this.positions.get(0),
                                          true
                                       );
                                       hand = MAIN_HAND;
                                       player2 = player3;
                                       clientPlayerInteractionManager2 = interactionManager;
                                       break label824;
                                    }

                                    positions = this.positions;
                                    break label825;
                                 }

                                 if (this.positions.size() != 0) {
                                    return;
                                 }

                                 s = "找不到能放置沙子的潜影盒，挖掘结束";
                                 autoMineSand2 = this;
                                 break;
                              case SupplyMove:
                                 if (this.getNeededSupplyItem() == null) {
                                    break label597;
                                 }

                                 if (this.cachedSandPositions.size() != 0) {
                                    if (!this.checkedSupply) {
                                       PathManagerProvider.getPathManager().pathTo((BlockPos)this.cachedSandPositions.get(0));
                                       this.checkedSupply = true;
                                    }

                                    BlockPos blockPos4 = mc.player.getBlockPos();
                                    if (Math.abs(((BlockPos)this.cachedSandPositions.get(0)).getX() - blockPos4.getX()) == 1
                                          && ((BlockPos)this.cachedSandPositions.get(0)).getZ() - blockPos4.getZ() == 0
                                       || ((BlockPos)this.cachedSandPositions.get(0)).getX() - blockPos4.getX() == 0
                                          && Math.abs(((BlockPos)this.cachedSandPositions.get(0)).getZ() - blockPos4.getZ()) == 1
                                       || Math.abs(((BlockPos)this.cachedSandPositions.get(0)).getX() - blockPos4.getX()) == 0
                                          && Math.abs(((BlockPos)this.cachedSandPositions.get(0)).getZ() - blockPos4.getZ()) == 0) {
                                       this.checkedSupply = false;
                                       this.autoMineSandStep = AutoMineSandStep.Supply;
                                    }

                                    return;
                                 }

                                 if (mc.currentScreen != null) {
                                    mc.currentScreen.close();
                                 }

                                 s = "补给失败，挖掘结束";
                                 autoMineSand2 = this;
                                 break;
                              case Supply:
                                 if (mc.currentScreen instanceof ShulkerBoxScreen shulkerBoxScreen2) {
                                    int i7;
                                    label738: {
                                       if (this.getNeededSupplyItem() == AutoMineSandItem.Food) {
                                          i7 = 0;
                                          if (mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() == Items.GOLDEN_CARROT
                                             || mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() == Items.BREAD) {
                                             break label738;
                                          }

                                          i7++;

                                          do {
                                             if (mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() == Items.GOLDEN_CARROT
                                                || mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() == Items.BREAD) {
                                                break label738;
                                             }
                                          } while (++i7 < 27);
                                       }

                                       int i8;
                                       label534: {
                                          label767: {
                                             label507:
                                             if (this.getNeededSupplyItem() == AutoMineSandItem.Totem) {
                                                label530: {
                                                   i7 = 0;
                                                   if (mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() == Items.TOTEM_OF_UNDYING) {
                                                      i8 = 27;
                                                      if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.AIR) {
                                                         break label767;
                                                      }

                                                      if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.SAND) {
                                                         break label530;
                                                      }

                                                      i8++;
                                                   } else {
                                                      if (++i7 >= 27) {
                                                         break label507;
                                                      }

                                                      while (
                                                         mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() != Items.TOTEM_OF_UNDYING
                                                      ) {
                                                         if (++i7 >= 27) {
                                                            break label507;
                                                         }
                                                      }

                                                      i8 = 27;
                                                   }

                                                   while (true) {
                                                      if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.AIR) {
                                                         break label767;
                                                      }

                                                      if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.SAND) {
                                                         break;
                                                      }

                                                      if (++i8 >= 63) {
                                                         do {
                                                            if (++i7 >= 27) {
                                                               break label507;
                                                            }
                                                         } while (
                                                            mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() != Items.TOTEM_OF_UNDYING
                                                         );

                                                         i8 = 27;
                                                      }
                                                   }
                                                }

                                                InventoryUtils.throwClick().quickClickSlot(i8);
                                                break label767;
                                             }

                                             label829: {
                                                label443:
                                                if (this.getNeededSupplyItem() == AutoMineSandItem.Shovel) {
                                                   label495: {
                                                      i7 = 0;
                                                      if (mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() instanceof ShovelItem
                                                         && mc.player.currentScreenHandler.slots.get(i7).getStack().getMaxDamage()
                                                               - mc.player.currentScreenHandler.slots.get(i7).getStack().getDamage()
                                                            > this.shovelDemage.getValue().intValue()) {
                                                         if (!this.hasAnyShovel()) {
                                                            i8 = 27;
                                                            if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.SAND) {
                                                               break label495;
                                                            }

                                                            while (true) {
                                                               if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.AIR) {
                                                                  break label495;
                                                               }

                                                               if (++i8 >= 63) {
                                                                  break;
                                                               }

                                                               if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.SAND) {
                                                                  break label495;
                                                               }
                                                            }
                                                         } else {
                                                            i8 = 27;

                                                            outerLoop:
                                                            while (true) {
                                                               if (!(
                                                                  mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() instanceof ShovelItem
                                                               )) {
                                                                  if (++i8 < 63) {
                                                                     continue;
                                                                  }
                                                                  break;
                                                               }

                                                               while (true) {
                                                                  if (mc.player.currentScreenHandler.slots.get(i8).getStack().getMaxDamage()
                                                                        - mc.player.currentScreenHandler.slots.get(i8).getStack().getDamage()
                                                                     <= this.shovelDemage.getValue().intValue()) {
                                                                     break label829;
                                                                  }

                                                                  do {
                                                                     if (++i8 >= 63) {
                                                                        break outerLoop;
                                                                     }
                                                                  } while (
                                                                     !(
                                                                        mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() instanceof ShovelItem
                                                                     )
                                                                  );
                                                               }
                                                            }
                                                         }
                                                      }

                                                      outerLoop2:
                                                      while (true) {
                                                         if (++i7 >= 27) {
                                                            break label443;
                                                         }

                                                         if (mc.player.currentScreenHandler.slots.get(i7).getStack().getItem() instanceof ShovelItem
                                                            && mc.player.currentScreenHandler.slots.get(i7).getStack().getMaxDamage()
                                                                  - mc.player.currentScreenHandler.slots.get(i7).getStack().getDamage()
                                                               > this.shovelDemage.getValue().intValue()) {
                                                            if (this.hasAnyShovel()) {
                                                               for (i8 = 27; i8 < 63; i8++) {
                                                                  if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() instanceof ShovelItem
                                                                     && mc.player.currentScreenHandler.slots.get(i8).getStack().getMaxDamage()
                                                                           - mc.player.currentScreenHandler.slots.get(i8).getStack().getDamage()
                                                                        <= this.shovelDemage.getValue().intValue()) {
                                                                     break label829;
                                                                  }
                                                               }
                                                            } else {
                                                               for (i8 = 27; i8 < 63; i8++) {
                                                                  if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.SAND
                                                                     || mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.AIR) {
                                                                     break outerLoop2;
                                                                  }
                                                               }
                                                            }
                                                         }
                                                      }
                                                   }

                                                   if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == Items.SAND) {
                                                      InventoryUtils.throwClick().click(i8);
                                                   }
                                                   break label829;
                                                }

                                                this.cachedSandPositions.remove(0);
                                                shulkerBoxScreen2.close();
                                                this.autoMineSandStep = AutoMineSandStep.SupplyMove;
                                                return;
                                             }

                                             this.boxOpened = true;
                                             autoMineSandItem = AutoMineSandItem.Shovel;
                                             autoMineSand = this;
                                             break label534;
                                          }

                                          this.boxOpened = true;
                                          autoMineSandItem = AutoMineSandItem.Totem;
                                          autoMineSand = this;
                                       }

                                       autoMineSand.autoMineSandItem = autoMineSandItem;
                                       this.sourceSlot = i7;
                                       this.targetSlot = i8;
                                       this.transferStage = 1;
                                       return;
                                    }

                                    this.boxOpened = true;
                                    this.autoMineSandItem = AutoMineSandItem.Food;
                                    this.sourceSlot = i7;
                                    return;
                                 }

                                 if (this.cachedSandPositions.size() > 0) {
                                    if (mc.world.getBlockState((BlockPos)this.cachedSandPositions.get(0)).getBlock() == Blocks.SHULKER_BOX) {
                                       GGBoyClient.rotationPacketSender
                                          .sendRotation(
                                             new Rotation(
                                                   (float)AngleUtils.getYawTo((BlockPos)this.cachedSandPositions.get(0)),
                                                   (float)AngleUtils.getPitchTo((BlockPos)this.cachedSandPositions.get(0))
                                                )
                                                .setPriority(10)
                                          );
                                       ClientPlayerInteractionManager interactionManager2 = mc.interactionManager;
                                       ClientPlayerEntity player4 = mc.player;
                                       Hand MAIN_HAND2 = Hand.MAIN_HAND;
                                       hitResult = new BlockHitResult(
                                          new Vec3d(
                                             ((BlockPos)this.cachedSandPositions.get(0)).getX() + 0.5,
                                             ((BlockPos)this.cachedSandPositions.get(0)).getY() + 0.5,
                                             ((BlockPos)this.cachedSandPositions.get(0)).getZ() + 0.5
                                          ),
                                          Direction.UP,
                                          (BlockPos)this.cachedSandPositions.get(0),
                                          true
                                       );
                                       hand = MAIN_HAND2;
                                       player2 = player4;
                                       clientPlayerInteractionManager2 = interactionManager2;
                                       break label824;
                                    }

                                    positions = this.cachedSandPositions;
                                    break label825;
                                 }

                                 if (this.cachedSandPositions.size() != 0) {
                                    return;
                                 }

                                 s = "未找到补给盒，挖掘结束";
                                 autoMineSand2 = this;
                                 break;
                              case SetSupplyPos:
                                 if (mc.currentScreen instanceof ShulkerBoxScreen shulkerBoxScreen3) {
                                    if (shulkerBoxScreen3.getTitle().getString().equals(this.supplyBoxName.getValue())) {
                                       this.sandPositions.add((BlockPos)this.nearbyShulkers.get(0));

                                       for (int i9 = 0; i9 < this.positions.size(); i9++) {
                                          if (((BlockPos)this.positions.get(i9)).getX() == ((BlockPos)this.nearbyShulkers.get(0)).getX()
                                             && ((BlockPos)this.positions.get(i9)).getY() == ((BlockPos)this.nearbyShulkers.get(0)).getY()
                                             && ((BlockPos)this.positions.get(i9)).getZ() == ((BlockPos)this.nearbyShulkers.get(0)).getZ()) {
                                             this.positions.remove(i9);
                                          }
                                       }
                                    }

                                    shulkerBoxScreen3.close();
                                    break label823;
                                 }

                                 if (this.nearbyShulkers.size() <= 0) {
                                    return;
                                 }

                                 if (mc.world.getBlockState((BlockPos)this.nearbyShulkers.get(0)).getBlock() != Blocks.SHULKER_BOX) {
                                    break label823;
                                 }

                                 GGBoyClient.rotationPacketSender
                                    .sendRotation(
                                       new Rotation(
                                             (float)AngleUtils.getYawTo((BlockPos)this.nearbyShulkers.get(0)),
                                             (float)AngleUtils.getPitchTo((BlockPos)this.nearbyShulkers.get(0))
                                          )
                                          .setPriority(10)
                                    );
                                 ClientPlayerInteractionManager interactionManager3 = mc.interactionManager;
                                 ClientPlayerEntity player5 = mc.player;
                                 Hand MAIN_HAND3 = Hand.MAIN_HAND;
                                 hitResult = new BlockHitResult(
                                    new Vec3d(
                                       ((BlockPos)this.nearbyShulkers.get(0)).getX() + 0.5,
                                       ((BlockPos)this.nearbyShulkers.get(0)).getY() + 0.5,
                                       ((BlockPos)this.nearbyShulkers.get(0)).getZ() + 0.5
                                    ),
                                    Direction.UP,
                                    (BlockPos)this.nearbyShulkers.get(0),
                                    true
                                 );
                                 hand = MAIN_HAND3;
                                 player2 = player5;
                                 clientPlayerInteractionManager2 = interactionManager3;
                                 break label824;
                              case Finish:
                                 if (this.pos != null) {
                                    if (!this.checkedSupply) {
                                       this.sendInfoMessage("背包已满，挖沙结束！");
                                       PathManagerProvider.getPathManager().pathTo(this.pos);
                                       this.checkedSupply = true;
                                    }

                                    BlockPos blockPos5 = mc.player.getBlockPos();
                                    if ((Math.abs(this.pos.getX() - blockPos5.getX()) != 1 || this.pos.getZ() - blockPos5.getZ() != 0)
                                       && (this.pos.getX() - blockPos5.getX() != 0 || Math.abs(this.pos.getZ() - blockPos5.getZ()) != 1)
                                       && (Math.abs(this.pos.getX() - blockPos5.getX()) != 0 || Math.abs(this.pos.getZ() - blockPos5.getZ()) != 0)) {
                                       return;
                                    }

                                    PathManagerProvider.getPathManager().cancelPathing();
                                    this.checkedSupply = false;
                                    if (this.autoLog.getValue()) {
                                       this.setEnabled(false);
                                       mc.player.networkHandler.onDisconnect(new DisconnectS2CPacket(Text.literal("[AutoLog] MineSand Finished!")));
                                    }
                                 }
                                 break label822;
                              default:
                                 return;
                           }

                           autoMineSand2.sendInfoMessage(s);
                           break label822;
                        }

                        this.autoMineSandStep = AutoMineSandStep.mineSand;
                        return;
                     }

                     positions.remove(0);
                     return;
                  }

                  clientPlayerInteractionManager2.interactBlock(player2, hand, hitResult);
                  GGBoyClient.rotationPacketSender.syncRotation();
                  return;
               }

               this.nearbyShulkers.remove(0);
               this.autoMineSandStep = AutoMineSandStep.FindSupplyBox;
               return;
            }

            this.setEnabled(false);
            return;
         }

         mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, this.sourceSlot, 0, SlotActionType.PICKUP, mc.player);
         this.transferStage = 2;
         return;
      }

      this.boxOpened = false;
      sandTaskActive = true;
   }

   public void ensureHealthyShovel() {
      int i = 0;
      if (!(mc.player.getInventory().getStack(0).getItem() instanceof ShovelItem)
         || mc.player.getInventory().getStack(0).getMaxDamage() - mc.player.getInventory().getStack(0).getDamage()
            <= this.shovelDemage.getValue().intValue()) {
         i++;
         if (!(mc.player.getInventory().getStack(i).getItem() instanceof ShovelItem)
            || mc.player.getInventory().getStack(i).getMaxDamage() - mc.player.getInventory().getStack(i).getDamage()
               <= this.shovelDemage.getValue().intValue()) {
            do {
               if (++i >= 36) {
                  return;
               }
            } while (
               !(mc.player.getInventory().getStack(i).getItem() instanceof ShovelItem)
                  || mc.player.getInventory().getStack(i).getMaxDamage() - mc.player.getInventory().getStack(i).getDamage()
                     <= this.shovelDemage.getValue().intValue()
            );

            if (i >= 9) {
               int i2 = 0;
               if (!mc.player.getInventory().getStack(i2).isEmpty()
                  && (
                     mc.player.getInventory().getStack(i2).getItem() instanceof PickaxeItem
                        || mc.player.getInventory().getStack(i2).getItem() instanceof SwordItem
                        || mc.player.getInventory().getStack(i2).getItem().getComponents().contains(DataComponentTypes.FOOD)
                  )) {
                  i2++;

                  while (
                     !mc.player.getInventory().getStack(i2).isEmpty()
                        && (
                           mc.player.getInventory().getStack(i2).getItem() instanceof PickaxeItem
                              || mc.player.getInventory().getStack(i2).getItem() instanceof SwordItem
                              || mc.player.getInventory().getStack(i2).getItem().getComponents().contains(DataComponentTypes.FOOD)
                        )
                  ) {
                     if (++i2 >= 9) {
                        InventoryUtils.pickup().fromInventorySlot(i).toInventorySlot(mc.player.getInventory().selectedSlot);
                        return;
                     }
                  }
               }

               InventoryUtils.pickup().fromInventorySlot(i).toInventorySlot(i2);
               InventoryUtils.selectHotbarSlot(i2);
               return;
            }
         }
      }

      InventoryUtils.selectHotbarSlot(i);
   }

   public int findPickaxeSlot() {
      int i = 0;

      while (!(mc.player.getInventory().getStack(i).getItem() instanceof PickaxeItem)) {
         if (++i >= 36) {
            return -1;
         }
      }

      return i;
   }

   public BlockPos findBoxPlacePos() {
      BlockPos blockPos = mc.player.getBlockPos();
      Vec3d eyePos = mc.player.getEyePos();
      Direction NORTH = Direction.NORTH;

      for (Direction direction : Direction.values()) {
         if (direction != Direction.UP && direction != Direction.DOWN) {
            BlockPos pos = blockPos.offset(direction);
            double d = eyePos.distanceTo(new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5));
            if (d > 0.0) {
               NORTH = direction;
            }
         }
      }

      return blockPos.offset(NORTH);
   }

   private boolean hasFreeSpaceForSand() {
      int i = 0;

      do {
         Item item = mc.player.currentScreenHandler.slots.get(i).getStack().getItem();
         if (item == Items.AIR || item == Items.SAND && mc.player.currentScreenHandler.slots.get(i).getStack().getCount() < 64) {
            return false;
         }
      } while (++i < 27);

      return true;
   }

   @Override
   public void onEnable() {
      if (!this.isInWorld()) {
         this.setEnabled(false);
      } else {
         ((List)BaritoneAPI.getSettings().blocksToDisallowBreaking.get()).add(Blocks.SHULKER_BOX);
         PathManagerProvider.getPathManager().cancelPathing();
         this.autoMineSandStep = AutoMineSandStep.FindSupplyBox;
         this.needDepositSand = false;
         this.checkedSupply = false;
         this.supplyReady = false;
         this.positions = new ArrayList();
         this.nearbyShulkers = new ArrayList();
         this.sandPositions = new ArrayList();
         this.cachedSandPositions = new ArrayList();
         this.pos = null;
      }
   }

   public boolean hasAnyShovel() {
      int i = 0;
      if (!(mc.player.getInventory().getStack(i).getItem() instanceof ShovelItem)) {
         i++;

         while (!(mc.player.getInventory().getStack(i).getItem() instanceof ShovelItem)) {
            if (++i >= 36) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public void onDisable() {
      PathManagerProvider.getPathManager().cancelPathing();
      BaritoneAPI.getSettings().blocksToDisallowBreaking.reset();
      if (((Nuker)GGBoyClient.moduleManager.getModule(Nuker.class)).isEnabled()) {
         ((Nuker)GGBoyClient.moduleManager.getModule(Nuker.class)).setEnabled(false);
      }

      this.autoMineSandStep = AutoMineSandStep.FindSupplyBox;
      this.needDepositSand = false;
      this.checkedSupply = false;
      this.supplyReady = false;
      this.positions = new ArrayList();
      this.nearbyShulkers = new ArrayList();
      this.sandPositions = new ArrayList();
      this.cachedSandPositions = new ArrayList();
      this.pos = null;
   }
}
