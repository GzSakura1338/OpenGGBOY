package me.ggboy.mixins.gui;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.misc.AutoReconnect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget.Builder;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(DisconnectedScreen.class)
public class DisconnectedScreenMixin extends Screen {
   @Shadow
   @Final
   private DirectionalLayoutWidget grid;
   @Unique
   private ButtonWidget toggleButton;
   @Unique
   private ButtonWidget button;
   @Unique
   private double time = 100.0;

   protected DisconnectedScreenMixin(Text title) {
      super(title);
   }

   @Inject(
      method = "init",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/DirectionalLayoutWidget;refreshPositions()V", shift = Shift.BEFORE)
   )
   private void init(CallbackInfo info) {
      if (GGBoyClient.serverTracker.getLastServerConnection() != null) {
         this.button = new Builder(Text.literal(this.getText()), button -> this.tryConnecting()).width(200).build();
         this.toggleButton = new Builder(
               Text.literal(
                  "Toggle "
                     + (((AutoReconnect)GGBoyClient.moduleManager.getModule(AutoReconnect.class)).isEnabled() ? Formatting.GREEN : Formatting.RED)
                     + "AutoReconnect"
               ),
               button -> {
                  ((AutoReconnect)GGBoyClient.moduleManager.getModule(AutoReconnect.class))
                     .setEnabled(!((AutoReconnect)GGBoyClient.moduleManager.getModule(AutoReconnect.class)).isEnabled(), false);
                  this.toggleButton
                     .setMessage(
                        Text.literal(
                           "Toggle "
                              + (((AutoReconnect)GGBoyClient.moduleManager.getModule(AutoReconnect.class)).isEnabled() ? Formatting.GREEN : Formatting.RED)
                              + "AutoReconnect"
                        )
                     );
                  this.button.setMessage(Text.literal(this.getText()));
                  this.time = ((AutoReconnect)GGBoyClient.moduleManager.getModule(AutoReconnect.class)).delay.getValue().intValue() * 20;
               }
            )
            .width(200)
            .build();
         this.grid.add(this.button);
         this.grid.add(this.toggleButton);
      }
   }

   @Override
   public void tick() {
      if (((AutoReconnect)GGBoyClient.moduleManager.getModule(AutoReconnect.class)).isEnabled() && GGBoyClient.serverTracker.getLastServerConnection() != null) {
         if (this.time <= 0.0) {
            this.tryConnecting();
         } else {
            this.time--;
            if (this.button != null) {
               this.button.setMessage(Text.literal(this.getText()));
            }
         }
      }
   }

   @Unique
   private String getText() {
      String reconnectText = "Reconnect";
      if (((AutoReconnect)GGBoyClient.moduleManager.getModule(AutoReconnect.class)).isEnabled()) {
         reconnectText = reconnectText + " " + String.format("(" + Formatting.GREEN + "%.1fs" + Formatting.RESET + ")", this.time / 20.0);
      }

      return reconnectText;
   }

   @Unique
   private void tryConnecting() {
      ConnectScreen.connect(
         new TitleScreen(),
         MinecraftClient.getInstance(),
         (ServerAddress)GGBoyClient.serverTracker.getLastServerConnection().left(),
         (ServerInfo)GGBoyClient.serverTracker.getLastServerConnection().right(),
         false,
         null
      );
   }
}
