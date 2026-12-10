package de.blueprintascent.mixin;

import com.ldtteam.structurize.api.RotationMirror;
import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.minecolonies.api.blocks.AbstractBlockHut;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.util.MessageUtils;
import com.minecolonies.api.util.SoundUtils;
import com.minecolonies.api.util.Utils;
import com.minecolonies.core.blocks.huts.BlockHutTownHall;
import com.minecolonies.core.placementhandlers.main.SurvivalHandler;
import de.blueprintascent.BlueprintAscent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sicherheitsnetz auf dem Server: Eine Huette mit zu hoher Stufe wird gar nicht erst platziert.
 */
@Mixin(value = SurvivalHandler.class, remap = false)
public abstract class SurvivalHandlerMixin
{
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 0)
    private void blueprintascent$checkLevelOnPlacement(
      final Blueprint blueprint,
      final String packName,
      final String blueprintPath,
      final boolean clientPack,
      final Level world,
      final Player player,
      final BlockPos blockPos,
      final RotationMirror rotMir,
      final CallbackInfo ci)
    {
        try
        {
            if (blueprint == null)
            {
                return;
            }

            blueprint.setRotationMirror(rotMir, world);
            final BlockState anchor = blueprint.getBlockState(blueprint.getPrimaryBlockOffset());
            if (!(anchor.getBlock() instanceof AbstractBlockHut<?>) || anchor.getBlock() instanceof BlockHutTownHall)
            {
                return;
            }

            final int chosen = Utils.getBlueprintLevel(blueprintPath);
            BlueprintAscent.LOGGER.info("Platzierung: Pfad={} gewaehlte Stufe={}", blueprintPath, chosen);
            if (chosen <= 1)
            {
                return;
            }

            final IColony colony = IColonyManager.getInstance().getClosestColony(world, blockPos);
            if (colony == null)
            {
                return;
            }

            final var townHall = colony.getServerBuildingManager().getTownHall();
            final int townHallLevel = townHall == null ? 0 : townHall.getBuildingLevel();
            BlueprintAscent.LOGGER.info("Platzierung: Rathaus-Stufe={}", townHallLevel);

            if (chosen > townHallLevel)
            {
                MessageUtils.format("blueprintascent.message.townhall_too_low", Integer.toString(chosen), Integer.toString(townHallLevel)).sendTo(player);
                SoundUtils.playErrorSound(player, player.blockPosition());
                ci.cancel();
            }
        }
        catch (final Exception e)
        {
            BlueprintAscent.LOGGER.warn("Platzierungs-Pruefung fehlgeschlagen", e);
        }
    }
}
