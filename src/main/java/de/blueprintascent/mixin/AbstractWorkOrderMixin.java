package de.blueprintascent.mixin;

import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.minecolonies.api.colony.workorders.WorkOrderType;
import com.minecolonies.core.colony.workorders.AbstractWorkOrder;
import com.minecolonies.core.colony.workorders.WorkOrderBuilding;
import de.blueprintascent.BlueprintAscent;
import de.blueprintascent.BlueprintMerger;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Bei einem Direktbau (Zielstufe ueber 1) wird der geladene Bauplan mit den niedrigeren Stufen ergaenzt.
 */
@Mixin(value = AbstractWorkOrder.class, remap = false)
public abstract class AbstractWorkOrderMixin
{
    @ModifyVariable(method = "setBlueprint", at = @At("HEAD"), argsOnly = true, require = 0)
    private Blueprint blueprintascent$mergeLevels(final Blueprint blueprint)
    {
        final AbstractWorkOrder self = (AbstractWorkOrder) (Object) this;
        if (blueprint == null || !blueprintascent$needsMerge(self))
        {
            return blueprint;
        }

        try
        {
            return BlueprintMerger.merge(blueprint, self.getStructurePack(), self.getStructurePath(), self.getTargetLevel());
        }
        catch (final Exception e)
        {
            BlueprintAscent.LOGGER.warn("Ergaenzen des Bauplans fehlgeschlagen", e);
            return blueprint;
        }
    }

    @ModifyVariable(method = "loadBlueprint", at = @At("HEAD"), argsOnly = true, require = 0)
    private Consumer<Blueprint> blueprintascent$deliverMerged(final Consumer<Blueprint> afterLoad)
    {
        final AbstractWorkOrder self = (AbstractWorkOrder) (Object) this;
        if (afterLoad == null || !blueprintascent$needsMerge(self))
        {
            return afterLoad;
        }

        return loaded ->
        {
            final Blueprint merged = self.getBlueprint();
            afterLoad.accept(loaded != null && merged != null ? merged : loaded);
        };
    }

    private static boolean blueprintascent$needsMerge(final AbstractWorkOrder self)
    {
        return self instanceof WorkOrderBuilding && self.getWorkOrderType() == WorkOrderType.BUILD && self.getTargetLevel() > 1;
    }
}
