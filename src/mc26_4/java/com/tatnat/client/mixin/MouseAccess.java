package com.tatnat.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.MouseHandler;

/** 26.4 made the raw mouse position private. */
@Mixin(MouseHandler.class)
public interface MouseAccess {
	@Accessor("xpos")
	double tatnat$x();

	@Accessor("ypos")
	double tatnat$y();
}
