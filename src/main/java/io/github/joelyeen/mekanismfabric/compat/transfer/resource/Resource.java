package io.github.joelyeen.mekanismfabric.compat.transfer.resource;

/**
 * Something that can be stored and moved by a {@link io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler}, such as an item or fluid variant,
 * without an amount. Implementations must be immutable and implement {@code equals}/{@code hashCode}.
 */
public interface Resource {

    /**
     * {@return true if this is the empty resource, which can never be inserted or extracted}
     */
    boolean isEmpty();
}
