package net.mcreator.minigames.client;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(value = Dist.CLIENT)
public class ShieldHeartHud {

    private static final Identifier SPRITE = Identifier.parse("minigames:hud/heart/shield");
    private static final int HEART_SIZE = 9;
    private static final int HEART_STEP = 8;

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.PLAYER_HEALTH,
                SPRITE,
                ShieldHeartHud::renderShieldHeart
        );
    }

    private static void renderShieldHeart(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null
                || mc.gui.hud.isHidden()
                || (player.getData(MinigamesModVariables.PLAYER_VARIABLES).shieldHearts <= 0)
                || player.getData(MinigamesModVariables.PLAYER_VARIABLES).spectative) {
            return;
        }
        int maxHearts = (int) Math.ceil(player.getMaxHealth() / 2.0F);

        int left = guiGraphics.guiWidth() / 2 - 91;
        int top = guiGraphics.guiHeight() - 39;


        int startShieldX = left + maxHearts * HEART_STEP + 1;
        for (int i = 0; i < player.getData(MinigamesModVariables.PLAYER_VARIABLES).shieldHearts; i++) {
            int x = startShieldX + i * HEART_STEP;
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE, x, top, HEART_SIZE, HEART_SIZE);
        }
    }
}
