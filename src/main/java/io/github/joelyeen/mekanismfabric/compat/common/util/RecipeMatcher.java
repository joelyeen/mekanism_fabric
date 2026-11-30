package io.github.joelyeen.mekanismfabric.compat.common.util;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/** Matches inputs to ingredient tests so that every test gets a different input. */
public final class RecipeMatcher {

    private RecipeMatcher() {
    }

    /**
     * @return for each test, the index of the input matched to it, or null if the inputs can not satisfy every test. All inputs must also be used.
     */
    @Nullable
    public static <T> int[] findMatches(List<? extends T> inputs, List<? extends Predicate<? super T>> tests) {
        int count = inputs.size();
        if (count != tests.size()) {
            return null;
        }
        int[] testToInput = new int[count];
        Arrays.fill(testToInput, -1);
        for (int input = 0; input < count; input++) {
            if (!augment(input, inputs, tests, testToInput, new boolean[count])) {
                return null;
            }
        }
        return testToInput;
    }

    private static <T> boolean augment(int input, List<? extends T> inputs, List<? extends Predicate<? super T>> tests, int[] testToInput, boolean[] seen) {
        for (int test = 0; test < tests.size(); test++) {
            if (!seen[test] && tests.get(test).test(inputs.get(input))) {
                seen[test] = true;
                if (testToInput[test] == -1 || augment(testToInput[test], inputs, tests, testToInput, seen)) {
                    testToInput[test] = input;
                    return true;
                }
            }
        }
        return false;
    }
}
