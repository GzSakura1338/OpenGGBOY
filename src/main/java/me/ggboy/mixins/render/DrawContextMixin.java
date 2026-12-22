package me.ggboy.mixins.render;

import java.util.HashMap;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.Font;
import me.ggboy.modules.misc.ShulkerInfo;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.OrderedText;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(DrawContext.class)
public abstract class DrawContextMixin {
   @Final
   @Shadow
   private MatrixStack matrices;

   @Shadow
   public abstract void draw();

   @Shadow
   public void drawItem(ItemStack item, int x, int y) {
   }

   @Shadow
   private void drawStackCount(TextRenderer textRenderer, ItemStack stack, int x, int y, @Nullable String stackCountText) {
   }

   @Shadow
   private void drawCooldownProgress(ItemStack stack, int x, int y) {
   }

   @Shadow
   public final void drawItemBar(ItemStack stack, int x, int y) {
   }

   @Inject(method = "drawText(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;IIIZ)I", at = @At("HEAD"))
   private void drawText(TextRenderer textRenderer, String text, int x, int y, int color, boolean shadow, CallbackInfoReturnable<Integer> info) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).global.getValue()) {
         this.draw();
      }
   }

   @Inject(method = "drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;IIIZ)I", at = @At("HEAD"))
   private void drawText(TextRenderer textRenderer, OrderedText text, int x, int y, int color, boolean shadow, CallbackInfoReturnable<Integer> info) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).global.getValue()) {
         this.draw();
      }
   }

   @Inject(
      method = "drawStackOverlay(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   public void onDrawItem(TextRenderer textRenderer, ItemStack stack, int x, int y, String countOverride, CallbackInfo ci) {
      ci.cancel();
      if (!stack.isEmpty()) {
         this.matrices.push();
         this.drawItemBar(stack, x, y);
         this.drawStackCount(textRenderer, stack, x, y, countOverride);
         this.drawCooldownProgress(stack, x, y);
         if (((ShulkerInfo)GGBoyClient.moduleManager.getModule(ShulkerInfo.class)).isEnabled()
            && ((ShulkerInfo)GGBoyClient.moduleManager.getModule(ShulkerInfo.class)).icon.getValue()
            && stack.getItem() instanceof BlockItem blockItem
            && blockItem.getBlock() instanceof ShulkerBoxBlock) {
            ContainerComponent component = stack.get(DataComponentTypes.CONTAINER);
            if (component != null) {
               HashMap<Item, Integer> items = new HashMap<>();

               for (ItemStack shulkerStack : component.stream().toList()) {
                  if (!shulkerStack.isEmpty()) {
                     if (items.containsKey(shulkerStack.getItem())) {
                        items.put(shulkerStack.getItem(), (Integer)items.get(shulkerStack.getItem()) + this.getStackCount(shulkerStack));
                     } else {
                        items.put(shulkerStack.getItem(), this.getStackCount(shulkerStack));
                     }
                  }
               }

               if (!items.isEmpty()) {
                  Item maxItem = null;

                  for (Item item : items.keySet()) {
                     if (maxItem == null) {
                        maxItem = item;
                     } else if ((Integer)items.get(item) > (Integer)items.get(maxItem)) {
                        maxItem = item;
                     }
                  }

                  if (maxItem != null) {
                     ItemStack maxStack = new ItemStack(maxItem);
                     this.matrices.scale(0.5F, 0.5F, 1.0F);
                     this.matrices.translate(0.0F, 0.0F, 100.0F);
                     this.drawItem(maxStack, x * 2 + 18, y * 2 + 18);
                  }
               }
            }
         }

         this.matrices.pop();
      }
   }

   public int getStackCount(ItemStack stack) {
      if (stack.getMaxCount() == 1) {
         return 64;
      } else {
         return stack.getMaxCount() == 16 ? stack.getCount() * 4 : stack.getCount();
      }
   }
}
