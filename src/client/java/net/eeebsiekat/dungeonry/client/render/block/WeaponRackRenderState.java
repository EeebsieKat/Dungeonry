package net.eeebsiekat.dungeonry.client.render.block;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

public class WeaponRackRenderState extends BlockEntityRenderState {
    public Direction facing = Direction.NORTH;
    public final ItemStackRenderState[] items = {
            new ItemStackRenderState(), new ItemStackRenderState(),
            new ItemStackRenderState(), new ItemStackRenderState()
    };
    public final WeaponRackRenderer.Display[] displays = new WeaponRackRenderer.Display[4];
    public boolean wall;
}
