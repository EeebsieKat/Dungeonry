package net.eeebsiekat.dungeonry.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import net.eeebsiekat.dungeonry.dungeon.RoomRecorder;

@Mixin(StructureTemplate.class)
abstract class StructureTemplateMixin {
    @Inject(method = "placeInWorld", at = @At("HEAD"))
    private void dungeonry$recordRoom(ServerLevelAccessor level, BlockPos position, BlockPos referencePos,
                                      StructurePlaceSettings settings, RandomSource random, int updateMode,
                                      CallbackInfoReturnable<Boolean> cir) {
        StructureTemplate template = (StructureTemplate) (Object) this;
        RoomRecorder.record(level, template.getBoundingBox(settings, position), settings.getBoundingBox());
    }
}