package me.ggboy.api;

import java.util.Random;
import net.minecraft.client.MinecraftClient;
public interface MinecraftAccess {
   MinecraftClient mc = MinecraftClient.getInstance();
   Random random = new Random();
}
