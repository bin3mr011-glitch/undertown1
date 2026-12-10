package dev.underborough;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class Underborough implements ModInitializer {
    @Override
    public void onInitialize() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockPos bell = hit.getBlockPos();
            if (!world.getBlockState(bell).isOf(Blocks.BELL)) return ActionResult.PASS;
            if (world.isClient) return ActionResult.SUCCESS;
            if (!(world instanceof ServerWorld serverWorld)) return ActionResult.PASS;

            BlockPos marker = bell.add(9, -18, 0);
            if (world.getBlockState(marker).isOf(Blocks.GILDED_BLACKSTONE)) {
                player.sendMessage(Text.literal("The Underborough is already open beneath this bell."), true);
                return ActionResult.SUCCESS;
            }
            buildDistrict(serverWorld, bell, marker);
            player.sendMessage(Text.literal("A stairway opens beneath the village bell. The Underborough awaits!"), false);
            return ActionResult.SUCCESS;
        });
    }

    private static void buildDistrict(ServerWorld world, BlockPos bell, BlockPos marker) {
        int floorY = bell.getY() - 19;
        BlockPos center = new BlockPos(bell.getX(), floorY, bell.getZ());

        // Carve a 17 by 13 hall below the village and line it with brick.
        for (int x = -8; x <= 8; x++) {
            for (int z = -6; z <= 6; z++) {
                for (int y = 1; y <= 5; y++) {
                    BlockPos p = center.add(x, y, z);
                    world.setBlockState(p, Blocks.AIR.getDefaultState());
                }
                boolean wall = Math.abs(x) == 8 || Math.abs(z) == 6;
                world.setBlockState(center.add(x, 0, z), Blocks.DEEPSLATE_BRICKS.getDefaultState());
                if (wall) for (int y = 1; y <= 5; y++)
                    world.setBlockState(center.add(x, y, z), Blocks.DEEPSLATE_BRICKS.getDefaultState());
            }
        }
        world.setBlockState(marker, Blocks.GILDED_BLACKSTONE.getDefaultState());
        world.setBlockState(center.add(0, 5, 0), Blocks.LANTERN.getDefaultState());
        world.setBlockState(center.add(-4, 1, -2), Blocks.BARREL.getDefaultState());
        world.setBlockState(center.add(4, 1, -2), Blocks.CRAFTING_TABLE.getDefaultState());
        world.setBlockState(center.add(-4, 1, 2), Blocks.SMITHING_TABLE.getDefaultState());
        BlockPos chestPos = center.add(0, 1, 4);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(Items.BREAD, 8));
            chest.setStack(1, new ItemStack(Items.EMERALD, 3));
            chest.setStack(2, new ItemStack(Items.TORCH, 16));
        }

        // Mark the stair route with a laddered shaft from the bell to the hall.
        for (int y = floorY + 1; y < bell.getY(); y++) {
            BlockPos shaft = new BlockPos(bell.getX(), y, bell.getZ());
            world.setBlockState(shaft, Blocks.AIR.getDefaultState());
        }
        for (int y = floorY + 1; y < bell.getY(); y++) {
            BlockPos shaft = new BlockPos(bell.getX(), y, bell.getZ());
            world.setBlockState(shaft.offset(Direction.EAST), Blocks.DEEPSLATE_BRICKS.getDefaultState());
            world.setBlockState(shaft, Blocks.LADDER.getDefaultState().with(net.minecraft.block.LadderBlock.FACING, Direction.WEST));
        }
        spawnResident(world, center.add(-5, 1, 0), "Moss the Mender");
        spawnResident(world, center.add(5, 1, 0), "Pip Underbough");
        spawnResident(world, center.add(0, 1, -4), "Old Nackle");
    }

    private static void spawnResident(ServerWorld world, BlockPos pos, String name) {
        VillagerEntity villager = net.minecraft.entity.EntityType.VILLAGER.create(world, SpawnReason.TRIGGERED);
        if (villager == null) return;
        villager.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        villager.setCustomName(Text.literal(name));
        villager.setPersistent();
        world.spawnEntity(villager);
    }
}




