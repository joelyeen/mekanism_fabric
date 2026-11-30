package io.github.joelyeen.mekanismfabric.compat.fml;

/** A version split into major, minor and incremental numbers (non-numeric parts are ignored). */
public final class ArtifactVersion {

    private final int major;
    private final int minor;
    private final int incremental;
    private final String raw;

    public ArtifactVersion(String raw) {
        this.raw = raw;
        String[] parts = raw.split("[.+\\-]");
        this.major = number(parts, 0);
        this.minor = number(parts, 1);
        this.incremental = number(parts, 2);
    }

    private static int number(String[] parts, int index) {
        if (index >= parts.length) {
            return 0;
        }
        try {
            return Integer.parseInt(parts[index]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public int getMajorVersion() {
        return major;
    }

    public int getMinorVersion() {
        return minor;
    }

    public int getIncrementalVersion() {
        return incremental;
    }

    @Override
    public String toString() {
        return raw;
    }
}
