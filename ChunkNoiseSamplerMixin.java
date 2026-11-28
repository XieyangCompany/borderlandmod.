package com.example.farlandsspawn.mixin;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkNoiseSampler.class)
public class ChunkNoiseSamplerMixin {

    /** 边境之地开始的距离（方块） */
    private static final double FARLANDS_START_DISTANCE = 1000.0;

    /** 原版边境之地开始的大致坐标 */
    private static final double FARLANDS_VANILLA_COORD = 12550821.0;

    /**
     * 放大系数：让 1000 格处的坐标经 171.103 放大后刚好达到 int 溢出阈值。
     * 推导：1000 * 171.103 * SCALE_FACTOR ≈ Integer.MAX_VALUE
     *      => SCALE_FACTOR ≈ 12550.821
     */
    private static final double SCALE_FACTOR = FARLANDS_VANILLA_COORD / FARLANDS_START_DISTANCE;

    @Redirect(
        method = "create",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/chunk/Chunk;getPos()Lnet/minecraft/util/math/ChunkPos;"
        )
    )
    private static ChunkPos redirectGetPos(Chunk chunk) {
        ChunkPos original = chunk.getPos();

        // 只对主世界生效，避免影响下界/末地
        World world = chunk.getWorld();
        if (world == null || !world.getRegistryKey().equals(World.OVERWORLD)) {
            return original;
        }

        int scaledStartX = applyFarlandsScaling(original.getStartX());
        int scaledStartZ = applyFarlandsScaling(original.getStartZ());

        // getStartX() 返回方块坐标，ChunkPos 构造需要区块坐标 => 除以 16
        return new ChunkPos(scaledStartX >> 4, scaledStartZ >> 4);
    }

    /**
     * 坐标缩放 + 模拟旧版 int 溢出：
     * - 距离 <= 1000：原样返回
     * - 距离 >  1000：乘以 171.103 * SCALE_FACTOR，超过 int 范围则截断为 Integer.MAX_VALUE/MIN_VALUE
     *   这会让噪声采样在远处“卡死”在同一个坐标，产生重复的边境之地地形。
     */
    private static int applyFarlandsScaling(int coord) {
        double distance = Math.abs((double) coord);
        if (distance <= FARLANDS_START_DISTANCE) {
            return coord;
        }

        double sign = Math.signum(coord);
        double amplified = distance * 171.103 * SCALE_FACTOR;

        if (amplified > Integer.MAX_VALUE) {
            amplified = Integer.MAX_VALUE;
        }

        return sign > 0 ? (int) amplified : (int) -amplified;
    }
}