package me.ggboy.modules.core;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSentEvent;
import me.ggboy.events.impl.Render2DEvent;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.gui.hud.HudIconEntry;
import me.ggboy.gui.hud.ModuleListEntry;
import me.ggboy.gui.hud.PlayerHeadEntry;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.misc.ShulkerInfo;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.anim.Animation;
import me.ggboy.render.anim.Easing;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.font.CustomFont;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.misc.TextStyleUtils;
import me.ggboy.utils.player.EntityInfoUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.DistanceUnit;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.potion.Potions;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import org.apache.commons.lang3.StringUtils;
import org.joml.Quaternionf;
import org.joml.Vector3f;
public class HUD extends Module {
   public GroupSetting watermark = new GroupSetting("Watermark", "The settings for the client's watermark.");
   public BooleanSetting watermark2 = new BooleanSetting(
      "Watermark", "Enabled", "Renders the client's name and version at the top left.", new GroupExpandedVisibility(this.watermark), true
   );
   public StringSetting watermarkText = new StringSetting("WatermarkText", "Text", "The client name that will be rendered.", new GroupExpandedVisibility(this.watermark), "GGBOY");
   public BooleanSetting watermarkVersion = new BooleanSetting(
      "WatermarkVersion", "Version", "Renders the client's version after the name.", new GroupExpandedVisibility(this.watermark), true
   );
   public BooleanSetting watermarkMinecraftVersion = new BooleanSetting(
      "WatermarkMinecraftVersion", "MinecraftVersion", "Renders the client's minecraft version after the version.", new GroupExpandedVisibility(this.watermark), false
   );
   public BooleanSetting watermarkRevision = new BooleanSetting(
      "WatermarkRevision", "Revision", "Renders the client's git revision next to the version.", new BooleanVisibility(this.watermarkVersion, true), true
   );
   public BooleanSetting watermarkSync = new BooleanSetting(
      "WatermarkSync", "ColorSync", "Uses the client's color for the version.", new GroupExpandedVisibility(this.watermark), false
   );
   public GroupSetting welcomer = new GroupSetting("Welcomer", "The settings for the client's welcomer.");
   public BooleanSetting welcomer2 = new BooleanSetting("Welcomer", "Enabled", "Renders a nice welcome message directed to you.", new GroupExpandedVisibility(this.welcomer), true);
   public StringSetting welcomerText = new StringSetting(
      "WelcomerText", "Text", "The message that will be rendered.", new GroupExpandedVisibility(this.welcomer), "Hello, [username]! :^)"
   );
   public BooleanSetting welcomerSync = new BooleanSetting("WelcomerSync", "ColorSync", "Uses the client's color for the username.", new GroupExpandedVisibility(this.welcomer), false);
   public GroupSetting moduleList = new GroupSetting("ModuleList", "The settings for the client's list of enabled modules.");
   public BooleanSetting moduleList2 = new BooleanSetting(
      "ModuleList", "Enabled", "Renders every enabled module in an organized list.", new GroupExpandedVisibility(this.moduleList), true
   );
   public BooleanSetting onlyBind = new BooleanSetting("OnlyBind", "OnlyBind", "只显示绑定了按键的模块", new GroupExpandedVisibility(this.moduleList), true);
   public BooleanSetting metaData = new BooleanSetting("MetaData", "Whether or not to show module metadata in the module list.", new GroupExpandedVisibility(this.moduleList), true);
   public ModeSetting moduleColor = new ModeSetting(
      "ModuleColor",
      "Color",
      "The color mode for the modules on the list.",
      new GroupExpandedVisibility(this.moduleList),
      "Default",
      new String[]{"Default", "Rainbow", "Random"}
   );
   public ModeSetting moduleListSorting = new ModeSetting(
      "ModuleListSorting",
      "Sorting",
      "The sorting for the modules on the list.",
      new GroupExpandedVisibility(this.moduleList),
      "Width",
      new String[]{"Width", "Alphabetical"}
   );
   public GroupSetting playerRadar = new GroupSetting("Player Radar", "The settings for the client's list of players in render distance.");
   public BooleanSetting playerRadar2 = new BooleanSetting(
      "PlayerRadar", "Enabled", "Renders the name of every player in render distance.", new GroupExpandedVisibility(this.playerRadar), true
   );
   public NumberSetting playerRadarLimit = new NumberSetting(
      "PlayerRadarLimit",
      "Limit",
      "The maximum amount of players that will be listed. Setting it to 0 means removing the limiter.",
      new GroupExpandedVisibility(this.playerRadar),
      8,
      0,
      100
   );
   public ModeSetting playerRadarSorting = new ModeSetting(
      "PlayerRadarSorting",
      "Sorting",
      "The sorting for the players on the radar.",
      new GroupExpandedVisibility(this.playerRadar),
      "Distance",
      new String[]{"None", "Distance", "Alphabetical"}
   );
   public BooleanSetting playerRadarAntiBot = new BooleanSetting(
      "PlayerRadarAntiBot", "AntiBot", "Prevents bots from being listed on the radar.", new GroupExpandedVisibility(this.playerRadar), true
   );
   public BooleanSetting playerIcons = new BooleanSetting(
      "PlayerIcons", "Icons", "Renders the player's head icon next to their name.", new GroupExpandedVisibility(this.playerRadar), true
   );
   public BooleanSetting playerRadarDistance = new BooleanSetting(
      "PlayerRadarDistance", "Distance", "Renders the distance between you and the player.", new GroupExpandedVisibility(this.playerRadar), true
   );
   public BooleanSetting playerRadarEntityID = new BooleanSetting(
      "PlayerRadarEntityID", "EntityID", "Renders the player's entity ID.", new GroupExpandedVisibility(this.playerRadar), false
   );
   public BooleanSetting playerRadarGameMode = new BooleanSetting(
      "PlayerRadarGameMode", "GameMode", "Renders the player's current gamemode.", new GroupExpandedVisibility(this.playerRadar), true
   );
   public BooleanSetting playerRadarPing = new BooleanSetting("PlayerRadarPing", "Ping", "Renders the player's current latency.", new GroupExpandedVisibility(this.playerRadar), true);
   public BooleanSetting playerRadarHealth = new BooleanSetting(
      "PlayerRadarHealth", "Health", "Renders the player's current health.", new GroupExpandedVisibility(this.playerRadar), true
   );
   public BooleanSetting playerRadarTotems = new BooleanSetting(
      "PlayerRadarTotems", "Totems", "Renders the amount of totems that the player has popped.", new GroupExpandedVisibility(this.playerRadar), true
   );
   public GroupSetting entityList = new GroupSetting("EntityList", "实体列表");
   public BooleanSetting entityListEnable = new BooleanSetting("EntityList Enable", "Enabled", "实体列表", new GroupExpandedVisibility(this.entityList), true);
   public BooleanSetting itemEntity = new BooleanSetting("ItemEntity", "掉落物", new GroupExpandedVisibility(this.entityList), true);
   public BooleanSetting livingEntity = new BooleanSetting("LivingEntity", "生物", new GroupExpandedVisibility(this.entityList), true);
   public BooleanSetting entityListEdit = new BooleanSetting("EntityListEdit", "编辑", new BooleanVisibility(this.entityListEnable, true), false);
   public ColorSetting fontColor = new ColorSetting("FontColor", "字体颜色.", new BooleanVisibility(this.entityListEnable, true), ColorUtil.getLightBlue());
   public NumberSetting fontSize = new NumberSetting("FontSize", "字体大小.", new BooleanVisibility(this.entityListEnable, true), 13, 1, 48);
   public NumberSetting lineSpacing = new NumberSetting("LineSpacing", "行间隔.", new BooleanVisibility(this.entityListEnable, true), 1, 1, 20);
   public NumberSetting listX = new NumberSetting("List_x", "屏幕横向距离.", new BooleanVisibility(this.entityListEnable, true), 0, 0, 4000);
   public NumberSetting listY = new NumberSetting("List_y", "屏幕纵向距离.", new BooleanVisibility(this.entityListEnable, true), 0, 0, 4000);
   public GroupSetting inventory = new GroupSetting("Inventory", "背包渲染");
   public BooleanSetting inventoryEnable = new BooleanSetting("InventoryEnable", "Enabled", "背包渲染开关", new GroupExpandedVisibility(this.inventory), true);
   public BooleanSetting inventoryEdit = new BooleanSetting("InventoryEdit", "编辑", new BooleanVisibility(this.inventoryEnable, true), false);
   public NumberSetting inventoryScale = new NumberSetting("InventoryScale", "Scale", "倍数调整.", new BooleanVisibility(this.inventoryEnable, true), 1.0F, 0.1F, 2.0F);
   public NumberSetting invX = new NumberSetting("Inv_x", "屏幕横向距离.", new BooleanVisibility(this.inventoryEnable, true), 0, 0, 4000);
   public NumberSetting invY = new NumberSetting("Inv_y", "屏幕纵向距离.", new BooleanVisibility(this.inventoryEnable, true), 0, 0, 4000);
   public GroupSetting itemCounter = new GroupSetting("itemCounter", "计数器");
   public BooleanSetting itemCounterEnable = new BooleanSetting("itemCounterEnable", "Enabled", "计数器", new GroupExpandedVisibility(this.itemCounter), true);
   public BooleanSetting itemCounterEdit = new BooleanSetting("itemCounterEdit", "编辑", new BooleanVisibility(this.itemCounterEnable, true), false);
   public RegistryListSetting countItems = new RegistryListSetting("countItems", "计数物品", new BooleanVisibility(this.itemCounterEnable, true), RegistryKind.ITEMS);
   public BooleanSetting turtle = new BooleanSetting("turtle", "神龟", new BooleanVisibility(this.itemCounterEnable, true), false);
   public BooleanSetting strength = new BooleanSetting("strength", "力量药水", new BooleanVisibility(this.itemCounterEnable, true), false);
   public BooleanSetting notice = new BooleanSetting("notice", "低数量提示", new BooleanVisibility(this.itemCounterEnable, true), false);
   public NumberSetting noticeNum = new NumberSetting("noticeNum", "最小值", new BooleanVisibility(this.notice, true), 30, 1, 256);
   public NumberSetting anmotionDelay = new NumberSetting("anmotionDelay", "动画速度", new BooleanVisibility(this.notice, true), 10, 1, 100);
   public ColorSetting noticeColor = new ColorSetting("noticeColor", "提示颜色.", new BooleanVisibility(this.notice, true), ColorUtil.getLightBlue());
   public NumberSetting itemCounterScale = new NumberSetting("itemCounterScale", "Scale", "倍数调整.", new BooleanVisibility(this.itemCounterEnable, true), 1.0F, 0.1F, 2.0F);
   public NumberSetting itemCounterX = new NumberSetting("itemCounter_x", "屏幕横向距离.", new BooleanVisibility(this.itemCounterEnable, true), 0, 0, 4000);
   public NumberSetting itemCounterY = new NumberSetting("itemCounter_y", "屏幕纵向距离.", new BooleanVisibility(this.itemCounterEnable, true), 0, 0, 4000);
   public GroupSetting items = new GroupSetting("Items", "The settings for information about items in your inventory and specific item counters.");
   public BooleanSetting armor = new BooleanSetting("Armor", "Renders the armor you're currently wearing and its status.", new GroupExpandedVisibility(this.items), true);
   public ModeSetting armorDurability = new ModeSetting(
      "ArmorDurability",
      "Durability",
      "The way that the durability will be rendered in.",
      new BooleanVisibility(this.armor, true),
      "Both",
      new String[]{"None", "Bar", "Percentage", "Both"}
   );
   public BooleanSetting totemCounter = new BooleanSetting(
      "TotemCounter", "Renders the amount of totems that you have in your inventory.", new GroupExpandedVisibility(this.items), true
   );
   public GroupSetting playerModel = new GroupSetting("PlayerModel", "玩家模型.");
   public BooleanSetting showPlayerModel = new BooleanSetting("ShowPlayerModel", "人物模型.", new GroupExpandedVisibility(this.playerModel), false);
   public BooleanSetting playerModelEdit = new BooleanSetting("PlayerModelEdit", "位置编辑.", new BooleanVisibility(this.showPlayerModel, true), false);
   public NumberSetting playerScale = new NumberSetting("playerScale", "Scale", "倍数调整.", new BooleanVisibility(this.showPlayerModel, true), 1.0F, 0.1F, 2.0F);
   public NumberSetting modelX = new NumberSetting("Model_X", "屏幕横向距离.", new BooleanVisibility(this.showPlayerModel, true), 0, 0, 4000);
   public NumberSetting modelY = new NumberSetting("Model_Y", "屏幕纵向距离.", new BooleanVisibility(this.showPlayerModel, true), 0, 0, 4000);
   public BooleanSetting counterChatOffset = new BooleanSetting(
      "CounterChatOffset", "ChatOffset", "Offsets the crystal and XP counter's positions whenever the chat is open.", new GroupExpandedVisibility(this.items), false
   );
   public GroupSetting information = new GroupSetting("Information", "The settings for information about the game and the client.");
   public BooleanSetting health = new BooleanSetting("Health", "Renders your current health in the middle of the screen.", new GroupExpandedVisibility(this.information), false);
   public BooleanSetting ping = new BooleanSetting("Ping", "Renders your current latency to the server in milliseconds.", new GroupExpandedVisibility(this.information), true);
   public BooleanSetting tPS = new BooleanSetting("TPS", "Renders the server's current tick-rate.", new GroupExpandedVisibility(this.information), true);
   public BooleanSetting fPS = new BooleanSetting("FPS", "Renders the game's frames per second counter.", new GroupExpandedVisibility(this.information), true);
   public BooleanSetting packets = new BooleanSetting("Packets", "每秒进出网络包", new GroupExpandedVisibility(this.information), true);
   public BooleanSetting durability = new BooleanSetting("Durability", "Renders your held item durability.", new GroupExpandedVisibility(this.information), true);
   public ModeSetting speed = new ModeSetting(
      "Speed",
      "Renders the speed that you are currently moving at.",
      new GroupExpandedVisibility(this.information),
      "Kilometers",
      new String[]{"None", "Meters", "Kilometers", "Avg"}
   );
   public BooleanSetting uptime = new BooleanSetting("Uptime", "Renders the uptime of the client.", new GroupExpandedVisibility(this.information), false);
   public BooleanSetting serverBrand = new BooleanSetting(
      "ServerBrand", "Renders the brand of the server that you are currently on.", new GroupExpandedVisibility(this.information), false
   );
   public BooleanSetting address = new BooleanSetting("Address", "server address", new GroupExpandedVisibility(this.information), false);
   public BooleanSetting informationSync = new BooleanSetting(
      "InformationSync", "ColorSync", "Uses the client's color for the information elements.", new GroupExpandedVisibility(this.information), true
   );
   public BooleanSetting informationChatOffset = new BooleanSetting(
      "InformationChatOffset", "ChatOffset", "Offsets the rendering when the chat is open.", new GroupExpandedVisibility(this.information), true
   );
   public BooleanSetting sort = new BooleanSetting("Sort", "Sort", "Sort", new GroupExpandedVisibility(this.information), false);
   public GroupSetting potions = new GroupSetting("Potions", "The settings for information about potion effects and their status.");
   public BooleanSetting potions2 = new BooleanSetting(
      "Potions", "Enabled", "Renders the name and status of every potion effect you have.", new GroupExpandedVisibility(this.potions), true
   );
   public BooleanSetting potionIcons = new BooleanSetting(
      "PotionIcons", "Icons", "Whether or not to render the icons next to the potion's name.", new GroupExpandedVisibility(this.potions), true
   );
   public ModeSetting potionColor = new ModeSetting(
      "PotionColor",
      "Color",
      "The color that will be used in rendering the potion's text.",
      new GroupExpandedVisibility(this.potions),
      "Enhanced",
      new String[]{"Vanilla", "Enhanced", "Client"}
   );
   public ModeSetting potionSorting = new ModeSetting(
      "PotionSorting",
      "Sorting",
      "The sorting for the potion effects rendered.",
      new GroupExpandedVisibility(this.potions),
      "Alphabetical",
      new String[]{"None", "Width", "Alphabetical"}
   );
   public ModeSetting vanillaPotions = new ModeSetting(
      "VanillaPotions", "The way that the vanilla potion icons will be handled.", new GroupExpandedVisibility(this.potions), "Hide", new String[]{"Keep", "Move", "Hide"}
   );
   public GroupSetting position = new GroupSetting("Position", "The settings for information about your current position and velocity.");
   public BooleanSetting coordinates = new BooleanSetting("Coordinates", "Renders your current coordinates.", new GroupExpandedVisibility(this.position), true);
   public BooleanSetting netherCoordinates = new BooleanSetting(
      "NetherCoordinates", "Renders your current coordinates in the alternate dimension.", new BooleanVisibility(this.coordinates, true), true
   );
   public BooleanSetting direction = new BooleanSetting("Direction", "Renders the current direction that you are facing.", new GroupExpandedVisibility(this.position), true);
   public BooleanSetting positionSync = new BooleanSetting(
      "PositionSync", "ColorSync", "Uses the client's color for the position elements.", new GroupExpandedVisibility(this.position), true
   );
   public BooleanSetting positionChatOffset = new BooleanSetting(
      "PositionChatOffset", "ChatOffset", "Offsets the text when the chat is open.", new GroupExpandedVisibility(this.position), true
   );
   public GroupSetting color = new GroupSetting("Color", "The settings for the coloring of the text.");
   public ModeSetting color2 = new ModeSetting(
      "Color", "The color that will be applied to the text.", new GroupExpandedVisibility(this.color), "Default", new String[]{"Default", "Rainbow", "Wave", "Custom"}
   );
   public ColorSetting customColor = new ColorSetting(
      "CustomColor", "The color that will be used for the Custom mode.", new ModeVisibility(this.color2, "Custom"), ColorUtil.getLightBlue()
   );
   public ModeSetting rainbow = new ModeSetting(
      "Rainbow", "The mode for the HUD Rainbow.", new ModeVisibility(this.color2, "Rainbow"), "Vertical", new String[]{"Vertical", "Horizontal"}
   );
   public NumberSetting rainbowOffset = new NumberSetting(
      "RainbowOffset", "Offset", "The offset that will be applied to the rainbow.", new ModeVisibility(this.color2, "Rainbow", "Wave"), 10L, 1L, 50L
   );
   public BooleanSetting inversion = new BooleanSetting("Inversion", "Inverts primary and secondary colors.", new GroupExpandedVisibility(this.color), false);
   private final Animation animation = new Animation(300, Easing.EASE_OUT_CUBIC);
   private final Animation chatOffsetAnimation = new Animation(300, Easing.EASE_OUT_CUBIC);
   private float chatOffsetY;
   private List<ModuleListEntry> moduleListEntries = new ArrayList<>();
   private List<PlayerHeadEntry> playerHeadEntries = new ArrayList<>();
   private List<HudIconEntry> hudIconEntries = new ArrayList<>();
   private List list = new ArrayList();
   private double scrollOffset = 0.0;
   private List<String> activeLines = new ArrayList<>();
   private CopyOnWriteArrayList<Long> totemPopTimes = new CopyOnWriteArrayList<>();
   private CopyOnWriteArrayList<Long> recentMessageTimes = new CopyOnWriteArrayList<>();
   private boolean textPending = false;

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.showPlayerModel.getValue()) {
            ClientPlayerEntity player2 = mc.player;
            if (player2 != null) {
               float f = MathHelper.wrapDegrees(player2.prevYaw + (player2.getYaw() - player2.prevYaw) * mc.getRenderTickCounter().getTickDelta(true) + 180.0F);
               float f2 = player2.getPitch();
               if (this.playerModelEdit.getValue() && mc.currentScreen instanceof ClickGuiScreen) {
                  this.setPanelExpanded(false);
                  this.modelX.setValue(mc.mouse.getX());
                  this.modelY.setValue(mc.mouse.getY());
               }

               this.drawEntityInventoryModel(
                  event.getContext(),
                  this.modelX.getValue().intValue(),
                  this.modelY.getValue().intValue(),
                  (int)(30.0F * this.playerScale.getValue().floatValue()),
                  -f,
                  -f2,
                  player2
               );
            }
         }
      }
   }

   public int getNormalizedStackCount(ItemStack stack) {
      if (stack.getMaxCount() == 1) {
         return 64;
      } else {
         return stack.getMaxCount() == 16 ? stack.getCount() * 4 : stack.getCount();
      }
   }

   @EventHandler
   public void onRenderPlayerRadar(Render2DEvent event) {
      if (this.playerRadar2.getValue()) {
         int i = 0;

         for (PlayerHeadEntry playerHeadEntry : this.playerHeadEntries) {
            if (playerHeadEntry.headTexture() != null) {
               PlayerSkinDrawer.draw(
                  event.getContext(),
                  playerHeadEntry.headTexture(),
                  2,
                  1 + GGBoyClient.fontManager.getFontHeight() * 2 + (GGBoyClient.fontManager.getFontHeight() + 1) * i,
                  GGBoyClient.fontManager.getFontHeight(),
                  true,
                  false,
                  java.awt.Color.WHITE.getRGB()
               );
            }

            this.drawTextWithGradient(
               event.getContext(),
               playerHeadEntry.text(),
               2 + (playerHeadEntry.headTexture() != null ? GGBoyClient.fontManager.getFontHeight() + 2 : 0),
               2 + GGBoyClient.fontManager.getFontHeight() * 2 + (GGBoyClient.fontManager.getFontHeight() + 1) * i,
               GGBoyClient.friendManager.isFriend(playerHeadEntry.player().getName().getString()) ? GGBoyClient.friendManager.getFriendColor() : null
            );
            i++;
         }
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.packets.getValue()) {
         if (!this.totemPopTimes.isEmpty()) {
            this.totemPopTimes.removeIf(arg -> arg < System.currentTimeMillis());
         }

         if (!this.recentMessageTimes.isEmpty()) {
            this.recentMessageTimes.removeIf(arg -> arg < System.currentTimeMillis());
         }
      }
   }

   @EventHandler
   public void onRenderCoordinates(Render2DEvent event) {
      if (mc.player != null && mc.world != null) {
         float f = this.positionChatOffset.getValue() ? this.chatOffsetY : 0.0F;
         int i = 0;
         if (this.coordinates.getValue()) {
            String s2 = ""
               + this.getWhiteFormatting()
               + mc.player.getBlockX()
               + (
                  this.netherCoordinates.getValue()
                     ? Formatting.GRAY + " [" + this.getWhiteFormatting() + WorldUtils.getCoordinateScale(mc.player.getBlockX()) + Formatting.GRAY + "]"
                     : ""
               )
               + (!this.inversion.getValue() && !this.positionSync.getValue() ? Formatting.GRAY : Formatting.RESET)
               + ", "
               + this.getWhiteFormatting()
               + mc.player.getBlockY()
               + (!this.inversion.getValue() && !this.positionSync.getValue() ? Formatting.GRAY : Formatting.RESET)
               + ", "
               + this.getWhiteFormatting()
               + mc.player.getBlockZ()
               + (
                  this.netherCoordinates.getValue()
                     ? Formatting.GRAY + " [" + this.getWhiteFormatting() + WorldUtils.getCoordinateScale(mc.player.getBlockZ()) + Formatting.GRAY + "]"
                     : ""
               );
            DrawContext context = event.getContext();
            float f2 = mc.getWindow().getScaledHeight() - f - 0.0F - GGBoyClient.fontManager.getFontHeight() - 2.0F;
            DrawContext context2 = context;
            this.getClass();
            this.drawTextWithGradient(context2, s2, 2.0F, f2, null);
            i = 0 + GGBoyClient.fontManager.getFontHeight();
         }

         if (this.direction.getValue()) {
            String s3 = this.getResetFormatting()
               + StringUtils.capitalize(mc.player.getMovementDirection().getName())
               + (this.inversion.getValue() ? this.getWhiteFormatting() : Formatting.GRAY)
               + " ["
               + (this.inversion.getValue() ? this.getWhiteFormatting() : Formatting.WHITE)
               + WorldUtils.getAxisSign(mc.player.getMovementDirection())
               + (this.inversion.getValue() ? this.getWhiteFormatting() : Formatting.GRAY)
               + "]";
            DrawContext context3 = event.getContext();
            float f3 = mc.getWindow().getScaledHeight() - f - i - GGBoyClient.fontManager.getFontHeight() - 2.0F;
            java.awt.Color WHITE = this.positionSync.getValue() ? null : java.awt.Color.WHITE;
            float f4 = f3;
            DrawContext context4 = context3;
            this.drawTextWithGradient(context4, s3, 2.0F, f4, WHITE);
         }
      }
   }

   @EventHandler
   public void onRenderChatOffset(Render2DEvent event) {
      if (mc.player != null) {
         float f = mc.currentScreen instanceof ChatScreen ? 14.0F : 0.0F;
         this.chatOffsetY = this.chatOffsetAnimation.animateTo(f);
         Render2DUtils.fillRect(
            event.getMatrices(),
            2.0F,
            mc.getWindow().getScaledHeight() - this.chatOffsetY,
            mc.getWindow().getScaledWidth() - 2,
            mc.getWindow().getScaledHeight() + 12 - this.chatOffsetY,
            new java.awt.Color(0, 0, 0, (int)(mc.options.getTextBackgroundOpacity().getValue() * 255.0))
         );
         if (this.watermark2.getValue()) {
            String s2 = this.watermarkText.getValue()
               + (
                  this.watermarkVersion.getValue()
                     ? (this.watermarkSync.getValue() ? "" : (this.inversion.getValue() ? Formatting.GRAY : Formatting.WHITE))
                        + " 0.3.5"
                        + (this.watermarkMinecraftVersion.getValue() ? "-mc1.21.4" : "")
                     : ""
               );
            DrawContext context = event.getContext();
            this.getClass();
            this.drawTextWithGradient(context, s2, 2.0F, 2.0F, null);
         }

         if (this.uptime.getValue()) {
            String[] strings = TextStyleUtils.formatDuration((System.currentTimeMillis() - GGBoyClient.START_TIME) / 1000L);
            this.drawTextWithGradient(
               event.getContext(),
               "Uptime " + Formatting.WHITE + strings[0] + ":" + strings[1] + ":" + strings[2],
               2.0F,
               2 + (this.watermark2.getValue() ? GGBoyClient.fontManager.getFontHeight() : 0),
               this.informationSync.getValue() ? null : new java.awt.Color(170, 170, 170)
            );
         }

         if (this.welcomer2.getValue()) {
            String s3 = this.welcomerText
               .getValue()
               .replace(
                  "[username]",
                  (this.welcomerSync.getValue() ? "" : (this.inversion.getValue() ? Formatting.GRAY : Formatting.WHITE))
                     + mc.player.getName().getString()
                     + Formatting.RESET
               );
            DrawContext context2 = event.getContext();
            float f2 = mc.getWindow().getScaledWidth() / 2.0F - GGBoyClient.fontManager.getStringWidth(s3) / 2.0F;
            DrawContext context3 = context2;
            this.getClass();
            this.drawTextWithGradient(context3, s3, f2, 6.0F, null);
         }
      }
   }

   private void drawColoredText(DrawContext context, String s2, float f, float f2) {
      this.drawTextWithGradient(context, s2, f, f2, null);
   }

   public void drawTextWithColor(DrawContext context, String s2, float f, float f2, java.awt.Color color, CustomFont customFont) {
      if (color == null) {
         color = this.getHudColor(f2);
      }

      MatrixStack matrices = context.getMatrices();
      matrices.push();
      matrices.translate(f, f2, 0.0F);
      GGBoyClient.fontManager.drawStringWithFont(context, s2, 0, 0, color, customFont);
      matrices.pop();
   }

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (event.getSetting() == this.fontSize) {
         ((Font)GGBoyClient.moduleManager.getModule(Font.class)).applySelectedFont();
      }
   }

   private Formatting getResetFormatting() {
      return this.inversion.getValue() ? Formatting.GRAY : Formatting.RESET;
   }

   public void drawTextWithOptionalRainbow(DrawContext context, String s2, float f, float f2, boolean flag, java.awt.Color color) {
      if (color == null) {
         color = this.getHudColor(f2);
      }

      MatrixStack matrices = context.getMatrices();
      matrices.push();
      matrices.translate(f, f2, 0.0F);
      if (flag) {
         GGBoyClient.fontManager.drawRainbowString(context, s2, 0, 0, this.rainbowOffset.getValue().longValue() * 5L);
      } else {
         byte b = 0;
         byte b2 = 0;
         GGBoyClient.fontManager.drawString(context, s2, b2, b, color);
      }

      matrices.pop();
   }

   public HUD() {
      super("HUD", "Renders information about the game and the client on the screen.", ModuleCategory.CORE, false, true, false, 0);
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.packets.getValue()) {
         this.totemPopTimes.add(System.currentTimeMillis() + 1000L);
      }
   }

   @EventHandler
   public void onRenderInfoList(Render2DEvent event) {
      if (mc.player != null) {
         MatrixStack matrices = event.getMatrices();
         int i = 0;
         float f = this.informationChatOffset.getValue() ? this.chatOffsetY : 0.0F;
         if (this.health.getValue()) {
            String s2 = ColorUtil.getTpsFormatting(mc.player.getHealth() + mc.player.getAbsorptionAmount())
               + new DecimalFormat("0").format(mc.player.getHealth() + mc.player.getAbsorptionAmount());
            GGBoyClient.fontManager
               .drawStringWithOutline(
                  event.getContext(),
                  s2,
                  mc.getWindow().getScaledWidth() / 2 - GGBoyClient.fontManager.getStringWidth(s2) / 2,
                  mc.getWindow().getScaledHeight() / 2 + 16,
                  java.awt.Color.WHITE,
                  java.awt.Color.BLACK
               );
         }

         if (this.potions2.getValue()) {
            for (HudIconEntry hudIconEntry : this.hudIconEntries) {
               if (hudIconEntry.sprite() != null) {
                  matrices.push();
                  matrices.translate(
                     (float)(mc.getWindow().getScaledWidth() - 2 - GGBoyClient.fontManager.getStringWidth(hudIconEntry.text()) - GGBoyClient.fontManager.getFontHeight() - 2),
                     mc.getWindow().getScaledHeight() - f - 2.0F - GGBoyClient.fontManager.getFontHeight() - GGBoyClient.fontManager.getFontHeight() * i - 1.0F,
                     0.0F
                  );
                  event.getContext()
                     .drawSpriteStretched(RenderLayer::getGuiTextured, hudIconEntry.sprite(), 0, 0, GGBoyClient.fontManager.getFontHeight(), GGBoyClient.fontManager.getFontHeight());
                  matrices.pop();
               }

               boolean flag;
               DrawContext context;
               String s3;
               float f2;
               float f3;
               label112: {
                  context = event.getContext();
                  s3 = hudIconEntry.text();
                  f2 = mc.getWindow().getScaledWidth() - 2 - GGBoyClient.fontManager.getStringWidth(hudIconEntry.text());
                  f3 = mc.getWindow().getScaledHeight() - f - 2.0F - GGBoyClient.fontManager.getFontHeight() - GGBoyClient.fontManager.getFontHeight() * i;
                  if (this.potionColor.getValue().equals("Client")) {
                     String value = this.color2.getValue();
                     if (Objects.equals("Rainbow", value) && this.rainbow.getValue().equals("Horizontal")) {
                        flag = true;
                        break label112;
                     }
                  }

                  flag = false;
               }

               this.drawTextWithOptionalRainbow(context, s3, f2, f3, flag, hudIconEntry.color());
               i++;
            }
         }

         ArrayList list = new ArrayList();
         if (this.ping.getValue()) {
            list.add(this.getResetFormatting() + "Ping " + this.getWhiteFormatting() + GGBoyClient.serverTracker.getPing() + "ms");
         }

         if (this.fPS.getValue()) {
            list.add(this.getResetFormatting() + "FPS " + this.getWhiteFormatting() + GGBoyClient.fadingBoxRenderer.getRecentCount());
         }

         if (this.packets.getValue()) {
            list.add(this.getResetFormatting() + "Packets " + this.getWhiteFormatting() + this.totemPopTimes.size() + " -> " + this.recentMessageTimes.size());
         }

         if (this.durability.getValue()) {
            String s4 = "Durability " + (mc.player.getMainHandStack().getMaxDamage() - mc.player.getMainHandStack().getDamage());
            ((List)list).add(s4);
         }

         if (!Objects.equals("None".toUpperCase(), this.speed.getValue().toUpperCase())) {
            if (Objects.equals("Avg".toUpperCase(), this.speed.getValue().toUpperCase())) {
               String s5 = this.getResetFormatting() + "Speed " + this.getWhiteFormatting() + new DecimalFormat("0.00").format(GGBoyClient.playerTracker.getAverageSpeed()) + "km/s";
               ((List)list).add(s5);
            } else {
               list.add(
                  this.getResetFormatting()
                     + "Speed "
                     + this.getWhiteFormatting()
                     + new DecimalFormat("0.00")
                        .format(
                           EntityInfoUtils.getSpeed(
                              mc.player,
                              Objects.equals("Meters".toUpperCase(), this.speed.getValue().toUpperCase()) ? DistanceUnit.METERS : DistanceUnit.KILOMETERS
                           )
                        )
                     + (Objects.equals("Meters".toUpperCase(), this.speed.getValue().toUpperCase()) ? "m/s" : "km/h")
               );
            }
         }

         if (this.serverBrand.getValue()) {
            list.add(this.getResetFormatting() + "Brand " + this.getWhiteFormatting() + GGBoyClient.serverTracker.getServerBrand());
         }

         if (this.address.getValue()) {
            list.add(this.getResetFormatting() + "Address " + this.getWhiteFormatting() + GGBoyClient.serverTracker.getServerAddress());
         }

         float f4 = GGBoyClient.serverTracker.getTps();
         if (this.tPS.getValue()) {
            list.add(this.getResetFormatting() + "TPS " + this.getWhiteFormatting() + (f4 > 19.79 ? "20.00" : new DecimalFormat("00.00").format(f4)));
         }

         if (!list.isEmpty()) {
            if (this.sort.getValue()) {
               list.sort(Comparator.comparingInt(GGBoyClient.fontManager::getStringWidth).reversed());
            }

            for (String s6 : (Iterable<String>) (list)) {
               if (s6.startsWith("Durability")) {
                  if (mc.player.getMainHandStack().isDamageable()) {
                     int i2 = mc.player.getMainHandStack().getMaxDamage();
                     int i3 = mc.player.getMainHandStack().getDamage();
                     String s7 = String.valueOf(i2 - i3);
                     this.drawTextWithGradient(
                        event.getContext(),
                        this.getResetFormatting() + "Durability ",
                        mc.getWindow().getScaledWidth() - 2 - GGBoyClient.fontManager.getStringWidth("Durability ") - GGBoyClient.fontManager.getStringWidth(s7),
                        mc.getWindow().getScaledHeight() - f - 2.0F - GGBoyClient.fontManager.getFontHeight() + i * -GGBoyClient.fontManager.getFontHeight(),
                        this.informationSync.getValue() ? null : new java.awt.Color(170, 170, 170)
                     );
                     this.drawTextWithOptionalRainbow(
                        event.getContext(),
                        s7,
                        mc.getWindow().getScaledWidth() - 2 - GGBoyClient.fontManager.getStringWidth(s7),
                        mc.getWindow().getScaledHeight() - f - 2.0F - GGBoyClient.fontManager.getFontHeight() + i * -GGBoyClient.fontManager.getFontHeight(),
                        false,
                        new java.awt.Color(1.0F - (float)(i2 - i3) / i2, (float)(i2 - i3) / i2, 0.0F)
                     );
                     i++;
                  }
               } else {
                  this.drawTextWithGradient(
                     event.getContext(),
                     s6,
                     mc.getWindow().getScaledWidth() - 2 - GGBoyClient.fontManager.getStringWidth(s6),
                     mc.getWindow().getScaledHeight() - f - 2.0F - GGBoyClient.fontManager.getFontHeight() + i * -GGBoyClient.fontManager.getFontHeight(),
                     this.informationSync.getValue() ? null : new java.awt.Color(170, 170, 170)
                  );
                  i++;
               }
            }
         }
      }
   }

   @EventHandler
   public void onRenderModuleList(Render2DEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.moduleList2.getValue()) {
            Animation animation = this.animation;
            String value = this.vanillaPotions.getValue();
            float f = Objects.equals("Move".toUpperCase(), value.toUpperCase()) && !mc.player.getStatusEffects().isEmpty() ? (EntityInfoUtils.hasNegativeEffect(mc.player) ? 51 : 25) : 0.0F;
            float f2 = animation.animateTo(f);
            int i = 0;

            for (ModuleListEntry moduleListEntry : this.moduleListEntries) {
               float f3 = mc.getWindow().getScaledWidth()
                  - moduleListEntry.module().getToggleAnimation().animateTo(moduleListEntry.module().isEnabled() ? GGBoyClient.fontManager.getStringWidth(moduleListEntry.text()) + 2 : 0.0F);
               float f4 = 2.0F + f2 + i * GGBoyClient.fontManager.getFontHeight();
               this.drawModuleEntry(moduleListEntry.module(), event.getContext(), moduleListEntry.text(), f3, f4);
               i++;
            }
         }
      }
   }

   @EventHandler
   public void onRenderEntityList(Render2DEvent event) {
      if (this.entityListEnable.getValue()) {
         if (this.entityListEdit.getValue() && mc.currentScreen instanceof ClickGuiScreen) {
            this.setPanelExpanded(false);
            this.listX.setValue(mc.mouse.getX());
            NumberSetting listY = this.listY;
            Double doubleValue = mc.mouse.getY();
            listY.setValue(doubleValue);
         }

         int i = mc.options.getGuiScale().getValue() == 0 ? 1 : mc.options.getGuiScale().getValue();
         int i2 = 0;

         for (String s2 : this.activeLines) {
            this.drawTextWithColor(
               event.getContext(),
               s2,
               this.listX.getValue().intValue() / i + GGBoyClient.fontManager.getFontHeight(),
               this.listY.getValue().intValue() / i + GGBoyClient.fontManager.getFontHeight() * 2
                  + (GGBoyClient.fontManager.getFontHeight() + 1 + this.lineSpacing.getValue().floatValue()) * i2,
               this.fontColor.getColorValue().getColor(),
               GGBoyClient.fontManager.getSecondaryFont()
            );
            i2++;
         }
      }
   }

   public void setPanelExpanded(boolean flag) {
      ArrayList categoryPanels = GGBoyClient.clickGui.getCategoryPanels();
      Iterator iterator = categoryPanels.iterator();

      while (iterator.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)iterator.next();
         categoryPanel.expanded = flag;
         categoryPanel.hovered = !flag;
      }

      if (!flag) {
         if (((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).blur.getValue()) {
            this.textPending = true;
            ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).blur.setValue(false);
         }

         GGBoyClient.clickGui.setBackgroundAlpha(0);
      } else {
         if (this.textPending) {
            ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).blur.setValue(true);
            this.textPending = false;
         }

         GGBoyClient.clickGui.setBackgroundAlpha(100);
      }
   }

   public String formatEffectText(StatusEffectInstance statusEffectInstance) {
      return statusEffectInstance.getEffectType().value().getName().getString()
         + " "
         + (statusEffectInstance.getAmplifier() + 1)
         + " "
         + Formatting.WHITE
         + StatusEffectUtil.getDurationText(statusEffectInstance, 1.0F, mc.world.getTickManager().getTickRate())
            .getString()
            .replace(Text.translatable("effect.duration.infinite").getString(), "**:**");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.moduleList2.getValue()) {
            Comparator comparator = Comparator.comparingInt(arg -> -GGBoyClient.fontManager.getStringWidth(this.formatModuleDisplay(arg)));
            Comparator comparator2 = Comparator.comparing(Module::getName);
            ArrayList list = new ArrayList();
            Stream stream = GGBoyClient.moduleManager.getList().stream();
            Predicate predicate = arg2 -> ((Module) arg2).isEnabled() || ((Module) arg2).getToggleAnimation().animateTo(0.0F) > 0.0F;
            stream = stream.filter(predicate).filter(arg2 -> ((Module) arg2).drawn.getValue()).filter(arg -> !this.onlyBind.getValue() || ((Module) arg).getBindKey() != 0);
            Comparator comparator3 = Objects.equals("Width".toUpperCase(), this.moduleListSorting.getValue().toUpperCase()) ? comparator : comparator2;
            List toList = stream.sorted(comparator3).toList();
            Iterator iterator = toList.iterator();

            while (iterator.hasNext()) {
               Module module2 = (Module)iterator.next();
               String s2 = this.formatModuleDisplay(module2);
               list.add(new ModuleListEntry(module2, s2));
            }

            this.moduleListEntries = list;
         }

         if (this.playerRadar2.getValue()) {
            Comparator comparator4 = Comparator.comparingDouble(arg2 -> mc.player.distanceTo(((Entity) arg2)));
            Comparator comparator5 = Comparator.comparing(arg2 -> ((AbstractClientPlayerEntity) arg2).getName().getString());
            ArrayList list2 = new ArrayList();
            Stream stream2 = mc.world.getPlayers().stream();
            Predicate predicate2 = arg2 -> arg2 != mc.player;
            List list3 = stream2.filter(predicate2)
               .filter(arg -> !this.playerRadarAntiBot.getValue() || !EntityInfoUtils.isRealPlayer(((PlayerEntity) arg)))
               .sorted(Objects.equals("Distance".toUpperCase(), this.playerRadarSorting.getValue().toUpperCase()) ? comparator4 : comparator5)
               .limit(this.playerRadarLimit.getValue().longValue())
               .toList();
            Iterator iterator2 = list3.iterator();

            while (iterator2.hasNext()) {
               PlayerEntity player2 = (PlayerEntity)iterator2.next();
               Identifier id = null;
               if (this.playerIcons.getValue() && mc.getNetworkHandler() != null) {
                  PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(player2.getName().getString());
                  if (playerListEntry != null) {
                     id = playerListEntry.getSkinTextures().texture();
                  }
               }

               Object obj = ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).fakeName.getValue()
                  ? PlayerUtils.encodePlayerName(player2)
                  : player2.getName().getString();
               if (this.playerRadarDistance.getValue()) {
                  obj = "" + obj + Formatting.WHITE + " " + new DecimalFormat("0.0").format(mc.player.distanceTo(player2));
               }

               if (this.playerRadarEntityID.getValue()) {
                  obj = "" + obj + Formatting.WHITE + " " + player2.getId();
               }

               if (this.playerRadarGameMode.getValue()) {
                  obj = "" + obj + Formatting.WHITE + " [" + EntityInfoUtils.getGameModeLabel(EntityInfoUtils.getGameMode(player2)) + "]";
               }

               if (this.playerRadarPing.getValue()) {
                  obj = "" + obj + Formatting.WHITE + " " + EntityInfoUtils.getLatency(player2) + "ms";
               }

               if (this.playerRadarHealth.getValue()) {
                  obj = "" + obj
                     + ColorUtil.getTpsFormatting(player2.getHealth() + player2.getAbsorptionAmount())
                     + " "
                     + new DecimalFormat("0.0").format(player2.getHealth() + player2.getAbsorptionAmount())
                     + Formatting.RESET;
               }

               int i = (Integer)GGBoyClient.playerTracker.getMap().getOrDefault(player2.getUuid(), 0);
               if (this.playerRadarTotems.getValue() && i > 0) {
                  obj = "" + obj + ColorUtil.getPingFormatting(i) + " -" + i + Formatting.RESET;
               }

               list2.add(new PlayerHeadEntry(player2, (String)obj, id));
            }

            this.playerHeadEntries = list2;
         }

         if (this.potions2.getValue()) {
            Comparator comparator6 = Comparator.comparingInt(
               arg2 -> -GGBoyClient.fontManager.getStringWidth(((StatusEffectInstance) arg2).getEffectType().value().getName().getString() + " " + (((StatusEffectInstance) arg2).getAmplifier() + 1))
            );
            Comparator comparator7 = Comparator.comparing(arg2 -> ((StatusEffectInstance) arg2).getEffectType().value().getName().getString());
            ArrayList list4 = new ArrayList();
            Stream stream3 = mc.player.getStatusEffects().stream();
            Comparator comparator8 = Objects.equals("Width".toUpperCase(), this.potionSorting.getValue().toUpperCase()) ? comparator6 : comparator7;
            List toList2 = stream3.sorted(comparator8).toList();
            Iterator iterator3 = toList2.iterator();

            while (iterator3.hasNext()) {
               StatusEffectInstance statusEffectInstance = (StatusEffectInstance)iterator3.next();
               String s3 = this.formatEffectText(statusEffectInstance);
               Sprite sprite = null;
               if (this.potionIcons.getValue()) {
                  sprite = mc.getStatusEffectSpriteManager().getSprite(statusEffectInstance.getEffectType());
               }

               list4.add(
                  new HudIconEntry(
                     s3,
                     sprite,
                     Objects.equals("Vanilla".toUpperCase(), this.potionColor.getValue().toUpperCase())
                        ? new java.awt.Color(statusEffectInstance.getEffectType().value().getColor())
                        : (
                           Objects.equals("Enhanced".toUpperCase(), this.potionColor.getValue().toUpperCase())
                              ? (
                                 EntityInfoUtils.colors.containsKey(statusEffectInstance.getEffectType().value())
                                    ? (java.awt.Color)EntityInfoUtils.colors.get(statusEffectInstance.getEffectType().value())
                                    : new java.awt.Color(statusEffectInstance.getEffectType().value().getColor())
                              )
                              : null
                        )
                  )
               );
            }

            this.hudIconEntries = list4;
         }

         if (this.entityListEnable.getValue()) {
            Comparator comparator9 = Comparator.comparing(arg2 -> ((String) arg2).length());
            HashMap map = new HashMap();

            for (Entity entity2 : mc.world.getEntities()) {
               if (entity2 instanceof ItemEntity && this.itemEntity.getValue()) {
                  String string = ((ItemEntity)entity2).getStack().getName().getString();
                  int i2 = ((ItemEntity)entity2).getStack().getCount();
                  if (map.containsKey(string)) {
                     map.put(string, (Integer)map.get(string) + i2);
                  } else {
                     map.put(string, i2);
                  }
               }

               if (entity2 instanceof LivingEntity && !(entity2 instanceof PlayerEntity) && this.livingEntity.getValue()) {
                  String string2 = entity2.getName().getString();
                  if (map.containsKey(string2)) {
                     map.put(string2, (Integer)map.get(string2) + 1);
                  } else {
                     map.put(string2, 1);
                  }
               }
            }

            ArrayList list5 = new ArrayList();
            Iterator iterator4 = map.keySet().iterator();

            while (iterator4.hasNext()) {
               String s4 = (String)iterator4.next();
               list5.add(s4 + " x" + map.get(s4));
            }

            list5.sort(comparator9);
            list5.add(0, "Entitys in radius: " + map.size());
            this.activeLines = list5;
         }
      }
   }

   @EventHandler
   public void onRenderArmorHud(Render2DEvent event) {
      if (mc.player != null) {
         MatrixStack matrices = event.getMatrices();
         if (this.armor.getValue()) {
            int i = 0;
            Iterator iterator = mc.player.getArmorItems().iterator();

            while (iterator.hasNext()) {
               ItemStack stack = (ItemStack)iterator.next();
               if (!stack.isEmpty()) {
                  byte b;
                  if (!mc.player.isSubmergedInWater() && mc.player.getAir() >= mc.player.getMaxAir()) {
                     b = 0;
                  } else {
                     b = 10;
                  }

                  label331: {
                     int i2 = mc.getWindow().getScaledWidth() / 2 + 69 - 18 * i;
                     int i3 = mc.getWindow().getScaledHeight() - 55 - b;
                     event.getContext().drawItem(stack, i2, i3);
                     event.getContext().drawStackOverlay(mc.textRenderer, stack, i2, i3);
                     int i4 = stack.getDamage();
                     int i5 = stack.getMaxDamage();
                     if (!Objects.equals("Percentage".toUpperCase(), this.armorDurability.getValue().toUpperCase())) {
                        String value = this.armorDurability.getValue();
                        if (!Objects.equals("Both".toUpperCase(), value.toUpperCase()) || i5 <= 0) {
                           break label331;
                        }
                     }

                     matrices.push();
                     float f = 0.625F;
                     float f2 = 0.625F;
                     float f3 = 0.625F;
                     matrices.scale(f3, f2, f);
                     this.drawTextWithOptionalRainbow(
                        event.getContext(),
                        (i5 - i4) * 100 / i5 + "%",
                        (int)(((mc.getWindow().getScaledWidth() >> 1) + 70 - 18 * i) * 1.6F),
                        (int)((mc.getWindow().getScaledHeight() - 58 - b) * 1.6F - 5.0F),
                        false,
                        java.awt.Color.YELLOW
                     );
                     matrices.pop();
                  }

                  i++;
               }
            }
         }

         if (this.totemCounter.getValue()) {
            int i6 = mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
            if (i6 > 0) {
               byte b2;
               int i7;
               ItemStack stack2;
               int i8;
               label321: {
                  stack2 = new ItemStack(Items.TOTEM_OF_UNDYING);
                  i7 = mc.getWindow().getScaledWidth() / 2 - 9;
                  int i9 = mc.getWindow().getScaledHeight() - 55;
                  boolean flag = mc.player.isSubmergedInWater();
                  i8 = i9;
                  if (flag) {
                     GameMode currentGameMode = mc.interactionManager.getCurrentGameMode();
                     GameMode CREATIVE = GameMode.CREATIVE;
                     GameMode gameMode = currentGameMode;
                     if (gameMode != CREATIVE) {
                        b2 = 10;
                        break label321;
                     }
                  }

                  b2 = 0;
               }

               int i10 = i8 - b2;
               event.getContext().drawItem(stack2, i7, i10);
               event.getContext().drawStackOverlay(mc.textRenderer, stack2, i7, i10, String.valueOf(i6));
            }
         }

         label260:
         if (this.inventoryEnable.getValue()) {
            if (this.inventoryEdit.getValue() && mc.currentScreen instanceof ClickGuiScreen) {
               this.setPanelExpanded(false);
               this.invX.setValue(mc.mouse.getX());
               NumberSetting invY = this.invY;
               Double doubleValue = mc.mouse.getY();
               invY.setValue(doubleValue);
            }

            int i11;
            int i12;
            int i13;
            float f4;
            if (mc.options.getGuiScale().getValue() == 0) {
               i11 = 1;
               f4 = this.inventoryScale.getValue().floatValue();
               i13 = 0;
               i12 = 0;
            } else {
               i11 = mc.options.getGuiScale().getValue();
               f4 = this.inventoryScale.getValue().floatValue();
               i13 = 0;

               while (true) {
                  if (i13 >= 3) {
                     break label260;
                  }

                  i12 = 0;
                  if (i12 < 9) {
                     break;
                  }

                  i13++;
               }
            }

            outerLoop:
            while (true) {
               ItemStack stack3 = mc.player.getInventory().getStack(i13 * 9 + i12 + 9);
               float f5 = this.invX.getValue().intValue() / i11 + i12 * 15 * f4;
               float f6 = this.invY.getValue().intValue() / i11 - (60.0F - i13 * 20 * f4);
               matrices.push();
               float f7 = 0.0F;
               matrices.translate(f5, f6, f7);
               matrices.scale(f4, f4, 1.0F);
               event.getContext().drawItem(stack3, 0, 0);
               if (stack3.getCount() > 1) {
                  event.getContext().drawStackOverlay(mc.textRenderer, stack3, 0, 0, String.valueOf(stack3.getCount()));
               }

               if (stack3.getDamage() < stack3.getMaxDamage()) {
                  event.getContext().drawItemBar(stack3, 0, 0);
               }

               if (((ShulkerInfo)GGBoyClient.moduleManager.getModule(ShulkerInfo.class)).isEnabled()
                  && ((ShulkerInfo)GGBoyClient.moduleManager.getModule(ShulkerInfo.class)).icon.getValue()
                  && stack3.getItem() instanceof BlockItem arg
                  && arg.getBlock() instanceof ShulkerBoxBlock) {
                  ContainerComponent containerComponent = stack3.get(DataComponentTypes.CONTAINER);
                  if (containerComponent != null) {
                     HashMap map = new HashMap();
                     Iterator iterator2 = containerComponent.stream().toList().iterator();

                     while (iterator2.hasNext()) {
                        ItemStack stack4 = (ItemStack)iterator2.next();
                        if (!stack4.isEmpty()) {
                           if (map.containsKey(stack4.getItem())) {
                              map.put(stack4.getItem(), (Integer)map.get(stack4.getItem()) + this.getNormalizedStackCount(stack4));
                           } else {
                              Item item2 = stack4.getItem();
                              Integer integer = this.getNormalizedStackCount(stack4);
                              Item item3 = item2;
                              map.put(item3, integer);
                           }
                        }
                     }

                     if (!map.isEmpty()) {
                        Iterator iterator3 = map.keySet().iterator();
                        if (iterator3.hasNext()) {
                           Item item4 = (Item)iterator3.next();

                           outerLoop2:
                           while (true) {
                              Item item5 = item4;

                              while (iterator3.hasNext()) {
                                 item4 = (Item)iterator3.next();
                                 if (item5 == null) {
                                    continue outerLoop2;
                                 }

                                 if ((Integer)map.get(item4) > (Integer)map.get(item5)) {
                                    item5 = item4;
                                 }
                              }

                              if (item5 != null) {
                                 ItemStack stack5 = new ItemStack(item5);
                                 matrices.scale(0.5F, 0.5F, 1.0F);
                                 matrices.translate(0.0F, 0.0F, 100.0F);
                                 event.getContext().drawItem(stack5, 18, 18);
                              }
                              break;
                           }
                        }
                     }
                  }
               }

               matrices.pop();
               i12++;

               while (i12 >= 9) {
                  if (++i13 >= 3) {
                     break outerLoop;
                  }

                  i12 = 0;
               }
            }
         }

         if (this.itemCounterEnable.getValue()) {
            if (this.itemCounterEdit.getValue() && mc.currentScreen instanceof ClickGuiScreen) {
               boolean flag2 = false;
               this.setPanelExpanded(flag2);
               this.itemCounterX.setValue(mc.mouse.getX());
               this.itemCounterY.setValue(mc.mouse.getY());
            }

            int i14;
            java.awt.Color color;
            int i15;
            float f8;
            label361: {
               int i16;
               label251: {
                  int i17;
                  if (mc.options.getGuiScale().getValue() == 0) {
                     i14 = 1;
                     f8 = this.itemCounterScale.getValue().floatValue();
                     color = new java.awt.Color(
                        this.noticeColor.getColor().getRed(),
                        this.noticeColor.getColor().getGreen(),
                        this.noticeColor.getColor().getBlue(),
                        (int)(
                           (float)(mc.world.getTime() % this.anmotionDelay.getValue().intValue())
                              / this.anmotionDelay.getValue().floatValue()
                              * this.noticeColor.getColor().getAlpha()
                        )
                     );
                     Set entries = this.countItems.getEntries();
                     i15 = 0;
                     if (!entries.isEmpty()) {
                        Iterator iterator4 = entries.iterator();

                        while (iterator4.hasNext()) {
                           if (iterator4.next() instanceof Item item6) {
                              int i18 = InventoryUtils.findItems(item6).count();
                              Item item7;
                              int i19;
                              if (i18 == 0) {
                                 i19 = 1;
                                 item7 = item6;
                              } else {
                                 i19 = i18;
                                 item7 = item6;
                              }

                              ItemStack stack6 = new ItemStack(item7, i19);
                              float f9 = this.itemCounterX.getValue().intValue() / i14 + i15 * 20 * f8;
                              float f10 = this.itemCounterY.getValue().intValue() / i14;
                              matrices.push();
                              matrices.translate(f9, f10, 0.0F);
                              matrices.scale(f8, f8, 1.0F);
                              event.getContext().drawItem(stack6, 0, 0);
                              if (i18 >= 1) {
                                 event.getContext().drawStackOverlay(mc.textRenderer, stack6, 0, 0, String.valueOf(stack6.getCount()));
                                 if (this.notice.getValue()
                                    && i18 < this.noticeNum.getValue().intValue()
                                    && (stack6.getMaxCount() == 64 || this.noticeNum.getValue().intValue() < stack6.getMaxCount())) {
                                    event.getContext().fill(0, 0, 16, 16, 0, color.getRGB());
                                 }
                              } else if (this.notice.getValue()) {
                                 event.getContext().fill(0, 0, 16, 16, 0, color.getRGB());
                              }

                              matrices.pop();
                              i15++;
                           }
                        }
                     }

                     if (!this.turtle.getValue()) {
                        break label361;
                     }

                     i16 = 0;
                     i17 = 0;
                  } else {
                     i14 = mc.options.getGuiScale().getValue();
                     f8 = this.itemCounterScale.getValue().floatValue();
                     color = new java.awt.Color(
                        this.noticeColor.getColor().getRed(),
                        this.noticeColor.getColor().getGreen(),
                        this.noticeColor.getColor().getBlue(),
                        (int)(
                           (float)(mc.world.getTime() % this.anmotionDelay.getValue().intValue())
                              / this.anmotionDelay.getValue().floatValue()
                              * this.noticeColor.getColor().getAlpha()
                        )
                     );
                     Set entries2 = this.countItems.getEntries();
                     i15 = 0;
                     if (!entries2.isEmpty()) {
                        Iterator iterator5 = entries2.iterator();

                        while (iterator5.hasNext()) {
                           if (iterator5.next() instanceof Item item8) {
                              int i20 = InventoryUtils.findItems(item8).count();
                              Item item9;
                              int i21;
                              if (i20 == 0) {
                                 i21 = 1;
                                 item9 = item8;
                              } else {
                                 i21 = i20;
                                 item9 = item8;
                              }

                              ItemStack stack7 = new ItemStack(item9, i21);
                              float f11 = this.itemCounterX.getValue().intValue() / i14 + i15 * 20 * f8;
                              float f12 = this.itemCounterY.getValue().intValue() / i14;
                              matrices.push();
                              matrices.translate(f11, f12, 0.0F);
                              matrices.scale(f8, f8, 1.0F);
                              event.getContext().drawItem(stack7, 0, 0);
                              if (i20 >= 1) {
                                 event.getContext().drawStackOverlay(mc.textRenderer, stack7, 0, 0, String.valueOf(stack7.getCount()));
                                 if (this.notice.getValue()
                                    && i20 < this.noticeNum.getValue().intValue()
                                    && (stack7.getMaxCount() == 64 || this.noticeNum.getValue().intValue() < stack7.getMaxCount())) {
                                    event.getContext().fill(0, 0, 16, 16, 0, color.getRGB());
                                 }
                              } else if (this.notice.getValue()) {
                                 event.getContext().fill(0, 0, 16, 16, 0, color.getRGB());
                              }

                              matrices.pop();
                              i15++;
                           }
                        }
                     }

                     if (!this.turtle.getValue()) {
                        break label361;
                     }

                     i16 = 0;
                     i17 = 0;
                     if (i17 >= 36) {
                        break label251;
                     }
                  }

                  do {
                     ItemStack stack8 = mc.player.getInventory().getStack(i17);
                     Item item10 = stack8.getItem();
                     if (item10 instanceof PotionItem && InventoryUtils.hasSplashPotionEffect(stack8, StatusEffects.RESISTANCE.value(), 0)) {
                        i16++;
                     }
                  } while (++i17 < 36);
               }

               Item SPLASH_POTION = Items.SPLASH_POTION;
               int i22;
               if (i16 == 0) {
                  i22 = 1;
               } else {
                  i22 = i16;
               }

               ItemStack stack9 = new ItemStack(SPLASH_POTION, i22);
               ComponentType POTION_CONTENTS = DataComponentTypes.POTION_CONTENTS;
               PotionContentsComponent potionContentsComponent = new PotionContentsComponent(Potions.TURTLE_MASTER);
               ComponentType componentType = POTION_CONTENTS;
               stack9.set(componentType, potionContentsComponent);
               float f13 = this.itemCounterX.getValue().intValue() / i14 + i15 * 20 * f8;
               float f14 = this.itemCounterY.getValue().intValue() / i14;
               matrices.push();
               matrices.translate(f13, f14, 0.0F);
               matrices.scale(f8, f8, 1.0F);
               event.getContext().drawItem(stack9, 0, 0);
               if (i16 >= 1) {
                  event.getContext().drawStackOverlay(mc.textRenderer, stack9, 0, 0, String.valueOf(stack9.getCount()));
                  if (this.notice.getValue()
                     && i16 < this.noticeNum.getValue().intValue()
                     && (stack9.getMaxCount() == 64 || this.noticeNum.getValue().intValue() < stack9.getMaxCount())) {
                     event.getContext().fill(0, 0, 16, 16, 0, color.getRGB());
                  }
               } else if (this.notice.getValue()) {
                  DrawContext context = event.getContext();
                  int i23 = color.getRGB();
                  byte b3 = 0;
                  byte b4 = 16;
                  byte b5 = 16;
                  byte b6 = 0;
                  byte b7 = 0;
                  context.fill(b7, b6, b5, b4, b3, i23);
               }

               matrices.pop();
               i15++;
            }

            if (this.strength.getValue()) {
               int i24 = 0;

               for (int i25 = 0; i25 < 36; i25++) {
                  ItemStack stack10 = mc.player.getInventory().getStack(i25);
                  Item item11 = stack10.getItem();
                  if (item11 instanceof PotionItem && InventoryUtils.hasSplashPotionEffect(stack10, StatusEffects.STRENGTH.value(), 0)) {
                     i24++;
                  }
               }

               Item SPLASH_POTION2 = Items.SPLASH_POTION;
               int i26;
               if (i24 == 0) {
                  i26 = 1;
               } else {
                  i26 = i24;
               }

               ItemStack stack11 = new ItemStack(SPLASH_POTION2, i26);
               stack11.set(DataComponentTypes.POTION_CONTENTS, new PotionContentsComponent(Potions.STRENGTH));
               float f15 = this.itemCounterX.getValue().intValue() / i14 + i15 * 20 * f8;
               float f16 = this.itemCounterY.getValue().intValue() / i14;
               matrices.push();
               matrices.translate(f15, f16, 0.0F);
               matrices.scale(f8, f8, 1.0F);
               event.getContext().drawItem(stack11, 0, 0);
               if (i24 >= 1) {
                  event.getContext().drawStackOverlay(mc.textRenderer, stack11, 0, 0, String.valueOf(stack11.getCount()));
                  if (this.notice.getValue()
                     && i24 < this.noticeNum.getValue().intValue()
                     && (stack11.getMaxCount() == 64 || this.noticeNum.getValue().intValue() < stack11.getMaxCount())) {
                     event.getContext().fill(0, 0, 16, 16, 0, color.getRGB());
                  }
               } else if (this.notice.getValue()) {
                  event.getContext().fill(0, 0, 16, 16, 0, color.getRGB());
               }

               matrices.pop();
            }
         }
      }
   }

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (mc.currentScreen instanceof ClickGuiScreen) {
         if (KeyAction.fromId(event.getAction()) == KeyAction.Press && event.getButton() == 0) {
            if (this.playerModelEdit.getValue()) {
               this.playerModelEdit.setValue(false);
               this.setPanelExpanded(true);
               return;
            }

            if (this.entityListEdit.getValue()) {
               boolean flag = false;
               this.entityListEdit.setValue(flag);
               boolean flag2 = true;
               this.setPanelExpanded(flag2);
               return;
            }

            if (this.inventoryEdit.getValue()) {
               this.inventoryEdit.setValue(false);
               this.setPanelExpanded(true);
               return;
            }

            if (this.itemCounterEdit.getValue()) {
               this.itemCounterEdit.setValue(false);
               this.setPanelExpanded(true);
               return;
            }
         }
      } else {
         if (this.playerModelEdit.getValue()) {
            this.playerModelEdit.setValue(false);
            boolean flag3 = true;
            this.setPanelExpanded(flag3);
         }

         if (this.entityListEdit.getValue()) {
            this.entityListEdit.setValue(false);
            this.setPanelExpanded(true);
         }

         if (this.inventoryEdit.getValue()) {
            this.inventoryEdit.setValue(false);
            boolean flag4 = true;
            this.setPanelExpanded(flag4);
         }

         if (this.itemCounterEdit.getValue()) {
            this.itemCounterEdit.setValue(false);
            this.setPanelExpanded(true);
            return;
         }
      }
   }

   private void drawModuleEntry(Object obj, Object obj2, Object obj3, float f, float f2) {
      java.awt.Color color = this.getHudColor(f2);
      if (Objects.equals("Rainbow".toUpperCase(), this.moduleColor.getValue().toUpperCase())) {
         long l = (long)f2 / GGBoyClient.fontManager.getFontHeight() * this.rainbowOffset.getValue().longValue() * 10L;
         color = ColorUtil.rainbowOpaque(l);
      } else if (this.moduleColor.getValue().equals("Random")) {
         color = ColorUtil.colorFromHash(((Module)obj).getName());
      }

      DrawContext context = (DrawContext)obj2;
      String s2 = (String)obj3;
      boolean flag = (
            this.moduleColor.getValue().equals("Rainbow")
               || Objects.equals("Default", this.moduleColor.getValue()) && this.color2.getValue().equals("Rainbow")
         )
         && this.rainbow.getValue().equals("Horizontal");
      String s3 = s2;
      DrawContext context2 = context;
      this.drawTextWithOptionalRainbow(context2, s3, f, f2, flag, color);
   }

   private Formatting getWhiteFormatting() {
      return this.inversion.getValue() ? Formatting.RESET : Formatting.WHITE;
   }

   public void drawTextWithGradient(DrawContext context, String s2, float f, float f2, java.awt.Color color) {
      String value = this.color2.getValue();
      this.drawTextWithOptionalRainbow(context, s2, f, f2, Objects.equals("Rainbow", value) && this.rainbow.getValue().equals("Horizontal"), color);
   }

   @EventHandler
   public void onPacketSent(PacketSentEvent event) {
      if (this.packets.getValue()) {
         this.recentMessageTimes.add(System.currentTimeMillis() + 1000L);
      }
   }

   private void drawEntityInventoryModel(Object obj, int i, int i2, int i3, float f, float f2, Object obj2) {
      float f3 = (float)Math.atan(f / 40.0F);
      float f4 = (float)Math.atan(f2 / 40.0F);
      Quaternionf quaternionf = new Quaternionf().rotateZ((float) Math.PI);
      float f5 = ((LivingEntity)obj2).bodyYaw;
      float f6 = ((LivingEntity)obj2).getYaw();
      float f7 = ((LivingEntity)obj2).getPitch();
      float f8 = ((LivingEntity)obj2).prevHeadYaw;
      float f9 = ((LivingEntity)obj2).headYaw;
      ((LivingEntity)obj2).bodyYaw = 180.0F + f3 * 20.0F;
      LivingEntity entity2 = (LivingEntity)obj2;
      float f10 = 180.0F + f3 * 40.0F;
      entity2.setYaw(f10);
      ((LivingEntity)obj2).setPitch(-f4 * 20.0F);
      ((LivingEntity)obj2).headYaw = ((LivingEntity)obj2).getYaw();
      ((LivingEntity)obj2).prevHeadYaw = ((LivingEntity)obj2).getYaw();
      int i4 = mc.options.getGuiScale().getValue() == 0 ? 1 : mc.options.getGuiScale().getValue();
      InventoryScreen.drawEntity((DrawContext)obj, i / i4, i2 / i4, i3, new Vector3f(), quaternionf, null, (LivingEntity)obj2);
      ((LivingEntity)obj2).bodyYaw = f5;
      ((LivingEntity)obj2).setYaw(f6);
      ((LivingEntity)obj2).setPitch(f7);
      ((LivingEntity)obj2).prevHeadYaw = f8;
      ((LivingEntity)obj2).headYaw = f9;
   }

   private String formatModuleDisplay(Object obj) {
      return ((Module)obj).getName()
         + (
            !((Module)obj).getSuffix().isEmpty() && this.metaData.getValue()
               ? Formatting.GRAY + " [" + Formatting.WHITE + ((Module)obj).getSuffix() + Formatting.GRAY + "]"
               : ""
         );
   }

   private java.awt.Color getHudColor(float f) {
      if (Objects.equals("Rainbow".toUpperCase(), this.color2.getValue().toUpperCase())) {
         long l = (long)f / GGBoyClient.fontManager.getFontHeight() * this.rainbowOffset.getValue().longValue() * 10L;
         return ColorUtil.rainbowOpaque(l);
      } else if (Objects.equals("Wave".toUpperCase(), this.color2.getValue().toUpperCase())) {
         long l2 = (long)f / GGBoyClient.fontManager.getFontHeight() * this.rainbowOffset.getValue().longValue() * 20L;
         return ColorUtil.pulseFromSettings(ColorUtil.getClientColor(), l2);
      } else {
         return Objects.equals("Custom".toUpperCase(), this.color2.getValue().toUpperCase())
            ? ColorUtil.withAlpha(this.customColor.getColor(), 255)
            : ColorUtil.getClientColor();
      }
   }
}
