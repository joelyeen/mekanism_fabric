package io.github.joelyeen.mekanismfabric.compat.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.FluidTags;

/**
 * NeoForge/older vanilla tracked how much vertical space the left and right HUD stacks used (leftHeight/rightHeight).
 * 26.3's Hud has no such fields, so this mirrors them: at the start of each frame the values are recomputed from the
 * camera player the way NeoForge's layers accumulate them (hearts rows, then armor on the left; food or mount hearts,
 * then air bubbles on the right), starting from vanilla's baseline of 39 pixels. Layers drawn afterwards (the MekaSuit
 * energy bar) then stack above those rows by adding to the value.
 */
public final class HudHeights {

    private static final int BASE = 39;
    public static int left = BASE;
    public static int right = BASE;

    private HudHeights() {
    }

    public static void reset() {
        left = BASE;
        right = BASE;
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) {
                //Vanilla does not draw the survival status rows at all
                return;
            }
            Player player = minecraft.getCameraEntity() instanceof Player camera ? camera : minecraft.player;
            if (player == null) {
                return;
            }
            //Hearts: same row math as vanilla's extractPlayerHealth
            float maxHealth = Math.max(player.getMaxHealth(), (float) Math.ceil(player.getHealth()));
            int absorption = (int) Math.ceil(player.getAbsorptionAmount());
            int heartRows = (int) Math.ceil((maxHealth + absorption) / 2F / 10F);
            int rowHeight = Math.max(10 - (heartRows - 2), 3);
            left += (heartRows - 1) * rowHeight + 10;
            if (player.getArmorValue() > 0) {
                left += 10;
            }
            //Right side: mount hearts replace the food bar
            LivingEntity vehicle = player.getVehicle() instanceof LivingEntity living && living.showVehicleHealth() ? living : null;
            if (vehicle == null) {
                right += 10;
            } else {
                int hearts = Math.min((int) (vehicle.getMaxHealth() + 0.5F) / 2, 30);
                right += 10 * (int) Math.ceil(hearts / 10D);
            }
            if (player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply()) {
                right += 10;
            }
        } catch (RuntimeException e) {
            left = BASE;
            right = BASE;
        }
    }
}
