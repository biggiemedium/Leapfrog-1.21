package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.World.WorldAttackBlockEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;

@Module.ModuleInterface(name = "Auto Tool", type = Type.Utility, description = "Picks best tool for breaking")
public class AutoTool extends Module {

    @Subscribe
    public void onBlockAttack(WorldAttackBlockEvent event) {
        BlockState state = mc.world.getBlockState(event.getPos());
        int blockSlot = getBestToolNoFallback(state);
        if (blockSlot != -1) {
            mc.player.getInventory().selectedSlot = blockSlot;
        }
    }

    public int getBestTool(final BlockState state) {
        int slot = getBestToolNoFallback(state);
        if (slot != -1) {
            return slot;
        }
        return mc.player.getInventory().selectedSlot;
    }

    public int getBestToolNoFallback(final BlockState state) {
        int slot = -1;
        float bestTool = 0.0f;
        for (int i = 0; i < 9; i++) {
            final ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof ToolItem)) {
                continue;
            }
            float speed = stack.getMiningSpeedMultiplier(state);
            final int efficiency = EnchantmentHelper.getLevel(mc.world.getRegistryManager().get(Enchantments.EFFICIENCY.getRegistryRef()).getEntry(Enchantments.EFFICIENCY).get(), stack);
            if (efficiency > 0) {
                speed += efficiency * efficiency + 1.0f;
            }
            if (speed > bestTool) {
                bestTool = speed;
                slot = i;
            }
        }
        return slot;
    }
}
