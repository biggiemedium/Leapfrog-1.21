package dev.px.leapfrog.Module.Impl.Utility;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Release.Beta;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

@Beta
@Module.ModuleInterface(name = "Chest Swap", type = Type.Utility, description = "Swaps elytra/chestplate slot")
public class ChestSwap extends Module {

    private final ModeSetting modeSetting = new ModeSetting("Priority Mode", this)
            .add(new SubMode("Netherite"))
            .add(new SubMode("Diamond"))
            .setDefault("Netherite");


}
