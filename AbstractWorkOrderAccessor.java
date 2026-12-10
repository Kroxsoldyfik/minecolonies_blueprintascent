package de.blueprintascent.mixin;

import com.minecolonies.core.colony.workorders.AbstractWorkOrder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Zugriff auf die privaten Felder des Bauauftrags (Zielstufe und Blueprint-Pfad).
 */
@Mixin(value = AbstractWorkOrder.class, remap = false)
public interface AbstractWorkOrderAccessor
{
    @Accessor("targetLevel")
    void blueprintascent$setTargetLevel(int targetLevel);

    @Accessor("path")
    void blueprintascent$setPath(String path);
}
