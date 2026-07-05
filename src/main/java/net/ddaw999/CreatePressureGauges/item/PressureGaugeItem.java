package net.ddaw999.CreatePressureGauges.item;

import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pump.PumpBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class PressureGaugeItem extends Item {
    public PressureGaugeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();

        if (!level.isClientSide) {
            BlockPos pos = context.getClickedPos();
            BlockState state = level.getBlockState(pos);
            Player player = context.getPlayer();

            // 1. Updated check to accept standard fluid pipes AND clear glass fluid pipes
            if ((state.getBlock() instanceof FluidPipeBlock || isGlassPipe(state.getBlock())) && player != null) {

                // 2. Scan the line for a pump
                int distanceToPump = getDistanceToPump(level, pos);
                Component message;

                if (distanceToPump == -1) {
                    message = Component.literal("§cNo pressure detected! Place a pump to move fluids.");
                } else if (distanceToPump > 15) {
                    int blocksOver = distanceToPump - 15;
                    message = Component.literal("§cNo pressure detected! Place a pump " + blocksOver + " blocks closer.");
                } else {
                    int pressureLeft = 15 - distanceToPump;
                    message = Component.literal("§a" + pressureLeft + " blocks of pressure left");
                }

                // 3. Display above the hotbar
                player.displayClientMessage(message, true);

                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    /**
     * Helper method to verify if a block matches Create's glass fluid pipe variants.
     */
    private boolean isGlassPipe(Block block) {
        String registryName = block.getClass().getName().toLowerCase();
        // Catch-all check for Create's internal glass pipe naming structures
        return registryName.contains("glassfluidpipe") || registryName.contains("fluidpipeblock$glass");
    }

    /**
     * Scans the pipeline network path to find the closest active PumpBlock.
     */
    private int getDistanceToPump(Level level, BlockPos startPos) {
        Set<BlockPos> visited = new HashSet<>();
        Queue<Node> queue = new LinkedList<>();

        queue.add(new Node(startPos, 0));
        visited.add(startPos);

        final int MAX_SEARCH_DISTANCE = 32;

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            if (current.distance > MAX_SEARCH_DISTANCE) {
                return -1;
            }

            for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
                BlockPos neighbor = current.pos.relative(direction);

                if (!visited.contains(neighbor)) {
                    BlockState neighborState = level.getBlockState(neighbor);
                    Block neighborBlock = neighborState.getBlock();

                    // If we hit a pump, return the path step count
                    if (neighborBlock instanceof PumpBlock) {
                        return current.distance + 1;
                    }

                    // If it's a regular pipe OR a glass pipe, the scanner can travel through it
                    if (neighborBlock instanceof FluidPipeBlock || isGlassPipe(neighborBlock)) {
                        visited.add(neighbor);
                        queue.add(new Node(neighbor, current.distance + 1));
                    }
                }
            }
        }
        return -1;
    }

    private static class Node {
        final BlockPos pos;
        final int distance;

        Node(BlockPos pos, int distance) {
            this.pos = pos;
            this.distance = distance;
        }
    }
}