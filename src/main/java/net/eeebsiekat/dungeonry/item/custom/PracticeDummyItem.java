package net.eeebsiekat.dungeonry.item.custom;

import net.eeebsiekat.dungeonry.entity.ModEntities;
import net.eeebsiekat.dungeonry.entity.custom.PracticeDummy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class PracticeDummyItem extends Item {
    public PracticeDummyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        PracticeDummy dummy = new PracticeDummy(ModEntities.PRACTICE_DUMMY, level);

        float yaw = Math.round((context.getRotation() + 180) / 45) * 45;
        dummy.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0);

        if (!level.noCollision(dummy)) {
            return InteractionResult.FAIL;
        }

        level.addFreshEntity(dummy);
        context.getItemInHand().consume(1, context.getPlayer());
        return InteractionResult.SUCCESS;
    }
}