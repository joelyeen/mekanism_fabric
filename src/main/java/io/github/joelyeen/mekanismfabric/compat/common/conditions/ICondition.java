package io.github.joelyeen.mekanismfabric.compat.common.conditions;

import io.github.joelyeen.mekanismfabric.compat.registry.NeoForgeRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;

/** A condition that decides whether a data file (recipe, advancement...) is loaded. */
public interface ICondition {

    Codec<ICondition> CODEC = Codec.lazyInitialized(() -> NeoForgeRegistries.CONDITION_SERIALIZERS.byNameCodec()
          .<ICondition>dispatch(ICondition::codec, Function.identity()));

    boolean test(IContext context);

    MapCodec<? extends ICondition> codec();

    /** What conditions can query while being tested. Nothing is exposed yet. */
    interface IContext {

        IContext EMPTY = new IContext() {
        };
        IContext TAGS_INVALID = new IContext() {
        };
    }
}
