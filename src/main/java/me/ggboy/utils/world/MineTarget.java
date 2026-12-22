package me.ggboy.utils.world;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
public record MineTarget(PlayerEntity player, List<BreakPosition> feetPositions, BlockPos position) {
}
