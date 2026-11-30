package io.github.joelyeen.mekanismfabric.compat.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/**
 * Describes the values of a config file: their names, defaults, comments and limits. Build one with {@link Builder}, register it
 * with {@link ModContainer#registerConfig}, and read values through the {@link ConfigValue}s the builder handed out.
 */
public final class ModConfigSpec implements IConfigSpec {

    final List<ConfigValue<?>> entries;
    @Nullable
    private volatile ModConfig config;
    private volatile boolean loaded;

    private ModConfigSpec(List<ConfigValue<?>> entries) {
        this.entries = entries;
    }

    void attach(ModConfig config) {
        this.config = config;
    }

    void setLoaded(boolean loaded) {
        this.loaded = loaded;
    }

    @Override
    public boolean isLoaded() {
        return loaded;
    }

    /** Writes the current values to the config file, if the spec is loaded from one. */
    public void save() {
        ModConfig current = config;
        if (current != null && loaded) {
            ConfigManager.save(current);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A value in a config file. */
    public static class ConfigValue<T> implements Supplier<T> {

        final List<String> path;
        final List<String> comment;
        final @Nullable String translationKey;
        final Supplier<T> defaultSupplier;
        final Function<Object, @Nullable T> coercer;
        final Predicate<T> validator;
        final @Nullable String rangeDescription;
        private @Nullable ModConfigSpec spec;
        private volatile @Nullable T value;

        ConfigValue(ModConfigSpec.Builder builder, List<String> path, Supplier<T> defaultSupplier, Function<Object, @Nullable T> coercer, Predicate<T> validator,
              @Nullable String rangeDescription) {
            this.path = List.copyOf(path);
            this.comment = builder.pendingComment;
            this.translationKey = builder.pendingTranslation;
            this.defaultSupplier = defaultSupplier;
            this.coercer = coercer;
            this.validator = validator;
            this.rangeDescription = rangeDescription;
        }

        void bind(ModConfigSpec spec) {
            this.spec = spec;
        }

        public List<String> getPath() {
            return path;
        }

        public T getDefault() {
            return defaultSupplier.get();
        }

        /** {@return the loaded value, or the default while the config is not loaded} */
        @Override
        public T get() {
            T current = value;
            return current == null ? getDefault() : current;
        }

        public void set(T newValue) {
            this.value = newValue;
        }

        public void save() {
            if (spec != null) {
                spec.save();
            }
        }

        /** Takes the raw value from a file, falling back to the default if it is missing, of the wrong type, or invalid. */
        boolean accept(@Nullable Object raw) {
            if (raw != null) {
                T coerced = coercer.apply(raw);
                if (coerced != null && validator.test(coerced)) {
                    value = coerced;
                    return true;
                }
            }
            value = getDefault();
            return false;
        }

        void reset() {
            value = null;
        }

        @Nullable
        Object rawValue() {
            return get();
        }
    }

    public static class BooleanValue extends ConfigValue<Boolean> {

        BooleanValue(Builder builder, List<String> path, boolean defaultValue) {
            super(builder, path, () -> defaultValue, raw -> raw instanceof Boolean b ? b : null, value -> true, null);
        }
    }

    public static class IntValue extends ConfigValue<Integer> {

        IntValue(Builder builder, List<String> path, int defaultValue, int min, int max) {
            super(builder, path, () -> defaultValue, raw -> raw instanceof Number n && n.longValue() == n.doubleValue() ? Integer.valueOf(n.intValue()) : null,
                  value -> value >= min && value <= max, min == Integer.MIN_VALUE && max == Integer.MAX_VALUE ? null : min + " ~ " + max);
        }
    }

    public static class LongValue extends ConfigValue<Long> {

        LongValue(Builder builder, List<String> path, long defaultValue, long min, long max) {
            super(builder, path, () -> defaultValue, raw -> raw instanceof Number n && n.longValue() == n.doubleValue() ? Long.valueOf(n.longValue()) : null,
                  value -> value >= min && value <= max, min == Long.MIN_VALUE && max == Long.MAX_VALUE ? null : min + " ~ " + max);
        }
    }

    public static class DoubleValue extends ConfigValue<Double> {

        DoubleValue(Builder builder, List<String> path, double defaultValue, double min, double max) {
            super(builder, path, () -> defaultValue, raw -> raw instanceof Number n ? Double.valueOf(n.doubleValue()) : null,
                  value -> value >= min && value <= max, min == -Double.MAX_VALUE && max == Double.MAX_VALUE ? null : min + " ~ " + max);
        }
    }

    public static class EnumValue<E extends Enum<E>> extends ConfigValue<E> {

        EnumValue(Builder builder, List<String> path, E defaultValue) {
            super(builder, path, () -> defaultValue, raw -> {
                if (raw instanceof String string) {
                    for (E constant : defaultValue.getDeclaringClass().getEnumConstants()) {
                        if (constant.name().equalsIgnoreCase(string)) {
                            return constant;
                        }
                    }
                }
                return null;
            }, value -> true, null);
        }
    }

    public static final class Builder {

        private final List<ConfigValue<?>> entries = new ArrayList<>();
        private final List<String> currentPath = new ArrayList<>();
        List<String> pendingComment = List.of();
        @Nullable
        String pendingTranslation;

        public Builder() {
        }

        public Builder comment(String... lines) {
            List<String> all = new ArrayList<>();
            for (String line : lines) {
                all.addAll(List.of(line.split("\n", -1)));
            }
            pendingComment = all;
            return this;
        }

        public Builder translation(String translationKey) {
            pendingTranslation = translationKey;
            return this;
        }

        /** Marks the next value as needing a world restart. Only a hint here. */
        public Builder worldRestart() {
            return this;
        }

        /** Marks the next value as needing a game restart. Only a hint here. */
        public Builder gameRestart() {
            return this;
        }

        public Builder push(String name) {
            currentPath.add(name);
            clearPending();
            return this;
        }

        public Builder push(List<String> names) {
            currentPath.addAll(names);
            clearPending();
            return this;
        }

        public Builder pop() {
            return pop(1);
        }

        public Builder pop(int count) {
            for (int i = 0; i < count; i++) {
                currentPath.removeLast();
            }
            return this;
        }

        private void clearPending() {
            pendingComment = List.of();
            pendingTranslation = null;
        }

        private List<String> pathOf(String name) {
            List<String> path = new ArrayList<>(currentPath);
            path.addAll(List.of(name.split("\\.")));
            return path;
        }

        private <T extends ConfigValue<?>> T add(T value) {
            entries.add(value);
            clearPending();
            return value;
        }

        public BooleanValue define(String name, boolean defaultValue) {
            return add(new BooleanValue(this, pathOf(name), defaultValue));
        }

        public IntValue define(String name, int defaultValue) {
            return defineInRange(name, defaultValue, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        public LongValue define(String name, long defaultValue) {
            return defineInRange(name, defaultValue, Long.MIN_VALUE, Long.MAX_VALUE);
        }

        public DoubleValue define(String name, double defaultValue) {
            return defineInRange(name, defaultValue, -Double.MAX_VALUE, Double.MAX_VALUE);
        }

        @SuppressWarnings("unchecked")
        public <T> ConfigValue<T> define(String name, T defaultValue) {
            Class<?> type = defaultValue.getClass();
            return add(new ConfigValue<>(this, pathOf(name), () -> defaultValue, raw -> type.isInstance(raw) ? (T) raw : null, value -> true, null));
        }

        /** Defines a value that must pass the validator, otherwise the default is used. */
        @SuppressWarnings("unchecked")
        public <T> ConfigValue<T> define(String name, T defaultValue, Predicate<Object> validator) {
            Class<?> type = defaultValue.getClass();
            return add(new ConfigValue<>(this, pathOf(name), () -> defaultValue, raw -> type.isInstance(raw) && validator.test(raw) ? (T) raw : null, value -> true, null));
        }

        public <T> ConfigValue<T> define(String name, Supplier<T> defaultSupplier, Predicate<Object> validator) {
            return add(new ConfigValue<T>(this, pathOf(name), defaultSupplier, raw -> {
                try {
                    @SuppressWarnings("unchecked")
                    T cast = validator.test(raw) ? (T) raw : null;
                    return cast;
                } catch (ClassCastException e) {
                    return null;
                }
            }, value -> true, null));
        }

        public IntValue defineInRange(String name, int defaultValue, int min, int max) {
            return add(new IntValue(this, pathOf(name), defaultValue, min, max));
        }

        public LongValue defineInRange(String name, long defaultValue, long min, long max) {
            return add(new LongValue(this, pathOf(name), defaultValue, min, max));
        }

        public DoubleValue defineInRange(String name, double defaultValue, double min, double max) {
            return add(new DoubleValue(this, pathOf(name), defaultValue, min, max));
        }

        public <E extends Enum<E>> EnumValue<E> defineEnum(String name, E defaultValue) {
            return add(new EnumValue<>(this, pathOf(name), defaultValue));
        }

        /** Defines a list of values that may be empty. Elements that fail the validator make the whole list fall back to the default. */
        @SuppressWarnings("unchecked")
        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String name, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier,
              Predicate<Object> elementValidator) {
            return add(new ConfigValue<List<? extends T>>(this, pathOf(name), defaultSupplier, raw -> {
                if (raw instanceof List<?> list) {
                    for (Object element : list) {
                        if (!elementValidator.test(element)) {
                            return null;
                        }
                    }
                    return (List<? extends T>) List.copyOf(list);
                }
                return null;
            }, value -> true, null));
        }

        public ModConfigSpec build() {
            ModConfigSpec spec = new ModConfigSpec(List.copyOf(entries));
            for (ConfigValue<?> entry : entries) {
                entry.bind(spec);
            }
            return spec;
        }
    }
}
