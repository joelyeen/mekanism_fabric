package io.github.joelyeen.mekanismfabric.compat.client.settings;

import com.mojang.blaze3d.platform.InputConstants;

public enum KeyModifier {
    CONTROL(InputConstants.KEY_LCONTROL, InputConstants.KEY_RCONTROL),
    SHIFT(InputConstants.KEY_LSHIFT, InputConstants.KEY_RSHIFT),
    ALT(InputConstants.KEY_LALT, InputConstants.KEY_RALT),
    NONE(-1, -1);

    private final int left;
    private final int right;

    KeyModifier(int left, int right) {
        this.left = left;
        this.right = right;
    }

    /** True if this modifier is the one that is held down (or if there is no modifier). */
    public boolean isActive(IKeyConflictContext context) {
        if (this == NONE) {
            return true;
        }
        return InputConstants.isKeyDown(left) || InputConstants.isKeyDown(right);
    }

    public static boolean isKeyCodeModifier(InputConstants.Key key) {
        if (key.getType() != InputConstants.Type.KEYBOARD) {
            return false;
        }
        int value = key.getValue();
        for (KeyModifier modifier : values()) {
            if (modifier != NONE && (modifier.left == value || modifier.right == value)) {
                return true;
            }
        }
        return false;
    }
}
