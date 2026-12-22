package me.ggboy.utils.player;

import java.util.List;
import net.minecraft.item.ItemStack;
public record EnchantedStack(ItemStack stack, List<String> enchantments) {
}
