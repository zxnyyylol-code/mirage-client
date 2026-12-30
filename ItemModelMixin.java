package com.mirage.mixin;

import com.mirage.SwordSkin;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Swaps which model is drawn for swords. The item itself is never changed. */
@Mixin(ItemModelResolver.class)
public class ItemModelMixin {
    @ModifyVariable(method = "appendItemLayers", at = @At("STORE"), ordinal = 0)
    private Identifier mirage$skin(Identifier original, ItemStackRenderState state, ItemStack stack,
                                   ItemDisplayContext context, Level level, ItemOwner owner, int seed) {
        if (SwordSkin.selected != SwordSkin.NONE && stack.is(ItemTags.SWORDS)) return SwordSkin.selected.model;
        return original;
    }
}
