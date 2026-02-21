package io.github.sulkywhale.fastfeller.listeners;

import com.destroystokyo.paper.MaterialSetTag;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

public class BlockBreakListener implements Listener {

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!event.getPlayer().hasPermission("fastfeller.use"))
            return;

        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        if (!MaterialSetTag.ITEMS_AXES.isTagged(tool.getType()))
            return;

        Block start = event.getBlock();
        if (!isValidLogBlock(start))
            return;

        BlockFace[] lateralBlockFaces = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};
        for (BlockFace face : lateralBlockFaces) {
            Block relativeBlock = start.getRelative(face);
            if (relativeBlock.getType() != Material.AIR) {
                return;
            }
        }

        boolean isCreativeGameMode = event.getPlayer().getGameMode() == GameMode.CREATIVE;
        Queue<Block> blocksToCheck = new ArrayDeque<>();
        Set<Block> visited = new HashSet<>();
        visited.add(start);
        blocksToCheck.offer(start);
        BlockFace[] blockFaces = {
                BlockFace.UP,
                // No DOWN to not break blocks below
                BlockFace.NORTH,
                BlockFace.SOUTH,
                BlockFace.EAST,
                BlockFace.WEST,
                BlockFace.NORTH_EAST,
                BlockFace.NORTH_WEST,
                BlockFace.SOUTH_EAST,
                BlockFace.SOUTH_WEST
        };
        while (!blocksToCheck.isEmpty()) {
            Block block = blocksToCheck.poll();
            for (BlockFace blockFace : blockFaces) {
                Block nextBlock = block.getRelative(blockFace);
                if (!visited.contains(nextBlock)) {
                    if (isValidLogBlock(nextBlock) || isValidLeafBlock(nextBlock) || isValidIndirectBlock(nextBlock, lateralBlockFaces)) {
                        breakBlock(nextBlock, tool, isCreativeGameMode);
                        visited.add(nextBlock);
                        blocksToCheck.offer(nextBlock);
                    }
                }
            }
        }
    }

    public boolean isValidIndirectBlock(Block block, BlockFace[] blockFaces) {
        for (BlockFace blockFace : blockFaces) {
            Block relativeBlock = block.getRelative(blockFace);
            if (isValidLogBlock(relativeBlock) || isValidLeafBlock(relativeBlock)) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidLogBlock(Block block) {
        return MaterialSetTag.LOGS.isTagged(block.getType());
    }

    private boolean isValidLeafBlock(Block block) {
        BlockData blockData = block.getState().getBlockData();
        if (!(blockData instanceof Leaves leaf))
            return false;

        // Only remove leaves that would decay
        return !leaf.isPersistent();
    }

    private void breakBlock(Block block, ItemStack tool, boolean isCreative) {
        if (block.getType() == Material.AIR)
            return;

        if (isCreative) {
            block.setType(Material.AIR, false);
        } else {
            block.breakNaturally(tool);
        }
    }
}
