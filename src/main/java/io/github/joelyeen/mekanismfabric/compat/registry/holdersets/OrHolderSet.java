package io.github.joelyeen.mekanismfabric.compat.registry.holdersets;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

/** The union of several holder sets. */
public class OrHolderSet<T> implements HolderSet<T> {

    private final List<? extends HolderSet<T>> components;

    public OrHolderSet(List<? extends HolderSet<T>> components) {
        this.components = List.copyOf(components);
    }

    public List<? extends HolderSet<T>> getComponents() {
        return components;
    }

    private List<Holder<T>> holders() {
        return components.stream().flatMap(HolderSet::stream).distinct().toList();
    }

    @Override
    public Stream<Holder<T>> stream() {
        return holders().stream();
    }

    @Override
    public int size() {
        return holders().size();
    }

    @Override
    public boolean isBound() {
        return components.stream().allMatch(HolderSet::isBound);
    }

    @Override
    public Either<TagKey<T>, List<Holder<T>>> unwrap() {
        return Either.right(new ArrayList<>(holders()));
    }

    @Override
    public Optional<Holder<T>> getRandomElement(RandomSource random) {
        List<Holder<T>> holders = holders();
        return holders.isEmpty() ? Optional.empty() : Optional.of(holders.get(random.nextInt(holders.size())));
    }

    @Override
    public Holder<T> get(int index) {
        return holders().get(index);
    }

    @Override
    public boolean contains(Holder<T> holder) {
        for (HolderSet<T> component : components) {
            if (component.contains(holder)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canSerializeIn(HolderOwner<T> owner) {
        return components.stream().allMatch(component -> component.canSerializeIn(owner));
    }

    @Override
    public Optional<TagKey<T>> unwrapKey() {
        return Optional.empty();
    }

    @Override
    public Iterator<Holder<T>> iterator() {
        return holders().iterator();
    }
}
