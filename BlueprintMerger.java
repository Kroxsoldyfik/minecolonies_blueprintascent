package de.blueprintascent;

import com.ldtteam.structurize.blocks.ModBlocks;
import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.ldtteam.structurize.storage.StructurePacks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fuellt die "nicht ueberbauen"-Bloecke (Substitution) eines Bauplans mit den Bloecken der
 * niedrigeren Stufen. So entsteht beim Direktbau ein vollstaendiges Gebaeude.
 */
public final class BlueprintMerger
{
    private BlueprintMerger()
    {
    }

    /**
     * @param top     der Bauplan der Zielstufe (wird nicht veraendert)
     * @param packName Name des Strukturpakets
     * @param topPath Pfad des Bauplans der Zielstufe (endet mit Stufenziffer und ".blueprint")
     * @param level   die Zielstufe
     * @return ein neuer, ergaenzter Bauplan, oder der urspruengliche, wenn nichts zu ergaenzen war
     */
    public static Blueprint merge(final Blueprint top, final String packName, final String topPath, final int level)
    {
        final HolderLookup.Provider registries = top.getRegistryAccess();
        final int sx = top.getSizeX();
        final int sy = top.getSizeY();
        final int sz = top.getSizeZ();
        final Block substitution = ModBlocks.blockSubstitution.get();

        final List<BlockState> palette = new ArrayList<>(Arrays.asList(top.getPalette()));
        final short[][][] oldStructure = top.getStructure();
        final CompoundTag[][][] oldTes = top.getTileEntities();
        final short[][][] structure = new short[sy][sz][sx];
        final CompoundTag[][][] tes = new CompoundTag[sy][sz][sx];
        final boolean[][][] resolved = new boolean[sy][sz][sx];

        for (int y = 0; y < sy; y++)
        {
            for (int z = 0; z < sz; z++)
            {
                for (int x = 0; x < sx; x++)
                {
                    structure[y][z][x] = oldStructure[y][z][x];
                    if (oldTes[y][z][x] != null)
                    {
                        tes[y][z][x] = oldTes[y][z][x].copy();
                    }
                    if (!palette.get(structure[y][z][x]).is(substitution))
                    {
                        resolved[y][z][x] = true;
                    }
                }
            }
        }

        final BlockPos topAnchor = top.getPrimaryBlockOffset();
        int filled = 0;

        for (int lvl = level - 1; lvl >= 1; lvl--)
        {
            final Blueprint low = StructurePacks.getBlueprint(packName, pathForLevel(topPath, lvl), true, registries);
            if (low == null)
            {
                continue;
            }

            final BlockPos delta = low.getPrimaryBlockOffset().subtract(topAnchor);
            final BlockState[] lowPalette = low.getPalette();
            final short[][][] lowStructure = low.getStructure();
            final CompoundTag[][][] lowTes = low.getTileEntities();

            for (int y = 0; y < sy; y++)
            {
                final int ly = y + delta.getY();
                if (ly < 0 || ly >= low.getSizeY())
                {
                    continue;
                }
                for (int z = 0; z < sz; z++)
                {
                    final int lz = z + delta.getZ();
                    if (lz < 0 || lz >= low.getSizeZ())
                    {
                        continue;
                    }
                    for (int x = 0; x < sx; x++)
                    {
                        final int lx = x + delta.getX();
                        if (resolved[y][z][x] || lx < 0 || lx >= low.getSizeX())
                        {
                            continue;
                        }

                        final BlockState lowState = lowPalette[lowStructure[ly][lz][lx]];
                        if (lowState.is(substitution))
                        {
                            continue;
                        }

                        int index = palette.indexOf(lowState);
                        if (index < 0)
                        {
                            palette.add(lowState);
                            index = palette.size() - 1;
                        }
                        structure[y][z][x] = (short) index;
                        resolved[y][z][x] = true;
                        filled++;

                        final CompoundTag te = lowTes[ly][lz][lx];
                        if (te != null)
                        {
                            final CompoundTag copy = te.copy();
                            copy.putShort("x", (short) x);
                            copy.putShort("y", (short) y);
                            copy.putShort("z", (short) z);
                            tes[y][z][x] = copy;
                        }
                    }
                }
            }
        }

        if (filled == 0)
        {
            return top;
        }

        final List<CompoundTag> teList = new ArrayList<>();
        for (int y = 0; y < sy; y++)
        {
            for (int z = 0; z < sz; z++)
            {
                for (int x = 0; x < sx; x++)
                {
                    if (tes[y][z][x] != null)
                    {
                        teList.add(tes[y][z][x]);
                    }
                }
            }
        }

        final Blueprint merged = new Blueprint((short) sx, (short) sy, (short) sz, (short) palette.size(), palette, structure,
          teList.toArray(new CompoundTag[0]), new ArrayList<>(top.getRequiredMods()), registries);

        if (top.getName() != null)
        {
            merged.setName(top.getName());
        }
        if (top.getFileName() != null)
        {
            merged.setFileName(top.getFileName());
        }
        if (top.getFilePath() != null)
        {
            merged.setFilePath(top.getFilePath());
        }
        if (top.getPackName() != null)
        {
            merged.setPackName(top.getPackName());
        }
        if (top.getArchitects() != null)
        {
            merged.setArchitects(top.getArchitects());
        }
        if (top.getEntities() != null)
        {
            merged.setEntities(top.getEntities());
        }

        BlueprintAscent.LOGGER.info("Bauplan {} ergaenzt: {} Stellen aus niedrigeren Stufen uebernommen", topPath, filled);
        return merged;
    }

    private static String pathForLevel(final String topPath, final int level)
    {
        final String base = topPath.replace(".blueprint", "");
        return base.substring(0, base.length() - 1) + level + ".blueprint";
    }
}
