package me.ggboy.gui.hud;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
public record PlayerHeadEntry(PlayerEntity player, String text, Identifier headTexture) {
}
