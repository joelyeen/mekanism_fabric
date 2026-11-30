package io.github.joelyeen.mekanismfabric.compat.common;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.common.damagesource.DamageContainer;
import io.github.joelyeen.mekanismfabric.compat.events.BreakBlockEvent;
import io.github.joelyeen.mekanismfabric.compat.events.LivingShieldBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class CommonHooks {

    private static final ThreadLocal<Player> CRAFTING_PLAYER = new ThreadLocal<>();

    private CommonHooks() {
    }

    /** Posts a {@link BreakBlockEvent} for a block break attempt, cancelling it up front if the game mode doesn't allow breaking. */
    public static BreakBlockEvent fireBlockBreak(Level level, GameType gameType, Player player, BlockPos pos, BlockState state) {
        BreakBlockEvent event = new BreakBlockEvent(level, pos, state, player);
        if (gameType == GameType.SPECTATOR || gameType == GameType.ADVENTURE && !player.mayBuild()) {
            event.setCanceled(true);
        }
        return NeoForge.EVENT_BUS.post(event);
    }

    public static LivingShieldBlockEvent onDamageBlock(LivingEntity entity, DamageContainer container, float blockedDamage, boolean originalBlock) {
        return NeoForge.EVENT_BUS.post(new LivingShieldBlockEvent(entity, container, blockedDamage, originalBlock));
    }

    public static void setCraftingPlayer(@Nullable Player player) {
        if (player == null) {
            CRAFTING_PLAYER.remove();
        } else {
            CRAFTING_PLAYER.set(player);
        }
    }

    public static @Nullable Player getCraftingPlayer() {
        return CRAFTING_PLAYER.get();
    }

    /**
     * Lets a dispenser shear a block (honey, growing plants...) using the tool-modified state. Not supported yet.
     *
     * @return {@code true} if something was sheared.
     */
    public static boolean tryDispenseShearsHarvestBlock(net.minecraft.core.dispenser.BlockSource source, net.minecraft.world.item.ItemStack stack,
          net.minecraft.server.level.ServerLevel level, BlockPos pos) {
        return false;
    }
}
