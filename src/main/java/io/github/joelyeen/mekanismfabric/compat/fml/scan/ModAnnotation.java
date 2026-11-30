package io.github.joelyeen.mekanismfabric.compat.fml.scan;

/** Value types found in scanned annotations. */
public final class ModAnnotation {

    private ModAnnotation() {
    }

    /** An enum constant used as an annotation value. */
    public record EnumHolder(String desc, String value) {
    }
}
