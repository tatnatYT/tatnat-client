package com.tatnat.client.mc;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/** A texture whose pixels we change ourselves (26.4 removed Minecraft's DynamicTexture). */
public final class LiveTexture {
	private final NativeImage pixels;
	private final TextureResources gpu;

	public LiveTexture(String label, NativeImage pixels) {
		this.pixels = pixels;
		gpu = TextureResources.from2dImage(() -> label, pixels);
	}

	public LiveTexture register(Identifier id) {
		Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(gpu));
		return this;
	}

	public NativeImage getPixels() {
		return pixels;
	}

	public com.mojang.renderpearl.api.textures.GpuTextureView view() {
		return gpu.textureView();
	}

	/** Sends the changed pixels to the graphics card. */
	public void upload() {
		pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), gpu.texture());
	}

	/** Release the id from the texture manager first. */
	public void close() {
		gpu.close();
		pixels.close();
	}
}
