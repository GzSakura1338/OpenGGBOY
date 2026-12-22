package me.ggboy.modules.player;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.GrindEBookStep;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.BookEnchantment;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.PreciseBlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.MerchantScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.VillagerProfession;
public class GrindEBook extends Module {
   public GroupSetting type1 = new GroupSetting("Type1", "附魔书类型1");
   public BooleanSetting type1Enable = new BooleanSetting("type_1_enable", "Enable", "启用", new GroupExpandedVisibility(this.type1), false);
   public ModeSetting bookType1 = new ModeSetting(
         "BookType1",
         "附魔书类型",
         new GroupExpandedVisibility(this.type1),
         BookEnchantment.BAO_HU.name(),
         (String[])Arrays.stream(BookEnchantment.values()).map(Enum::name).toArray(String[]::new)
      )
      .setTranslateValues(true);
   public NumberSetting level1 = new NumberSetting("Level1", "附魔等级", new GroupExpandedVisibility(this.type1), 1, 1, 10);
   public NumberSetting price1 = new NumberSetting("Price1", "价格", new GroupExpandedVisibility(this.type1), 64, 1, 64);
   public GroupSetting type2 = new GroupSetting("Type2", "附魔书类型2");
   public BooleanSetting type2Enable = new BooleanSetting("type_2_enable", "Enable", "启用", new GroupExpandedVisibility(this.type2), false);
   public ModeSetting bookType2 = new ModeSetting(
         "BookType2",
         "附魔书类型",
         new GroupExpandedVisibility(this.type2),
         BookEnchantment.BAO_HU.name(),
         (String[])Arrays.stream(BookEnchantment.values()).map(Enum::name).toArray(String[]::new)
      )
      .setTranslateValues(true);
   public NumberSetting level2 = new NumberSetting("Level2", "附魔等级", new GroupExpandedVisibility(this.type2), 1, 1, 10);
   public NumberSetting price2 = new NumberSetting("Price2", "价格", new GroupExpandedVisibility(this.type2), 64, 1, 64);
   public GroupSetting type3 = new GroupSetting("Type3", "附魔书类型3");
   public BooleanSetting type3Enable = new BooleanSetting("type_3_enable", "Enable", "启用", new GroupExpandedVisibility(this.type3), false);
   public ModeSetting modeSetting;
   public NumberSetting level3;
   public NumberSetting price3;
   public GroupSetting type4;
   public BooleanSetting type4Enable;
   public ModeSetting modeSetting2;
   public NumberSetting level4;
   public NumberSetting price4;
   public GroupSetting type5;
   public BooleanSetting type5Enable;
   public ModeSetting modeSetting3;
   public NumberSetting level5;
   public NumberSetting price5;
   public BooleanSetting truthInteract;
   public BooleanSetting pauseONScreen;
   public BooleanSetting showMsg;
   public GrindEBookStep grindEBookStep;
   public BlockPos pos;
   public VillagerEntity targetVillager;
   public float savedYaw;
   public float savedPitch;

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.pauseONScreen.getValue() || !(mc.currentScreen instanceof ClickGuiScreen)) {
            switch (this.grindEBookStep) {
               case Place:
                  if (this.targetVillager != null) {
                     ClientWorld world = mc.world;
                     int i = this.targetVillager.getId();
                     if (world.getEntityById(i) != null) {
                        if (this.targetVillager.getVillagerData().getProfession() == VillagerProfession.NONE) {
                           int i2 = HotbarUtils.findLastHotbarItemSlot(Items.LECTERN);
                           if (i2 == -1) {
                              i2 = HotbarUtils.findLastStorageItemSlot(Items.LECTERN);
                           }

                           if (i2 == -1) {
                              this.sendInfoMessage("未找到讲台！");
                              this.setEnabled(false);
                              return;
                           }

                           int i3 = mc.player.getInventory().selectedSlot;
                           if (i2 < 9) {
                              InventoryUtils.selectHotbarSlot(i2);
                           } else {
                              InventoryUtils.swapWithSelectedSlot(i2);
                           }

                           PlacementUtils.canPlaceAt(this.pos);
                           if (i2 < 9) {
                              InventoryUtils.selectHotbarSlot(i3);
                           } else {
                              InventoryUtils.swapWithSelectedSlot(i2);
                           }

                           this.grindEBookStep = GrindEBookStep.Check;
                           return;
                        }
                        break;
                     }
                  }

                  this.sendInfoMessage("未找到村民！");
                  this.setEnabled(false);
                  return;
               case Check:
                  if (this.pos != null && this.targetVillager != null) {
                     if (mc.world.getEntityById(this.targetVillager.getId()) == null) {
                        this.sendInfoMessage("未找到村民！");
                        this.setEnabled(false);
                        return;
                     }

                     if (this.targetVillager.getVillagerData().getProfession() != VillagerProfession.LIBRARIAN) {
                        break;
                     }

                     if (!(mc.currentScreen instanceof MerchantScreen merchantScreen)) {
                        if (this.truthInteract.getValue()) {
                           this.savedYaw = mc.player.getYaw();
                           this.savedPitch = mc.player.getPitch();
                           mc.player.setYaw((float)AngleUtils.getYawTo(this.targetVillager.getEyePos()));
                           mc.player.setPitch((float)AngleUtils.getPitchTo(this.targetVillager.getEyePos()));
                           PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                           mc.options.useKey.setPressed(true);
                           mc.interactionManager.interactEntity(mc.player, this.targetVillager, Hand.MAIN_HAND);
                        } else {
                           GGBoyClient.rotationPacketSender
                              .sendRotation(new Rotation((float)AngleUtils.getYawTo(this.targetVillager), (float)AngleUtils.getBodyCenterY(this.targetVillager)).setPriority(15));
                           mc.interactionManager.interactEntity(mc.player, this.targetVillager, Hand.MAIN_HAND);
                           mc.player
                              .networkHandler
                              .sendPacket(PlayerInteractEntityC2SPacket.interact(this.targetVillager, mc.player.isSneaking(), Hand.MAIN_HAND));
                           PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                           GGBoyClient.rotationPacketSender.syncRotation();
                        }
                        break;
                     }

                     TradeOfferList recipes = merchantScreen.getScreenHandler().getRecipes();
                     int i4 = 0;

                     Entry entry;
                     TradeOffer tradeOffer;
                     outerLoop:
                     while (true) {
                        if (i4 >= recipes.size()) {
                           this.grindEBookStep = GrindEBookStep.Break;
                           mc.currentScreen.close();
                           return;
                        }

                        tradeOffer = (TradeOffer)recipes.get(i4);
                        ItemStack sellItem = tradeOffer.getSellItem();
                        if (sellItem.getItem() == Items.ENCHANTED_BOOK) {
                           for (Entry entry2 : sellItem.get(DataComponentTypes.STORED_ENCHANTMENTS).getEnchantmentEntries()) {
                              entry = entry2;
                              String string = ((Enchantment)((RegistryEntry)entry.getKey()).value()).description().getString();
                              int i5 = entry.getIntValue();
                              int i6 = tradeOffer.getDisplayedFirstBuyItem().getCount();
                              if (this.type1Enable.getValue()
                                    && Objects.equals(BookEnchantment.valueOf(this.bookType1.getValue()).displayName, string)
                                    && i5 == this.level1.getValue().intValue()
                                    && i6 <= this.price1.getValue().intValue()
                                 || this.type2Enable.getValue()
                                    && string.equals(BookEnchantment.valueOf(this.bookType2.getValue()).displayName)
                                    && i5 == this.level2.getValue().intValue()
                                    && i6 <= this.price2.getValue().intValue()
                                 || this.type3Enable.getValue()
                                    && string.equals(BookEnchantment.valueOf(this.modeSetting.getValue()).displayName)
                                    && i5 == this.level3.getValue().intValue()
                                    && i6 <= this.price3.getValue().intValue()
                                 || this.type4Enable.getValue()
                                    && string.equals(BookEnchantment.valueOf(this.modeSetting2.getValue()).displayName)
                                    && i5 == this.level4.getValue().intValue()
                                    && i6 <= this.price4.getValue().intValue()) {
                                 break outerLoop;
                              }

                              if (this.type5Enable.getValue()) {
                                 if (Objects.equals(BookEnchantment.valueOf(this.modeSetting3.getValue()).displayName, string) && i5 == this.level5.getValue().intValue() && i6 <= this.price5.getValue().intValue()) {
                                    break outerLoop;
                                 }
                              }

                              if (this.showMsg.getValue()) {
                                 this.sendMessage(
                                    "发现："
                                       + entry.getIntValue()
                                       + " 级 "
                                       + ((Enchantment)((RegistryEntry)entry.getKey()).value()).description().getString()
                                       + "  价格："
                                       + tradeOffer.getDisplayedFirstBuyItem().getCount()
                                 );
                              }
                           }
                        }

                        i4++;
                     }

                     this.sendMessage(
                        "已找到："
                           + entry.getIntValue()
                           + " 级 "
                           + ((Enchantment)((RegistryEntry)entry.getKey()).value()).description().getString()
                           + "  价格："
                           + tradeOffer.getDisplayedFirstBuyItem().getCount()
                     );
                     this.setEnabled(false);
                     return;
                  }

                  this.sendInfoMessage("未找到村民或者讲台");
                  this.setEnabled(false);
                  return;
               case Break:
                  if (this.pos == null) {
                     this.sendInfoMessage("未找到讲台坐标！");
                     this.setEnabled(false);
                     return;
                  }

                  if (mc.currentScreen != null && !(mc.currentScreen instanceof ClickGuiScreen)) {
                     mc.currentScreen.close();
                  }

                  if (mc.world.getBlockState(this.pos).getBlock().asItem() == Items.AIR) {
                     this.grindEBookStep = GrindEBookStep.Place;
                  } else {
                     this.savedYaw = mc.player.getYaw();
                     this.savedPitch = mc.player.getPitch();
                     ClientPlayerEntity player = mc.player;
                     float f = (float)AngleUtils.getYawTo(this.pos);
                     player.setYaw(f);
                     mc.player.setPitch((float)AngleUtils.getPitchTo(this.pos));
                     if (!(mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
                        int i7 = InventoryUtils.findContainerSlotByClass(AxeItem.class);
                        if (i7 == -1) {
                           this.sendInfoMessage("未找到斧头！");
                           this.setEnabled(false);
                           return;
                        }

                        InventoryUtils.swapWithSelectedSlot(i7);
                     }

                     mc.interactionManager.updateBlockBreakingProgress(this.pos, PlayerUtils.getClosestFacing(this.pos));
                  }
            }
         }
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedYaw != -999.0F) {
            mc.player.setYaw(this.savedYaw);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            float f = this.savedPitch;
            mc.player.setPitch(f);
            this.savedPitch = -999.0F;
         }
      }
   }

   public GrindEBook() {
      super("GrindEBook", "刷附魔书", ModuleCategory.PLAYER);
      GroupExpandedVisibility groupExpandedVisibility = new GroupExpandedVisibility(this.type3);
      String s = BookEnchantment.BAO_HU.name();
      Stream stream = Arrays.stream(BookEnchantment.values()).map(Enum::name);
      IntFunction intFunction = String[]::new;
      this.modeSetting = new ModeSetting("BookType3", "附魔书类型", groupExpandedVisibility, s, (String[])stream.toArray(intFunction)).setTranslateValues(true);
      this.level3 = new NumberSetting("Level3", "附魔等级", new GroupExpandedVisibility(this.type3), 1, 1, 10);
      this.price3 = new NumberSetting("Price3", "价格", new GroupExpandedVisibility(this.type3), 64, 1, 64);
      this.type4 = new GroupSetting("Type4", "附魔书类型4");
      this.type4Enable = new BooleanSetting("type_4_enable", "Enable", "启用", new GroupExpandedVisibility(this.type4), false);
      groupExpandedVisibility = new GroupExpandedVisibility(this.type4);
      s = BookEnchantment.BAO_HU.name();
      stream = Arrays.stream(BookEnchantment.values()).map(Enum::name);
      IntFunction intFunction2 = String[]::new;
      this.modeSetting2 = new ModeSetting("BookType4", "附魔书类型", groupExpandedVisibility, s, (String[])stream.toArray(intFunction2)).setTranslateValues(true);
      this.level4 = new NumberSetting("Level4", "附魔等级", new GroupExpandedVisibility(this.type4), 1, 1, 10);
      this.price4 = new NumberSetting("Price4", "价格", new GroupExpandedVisibility(this.type4), 64, 1, 64);
      this.type5 = new GroupSetting("Type5", "附魔书类型5");
      this.type5Enable = new BooleanSetting("type_5_enable", "Enable", "启用", new GroupExpandedVisibility(this.type5), false);
      this.modeSetting3 = new ModeSetting(
            "BookType5",
            "附魔书类型",
            new GroupExpandedVisibility(this.type5),
            BookEnchantment.BAO_HU.name(),
            (String[])Arrays.stream(BookEnchantment.values()).map(Enum::name).toArray(String[]::new)
         )
         .setTranslateValues(true);
      this.level5 = new NumberSetting("Level5", "附魔等级", new GroupExpandedVisibility(this.type5), 1, 1, 10);
      this.price5 = new NumberSetting("Price5", "价格", new GroupExpandedVisibility(this.type5), 64, 1, 64);
      this.truthInteract = new BooleanSetting("TruthInteract", "真实交互", false);
      this.pauseONScreen = new BooleanSetting("PauseONScreen", "ClickGui暂停", false);
      this.showMsg = new BooleanSetting("ShowMsg", "显示信息", false);
      this.grindEBookStep = GrindEBookStep.Check;
      this.pos = null;
      this.targetVillager = null;
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
      this.setDescription("刷附魔书");
   }

   @Override
   public void onEnable() {
      if (this.isInWorld()) {
         this.savedYaw = -999.0F;
         this.savedPitch = -999.0F;
         this.pos = null;
         this.targetVillager = null;
         if (mc.crosshairTarget.getType() != Type.BLOCK) {
            this.sendInfoMessage("请先将视线对准讲台！");
            this.setEnabled(false);
         } else {
            this.pos = new PreciseBlockPos(mc.crosshairTarget.getPos());
            if (mc.world.getBlockState(this.pos).getBlock() != Blocks.LECTERN) {
               this.sendInfoMessage("请先将视线对准讲台！");
               this.setEnabled(false);
            } else {
               double d = 0.0;

               for (Entity entity : mc.world.getEntities()) {
                  if (entity instanceof VillagerEntity && PlayerUtils.distanceTo(entity) < 5.0) {
                     double d2 = PlayerUtils.distanceBetweenBlocks(entity.getBlockPos(), this.pos);
                     if (this.targetVillager == null) {
                        this.targetVillager = (VillagerEntity)entity;
                        d = d2;
                     } else if (d2 < d) {
                        this.targetVillager = (VillagerEntity)entity;
                        d = d2;
                     }
                  }
               }
            }
         }
      }
   }
}
