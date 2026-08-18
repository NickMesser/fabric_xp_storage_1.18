package com.notker.xp_storage.blocks;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class ObeliskRenderState extends BlockEntityRenderState {
    /** The hovering xp text, null unless the crosshair is on this obelisk. */
    @Nullable
    public Component text;
    public double distanceSq;

    public boolean showItem;
    public final ItemStackRenderState item = new ItemStackRenderState();
    public float spinDegrees;
    public float bobOffset;
}
