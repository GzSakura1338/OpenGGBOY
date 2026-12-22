package me.ggboy.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.StaticPlayerAccess;
import me.ggboy.events.impl.ConsumeItemEvent;
import me.ggboy.events.impl.EntityJumpEvent;
import me.ggboy.events.impl.EntityJumpPostEvent;
import me.ggboy.events.impl.SetCurrentHandEvent;
import me.ggboy.events.impl.SetCurrentHandPostEvent;
import me.ggboy.modules.modes.ElytraFlyMode;
import me.ggboy.modules.movement.AntiLevitation;
import me.ggboy.modules.movement.ElytraFly;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.modules.movement.NoJumpDelay;
import me.ggboy.modules.movement.Sprint;
import me.ggboy.modules.movement.Step;
import me.ggboy.modules.movement.Velocity;
import me.ggboy.modules.visuals.ViewModel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements StaticPlayerAccess, MinecraftAccess {
   @Shadow
   @Final
   private static EntityAttributeModifier SPRINTING_SPEED_BOOST;
   @Shadow
   private int jumpingCooldown;
   @Shadow
   protected ItemStack activeItemStack;
   @Unique
   private boolean staticPlayerEntity = false;
   @Unique
   private boolean previousElytra = false;

   @Shadow
   @Nullable
   public abstract EntityAttributeInstance getAttributeInstance(RegistryEntry<EntityAttribute> registryEntry);

   @Shadow
   @Override
   public abstract void remove(RemovalReason removalReason);

   public LivingEntityMixin(EntityType<?> type, World world) {
      super(type, world);
   }

   @Override
   public boolean sydney$isStaticPlayerEntity() {
      return this.staticPlayerEntity;
   }

   @Override
   public void sydney$setStaticPlayerEntity(boolean staticPlayerEntity) {
      this.staticPlayerEntity = staticPlayerEntity;
   }

   @WrapMethod(method = "getStepHeight")
   private float getStepHeight(Operation<Float> original) {
      return ((Object) this) != mc.player
            || GGBoyClient.moduleManager == null
            || (!((Step)GGBoyClient.moduleManager.getModule(Step.class)).isEnabled() || !mc.player.isOnGround())
               && (
                  !((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).isEnabled()
                     || !((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).step.getValue()
               )
         ? (Float)original.call(new Object[0])
         : ((Step)GGBoyClient.moduleManager.getModule(Step.class)).height.getValue().floatValue();
   }

   @Inject(method = "setCurrentHand", at = @At("HEAD"), cancellable = true)
   private void beforeUseItem(Hand hand, CallbackInfo ci) {
      GGBoyClient.EVENT_BUS.post(new SetCurrentHandEvent());
   }

   @Inject(method = "setCurrentHand", at = @At("RETURN"), cancellable = true)
   private void afterUseItem(Hand hand, CallbackInfo ci) {
      GGBoyClient.EVENT_BUS.post(new SetCurrentHandPostEvent());
   }

   @Inject(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;pop()V", ordinal = 2, shift = Shift.BEFORE))
   private void doItemUse(CallbackInfo info) {
      if (GGBoyClient.moduleManager != null && ((NoJumpDelay)GGBoyClient.moduleManager.getModule(NoJumpDelay.class)).isEnabled() && this.jumpingCooldown == 10) {
         this.jumpingCooldown = ((NoJumpDelay)GGBoyClient.moduleManager.getModule(NoJumpDelay.class)).ticks.getValue().intValue();
      }
   }

   @Inject(method = "getHandSwingDuration", at = @At("HEAD"), cancellable = true)
   private void getHandSwingDuration(CallbackInfoReturnable<Integer> cir) {
      if (((Object) this) == mc.player) {
         cir.setReturnValue(
            ((ViewModel)GGBoyClient.moduleManager.getModule(ViewModel.class)).isEnabled()
                  && ((ViewModel)GGBoyClient.moduleManager.getModule(ViewModel.class)).modifySpeed.getValue()
                  && mc.options.getPerspective().isFirstPerson()
               ? 21 - ((ViewModel)GGBoyClient.moduleManager.getModule(ViewModel.class)).speed2.getValue().intValue()
               : 6
         );
         cir.cancel();
      }
   }

   @Inject(method = "isGliding", at = @At("TAIL"), cancellable = true)
   public void recastOnLand(CallbackInfoReturnable<Boolean> cir) {
      if (mc.player != null && ((Object) this) == mc.player) {
         boolean elytra = (Boolean)cir.getReturnValue();
         if (this.previousElytra
            && !elytra
            && ((ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class)).isEnabled()
            && ((ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class)).mode.getValue().equals(ElytraFlyMode.Bounce.name())
            && ((ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class)).restorePitchPending) {
            ElytraFly elytraFly = (ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class);
            cir.setReturnValue(ElytraFly.tryStartGliding(MinecraftClient.getInstance().player));
         }

         this.previousElytra = elytra;
      }
   }

   @Inject(
      method = "consumeItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;finishUsing(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/item/ItemStack;",
         shift = Shift.AFTER
      )
   )
   private void consumeItem(CallbackInfo ci) {
      if (((Object) this) == mc.player) {
         GGBoyClient.EVENT_BUS.post(new ConsumeItemEvent(this.activeItemStack));
      }
   }

   @Inject(
      method = "setSprinting",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setSprinting(Z)V", shift = Shift.AFTER),
      cancellable = true
   )
   private void setSprinting$setSprinting(boolean sprinting, CallbackInfo info) {
      if (((Object) this) == mc.player && ((Sprint)GGBoyClient.moduleManager.getModule(Sprint.class)).isEnabled()) {
         EntityAttributeInstance entityAttributeInstance = this.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
         entityAttributeInstance.removeModifier(SPRINTING_SPEED_BOOST.id());
         if (((Sprint)GGBoyClient.moduleManager.getModule(Sprint.class)).canSprint()) {
            this.setFlag(3, true);
            entityAttributeInstance.addTemporaryModifier(SPRINTING_SPEED_BOOST);
         } else {
            this.setFlag(3, false);
         }

         info.cancel();
      }
   }

   @ModifyExpressionValue(
      method = "travelMidAir",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Lnet/minecraft/entity/effect/StatusEffectInstance;"
      )
   )
   @Nullable
   private StatusEffectInstance travelMidAir$getStatusEffect(@Nullable StatusEffectInstance original) {
      return ((AntiLevitation)GGBoyClient.moduleManager.getModule(AntiLevitation.class)).isEnabled() ? null : original;
   }

   @ModifyExpressionValue(
      method = "tickMovement",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z", ordinal = 1)
   )
   private boolean tickMovement$hasStatusEffect(boolean original) {
      return ((AntiLevitation)GGBoyClient.moduleManager.getModule(AntiLevitation.class)).isEnabled() ? false : original;
   }

   @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
   private void jump$HEAD(CallbackInfo info) {
      LivingEntity entity = (LivingEntity)((Object) this);
      EntityJumpEvent event = new EntityJumpEvent(entity);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         info.cancel();
      }
   }

   @Inject(method = "jump", at = @At("RETURN"))
   private void jump$RETURN(CallbackInfo info) {
      if (((Object) this) == mc.player) {
         LivingEntity entity = (LivingEntity)((Object) this);
         GGBoyClient.EVENT_BUS.post(new EntityJumpPostEvent(entity));
      }
   }

   @Redirect(method = "applyMovementInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isClimbing()Z"), require = 0)
   public boolean climbingHook(LivingEntity instance) {
      return ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).isEnabled()
            && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).noClimb.getValue()
            && ((Object) this) == mc.player
         ? false
         : instance.isClimbing();
   }
}
