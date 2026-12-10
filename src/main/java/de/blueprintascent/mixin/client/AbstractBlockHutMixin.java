package de.blueprintascent.mixin.client;

import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.ldtteam.structurize.storage.rendering.RenderingCache;
import com.minecolonies.api.blocks.AbstractBlockHut;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.IColonyView;
import com.minecolonies.api.util.Utils;
import com.minecolonies.core.blocks.huts.BlockHutTownHall;
import de.blueprintascent.BlueprintAscent;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Zeigt in der Bauvorschau eine rote Anforderung, wenn die gewaehlte Stufe hoeher ist als das Rathaus.
 * Solange eine Anforderung offen ist, kann das Gebaeude im Ueberlebensmodus nicht platziert werden.
 */
@Mixin(value = AbstractBlockHut.class, remap = false)
public abstract class AbstractBlockHutMixin
{
    @Inject(method = "getRequirements", at = @At("RETURN"), require = 0)
    private void blueprintascent$townHallRequirement(
      final ClientLevel level,
      final BlockPos pos,
      final LocalPlayer player,
      final CallbackInfoReturnable<List<MutableComponent>> cir)
    {
        try
        {
            if ((Object) this instanceof BlockHutTownHall)
            {
                return;
            }

            final Blueprint blueprint = RenderingCache.getOrCreateBlueprintPreviewData("blueprint").getBlueprint();
            if (blueprint == null)
            {
                return;
            }

            final int chosen = Utils.getBlueprintLevel(blueprint.getFileName());
            if (chosen <= 1)
            {
                return;
            }

            final IColonyView colonyView = IColonyManager.getInstance().getClosestColonyView(level, pos);
            if (colonyView == null)
            {
                return;
            }

            final var townHall = colonyView.getClientBuildingManager().getTownHall();
            final int townHallLevel = townHall == null ? 0 : townHall.getBuildingLevel();

            if (chosen > townHallLevel)
            {
                cir.getReturnValue().add(
                  Component.translatable("blueprintascent.message.townhall_too_low", chosen, townHallLevel).withStyle(ChatFormatting.RED));
            }
        }
        catch (final Exception e)
        {
            BlueprintAscent.LOGGER.warn("Vorschau-Pruefung fehlgeschlagen", e);
        }
    }
}
