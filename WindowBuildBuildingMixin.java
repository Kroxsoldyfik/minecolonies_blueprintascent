package de.blueprintascent.mixin.client;

import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.api.util.Utils;
import com.minecolonies.core.client.gui.WindowBuildBuilding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Die Materialvorschau im Fenster "Bauen" rechnet fest mit "aktuelle Stufe + 1".
 * Bei einem neuen Gebaeude zeigen wir stattdessen die in der Vorschau gewaehlte Stufe.
 */
@Mixin(value = WindowBuildBuilding.class, remap = false)
public abstract class WindowBuildBuildingMixin
{
    @Redirect(method = "updateResources",
      at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/colony/buildings/views/IBuildingView;getBuildingLevel()I"),
      require = 0)
    private int blueprintascent$previewChosenLevel(final IBuildingView view)
    {
        final int level = view.getBuildingLevel();
        if (level == 0)
        {
            final int chosen = Utils.getBlueprintLevel(view.getStructurePath());
            if (chosen > 1)
            {
                // Der Aufrufer addiert danach 1
                return chosen - 1;
            }
        }
        return level;
    }
}
