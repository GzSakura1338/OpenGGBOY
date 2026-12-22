package me.ggboy.mixins.render;

import me.ggboy.api.ducks.SpearingAccess;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
@Mixin(PlayerEntityRenderState.class)
public class PlayerEntityRenderStateMixin implements SpearingAccess {
   @Unique
   private Arm spearHand;
   @Unique
   private ItemStack spearItemStack;

   @Unique
   @Override
   public Arm getSpearingHand() {
      return this.spearHand;
   }

   @Unique
   @Override
   public void setSpearingHand(Arm hand) {
      this.spearHand = hand;
   }

   @Unique
   @Override
   public ItemStack getSpearingItem() {
      return this.spearItemStack;
   }

   @Unique
   @Override
   public void setSpearingItem(ItemStack stack) {
      this.spearItemStack = stack;
   }
}
