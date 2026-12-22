package me.ggboy.modules.player;

import baritone.api.BaritoneAPI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.managers.RotationPacketSender;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.AutoBuyState;
import me.ggboy.modules.modes.BuyItem;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.EntityInfoUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.player.SlotResult;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.MerchantScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectMerchantTradeC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.chunk.WorldChunk;
public class AutoBuy extends Module {
   private HashMap map = new HashMap();
   public ModeSetting buyItem = new ModeSetting("BuyItem", "购买物品", BuyItem.XP.name(), (String[])Arrays.stream(BuyItem.values()).map(Enum::name).toArray(String[]::new));
   public NumberSetting boxRange = new NumberSetting("BoxRange", "箱子范围", 2.0F, 2.0F, 8.0F);
   public NumberSetting villagerRange = new NumberSetting("VillagerRange", "村民范围", 15.0F, 2.0F, 100.0F);
   public NumberSetting maxPrice = new NumberSetting("MaxPrice", "超过这个价格不进行购买", 3, 1, 64);
   public NumberSetting clickTimes = new NumberSetting("ClickTimes", "开箱点击次数", 100, 1, 100);
   public NumberSetting clickDelay = new NumberSetting("ClickDelay", "点击延迟", 5, 0, 100);
   public NumberSetting waitTimer = new NumberSetting("WaitTimer", "关闭界面等待", 10, 0, 50);
   public NumberSetting emeRaldNums = new NumberSetting("EmeRaldNums", "补给绿宝石数量", 640, 1, 1280);
   public BooleanSetting truthInteract = new BooleanSetting("TruthInteract", "真实交互", false);
   public BooleanSetting pauseONScreen = new BooleanSetting("PauseONScreen", "ClickGui暂停", false);
   public BooleanSetting render = new BooleanSetting("Render", "渲染", true);
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color that will be used for the fill rendering.", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color that will be used for the outline rendering.", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue120()
   );
   public VillagerEntity activeVillager = null;
   public AutoBuyState autoBuyState = AutoBuyState.SUPPLY;
   private List list = new ArrayList();
   private List<BlockPos> positions = new ArrayList<>();
   public BlockPos pos = null;
   private List<VillagerEntity> scannedBlockEntities = new ArrayList<>();
   private List<Entity> entities = new ArrayList<>();
   public int tradeWaitTicks = 0;
   public float savedYaw = -999.0F;
   public float savedPitch = -999.0F;
   public Stopwatch stopwatch = new Stopwatch();
   public Stopwatch stopwatch2 = new Stopwatch();
   public boolean tradingActive = false;

   public static List getLoadedChunks() {
      ArrayList list = new ArrayList();
      int i = mc.options.getViewDistance().getValue();

      for (int i2 = -i; i2 <= i; i2++) {
         for (int j = -i; j <= i; j++) {
            WorldChunk worldChunk = mc.world.getChunkManager().getWorldChunk((int)mc.player.getX() / 16 + i2, (int)mc.player.getZ() / 16 + j);
            if (worldChunk != null) {
               list.add(worldChunk);
            }
         }
      }

      return list;
   }

   public boolean pathToPos(BlockPos pos, float f) {
      if (pos == null) {
         this.setEnabled(false);
         return true;
      } else {
         if (!PathManagerProvider.getPathManager().isPathing()) {
            if (mc.player.getBlockPos().getSquaredDistance(pos.toCenterPos()) < 1.5) {
               BlockPos blockPos = mc.player.getBlockPos();
               Vec3d toCenterPos = pos.toCenterPos();
               if (blockPos.getSquaredDistance(toCenterPos) >= f) {
                  this.savedYaw = mc.player.getYaw();
                  this.savedPitch = mc.player.getPitch();
                  float f2 = (float)AngleUtils.getYawTo(pos);
                  float f3 = (float)AngleUtils.getPitchTo(pos);
                  mc.player.setYaw(f2);
                  mc.player.setPitch(f3);
                  mc.options.forwardKey.setPressed(true);
                  return true;
               }
            }

            if (mc.player.getBlockPos().getSquaredDistance(pos.toCenterPos()) < f) {
               mc.options.forwardKey.setPressed(false);
               return false;
            }

            PathManagerProvider.getPathManager().pathTo(pos);
         }

         return true;
      }
   }

   public String getProfessionId(String s) {
      if (Objects.equals(BuyItem.XP.name(), s) || s.equals(BuyItem.GLOWSTONE.name()) || s.equals(BuyItem.PEAL.name())) {
         return VillagerProfession.CLERIC.id();
      } else if (s.equals(BuyItem.GLASS.name())) {
         return VillagerProfession.LIBRARIAN.id();
      } else {
         return s.equals(BuyItem.APPLE.name()) ? VillagerProfession.FARMER.id() : VillagerProfession.CLERIC.id();
      }
   }

   public boolean hasMultipleEmptySlots() {
      int i = 0;
      int i2 = 0;

      do {
         if (mc.player.getInventory().getStack(i2).isEmpty()) {
            i++;
         }
      } while (++i2 < 36);

      return i > 1;
   }

   @Override
   public void onDisable() {
      this.map.clear();
      this.activeVillager = null;
      this.tradeWaitTicks = 0;
      this.autoBuyState = AutoBuyState.BUY;
      this.tradingActive = false;
      BaritoneAPI.getSettings().allowBreak.value = 0;
      this.list.clear();
      this.positions.clear();
      this.entities.clear();
      this.pos = null;
      if (this.isInWorld()) {
         PathManagerProvider.getPathManager().cancelPathing();
         mc.options.forwardKey.setPressed(false);
      }
   }

   public boolean hasEmptySlot() {
      int i = 0;

      while (!mc.player.getInventory().getStack(i).isEmpty()) {
         if (++i >= 36) {
            return false;
         }
      }

      return true;
   }

   public void scanWorkstations() {
      this.list.clear();
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();

      for (WorldChunk worldChunk : (Iterable<WorldChunk>) (getLoadedChunks())) {
         list2.addAll(worldChunk.getBlockEntities().values());
      }

      for (BlockEntity blockEntity : (Iterable<BlockEntity>) (list2)) {
         BlockState state = mc.world.getBlockState(blockEntity.getPos());
         if (blockEntity instanceof ChestBlockEntity
            && PlayerUtils.distanceTo(blockEntity.getPos()) < this.boxRange.getValue().floatValue()
            && (state.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE || state.get(ChestBlock.CHEST_TYPE) == ChestType.LEFT)) {
            list.add(blockEntity.getPos());
         }
      }

      list.stream().sorted(Comparator.comparingInt(Vec3i::getY)).forEach(this.list::add);
   }

   public AutoBuy() {
      super("AutoBuy", "自动购买", ModuleCategory.PLAYER);
      String s = "自动购买";
      this.setDescription(s);
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.pauseONScreen.getValue() || !(mc.currentScreen instanceof ClickGuiScreen)) {
            if (!mc.player.isUsingItem()) {
               if (this.stopwatch.hasPassed(this.waitTimer.getValue().intValue() * 100L)) {
                  if (this.stopwatch2.hasPassed(this.clickDelay.getValue().intValue() * 100L)) {
                     switch (this.autoBuyState) {
                        case SUPPLY:
                           mc.options.useKey.setPressed(false);
                           if (this.pathToPos(this.pos, 0.2F)) {
                              if (mc.currentScreen != null && !(mc.currentScreen instanceof ClickGuiScreen)) {
                                 mc.player.closeHandledScreen();
                              }

                              return;
                           }

                           if (mc.currentScreen instanceof GenericContainerScreen) {
                              if (this.tradingActive) {
                                 mc.player.closeHandledScreen();
                                 return;
                              }

                              int i = 0;
                              int i2 = mc.player.currentScreenHandler.slots.size();

                              for (int i3 = i2 - 36; i3 < i2; i3++) {
                                 if (i > this.clickTimes.getValue().intValue()) {
                                    return;
                                 }

                                 Item item = mc.player.currentScreenHandler.slots.get(i3).getStack().getItem();
                                 if (item == BuyItem.valueOf(this.buyItem.getValue()).item) {
                                    mc.player.closeHandledScreen();
                                    this.positions.clear();
                                    this.positions.addAll(this.list);
                                    this.autoBuyState = AutoBuyState.PUTBACK;
                                    return;
                                 }
                              }

                              for (int j = 0; j < i2 - 36; j++) {
                                 if (!this.hasMultipleEmptySlots()) {
                                    if (InventoryUtils.findItems(Items.EMERALD).count() == 0) {
                                       String s = "不及失败！背包空间不足！";
                                       this.sendInfoMessage(s);
                                       this.setEnabled(false);
                                       return;
                                    }

                                    this.autoBuyState = AutoBuyState.BUY;
                                    this.positions.clear();
                                    this.positions.addAll(this.list);
                                    mc.player.closeHandledScreen();
                                    return;
                                 }

                                 if (i > this.clickTimes.getValue().intValue()) {
                                    this.stopwatch2.reset();
                                    return;
                                 }

                                 if (InventoryUtils.findItems(Items.EMERALD).count() >= this.emeRaldNums.getValue().intValue()) {
                                    this.autoBuyState = AutoBuyState.BUY;
                                    this.positions.clear();
                                    this.positions.addAll(this.list);
                                    mc.player.closeHandledScreen();
                                    return;
                                 }

                                 Item item2 = mc.player.currentScreenHandler.slots.get(j).getStack().getItem();
                                 if (item2 == Items.EMERALD && this.hasMultipleEmptySlots()) {
                                    ClientPlayerEntity player = mc.player;
                                    SlotActionType QUICK_MOVE = SlotActionType.QUICK_MOVE;
                                    byte b = 0;
                                    int i4 = mc.player.currentScreenHandler.syncId;
                                    mc.interactionManager.clickSlot(i4, j, b, QUICK_MOVE, player);
                                    i++;
                                 }
                              }

                              mc.player.closeHandledScreen();
                              this.stopwatch.reset();
                              this.tradingActive = true;
                              if (!this.positions.isEmpty()) {
                                 this.positions.remove(0);
                              }
                           } else {
                              if (this.positions.isEmpty()) {
                                 SlotResult slotResult = InventoryUtils.findItems(Items.EMERALD);
                                 if (slotResult.count() >= this.maxPrice.getValue().intValue()) {
                                    this.autoBuyState = AutoBuyState.BUY;
                                    this.positions.clear();
                                    this.positions.addAll(this.list);
                                    return;
                                 }

                                 String s2 = "补给失败！";
                                 this.sendInfoMessage(s2);
                                 this.setEnabled(false);
                                 return;
                              }

                              BlockPos pos = (BlockPos)this.positions.get(0);
                              GGBoyClient.rotationPacketSender
                                 .sendRotation(new Rotation((float)AngleUtils.getYawTo(pos), (float)AngleUtils.getPitchTo(pos)).setPriority(10));
                              PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                              PlacementUtils.interactBlock(pos, PlayerUtils.getClosestFacing(pos), true, Hand.MAIN_HAND, SwingMode.All);
                              this.stopwatch.reset();
                              PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                              GGBoyClient.rotationPacketSender.syncRotation();
                              this.tradingActive = false;
                           }
                           break;
                        case BUY:
                           if (mc.currentScreen == null
                              && (
                                 !InventoryUtils.findItems(Items.EMERALD).isFound()
                                    || InventoryUtils.findItems(Items.EMERALD).count() < this.maxPrice.getValue().intValue()
                              )) {
                              this.autoBuyState = AutoBuyState.SUPPLY;
                              this.positions.clear();
                              this.positions.addAll(this.list);
                              this.tradingActive = false;
                              return;
                           }

                           if (this.entities.isEmpty()) {
                              this.entities.addAll(this.scannedBlockEntities);
                           }

                           if (this.pathToPos(this.findStandPosNear((Entity)this.entities.get(0)), 0.2F)) {
                              if (mc.currentScreen != null && !(mc.currentScreen instanceof ClickGuiScreen)) {
                                 mc.player.closeHandledScreen();
                              }

                              return;
                           }

                           if (!InventoryUtils.findItems(Items.EMERALD).isFound()) {
                              if (mc.currentScreen != null && !(mc.currentScreen instanceof ClickGuiScreen)) {
                                 mc.player.closeHandledScreen();
                              }

                              this.autoBuyState = AutoBuyState.SUPPLY;
                              this.positions.clear();
                              this.positions.addAll(this.list);
                              this.tradingActive = false;
                              return;
                           }

                           if (!this.hasEmptySlot()) {
                              if (!InventoryUtils.findItems(BuyItem.valueOf(this.buyItem.getValue()).item).isFound()) {
                                 this.sendInfoMessage("购买失败！背包空间不足！");
                                 this.setEnabled(false);
                                 return;
                              }

                              if (mc.currentScreen != null && !(mc.currentScreen instanceof ClickGuiScreen)) {
                                 mc.player.closeHandledScreen();
                              }

                              this.positions.clear();
                              this.positions.addAll(this.list);
                              this.autoBuyState = AutoBuyState.PUTBACK;
                              return;
                           }

                           if (mc.currentScreen instanceof MerchantScreen) {
                              mc.options.useKey.setPressed(false);
                              MerchantScreen currentScreen = (MerchantScreen)mc.currentScreen;
                              TradeOfferList recipes = currentScreen.getScreenHandler().getRecipes();

                              for (int k = 0; k < recipes.size(); k++) {
                                 TradeOffer tradeOffer = (TradeOffer)recipes.get(k);
                                 if (tradeOffer.getSellItem().getItem() == BuyItem.valueOf(this.buyItem.getValue()).item) {
                                    if (tradeOffer.getDisplayedFirstBuyItem().getCount() > this.maxPrice.getValue().intValue()) {
                                       break;
                                    }

                                    if (mc.player.getInventory().contains(Items.EMERALD.getDefaultStack()) && tradeOffer.getUses() != tradeOffer.getMaxUses()) {
                                       mc.player.networkHandler.sendPacket(new SelectMerchantTradeC2SPacket(k));
                                       if (tradeOffer.getDisplayedFirstBuyItem().getCount() > InventoryUtils.findItems(Items.EMERALD).count()) {
                                          this.autoBuyState = AutoBuyState.SUPPLY;
                                          this.positions.clear();
                                          this.positions.addAll(this.list);
                                          mc.player.closeHandledScreen();
                                          this.tradingActive = false;
                                          return;
                                       }

                                       mc.interactionManager.clickSlot(currentScreen.getScreenHandler().syncId, 2, 0, SlotActionType.QUICK_MOVE, mc.player);
                                    }
                                 }
                              }

                              currentScreen.close();
                              if (!this.entities.isEmpty()) {
                                 this.entities.remove(0);
                                 this.entities.sort(Comparator.comparingDouble(PlayerUtils::distanceTo));
                              }

                              return;
                           }

                           if (this.truthInteract.getValue()) {
                              this.savedYaw = mc.player.getYaw();
                              this.savedPitch = mc.player.getPitch();
                              byte b2 = 0;
                              mc.player.setYaw((float)AngleUtils.getYawTo(((VillagerEntity)this.entities.get(b2)).getEyePos()));
                              mc.player.setPitch((float)AngleUtils.getPitchTo(((VillagerEntity)this.entities.get(0)).getEyePos()));
                              PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                              mc.options.useKey.setPressed(true);
                              mc.interactionManager.interactEntity(mc.player, (Entity)this.entities.get(0), Hand.MAIN_HAND);
                           } else {
                              RotationPacketSender rotationPacketSender = GGBoyClient.rotationPacketSender;
                              Rotation rotation = new Rotation(
                                 (float)AngleUtils.getYawTo((Entity)this.entities.get(0)), (float)AngleUtils.getBodyCenterY((Entity)this.entities.get(0))
                              );
                              byte b3 = 15;
                              rotationPacketSender.sendRotation(rotation.setPriority(b3));
                              mc.interactionManager.interactEntity(mc.player, (Entity)this.entities.get(0), Hand.MAIN_HAND);
                              mc.player
                                 .networkHandler
                                 .sendPacket(PlayerInteractEntityC2SPacket.interact((Entity)this.entities.get(0), mc.player.isSneaking(), Hand.MAIN_HAND));
                              PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                              GGBoyClient.rotationPacketSender.syncRotation();
                           }
                           break;
                        case PUTBACK:
                           mc.options.useKey.setPressed(false);
                           if (this.pathToPos(this.pos, 0.2F)) {
                              if (mc.currentScreen != null && !(mc.currentScreen instanceof ClickGuiScreen)) {
                                 mc.player.closeHandledScreen();
                              }

                              return;
                           }

                           if (mc.currentScreen instanceof GenericContainerScreen) {
                              int i5 = mc.player.currentScreenHandler.slots.size();
                              int i6 = 0;
                              int i7 = i5 - 36;

                              label288: {
                                 outerLoop:
                                 while (i7 < i5) {
                                    Item item3 = mc.player.currentScreenHandler.slots.get(i7).getStack().getItem();

                                    for (int l = 0; l < i5 - 36; l++) {
                                       Item item4 = mc.player.currentScreenHandler.slots.get(l).getStack().getItem();
                                       if (item4 == Items.AIR) {
                                          if (i6 <= this.clickTimes.getValue().intValue()) {
                                             if (item3 == BuyItem.valueOf(this.buyItem.getValue()).item) {
                                                mc.interactionManager
                                                   .clickSlot(mc.player.currentScreenHandler.syncId, i7, 0, SlotActionType.QUICK_MOVE, mc.player);
                                                i6++;
                                             }

                                             i7++;
                                             continue outerLoop;
                                          }
                                          break label288;
                                       }
                                    }

                                    if (i6 > this.clickTimes.getValue().intValue()) {
                                       break label288;
                                    }
                                    break;
                                 }

                                 mc.player.closeHandledScreen();
                                 this.stopwatch.reset();
                                 if (!this.positions.isEmpty()) {
                                    this.positions.remove(0);
                                 }

                                 return;
                              }

                              this.stopwatch2.reset();
                              return;
                           } else {
                              if (this.positions.isEmpty()) {
                                 if (this.hasEmptySlot()) {
                                    this.autoBuyState = AutoBuyState.BUY;
                                    return;
                                 }

                                 this.sendMessage("箱子已经满了！放回失败！");
                                 this.setEnabled(false);
                                 return;
                              }

                              if (!InventoryUtils.findItems(BuyItem.valueOf(this.buyItem.getValue()).item).isFound()) {
                                 this.autoBuyState = AutoBuyState.BUY;
                                 return;
                              }

                              BlockPos pos2 = (BlockPos)this.positions.get(0);
                              RotationPacketSender rotationPacketSender2 = GGBoyClient.rotationPacketSender;
                              Rotation rotation2 = new Rotation((float)AngleUtils.getYawTo(pos2), (float)AngleUtils.getPitchTo(pos2)).setPriority(10);
                              rotationPacketSender2.sendRotation(rotation2);
                              PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                              PlacementUtils.interactBlock(pos2, PlayerUtils.getClosestFacing(pos2), true, Hand.MAIN_HAND, SwingMode.All);
                              this.stopwatch.reset();
                              PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                              GGBoyClient.rotationPacketSender.syncRotation();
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
      if (!this.entities.isEmpty()) {
         for (Entity entity : this.entities) {
            Vec3d vec = EntityInfoUtils.getInterpolatedPos(entity, event.getTickDelta());
            Box box = new Box(
               vec.x - entity.getBoundingBox().getLengthX() / 2.0,
               vec.y,
               vec.z - entity.getBoundingBox().getLengthZ() / 2.0,
               vec.x + entity.getBoundingBox().getLengthX() / 2.0,
               vec.y + entity.getBoundingBox().getLengthY(),
               vec.z + entity.getBoundingBox().getLengthZ() / 2.0
            );
            RenderUtils.queueFilledBox(event.getMatrices(), box, this.fillColor.getColor());
            RenderUtils.queueBoxOutline(event.getMatrices(), box, this.outlineColor.getColor());
         }
      }
   }

   public void scanVillagers() {
      this.scannedBlockEntities.clear();
      Iterator iterator = mc.world.getEntities().iterator();

      while (iterator.hasNext()) {
         Entity entity = (Entity)iterator.next();
         if (entity instanceof VillagerEntity arg
            && arg.getVillagerData().getProfession().id().equals(this.getProfessionId(this.buyItem.getValue()))
            && PlayerUtils.distanceTo(arg) < this.villagerRange.getValue().floatValue()) {
            this.scannedBlockEntities.add(arg);
         }
      }

      this.scannedBlockEntities.sort(Comparator.comparingDouble(PlayerUtils::distanceTo));
      if (this.scannedBlockEntities.isEmpty()) {
         this.sendInfoMessage("未找到目标村民");
         this.setEnabled(false);
      }
   }

   @Override
   public void onEnable() {
      this.map.clear();
      this.activeVillager = null;
      this.tradeWaitTicks = 0;
      this.autoBuyState = AutoBuyState.SUPPLY;
      this.tradingActive = false;
      if (this.isInWorld()) {
         this.scanWorkstations();
         this.positions.clear();
         this.positions.addAll(this.list);
         this.pos = mc.player.getBlockPos();
         this.scanVillagers();
         this.entities.clear();
         this.entities.addAll(this.scannedBlockEntities);
         BaritoneAPI.getSettings().allowBreak.value = 0;
      }
   }

   public Block getWorkstationBlock() {
      if (!this.buyItem.getValue().equals(BuyItem.XP.name())) {
         String value = this.buyItem.getValue();
         if (!Objects.equals(BuyItem.GLOWSTONE.name(), value) && !this.buyItem.getValue().equals(BuyItem.PEAL.name())) {
            if (Objects.equals(BuyItem.GLASS.name(), this.buyItem.getValue())) {
               return Blocks.LECTERN;
            }

            value = this.buyItem.getValue();
            if (Objects.equals(BuyItem.APPLE.name(), value)) {
               return Blocks.COMPOSTER;
            }

            return Blocks.BREWING_STAND;
         }
      }

      return Blocks.BREWING_STAND;
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedYaw != -999.0F) {
            mc.player.setYaw(this.savedYaw);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            this.savedPitch = -999.0F;
         }
      }
   }

   public BlockPos findStandPosNear(Entity entity) {
      BlockPos blockPos = entity.getBlockPos();

      for (Direction direction : Direction.values()) {
         if (direction != Direction.DOWN && direction != Direction.UP && mc.world.getBlockState(blockPos.offset(direction)).getBlock().equals(this.getWorkstationBlock())) {
            return blockPos.offset(direction).offset(direction);
         }
      }

      return blockPos;
   }
}
