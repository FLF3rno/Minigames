package net.mcreator.minigames.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockBehaviour;


















public class RubyFroglightBlock extends Block
{
public RubyFroglightBlock(BlockBehaviour.Properties properties) {
super(
properties
.sound(SoundType.FROGLIGHT)
.strength(1f, 10f)
.lightLevel(blockstate -> 15)
.postProcess((bs, br, bp) -> bp)
.emissiveRendering(bs -> true)
);
}
}

