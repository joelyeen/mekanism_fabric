package io.github.joelyeen.mekanismfabric.compat.fluids;

/** A kind of sound a fluid type can make, such as being scooped into a bucket. */
public record SoundAction(String name) {

    public static SoundAction get(String name) {
        return new SoundAction(name);
    }
}
