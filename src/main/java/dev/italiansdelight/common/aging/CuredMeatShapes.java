package dev.italiansdelight.common.aging;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Selection volumes matching the seven hanging meat model profiles. */
public final class CuredMeatShapes {
    private CuredMeatShapes() {}

    public static final VoxelShape PROSCIUTTO = Shapes.or(
        Block.box(7, -12, 8, 11, -11, 11),
        Block.box(8, -12, 7, 10, -11, 8),
        Block.box(8, -12, 11, 10, -11, 12),
        Block.box(6, -11, 7, 12, -10, 11),
        Block.box(7, -11, 6, 11, -10, 7),
        Block.box(7, -11, 11, 11, -10, 12),
        Block.box(4, -10, 6, 13, -7, 11),
        Block.box(5, -10, 5, 12, -7, 6),
        Block.box(5, -10, 11, 12, -7, 12),
        Block.box(4, -7, 6, 13, -4, 11),
        Block.box(5, -7, 5, 12, -4, 6),
        Block.box(5, -7, 11, 12, -4, 12),
        Block.box(5, -4, 6, 12, -2, 11),
        Block.box(6, -4, 5, 11, -2, 6),
        Block.box(6, -4, 11, 11, -2, 12),
        Block.box(7, -2, 7, 11, 0, 9),
        Block.box(8, -2, 6, 10, 0, 7),
        Block.box(8, -2, 9, 10, 0, 10),
        Block.box(7, 0, 7, 10, 2, 9),
        Block.box(8, 2, 8, 9, 4, 9),
        Block.box(7, 4, 7, 9, 5, 9),
        Block.box(6.75, 1.8, 7.75, 7.25, 6, 8.25),
        Block.box(8.75, 1.8, 7.75, 9.25, 6, 8.25),
        Block.box(7.25, 5.5, 7.75, 8.75, 6, 8.25)
    ).optimize();

    public static final VoxelShape SALAME = Shapes.or(
        Block.box(7, -11, 7, 9, -10, 9),
        Block.box(7, -10, 8, 10, -9, 9),
        Block.box(8, -10, 7, 9, -9, 8),
        Block.box(8, -10, 9, 9, -9, 10),
        Block.box(6, -9, 7, 10, 1, 9),
        Block.box(7, -9, 6, 9, 1, 7),
        Block.box(7, -9, 9, 9, 1, 10),
        Block.box(7, 1, 8, 10, 2, 9),
        Block.box(8, 1, 7, 9, 2, 8),
        Block.box(8, 1, 9, 9, 2, 10),
        Block.box(7, 2, 7, 9, 3, 9),
        Block.box(6.75, 2.6, 7.75, 7.25, 6, 8.25),
        Block.box(8.75, 2.6, 7.75, 9.25, 6, 8.25),
        Block.box(7.25, 5.57143, 7.75, 8.75, 6, 8.25)
    ).optimize();

    public static final VoxelShape PANCETTA = Shapes.or(
        Block.box(5, -7, 8, 12, -6, 9),
        Block.box(6, -7, 7, 11, -6, 8),
        Block.box(6, -7, 9, 11, -6, 10),
        Block.box(4, -6, 7, 12, 2, 9),
        Block.box(5, -6, 6, 11, 2, 7),
        Block.box(5, -6, 9, 11, 2, 10),
        Block.box(5, 2, 8, 12, 3, 9),
        Block.box(6, 2, 7, 11, 3, 8),
        Block.box(6, 2, 9, 11, 3, 10),
        Block.box(6.75, 2.8, 7.75, 7.25, 6, 8.25),
        Block.box(8.75, 2.8, 7.75, 9.25, 6, 8.25),
        Block.box(7.25, 5.57143, 7.75, 8.75, 6, 8.25)
    ).optimize();

    public static final VoxelShape GUANCIALE = Shapes.or(
        Block.box(7, -8, 8, 9, -7, 9),
        Block.box(7, -8, 7, 9, -7, 8),
        Block.box(7, -8, 9, 9, -7, 10),
        Block.box(7, -7, 8, 10, -5, 9),
        Block.box(8, -7, 7, 9, -5, 8),
        Block.box(8, -7, 9, 9, -5, 10),
        Block.box(6, -5, 7, 11, -3, 9),
        Block.box(7, -5, 6, 10, -3, 7),
        Block.box(7, -5, 9, 10, -3, 10),
        Block.box(5, -3, 7, 12, 0, 9),
        Block.box(6, -3, 6, 11, 0, 7),
        Block.box(6, -3, 9, 11, 0, 10),
        Block.box(5, 0, 7, 11, 2, 9),
        Block.box(6, 0, 6, 10, 2, 7),
        Block.box(6, 0, 9, 10, 2, 10),
        Block.box(6, 2, 7, 10, 3, 9),
        Block.box(6.75, 2.8, 7.75, 7.25, 6, 8.25),
        Block.box(8.75, 2.8, 7.75, 9.25, 6, 8.25),
        Block.box(7.25, 5.57143, 7.75, 8.75, 6, 8.25)
    ).optimize();

    public static final VoxelShape BRESAOLA = Shapes.or(
        Block.box(7, -11, 7, 9, -10, 9),
        Block.box(6, -10, 7, 10, -9, 9),
        Block.box(7, -10, 6, 9, -9, 7),
        Block.box(7, -10, 9, 9, -9, 10),
        Block.box(5, -9, 7, 11, 0, 9),
        Block.box(6, -9, 6, 10, 0, 7),
        Block.box(6, -9, 9, 10, 0, 10),
        Block.box(6, 0, 7, 10, 2, 9),
        Block.box(7, 0, 6, 9, 2, 7),
        Block.box(7, 0, 9, 9, 2, 10),
        Block.box(7, 2, 7, 9, 3, 9),
        Block.box(6.75, 2.8, 7.75, 7.25, 6, 8.25),
        Block.box(8.75, 2.8, 7.75, 9.25, 6, 8.25),
        Block.box(7.25, 5.57143, 7.75, 8.75, 6, 8.25)
    ).optimize();

    public static final VoxelShape COPPA = Shapes.or(
        Block.box(6, -8, 7, 10, -7, 10),
        Block.box(7, -8, 6, 9, -7, 7),
        Block.box(7, -8, 10, 9, -7, 11),
        Block.box(5, -7, 7, 11, -5, 10),
        Block.box(6, -7, 6, 10, -5, 7),
        Block.box(6, -7, 10, 10, -5, 11),
        Block.box(4, -5, 6, 12, 0, 10),
        Block.box(5, -5, 5, 11, 0, 6),
        Block.box(5, -5, 10, 11, 0, 11),
        Block.box(5, 0, 7, 11, 2, 9),
        Block.box(6, 0, 6, 10, 2, 7),
        Block.box(6, 0, 9, 10, 2, 10),
        Block.box(7, 2, 7, 10, 3, 9),
        Block.box(6.75, 2.8, 7.75, 7.25, 6, 8.25),
        Block.box(8.75, 2.8, 7.75, 9.25, 6, 8.25),
        Block.box(7.25, 5.57143, 7.75, 8.75, 6, 8.25)
    ).optimize();

    public static final VoxelShape SPECK = Shapes.or(
        Block.box(5, -8, 7, 12, -7, 10),
        Block.box(6, -8, 6, 11, -7, 7),
        Block.box(6, -8, 10, 11, -7, 11),
        Block.box(4, -7, 7, 12, 1, 10),
        Block.box(5, -7, 6, 11, 1, 7),
        Block.box(5, -7, 10, 11, 1, 11),
        Block.box(5, 1, 7, 12, 2, 9),
        Block.box(6, 1, 6, 11, 2, 7),
        Block.box(6, 1, 9, 11, 2, 10),
        Block.box(6.75, 1.8, 7.75, 7.25, 6, 8.25),
        Block.box(8.75, 1.8, 7.75, 9.25, 6, 8.25),
        Block.box(7.25, 5.5, 7.75, 8.75, 6, 8.25)
    ).optimize();

}
