package net.mcreator.minigames.client.gui;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.mcreator.minigames.world.inventory.MinigameGUITNTRouletteMenu;
import net.mcreator.minigames.network.MinigameGUITNTRouletteButtonMessage;
import net.mcreator.minigames.init.MinigamesModScreens;

import com.mojang.blaze3d.platform.InputConstants;

public class MinigameGUITNTRouletteScreen extends AbstractContainerScreen<MinigameGUITNTRouletteMenu> implements MinigamesModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;
	private Button button_start_normal;
	private ImageButton imagebutton_compass_16;
	private ImageButton imagebutton_bucket;
	private ExtendedSlider tntblocks;
	private ExtendedSlider powerup;
	private ExtendedSlider gridheight;
	private ExtendedSlider gridlength;
	private ExtendedSlider itemeveryblock;
	private ExtendedSlider playerhp;
	private static final Identifier IMAGE_0 = Identifier.parse("minigames:textures/screens/tntwindow.png");
	private static final Identifier IMAGE_1 = Identifier.parse("minigames:textures/screens/diamond_sword.png");
	private static final Identifier IMAGE_2 = Identifier.parse("minigames:textures/screens/crown.png");
	private static final Identifier IMAGE_3 = Identifier.parse("minigames:textures/screens/halfextraslot.png");
	private static final Identifier IMAGE_4 = Identifier.parse("minigames:textures/screens/halfextraslot.png");
	private static final Identifier IMAGE_5 = Identifier.parse("minigames:textures/screens/health_boost.png");

	public MinigameGUITNTRouletteScreen(MinigameGUITNTRouletteMenu container, Inventory inventory, Component title) {
		super(container, inventory, title, 176, 166);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		if (elementType == 2 && elementState instanceof Number n) {
			if (name.equals("tntblocks"))
				tntblocks.setValue(n.doubleValue());
			else if (name.equals("powerup"))
				powerup.setValue(n.doubleValue());
			else if (name.equals("gridheight"))
				gridheight.setValue(n.doubleValue());
			else if (name.equals("gridlength"))
				gridlength.setValue(n.doubleValue());
			else if (name.equals("itemeveryblock"))
				itemeveryblock.setValue(n.doubleValue());
			else if (name.equals("playerhp"))
				playerhp.setValue(n.doubleValue());
		}
		menuStateUpdateActive = false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		if (mouseX > leftPos + 65 && mouseX < leftPos + 114 && mouseY > topPos + 10 && mouseY < topPos + 55) {
			guiGraphics.setTooltipForNextFrame(font, Component.translatable("gui.minigames.minigame_guitnt_roulette.tooltip_night_vision"), mouseX, mouseY);
		}
		if (mouseX > leftPos + 158 && mouseX < leftPos + 211 && mouseY > topPos + 37 && mouseY < topPos + 107) {
			guiGraphics.setTooltipForNextFrame(font, Component.translatable("gui.minigames.minigame_guitnt_roulette.tooltip_health_amount"), mouseX, mouseY);
		}
		if (mouseX > leftPos + 63 && mouseX < leftPos + 117 && mouseY > topPos + 56 && mouseY < topPos + 83) {
			guiGraphics.setTooltipForNextFrame(font, Component.translatable("gui.minigames.minigame_guitnt_roulette.tooltip_tnt_blocks_in_the_game"), mouseX, mouseY);
		}
		if (mouseX > leftPos + 63 && mouseX < leftPos + 119 && mouseY > topPos + 83 && mouseY < topPos + 108) {
			guiGraphics.setTooltipForNextFrame(font, Component.translatable("gui.minigames.minigame_guitnt_roulette.tooltip_powerup_blocks_in_the_grid"), mouseX, mouseY);
		}
		if (mouseX > leftPos + 61 && mouseX < leftPos + 116 && mouseY > topPos + 108 && mouseY < topPos + 129) {
			guiGraphics.setTooltipForNextFrame(font, Component.translatable("gui.minigames.minigame_guitnt_roulette.tooltip_grids_height"), mouseX, mouseY);
		}
		if (mouseX > leftPos + 62 && mouseX < leftPos + 116 && mouseY > topPos + 130 && mouseY < topPos + 152) {
			guiGraphics.setTooltipForNextFrame(font, Component.translatable("gui.minigames.minigame_guitnt_roulette.tooltip_grids_length"), mouseX, mouseY);
		}
		if (mouseX > leftPos + -43 && mouseX < leftPos + 18 && mouseY > topPos + 32 && mouseY < topPos + 117) {
			guiGraphics.setTooltipForNextFrame(font, Component.translatable("gui.minigames.minigame_guitnt_roulette.tooltip_number_of_hits_any_player_can_ta"), mouseX, mouseY);
		}
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, IMAGE_0, this.leftPos + -102, this.topPos + -29, 0, 0, 384, 384, 384, 384);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, IMAGE_1, this.leftPos + 158, this.topPos + 36, 0, 0, 48, 48, 48, 48);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, IMAGE_2, this.leftPos + 63, this.topPos + 10, 0, 0, 48, 48, 48, 48);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, IMAGE_3, this.leftPos + -96, this.topPos + 168, 0, 0, 41, 51, 41, 51);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, IMAGE_4, this.leftPos + 231, this.topPos + 168, 0, 0, 41, 51, 41, 51);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, IMAGE_5, this.leftPos + -34, this.topPos + 38, 0, 0, 46, 46, 46, 46);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = InputConstants.getKey(event).getValue();
		if (key == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
		guiGraphics.text(this.font, Component.translatable("gui.minigames.minigame_guitnt_roulette.label_achievement_run"), -90, -20, -12829636, false);
	}

	@Override
	public void init() {
		super.init();
		button_start_normal = Button.builder(Component.translatable("gui.minigames.minigame_guitnt_roulette.button_start_normal"), e -> {
			int x = MinigameGUITNTRouletteScreen.this.x;
			int y = MinigameGUITNTRouletteScreen.this.y;
			if (true) {
				ClientPacketDistributor.sendToServer(new MinigameGUITNTRouletteButtonMessage(0, x, y, z));
				MinigameGUITNTRouletteButtonMessage.handleButtonAction(entity, 0, x, y, z);
			}
		}).bounds(this.leftPos + 38, this.topPos + 163, 98, 20).build();
		this.addRenderableWidget(button_start_normal);
		imagebutton_compass_16 = new ImageButton(this.leftPos + -94, this.topPos + 182, 36, 36, new WidgetSprites(Identifier.parse("minigames:textures/screens/compass_16.png"), Identifier.parse("minigames:textures/screens/selectedgamecompass.png")),
				e -> {
					int x = MinigameGUITNTRouletteScreen.this.x;
					int y = MinigameGUITNTRouletteScreen.this.y;
					if (true) {
						ClientPacketDistributor.sendToServer(new MinigameGUITNTRouletteButtonMessage(1, x, y, z));
						MinigameGUITNTRouletteButtonMessage.handleButtonAction(entity, 1, x, y, z);
					}
				}) {
			@Override
			public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
				guiGraphics.blit(RenderPipelines.GUI_TEXTURED, sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
			}
		};
		this.addRenderableWidget(imagebutton_compass_16);
		imagebutton_bucket = new ImageButton(this.leftPos + 235, this.topPos + 182, 32, 32, new WidgetSprites(Identifier.parse("minigames:textures/screens/bucket.png"), Identifier.parse("minigames:textures/screens/selectcolor.png")), e -> {
			int x = MinigameGUITNTRouletteScreen.this.x;
			int y = MinigameGUITNTRouletteScreen.this.y;
			if (true) {
				ClientPacketDistributor.sendToServer(new MinigameGUITNTRouletteButtonMessage(2, x, y, z));
				MinigameGUITNTRouletteButtonMessage.handleButtonAction(entity, 2, x, y, z);
			}
		}) {
			@Override
			public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
				guiGraphics.blit(RenderPipelines.GUI_TEXTURED, sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
			}
		};
		this.addRenderableWidget(imagebutton_bucket);
		tntblocks = new ExtendedSlider(this.leftPos + 67, this.topPos + 58, 45, 20, Component.translatable("gui.minigames.minigame_guitnt_roulette.tntblocks_prefix"), Component.translatable("gui.minigames.minigame_guitnt_roulette.tntblocks_suffix"),
				1, 10, 3, 1, 0, true) {
			@Override
			protected void applyValue() {
				if (!menuStateUpdateActive)
					menu.sendMenuStateUpdate(entity, 2, "tntblocks", this.getValue(), false);
			}
		};
		this.addRenderableWidget(tntblocks);
		if (!menuStateUpdateActive)
			menu.sendMenuStateUpdate(entity, 2, "tntblocks", tntblocks.getValue(), false);
		powerup = new ExtendedSlider(this.leftPos + 67, this.topPos + 84, 45, 20, Component.translatable("gui.minigames.minigame_guitnt_roulette.powerup_prefix"), Component.translatable("gui.minigames.minigame_guitnt_roulette.powerup_suffix"), 0, 10,
				4, 1, 0, true) {
			@Override
			protected void applyValue() {
				if (!menuStateUpdateActive)
					menu.sendMenuStateUpdate(entity, 2, "powerup", this.getValue(), false);
			}
		};
		this.addRenderableWidget(powerup);
		if (!menuStateUpdateActive)
			menu.sendMenuStateUpdate(entity, 2, "powerup", powerup.getValue(), false);
		gridheight = new ExtendedSlider(this.leftPos + 64, this.topPos + 108, 50, 20, Component.translatable("gui.minigames.minigame_guitnt_roulette.gridheight_prefix"),
				Component.translatable("gui.minigames.minigame_guitnt_roulette.gridheight_suffix"), 0, 25, 6, 1, 0, true) {
			@Override
			protected void applyValue() {
				if (!menuStateUpdateActive)
					menu.sendMenuStateUpdate(entity, 2, "gridheight", this.getValue(), false);
			}
		};
		this.addRenderableWidget(gridheight);
		if (!menuStateUpdateActive)
			menu.sendMenuStateUpdate(entity, 2, "gridheight", gridheight.getValue(), false);
		gridlength = new ExtendedSlider(this.leftPos + 64, this.topPos + 132, 50, 20, Component.translatable("gui.minigames.minigame_guitnt_roulette.gridlength_prefix"),
				Component.translatable("gui.minigames.minigame_guitnt_roulette.gridlength_suffix"), 0, 25, 7, 1, 0, true) {
			@Override
			protected void applyValue() {
				if (!menuStateUpdateActive)
					menu.sendMenuStateUpdate(entity, 2, "gridlength", this.getValue(), false);
			}
		};
		this.addRenderableWidget(gridlength);
		if (!menuStateUpdateActive)
			menu.sendMenuStateUpdate(entity, 2, "gridlength", gridlength.getValue(), false);
		itemeveryblock = new ExtendedSlider(this.leftPos + 158, this.topPos + 83, 50, 20, Component.translatable("gui.minigames.minigame_guitnt_roulette.itemeveryblock_prefix"),
				Component.translatable("gui.minigames.minigame_guitnt_roulette.itemeveryblock_suffix"), 1, 7, 2, 1, 0, true) {
			@Override
			protected void applyValue() {
				if (!menuStateUpdateActive)
					menu.sendMenuStateUpdate(entity, 2, "itemeveryblock", this.getValue(), false);
			}
		};
		this.addRenderableWidget(itemeveryblock);
		if (!menuStateUpdateActive)
			menu.sendMenuStateUpdate(entity, 2, "itemeveryblock", itemeveryblock.getValue(), false);
		playerhp = new ExtendedSlider(this.leftPos + -33, this.topPos + 89, 45, 20, Component.translatable("gui.minigames.minigame_guitnt_roulette.playerhp_prefix"), Component.translatable("gui.minigames.minigame_guitnt_roulette.playerhp_suffix"), 1,
				10, 3, 1, 0, true) {
			@Override
			protected void applyValue() {
				if (!menuStateUpdateActive)
					menu.sendMenuStateUpdate(entity, 2, "playerhp", this.getValue(), false);
			}
		};
		this.addRenderableWidget(playerhp);
		if (!menuStateUpdateActive)
			menu.sendMenuStateUpdate(entity, 2, "playerhp", playerhp.getValue(), false);
	}
}