package de.blueprintascent.mixin;

import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.buildings.workerbuildings.ITownHall;
import com.minecolonies.api.colony.workorders.WorkOrderType;
import com.minecolonies.api.util.MessageUtils;
import com.minecolonies.api.util.Utils;
import com.minecolonies.core.colony.buildings.AbstractBuilding;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingTownHall;
import de.blueprintascent.BlueprintAscent;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prueft auf dem Server, ob die in der Vorschau gewaehlte Stufe hoechstens so hoch ist
 * wie die Stufe des Rathauses der jeweiligen Kolonie. Sonst gibt es keinen Bauauftrag.
 */
@Mixin(value = AbstractBuilding.class, remap = false)
public abstract class AbstractBuildingMixin
{
    @Inject(method = "requestWorkOrder", at = @At("HEAD"), cancellable = true)
    private void blueprintascent$checkTownHall(final WorkOrderType type, final BlockPos builder, final CallbackInfo ci)
    {
        if (type != WorkOrderType.BUILD)
        {
            return;
        }

        final AbstractBuilding self = (AbstractBuilding) (Object) this;
        if (self instanceof BuildingTownHall)
        {
            return;
        }

        final int chosen = Utils.getBlueprintLevel(self.getBlueprintPath());
        if (chosen <= 1)
        {
            return;
        }

        BlueprintAscent.LOGGER.info("Bauanforderung: Pfad={} gewaehlte Stufe={}", self.getBlueprintPath(), chosen);
        final IColony colony = self.getColony();
        final ITownHall townHall = colony.getServerBuildingManager().getTownHall();
        final int townHallLevel = townHall == null ? 0 : townHall.getBuildingLevel();

        if (chosen > townHallLevel)
        {
            MessageUtils.format("blueprintascent.message.townhall_too_low", Integer.toString(chosen), Integer.toString(townHallLevel))
              .sendTo(colony).forAllPlayers();
            ci.cancel();
        }
    }
}
