package jp.aquafactory.apprenticecodex.item.curios.archivistsgrimoire;

import com.mojang.blaze3d.platform.InputConstants;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.gui.overlays.SpellWheelOverlay;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import jp.aquafactory.apprenticecodex.ApprenticeCodex;
import jp.aquafactory.apprenticecodex.network.Networks;
import jp.aquafactory.apprenticecodex.network.packet.ClientChangeArchivistsGrimoireRowPacket;
import jp.aquafactory.apprenticecodex.network.packet.ClientSelectArchivistsGrimoirePagePacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = ApprenticeCodex.MODID, value = Dist.CLIENT)
public final class ArchivistsGrimoireClientEvents {
    private static final IKeyConflictContext EQUIPPED = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            var minecraft = Minecraft.getInstance();
            if (minecraft.screen != null || minecraft.player == null || minecraft.player.isSpectator()) {
                return false;
            }
            var stack = Utils.getPlayerSpellbookStack(minecraft.player);
            return stack != null && stack.getItem() instanceof ArchivistsGrimoire;
        }

        @Override
        public boolean conflicts(@NotNull IKeyConflictContext other) {
            return other == this || other == KeyConflictContext.IN_GAME || other == KeyConflictContext.UNIVERSAL;
        }
    };
    private static final List<PageBinding> PAGE_BINDINGS = createPageBindings();

    private ArchivistsGrimoireClientEvents() {
    }

    private static List<PageBinding> createPageBindings() {
        var bindings = new ArrayList<PageBinding>();
        bindings.add(new PageBinding("previous", new ClientChangeArchivistsGrimoireRowPacket(-1)));
        bindings.add(new PageBinding("next", new ClientChangeArchivistsGrimoireRowPacket(1)));
        for (var page = 1; page <= ArchivistsGrimoire.ROW_COUNT; ++page) {
            bindings.add(new PageBinding("page_" + page, new ClientSelectArchivistsGrimoirePagePacket(page)));
        }
        return List.copyOf(bindings);
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getAction() == GLFW.GLFW_PRESS) {
            onPageBindingPressed(InputConstants.getKey(event.getKey(), event.getScanCode()));
        }
    }

    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton.Post event) {
        if (event.getAction() == GLFW.GLFW_PRESS) {
            onPageBindingPressed(InputConstants.Type.MOUSE.getOrCreate(event.getButton()));
        }
    }

    private static void onPageBindingPressed(InputConstants.Key key) {
        Object request = null;
        // 通常の入力をキャンセルせず、割り当て操作が一意の押下だけを処理する。
        for (var binding : PAGE_BINDINGS) {
            if (!binding.mapping().isActiveAndMatches(key)) {
                continue;
            }
            if (request != null) {
                return;
            }
            request = binding.request();
        }
        if (request != null) {
            Networks.sendToServer(request);
        }
    }

    @SubscribeEvent
    public static void onMouseScrolling(InputEvent.MouseScrollingEvent event) {
        if (!SpellWheelOverlay.instance.active || event.getScrollDelta() == 0.0D) {
            return;
        }

        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        var spellbookStack = Utils.getPlayerSpellbookStack(player);
        if (spellbookStack == null || !(spellbookStack.getItem() instanceof ArchivistsGrimoire)) {
            return;
        }

        var delta = event.getScrollDelta() > 0.0D ? -1 : 1;
        if (!ArchivistsGrimoire.changeSelectedRowToPopulatedRow(spellbookStack, delta)) {
            return;
        }

        ClientMagicData.updateSpellSelectionManager();
        Networks.sendToServer(new ClientChangeArchivistsGrimoireRowPacket(delta));
        event.setCanceled(true);
    }

    private record PageBinding(KeyMapping mapping, Object request) {
        private PageBinding(String name, Object request) {
            this(new KeyMapping("key.apprenticecodex.archivists_switch_" + name, EQUIPPED,
                    InputConstants.UNKNOWN, "key.categories.apprenticecodex"), request);
        }
    }

    @Mod.EventBusSubscriber(modid = ApprenticeCodex.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent event) {
            for (var binding : PAGE_BINDINGS) {
                event.register(binding.mapping());
            }
        }
    }
}
