package net.mcreator.enhancedenchanting.client.screens;

import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;

import net.mcreator.enhancedenchanting.init.EnhancedEnchantingModAttributes;
import net.minecraft.core.BlockPos;

@EventBusSubscriber(Dist.CLIENT)
public class BackgroundOverlay {
	// width -> 7 | height -> 100
	private static final ResourceLocation BACKGROUND = ResourceLocation.parse("enhanced_enchanting:textures/screens/background.png");
	//width -> 7 | height -> 9
	private static final ResourceLocation SOUL = ResourceLocation.parse("enhanced_enchanting:textures/screens/soul.png");

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void eventHandler(RenderGuiEvent.Pre event) {
		Player entity = Minecraft.getInstance().player;
		if (entity == null ||
		entity.getData(net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables.PLAYER_VARIABLES) == null
		)
			return;
		int w = event.getGuiGraphics().guiWidth();
		int h = event.getGuiGraphics().guiHeight();
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		if (entity.getAttribute(EnhancedEnchantingModAttributes.SOUL_GATHERING).getValue() != 0d) {
			int pixels = 10;
			int maxSouls = (int) entity.getAttribute(EnhancedEnchantingModAttributes.MAX_SOULS).getValue();
			//renders souls' backgrounds
			while (maxSouls != 0) {
				event.getGuiGraphics().blit(BACKGROUND, 0, h - pixels, 0, 0, 7, 9, 7, 9);
				pixels += 10;
				maxSouls--;
			}
			int souls = (int) entity.getData(net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables.PLAYER_VARIABLES).souls;
			pixels = 10;
			//renders souls
			while (souls != 0) {
				event.getGuiGraphics().blit(SOUL, 0, h - pixels, 0, 0, 7, 9, 7, 9);
				pixels += 10;
				souls--;
			}

		}
		RenderSystem.depthMask(true);
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableDepthTest();
		RenderSystem.disableBlend();
		RenderSystem.setShaderColor(1, 1, 1, 1);
	}
}