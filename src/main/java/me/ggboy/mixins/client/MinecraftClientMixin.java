package me.ggboy.mixins.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.RightClickAccess;
import me.ggboy.events.impl.ClientRenderEvent;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.CrosshairTargetEvent;
import me.ggboy.events.impl.OpenScreenEvent;
import me.ggboy.events.impl.ScreenOpenedEvent;
import me.ggboy.gui.MainMenuScreen;
import me.ggboy.modules.combat.NoHitDelay;
import me.ggboy.modules.core.Menu;
import me.ggboy.modules.misc.AutoRespawn;
import me.ggboy.modules.player.FastPlace;
import me.ggboy.modules.player.MultiTask;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.profiler.Profilers;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value = MinecraftClient.class, priority = 1001)
public abstract class MinecraftClientMixin implements MinecraftAccess, RightClickAccess {
   @Shadow
   @Nullable
   public ClientPlayerEntity player;
   @Shadow
   private int itemUseCooldown;
   @Shadow
   @Final
   public GameOptions options;
   @Shadow
   public int attackCooldown;
   @Unique
   private boolean rightClick;
   @Shadow
   @Nullable
   public ClientPlayerInteractionManager interactionManager;

   @Shadow
   public abstract void setScreen(@Nullable Screen screen2);

   @Shadow
   protected abstract void doItemUse();

   @Inject(
      method = "<init>",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;setOverlay(Lnet/minecraft/client/gui/screen/Overlay;)V", shift = Shift.BEFORE)
   )
   private void init(RunArgs args, CallbackInfo info) {
      GGBoyClient.postInitialize();
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;runTasks()V", shift = Shift.AFTER))
   private void runTickHook(boolean tick, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new ClientRenderEvent());
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void tick(CallbackInfo info) {
      Profilers.get().push("ggboy_pre_update");
      GGBoyClient.EVENT_BUS.post(new ClientTickEvent());
      Profilers.get().pop();
      if (this.rightClick && this.interactionManager != null) {
         this.doItemUse();
      }

      this.rightClick = false;
   }

   @Inject(at = @At("TAIL"), method = "tick")
   private void onTick(CallbackInfo info) {
      Profilers.get().push("ggboy_post_update");
      GGBoyClient.EVENT_BUS.post(new ClientTickEndEvent());
      Profilers.get().pop();
   }

   @Inject(
      method = "doItemUse",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isRiding()Z", ordinal = 0, shift = Shift.BEFORE)
   )
   private void doItemUse(CallbackInfo info) {
      if (GGBoyClient.moduleManager != null
         && ((FastPlace)GGBoyClient.moduleManager.getModule(FastPlace.class)).isEnabled()
         && ((FastPlace)GGBoyClient.moduleManager.getModule(FastPlace.class)).isAllowedItem(this.player.getMainHandStack().getItem())) {
         this.itemUseCooldown = ((FastPlace)GGBoyClient.moduleManager.getModule(FastPlace.class)).ticks.getValue().intValue();
      }
   }

   @ModifyExpressionValue(
      method = "handleBlockBreaking",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z")
   )
   private boolean handleBlockBreaking(boolean original) {
      return GGBoyClient.moduleManager != null && ((MultiTask)GGBoyClient.moduleManager.getModule(MultiTask.class)).isEnabled() ? false : original;
   }

   @ModifyExpressionValue(
      method = "doItemUse",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;isBreakingBlock()Z")
   )
   private boolean handleInputEvents(boolean original) {
      return GGBoyClient.moduleManager != null && ((MultiTask)GGBoyClient.moduleManager.getModule(MultiTask.class)).isEnabled() ? false : original;
   }

   @ModifyExpressionValue(
      method = "doItemUse",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;crosshairTarget:Lnet/minecraft/util/hit/HitResult;", ordinal = 1)
   )
   private HitResult doItemUseMinecraftClientCrosshairTargetProxy(HitResult original) {
      CrosshairTargetEvent event = CrosshairTargetEvent.create(original);
      GGBoyClient.EVENT_BUS.post(event);
      return event.hitResult;
   }

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void setScreen(Screen screen, CallbackInfo info) {
      if (screen instanceof DeathScreen && this.player != null && ((AutoRespawn)GGBoyClient.moduleManager.getModule(AutoRespawn.class)).isEnabled()) {
         this.player.requestRespawn();
         info.cancel();
      }

      if (screen instanceof TitleScreen
         && ((Menu)GGBoyClient.moduleManager.getModule(Menu.class)).isEnabled()
         && ((Menu)GGBoyClient.moduleManager.getModule(Menu.class)).mainMenu2.getValue()) {
         this.setScreen(new MainMenuScreen());
         info.cancel();
      }

      OpenScreenEvent event = OpenScreenEvent.create(screen);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         info.cancel();
      }
   }

   @Inject(method = "setScreen", at = @At("RETURN"))
   private void setScreenAfter(Screen screen, CallbackInfo info) {
      ScreenOpenedEvent event = ScreenOpenedEvent.create(screen);
      GGBoyClient.EVENT_BUS.post(event);
   }

   @Inject(method = "doAttack", at = @At("HEAD"))
   private void doAttack(CallbackInfoReturnable<Boolean> info) {
      if (GGBoyClient.moduleManager != null && ((NoHitDelay)GGBoyClient.moduleManager.getModule(NoHitDelay.class)).isEnabled()) {
         this.attackCooldown = 0;
      }
   }

   @Override
   public void meteor_client$rightClick() {
      this.rightClick = true;
   }
}
