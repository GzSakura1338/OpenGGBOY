package me.ggboy.modules.misc;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.MouseScrollEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.world.GameMode;
public class ExtraTab extends Module {
   public NumberSetting tabSize = new NumberSetting("TabSize", "在Tab列表中显示的玩家总数", 1000, 1, 1000);
   public NumberSetting tabHeight = new NumberSetting("TabHeight", "列高", 20, 1, 1000);
   public BooleanSetting scollable = new BooleanSetting("scollable", "Tap滚动", true);
   public NumberSetting scrollSpeed = new NumberSetting("scrollSpeed", "滚动速度", new BooleanVisibility(this.scollable, true), 10, 1, 50);
   public BooleanSetting self = new BooleanSetting("Self", "高亮显示自己", true);
   public ColorSetting selfColor = new ColorSetting(
      "SelfColor", "高亮显示自己的颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public BooleanSetting friends = new BooleanSetting("Friends", "高亮显示好友", true);
   public ColorSetting friendColor = new ColorSetting(
      "FriendColor", "高亮显示好友的颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public BooleanSetting accurateLatency = new BooleanSetting("AccurateLatency", "显示延迟", true);
   public BooleanSetting gamemode = new BooleanSetting("Gamemode", "游戏模式", false);
   public double scrollOffset = 0.0;

   public Text formatPlayerName(PlayerListEntry playerListEntry) {
      Text displayName = playerListEntry.getDisplayName();
      if (displayName == null) {
         displayName = Text.literal(playerListEntry.getProfile().getName());
      }

      label63: {
         java.awt.Color color;
         if (playerListEntry.getProfile().getId().toString().equals(mc.player.getGameProfile().getId().toString()) && this.self.getValue()) {
            color = this.selfColor.getColor();
         } else {
            if (!this.friends.getValue() || !GGBoyClient.friendManager.isFriend(playerListEntry.getProfile().getName())) {
               break label63;
            }

            color = this.friendColor.getColor();
         }

         if (color != null) {
            String string = ((Text)displayName).getString();

            for (Formatting formatting : Formatting.values()) {
               if (formatting.isColor()) {
                  string = string.replace(formatting.toString(), "");
               }
            }

            displayName = Text.literal(string).setStyle(displayName.getStyle().withColor(TextColor.fromRgb(this.colorToArgb(color))));
         }
      }

      if (this.gamemode.getValue()) {
         GameMode gameMode = playerListEntry.getGameMode();
         String s = "?";
         if (gameMode != null) {
            s = switch (gameMode) {
               case SPECTATOR -> "Sp";
               case SURVIVAL -> "S";
               case CREATIVE -> "C";
               case ADVENTURE -> "A";
               default -> throw new MatchException(null, null);
            };
         }

         MutableText mutableText = Text.literal("");
         mutableText.append((Text)displayName);
         mutableText.append(" [" + s + "]");
         displayName = mutableText;
      }

      return (Text)displayName;
   }

   public ExtraTab() {
      super("ExtraTab", "Extends the size of the player list.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("Tab优化");
   }

   @EventHandler
   public void onMouseScroll(MouseScrollEvent event) {
      if (!this.isOutOfWorld()) {
         if (this.scollable.getValue()) {
            if (mc.options.playerListKey.isPressed()) {
               this.scrollOffset = this.scrollOffset + event.vertical * this.scrollSpeed.getValue().intValue();
               event.setCancelled(true);
            }
         }
      }
   }

   public static int packArgb(int i, int i2, int i3, int i4) {
      return (i << 16) + (i2 << 8) + i3 + (i4 << 24);
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         if (!mc.options.playerListKey.isPressed()) {
            this.scrollOffset = 0.0;
         }
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof PlayerListS2CPacket playerListS2CPacket) {
         System.out.println(playerListS2CPacket.getEntries());
         System.out.println(playerListS2CPacket.getPlayerAdditionEntries());
         System.out.println("==================================");
      }
   }

   public int colorToArgb(java.awt.Color color) {
      return packArgb(color.getRed(), color.getGreen(), color.getGreen(), color.getAlpha());
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.tabSize.getValue().intValue());
   }
}
