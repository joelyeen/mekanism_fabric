package io.github.joelyeen.mekanismfabric.compat.client.model.obj;

import java.util.Set;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;

/** Marker for OBJ based geometry. There is no OBJ loader on Fabric here yet, so nothing implements this. */
public interface ObjGeometry extends UnbakedGeometry {

    Set<String> getRootComponentNames();
}
