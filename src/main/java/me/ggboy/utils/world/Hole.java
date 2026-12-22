package me.ggboy.utils.world;

import net.minecraft.util.math.Box;
public record Hole(Box box, HoleType type, HoleMaterial safety) {
}
