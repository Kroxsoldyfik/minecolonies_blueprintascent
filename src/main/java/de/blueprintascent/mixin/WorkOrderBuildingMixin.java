package de.blueprintascent.mixin;

import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.colony.workorders.WorkOrderType;
import com.minecolonies.api.util.Utils;
import com.minecolonies.core.colony.workorders.WorkOrderBuilding;
import de.blueprintascent.BlueprintAscent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Normalerweise startet ein Bauauftrag vom Typ BUILD immer mit Stufe 1.
 * Hier wird stattdessen die Stufe genommen, die in der Vorschau gewaehlt wurde
 * (steht als Ziffer am Ende des Blueprint-Pfads des Gebaeudes).
 */
@Mixin(value = WorkOrderBuilding.class, remap = false)
public abstract class WorkOrderBuildingMixin
{
    @Inject(method = "create", at = @At("RETURN"))
    private static void blueprintascent$useChosenLevel(
      final WorkOrderType type,
      final IBuilding building,
      final CallbackInfoReturnable<WorkOrderBuilding> cir)
    {
        if (type != WorkOrderType.BUILD)
        {
            return;
        }

        final String path = building.getBlueprintPath();
        final int chosen = Utils.getBlueprintLevel(path);
        BlueprintAscent.LOGGER.info("Bauauftrag: Pfad={} gewaehlte Stufe={}", path, chosen);
        if (chosen <= 1)
        {
            return;
        }

        final int target = Math.min(chosen, building.getMaxBuildingLevel());
        if (target <= 1)
        {
            return;
        }

        final String base = path.replace(".blueprint", "");
        final String newPath = base.substring(0, base.length() - 1) + target + ".blueprint";

        final AbstractWorkOrderAccessor accessor = (AbstractWorkOrderAccessor) (Object) cir.getReturnValue();
        accessor.blueprintascent$setPath(newPath);
        accessor.blueprintascent$setTargetLevel(target);
        BlueprintAscent.LOGGER.info("Bauauftrag auf Zielstufe {} gesetzt ({})", target, newPath);
    }
}
