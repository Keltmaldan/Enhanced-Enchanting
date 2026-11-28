package net.mcreator.enhancedenchanting;

import net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables;

import java.util.HashMap;
import java.util.List;
import net.minecraft.world.entity.projectile.Arrow;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Pre;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Vector3f;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;
import java.util.ArrayList;
import javax.annotation.Nullable;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;

@EventBusSubscriber(value = Dist.CLIENT)
public class SoulArrowDatas {
	private static int[] COLOR = {0xBF, 0xED, 0xFF};
	private static int TRAIL_LENGHT = 32;
	private static int OPACITY_STEP = 0xFF / TRAIL_LENGHT;
	private static HashMap<Arrow, List<Vector3f>> arrowPointMap = new HashMap<>();
	
	@SubscribeEvent
	public static void onTick(Pre event) {
		if (event.getEntity() instanceof Arrow arrow && arrow.level().isClientSide() && arrow.getData(EnhancedEnchantingModVariables.PLAYER_VARIABLES).isSoulArrow) {
			List<Vector3f> list = arrowPointMap.get(arrow);
			Vector3f pos = fromVec3(arrow.position());
			if (list== null || list.size() <= TRAIL_LENGHT) {
				list = new ArrayList<Vector3f>(5);
				for (int i = 0; i <= TRAIL_LENGHT; i++) {
					list.add(new Vector3f(pos));
				}
			}
			
			for (int i = TRAIL_LENGHT; i > 0; i--) {
				list.set(i, list.get(i - 1));
			}
			list.set(0, pos);
			arrowPointMap.put(arrow, list);
		}
	}

	@SubscribeEvent
	public static void worldTick(Post event) {
		ArrayList<Arrow> toRm = new ArrayList<>();
		for (Arrow arrow : arrowPointMap.keySet()) {
			if (arrow.isRemoved())
				toRm.add(arrow);
		}
		for (Arrow arrow : toRm) {
			arrowPointMap.remove(arrow);
		}
	}

	@OnlyIn(Dist.CLIENT)
	@SubscribeEvent
	public static void onRender(RenderLevelStageEvent event) {
		for (List<Vector3f> list : new ArrayList<>(arrowPointMap.values())) {
			for (int i = 0; i < TRAIL_LENGHT; i++) {
				renderLine(list.get(i), list.get(i + 1),(TRAIL_LENGHT - i) * OPACITY_STEP, event);
			}
		}
	}

	@OnlyIn(Dist.CLIENT)
	private static void renderLine(@Nullable Vector3f _pos1, @Nullable Vector3f _pos2, int opacity, RenderLevelStageEvent event) {
		if (_pos1 == null || _pos2 == null || event.getStage() != Stage.AFTER_PARTICLES)
			return;
		Vector3f pos1 = new Vector3f(_pos1);
		Vector3f pos2 = new Vector3f(_pos2);
		Vector3f camera = fromVec3(event.getCamera().getPosition());
		
		PoseStack poseStack = event.getPoseStack();
		poseStack.pushPose();
		poseStack.translate(-camera.x, -camera.y, -camera.z);
		MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
		VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
		PoseStack.Pose pose = poseStack.last();
		consumer.addVertex(pose.pose(), pos1.x, pos1.y, pos1.z).setColor(COLOR[0], COLOR[1], COLOR[2], opacity).setNormal(pose, 4, 4, 4);
		consumer.addVertex(pose.pose(), pos2.x, pos2.y, pos2.z).setColor(COLOR[0], COLOR[1], COLOR[2], opacity).setNormal(pose, 4, 4, 4);
		buffer.endBatch(RenderType.lines());
		poseStack.popPose();
		
	}
	private static Vector3f fromVec3(Vec3 vec3) {
		Vector3f vec = new Vector3f(0f, 0f, 0f);
		vec.x = (float) vec3.x();
		vec.y = (float) vec3.y();
		vec.z = (float) vec3.z();
		return vec;
	}
}