package net.mcreator.minigames.client.renderer.block;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.AnimationDefinition;

import net.mcreator.minigames.procedures.PlayingMinigameProcedure;
import net.mcreator.minigames.init.MinigamesModBlockEntities;
import net.mcreator.minigames.client.model.animations.itemchipperAnimation;
import net.mcreator.minigames.client.model.Modelitemchipper;
import net.mcreator.minigames.block.entity.ItemChipperBlockEntity;
import net.mcreator.minigames.block.ItemChipperBlock;

import java.util.Map;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;

@EventBusSubscriber(Dist.CLIENT)
public class ItemChipperRenderer implements BlockEntityRenderer<ItemChipperBlockEntity, ItemChipperRenderer.CustomRenderState> {
	private final CustomHierarchicalModel model;
	private final Identifier texture;

	ItemChipperRenderer(BlockEntityRendererProvider.Context context) {
		this.model = new CustomHierarchicalModel(context.bakeLayer(Modelitemchipper.LAYER_LOCATION));
		this.texture = Identifier.parse("minigames:textures/block/itemchipper.png");
	}

	@Override
	public CustomRenderState createRenderState() {
		return new CustomRenderState();
	}

	@Override
	public void extractRenderState(ItemChipperBlockEntity blockEntity, CustomRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
		BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
		state.entityRenderState.blockEntity = blockEntity;
		state.blockState = blockEntity.getBlockState();
		int tickCount = blockEntity.getTickCount();
		state.entityRenderState.ageInTicks = tickCount + partialTicks;
		blockEntity.animationState0.animateWhen(PlayingMinigameProcedure.execute(blockEntity.getLevel()), tickCount);
	}

	@Override
	public void submit(CustomRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
		poseStack.pushPose();
		poseStack.scale(-1, -1, 1);
		poseStack.translate(-0.5, -0.5, 0.5);
		BlockState state = renderState.blockState;
		Direction facing = state.getValue(ItemChipperBlock.FACING);
		switch (facing) {
			case NORTH -> {
			}
			case EAST -> poseStack.rotate(Axis.YP.rotationDegrees(90));
			case WEST -> poseStack.rotate(Axis.YP.rotationDegrees(-90));
			case SOUTH -> poseStack.rotate(Axis.YP.rotationDegrees(180));
		}
		poseStack.translate(0, -1, 0);
		submitNodeCollector.submitModel(this.model, renderState.entityRenderState, poseStack, RenderTypes.entityCutout(texture), renderState.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	@SubscribeEvent
	public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(MinigamesModBlockEntities.ITEM_CHIPPER.get(), ItemChipperRenderer::new);
	}

	public static class CustomRenderState extends BlockEntityRenderState {
		protected final CustomEntityRenderState entityRenderState = new CustomEntityRenderState();
		protected BlockState blockState;
	}

	public static class CustomEntityRenderState extends LivingEntityRenderState {
		protected ItemChipperBlockEntity blockEntity;
	}

	private static final class CustomHierarchicalModel extends Modelitemchipper {
		private final KeyframeAnimation keyframeAnimation0;

		public CustomHierarchicalModel(ModelPart root) {
			super(root);
			this.keyframeAnimation0 = safeBake(itemchipperAnimation.spin);
		}

		private KeyframeAnimation safeBake(AnimationDefinition source) {
			try {
				return source.bake(root);
			} catch (IllegalArgumentException e) {
				return new AnimationDefinition(0, false, Map.of()).bake(root);
			}
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			ItemChipperBlockEntity blockEntity = ((CustomEntityRenderState) state).blockEntity;
			this.root().getAllParts().forEach(ModelPart::resetPose);
			this.keyframeAnimation0.apply(blockEntity.animationState0, state.ageInTicks, 1f);
			super.setupAnim(state);
		}
	}
}