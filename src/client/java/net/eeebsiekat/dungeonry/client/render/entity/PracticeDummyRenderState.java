package net.eeebsiekat.dungeonry.client.render.entity;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

public class PracticeDummyRenderState extends LivingEntityRenderState {
    public float torsoPitch;
    public float torsoRoll;
    public float headPitch;
    public float headRoll;
    public float armSwing;
    public float armFlail;
    public Identifier skin;
    public PlayerSkin playerSkin;
    public boolean slim;
}