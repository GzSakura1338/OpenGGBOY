package me.ggboy.api;

import net.minecraft.nbt.NbtCompound;
public interface NbtSerializable {
   Object fromTag(NbtCompound nbtCompound);

   NbtCompound toTag();
}
