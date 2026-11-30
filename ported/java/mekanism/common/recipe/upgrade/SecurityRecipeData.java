package mekanism.common.recipe.upgrade;

import java.util.UUID;
import mekanism.api.security.IItemSecurityUtils;
import mekanism.api.security.IOwnerObject;
import mekanism.api.security.ISecurityObject;
import mekanism.api.security.ISecurityUtils;
import mekanism.api.security.SecurityMode;
import io.github.joelyeen.mekanismfabric.compat.transfer.access.ItemAccess;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public class SecurityRecipeData implements RecipeUpgradeData<SecurityRecipeData> {

    private final UUID owner;
    private final SecurityMode mode;

    SecurityRecipeData(UUID owner, SecurityMode mode) {
        this.owner = owner;
        this.mode = mode;
    }

    @Nullable
    @Override
    public SecurityRecipeData merge(SecurityRecipeData other) {
        if (owner.equals(other.owner)) {
            //Pick the most restrictive security mode
            return ISecurityUtils.INSTANCE.moreRestrictive(mode, other.mode) ? other : this;
        }
        //If the owners don't match fail
        return null;
    }

    @Override
    public boolean applyToStack(ItemAccess itemAccess, TransactionContext transaction) {
        IOwnerObject ownerObject = IItemSecurityUtils.INSTANCE.ownerCapability(itemAccess);
        if (ownerObject != null) {
            ownerObject.setOwnerUUID(owner, transaction);
            ISecurityObject security = IItemSecurityUtils.INSTANCE.securityCapability(itemAccess);
            if (security != null) {
                security.setSecurityMode(mode, transaction);
            }
        }
        return true;
    }
}