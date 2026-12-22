package me.ggboy.api;

import java.util.function.BiFunction;
import me.ggboy.utils.world.Ray;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
@FunctionalInterface
public interface RaycastFunction extends BiFunction<Ray, BlockPos, BlockHitResult> {
}
