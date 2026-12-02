package jp.aquafactory.apprenticecodex.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import jp.aquafactory.apprenticecodex.compat.magitech.MagiEngineersStaffCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.stln.magitech.content.gui.overlay.ManaGaugeOverlay;
import net.stln.magitech.content.item.tool.toolitem.SpellCasterItem;
import net.stln.magitech.feature.magic.MagicPerformanceHelper;
import net.stln.magitech.feature.magic.spell.ISpell;
import net.stln.magitech.helper.ClientHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ManaGaugeOverlay.class, remap = false)
public abstract class MagitechStaffOverlayMixin {
    // 最初の判定で表示だけを有効にし、後段の手持ち選択と Magi Tinkerer の収納杖判定を保つ。
    @Definition(id = "SpellCasterItem", type = SpellCasterItem.class)
    @Expression("? instanceof SpellCasterItem")
    @ModifyExpressionValue(method = "render", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 0))
    private boolean apprenticecodex$recognizeStaff(boolean original) {
        return original || !MagiEngineersStaffCompat.displayMagiEngineersStaff(ClientHelper.getPlayer()).isEmpty();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target =
            "Lnet/stln/magitech/feature/magic/MagicPerformanceHelper;getEffectiveCost(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/stln/magitech/feature/magic/spell/ISpell;)F"))
    private float apprenticecodex$manaCost(LivingEntity caster, ItemStack wand, ISpell spell, Operation<Float> original) {
        var staff = MagiEngineersStaffCompat.displayMagiEngineersStaff(caster);
        if (staff.isEmpty()) return original.call(caster, wand, spell);
        // 魔技師の杖を選んだ場合は、表示側で収納杖へ差し替わる前に専用杖の性能で計算する。
        return MagicPerformanceHelper.getEffectiveCost(caster, staff, spell);
    }
}
