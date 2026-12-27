package com.tatnat.client.mixin;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;
import com.tatnat.client.modules.impl.visual.ChunkAnimator;
import com.tatnat.client.modules.impl.visual.ClearWater;
import com.tatnat.client.mc.FeaturesImpl;
import com.tatnat.client.modules.impl.visual.TimeChanger;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.Level;

/** World appearance hooks: water fog, hit flash colour, time / weather, chunk slide-in. */
public final class WorldLookMixins {
	private WorldLookMixins() {
	}

	@Mixin(WaterFogEnvironment.class)
	public static class WaterFog {
		@Inject(method = "setupFog", at = @At("TAIL"))
		private void tatnat$clearWater(FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker delta, CallbackInfo ci) {
			if (!ClearWater.active()) return;
			float s = ClearWater.INSTANCE.strength.floatValue() / 100f;
			float far = Math.max(fog.environmentalEnd, fog.renderDistanceEnd);
			fog.environmentalEnd += (far - fog.environmentalEnd) * s;
			fog.environmentalStart += (fog.environmentalEnd * 0.8f - fog.environmentalStart) * s;
		}
	}

	@Mixin(OverlayTexture.class)
	public static class Overlay implements FeaturesImpl.HurtOverlay {
		/** Our copy of the overlay: vanilla closes its texture for writing right after creating it. */
		@org.spongepowered.asm.mixin.Unique
		private com.tatnat.client.mc.LiveTexture tatnat$own;

		@Inject(method = "<init>", at = @At("RETURN"))
		private void tatnat$capture(CallbackInfo ci) {
			FeaturesImpl.overlay = this;
		}

		@Inject(method = "getTextureView", at = @At("HEAD"), cancellable = true)
		private void tatnat$view(CallbackInfoReturnable<com.mojang.renderpearl.api.textures.GpuTextureView> cir) {
			if (tatnat$own != null) cir.setReturnValue(tatnat$own.view());
		}

		@Inject(method = "close", at = @At("HEAD"))
		private void tatnat$close(CallbackInfo ci) {
			if (tatnat$own != null) tatnat$own.close();
			tatnat$own = null;
		}

		@Override
		public void tatnat$setHurtColor(int argb) {
			com.mojang.blaze3d.platform.NativeImage img = tatnat$own != null ? tatnat$own.getPixels() : new com.mojang.blaze3d.platform.NativeImage(16, 16, false);
			// Rows 0-7 are the "hurt" half of the 16x16 overlay; the rest is vanilla's white flash, fading over x.
			for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++)
				img.setPixel(x, y, y < 8 ? argb : (int) ((1f - x / 15f * 0.75f) * 255f) << 24 | 0xFFFFFF);
			if (tatnat$own == null) tatnat$own = new com.tatnat.client.mc.LiveTexture("tatnat hit colour", img);
			else tatnat$own.upload();
		}
	}

	/** 26.3 keeps time in world clocks; the client copies only drive what you see. */
	@Mixin(net.minecraft.client.ClientClockManager.ClientClockInstance.class)
	public static class DayTime {
		@Inject(method = "totalTicks", at = @At("RETURN"), cancellable = true)
		private void tatnat$time(CallbackInfoReturnable<Long> cir) {
			if (TimeChanger.active()) cir.setReturnValue(TimeChanger.INSTANCE.time.get().longValue());
		}

		@Inject(method = "partialTick", at = @At("RETURN"), cancellable = true)
		private void tatnat$frozen(CallbackInfoReturnable<Float> cir) {
			if (TimeChanger.active()) cir.setReturnValue(0f);
		}
	}

	@Mixin(Level.class)
	public static class Weather {
		@Inject(method = "getRainLevel", at = @At("RETURN"), cancellable = true)
		private void tatnat$rain(float partialTick, CallbackInfoReturnable<Float> cir) {
			if (!((Object) this instanceof ClientLevel) || !TimeChanger.active() || TimeChanger.INSTANCE.weather.is("Server")) return;
			cir.setReturnValue(TimeChanger.INSTANCE.weather.is("Clear") ? 0f : 1f);
		}

		@Inject(method = "getThunderLevel", at = @At("RETURN"), cancellable = true)
		private void tatnat$thunder(float partialTick, CallbackInfoReturnable<Float> cir) {
			if (!((Object) this instanceof ClientLevel) || !TimeChanger.active() || TimeChanger.INSTANCE.weather.is("Server")) return;
			cir.setReturnValue(TimeChanger.INSTANCE.weather.is("Thunder") ? 1f : 0f);
		}
	}

	/**
	 * Chunk Animator: offsets each section's model-view matrix while it slides in. Optional
	 * ({@code require = 0}) because Sodium replaces this code path.
	 */
	@Mixin(LevelRenderer.class)
	public static class Chunks {
		@ModifyArg(method = "prepareChunkRenders", require = 0, at = @At(value = "INVOKE",
				target = "Lnet/minecraft/client/renderer/DynamicUniforms$ChunkSectionInfo;<init>(Lorg/joml/Matrix4fc;IIIFII)V"), index = 0)
		private Matrix4fc tatnat$slide(Matrix4fc modelView, @Local SectionRenderDispatcher.RenderSection section) {
			if (!ChunkAnimator.active()) return modelView;
			float off = ChunkAnimator.INSTANCE.offset(section, section.getRenderOrigin().getY());
			if (off == 0f) return modelView;
			return new Matrix4f(modelView).translate(0f, off, 0f);
		}
	}
}
