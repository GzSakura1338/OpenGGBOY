package me.ggboy.api.ducks;

import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
public interface SpearingAccess {
   void setSpearingHand(Arm arm);

   void setSpearingItem(ItemStack stack);

   Arm getSpearingHand();

   ItemStack getSpearingItem();
}
