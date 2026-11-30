package io.github.joelyeen.mekanismfabric.compat.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

/** The common ({@code c:}) tags that NeoForge defines and Mekanism uses. */
public final class Tags {

    private Tags() {
    }

    private static Identifier common(String name) {
        return Identifier.fromNamespaceAndPath("c", name);
    }

    public static final class Blocks {

        /** Blocks that must not be moved, for example by pistons or other movers. */
        public static final TagKey<Block> RELOCATION_NOT_SUPPORTED = TagKey.create(Registries.BLOCK, common("relocation_not_supported"));

        private Blocks() {
        }
    }

    public static final class BlockItems {

        public static final BlockItemTagId ORES = BlockItemTagId.create(common("ores"), common("ores"));
        public static final BlockItemTagId ORES_IRON = BlockItemTagId.create(common("ores/iron"), common("ores/iron"));
        public static final BlockItemTagId ORES_GOLD = BlockItemTagId.create(common("ores/gold"), common("ores/gold"));
        public static final BlockItemTagId ORES_COPPER = BlockItemTagId.create(common("ores/copper"), common("ores/copper"));

        private BlockItems() {
        }
    }

    public static final class Fluids {

        public static final TagKey<Fluid> GASEOUS = TagKey.create(Registries.FLUID, common("gaseous"));
        public static final TagKey<Fluid> HIDDEN_FROM_RECIPE_VIEWERS = TagKey.create(Registries.FLUID, common("hidden_from_recipe_viewers"));

        private Fluids() {
        }
    }

    public static final class EntityTypes {

        public static final TagKey<EntityType<?>> TELEPORTING_NOT_SUPPORTED = TagKey.create(Registries.ENTITY_TYPE, common("teleporting_not_supported"));

        private EntityTypes() {
        }
    }

    public static final class DamageTypes {

        public static final TagKey<DamageType> IS_TECHNICAL = TagKey.create(Registries.DAMAGE_TYPE, common("is_technical"));

        private DamageTypes() {
        }
    }
}
