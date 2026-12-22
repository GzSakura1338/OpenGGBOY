package me.ggboy.mixins.gui;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import java.util.Comparator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.misc.ExtraTab;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
   @Unique
   private static final Identifier PING_UNKNOWN_ICON_TEXTURE = Identifier.ofVanilla("icon/ping_unknown");
   @Unique
   private static final Identifier PING_1_ICON_TEXTURE = Identifier.ofVanilla("icon/ping_1");
   @Unique
   private static final Identifier PING_2_ICON_TEXTURE = Identifier.ofVanilla("icon/ping_2");
   @Unique
   private static final Identifier PING_3_ICON_TEXTURE = Identifier.ofVanilla("icon/ping_3");
   @Unique
   private static final Identifier PING_4_ICON_TEXTURE = Identifier.ofVanilla("icon/ping_4");
   @Unique
   private static final Identifier PING_5_ICON_TEXTURE = Identifier.ofVanilla("icon/ping_5");
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   @Final
   private static Comparator<PlayerListEntry> ENTRY_ORDERING;

   @Shadow
   protected abstract List<PlayerListEntry> collectPlayerEntries();

   @Shadow
   protected abstract Text applyGameModeFormatting(PlayerListEntry playerListEntry2, MutableText mutableText);

   @Inject(method = "collectPlayerEntries", at = @At("HEAD"), cancellable = true)
   private void collectPlayerEntries(CallbackInfoReturnable<List<PlayerListEntry>> info) {
      if (((ExtraTab)GGBoyClient.moduleManager.getModule(ExtraTab.class)).isEnabled()) {
         info.setReturnValue(
            this.client
               .player
               .networkHandler
               .getListedPlayerListEntries()
               .stream()
               .sorted(ENTRY_ORDERING)
               .limit(((ExtraTab)GGBoyClient.moduleManager.getModule(ExtraTab.class)).tabSize.getValue().longValue())
               .toList()
         );
      }
   }

   @Inject(method = "getPlayerName", at = @At("HEAD"), cancellable = true)
   public void getPlayerName(PlayerListEntry playerListEntry, CallbackInfoReturnable<Text> info) {
      ExtraTab betterTab = (ExtraTab)GGBoyClient.moduleManager.getModule(ExtraTab.class);
      if (betterTab.isEnabled()) {
         info.setReturnValue(betterTab.formatPlayerName(playerListEntry));
      }
   }

   @ModifyArg(method = "render", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I"), index = 0)
   private int modifyWidth(int width) {
      ExtraTab betterTab = (ExtraTab)GGBoyClient.moduleManager.getModule(ExtraTab.class);
      return betterTab.isEnabled() && betterTab.accurateLatency.getValue() ? width + 30 : width;
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I", shift = Shift.BEFORE))
   private void modifyHeight(CallbackInfo ci, @Local(ordinal = 5) LocalIntRef o, @Local(ordinal = 6) LocalIntRef p) {
      ExtraTab betterTab = (ExtraTab)GGBoyClient.moduleManager.getModule(ExtraTab.class);
      if (betterTab.isEnabled()) {
         int newP = 1;

         int newO;
         for (int totalPlayers = newO = this.collectPlayerEntries().size();
            newO > betterTab.tabHeight.getValue().intValue();
            newO = (totalPlayers + newP - 1) / newP
         ) {
            newP++;
         }

         o.set(newO);
         p.set(newP);
      }
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void shiftWholeTabMatrix(DrawContext context, int scaledWindowWidth, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
      ExtraTab betterTab = (ExtraTab)GGBoyClient.moduleManager.getModule(ExtraTab.class);
      if (betterTab.isEnabled() && betterTab.scollable.getValue()) {
         int off = (int)betterTab.scrollOffset;
         context.getMatrices().translate(0.0F, (float)(-off), 0.0F);
      }
   }
}
