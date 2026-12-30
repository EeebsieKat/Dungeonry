package net.eeebsiekat.dungeonry.client.render.block;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;

public class DungeonDoorRenderState extends BlockEntityRenderState {
    public Direction facing = Direction.NORTH;
    public float openness;
    public int requiredLevel = 1;
    public boolean locked;
    public int secondsLeft;
}