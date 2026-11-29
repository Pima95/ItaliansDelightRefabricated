package dev.italiansdelight.common.salt;

import java.util.Iterator;
import java.util.Map;

import dev.italiansdelight.common.registry.ModBlocks;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Handles passive salt production in full vanilla water cauldrons.
 */
public final class SaltCauldronManager {

    // Number of actually valid ticks required; night, bad weather, and obstacles
    // pause the counter and therefore do not contribute to the total.
    public static final int REQUIRED_USEFUL_TICKS = 12_000;

    private SaltCauldronManager() {
    }

    // Registers the two system entry points: dimension ticks and loaded-chunk
    // scanning used to recover cauldrons that already exist.
    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(SaltCauldronManager::afterLevelTick);
        MinecraftForge.EVENT_BUS.addListener(SaltCauldronManager::chunkLoaded);
    }

    private static void afterLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.level instanceof ServerLevel level) tickLevel(level);
    }

    private static void chunkLoaded(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) {
            onChunkLoad(level, chunk);
        }
    }

    /**
     * Called by the Level mixin after a vanilla cauldron state has actually
     * changed.
     */
    public static void onCauldronStateChanged(
        ServerLevel level,
        BlockPos pos,
        BlockState state
    ) {
        SaltCauldronProgressData data =
            SaltCauldronProgressData.get(level);

        long packedPos = pos.asLong();

        if (isFullWaterCauldron(state)) {
            if (
                data.progressByPosition()
                    .putIfAbsent(packedPos, 0) == null
            ) {
                data.setDirty();
            }

            return;
        }

        if (
            data.progressByPosition()
                .remove(packedPos) != null
        ) {
            data.setDirty();
        }
    }

    public static boolean isFullWaterCauldron(
        BlockState state
    ) {
        return state.is(Blocks.WATER_CAULDRON)
            && state.getValue(
                LayeredCauldronBlock.LEVEL
            ) == LayeredCauldronBlock.MAX_FILL_LEVEL;
    }

    /**
     * Looks for full cauldrons that already exist in the chunk. It first checks
     * each section palette, avoiding a 4096-block scan when the section cannot
     * possibly contain a full water cauldron.
     */
    private static void onChunkLoad(
        ServerLevel level,
        LevelChunk chunk
    ) {
        SaltCauldronProgressData data =
            SaltCauldronProgressData.get(level);

        LevelChunkSection[] sections =
            chunk.getSections();

        ChunkPos chunkPos =
            chunk.getPos();

        boolean changed = false;

        for (
            int sectionIndex = 0;
            sectionIndex < sections.length;
            sectionIndex++
        ) {
            LevelChunkSection section =
                sections[sectionIndex];

            if (
                !section.maybeHas(
                    SaltCauldronManager::isFullWaterCauldron
                )
            ) {
                continue;
            }

            int sectionY =
                chunk.getSectionYFromSectionIndex(
                    sectionIndex
                );

            int baseY =
                SectionPos.sectionToBlockCoord(
                    sectionY
                );

            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state =
                            section.getBlockState(
                                x,
                                y,
                                z
                            );

                        if (!isFullWaterCauldron(state)) {
                            continue;
                        }

                        long packedPos =
                            BlockPos.asLong(
                                chunkPos.getMinBlockX() + x,
                                baseY + y,
                                chunkPos.getMinBlockZ() + z
                            );

                        if (
                            data.progressByPosition()
                                .putIfAbsent(
                                    packedPos,
                                    0
                                ) == null
                        ) {
                            changed = true;
                        }
                    }
                }
            }
        }

        if (changed) {
            data.setDirty();
        }
    }

    /**
     * Updates all tracked cauldrons in the dimension. It never force-loads
     * chunks: unloaded chunks simply remain paused.
     */
    private static void tickLevel(
        ServerLevel level
    ) {
        SaltCauldronProgressData data =
            SaltCauldronProgressData.get(level);

        // Most worlds have no salt-making cauldrons. Skip the entire
        // environment/iterator path without affecting the progression clock.
        if (data.progressByPosition().isEmpty()) {
            return;
        }

        Iterator<Map.Entry<Long, Integer>> iterator =
            data.progressByPosition()
                .entrySet()
                .iterator();

        boolean changed = false;

        // These conditions are level-wide, so evaluate them once per tick
        // instead of once for every tracked cauldron.
        boolean environmentAllowsProgress =
            level.isDay()
            && !level.isRaining()
            && !level.isThundering();

        // Reuse a single mutable position: no allocation per cauldron/tick.
        BlockPos.MutableBlockPos reusablePos = new BlockPos.MutableBlockPos();
        while (iterator.hasNext()) {
            Map.Entry<Long, Integer> entry = iterator.next();
            long packed = entry.getKey();
            BlockPos pos = reusablePos.set(
                    BlockPos.getX(packed), BlockPos.getY(packed), BlockPos.getZ(packed));

            // Unloaded chunks must neither progress nor be force-loaded.
            if (!level.hasChunkAt(pos)) {
                continue;
            }

            BlockState state =
                level.getBlockState(pos);

            // Water removed, level lowered or cauldron replaced/broken:
            // progress is lost completely.
            if (!isFullWaterCauldron(state)) {
                iterator.remove();
                changed = true;
                continue;
            }

            // Invalid environmental conditions pause, rather than reset,
            // the process. The column check remains position-specific.
            if (
                !environmentAllowsProgress
                || !isCompletelyOpenAbove(
                    level,
                    pos
                )
            ) {
                continue;
            }

            int nextProgress =
                entry.getValue() + 1;

            if (
                nextProgress
                    >= REQUIRED_USEFUL_TICKS
            ) {
                // Remove tracking only after the block transition succeeds.
                // If another mod prevents replacement, keep the cauldron at
                // completion and retry later instead of silently losing it.
                if (
                    level.setBlockAndUpdate(
                        pos,
                        ModBlocks.SALT_CAULDRON
                            .defaultBlockState()
                    )
                ) {
                    iterator.remove();
                    changed = true;
                } else if (
                    entry.getValue()
                        != REQUIRED_USEFUL_TICKS
                ) {
                    entry.setValue(
                        REQUIRED_USEFUL_TICKS
                    );
                    changed = true;
                }

                continue;
            }

            entry.setValue(nextProgress);
            changed = true;
        }

        if (changed) {
            data.setDirty();
        }
    }

    /**
     * WORLD_SURFACE reports one block above the highest non-air block in the
     * column. Therefore it equals cauldronY + 1 only when every block above the
     * cauldron is air, including cases such as open trapdoors, glass and leaves.
     */
    private static boolean isCompletelyOpenAbove(
        ServerLevel level,
        BlockPos pos
    ) {
        int surfaceY =
            level.getHeight(
                Heightmap.Types.WORLD_SURFACE,
                pos.getX(),
                pos.getZ()
            );

        return surfaceY == pos.getY() + 1;
    }
}
