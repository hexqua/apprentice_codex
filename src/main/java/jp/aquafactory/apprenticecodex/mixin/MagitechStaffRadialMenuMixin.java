package jp.aquafactory.apprenticecodex.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import jp.aquafactory.apprenticecodex.compat.magitech.MagiEngineersStaffCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.stln.magitech.content.gui.overlay.RadialSpellMenuOverlay;
import net.stln.magitech.feature.magic.spell.ISpell;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = RadialSpellMenuOverlay.class, remap = false)
public abstract class MagitechStaffRadialMenuMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target =
            "Lnet/stln/magitech/feature/magic/spell/ISpell;getTooltip(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"))
    private List<Component> apprenticecodex$tooltip(ISpell spell, Level level, LivingEntity caster, ItemStack wand,
                                                    Operation<List<Component>> original) {
        var staff = MagiEngineersStaffCompat.displayMagiEngineersStaff(caster);
        if (staff.isEmpty()) return original.call(spell, level, caster, wand);
        // 魔技師の杖は Magitech の杖型を継承しないため、収納杖へのフォールバックを通さず計算する。
        return spell.getTooltip(level, caster, staff);
    }
}
