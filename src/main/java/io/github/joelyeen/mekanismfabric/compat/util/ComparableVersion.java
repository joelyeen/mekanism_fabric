package io.github.joelyeen.mekanismfabric.compat.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Small stand-in for Maven's {@code ComparableVersion}: splits on {@code .} and {@code -} and compares number parts numerically, other parts as text.
 * Good enough for comparing mod versions.
 */
public class ComparableVersion implements Comparable<ComparableVersion> {

    private static final Pattern SPLIT = Pattern.compile("[.\\-+_]");
    private final String version;
    private final List<String> parts = new ArrayList<>();

    public ComparableVersion(String version) {
        this.version = version;
        for (String part : SPLIT.split(version.trim())) {
            if (!part.isEmpty()) {
                parts.add(part);
            }
        }
    }

    @Override
    public int compareTo(ComparableVersion other) {
        int count = Math.max(parts.size(), other.parts.size());
        for (int i = 0; i < count; i++) {
            String a = i < parts.size() ? parts.get(i) : "0";
            String b = i < other.parts.size() ? other.parts.get(i) : "0";
            int result = comparePart(a, b);
            if (result != 0) {
                return result;
            }
        }
        return 0;
    }

    private static int comparePart(String a, String b) {
        boolean aNumber = a.chars().allMatch(Character::isDigit);
        boolean bNumber = b.chars().allMatch(Character::isDigit);
        if (aNumber && bNumber) {
            return new java.math.BigInteger(a).compareTo(new java.math.BigInteger(b));
        } else if (aNumber) {
            //A release is newer than a qualifier such as "beta"
            return 1;
        } else if (bNumber) {
            return -1;
        }
        return a.compareToIgnoreCase(b);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ComparableVersion other && compareTo(other) == 0;
    }

    @Override
    public int hashCode() {
        return parts.hashCode();
    }

    @Override
    public String toString() {
        return version;
    }
}
