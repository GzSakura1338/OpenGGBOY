package me.ggboy.utils.world;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
public record TrapTarget(PlayerEntity player, List<BlockPos> positions) {
}
