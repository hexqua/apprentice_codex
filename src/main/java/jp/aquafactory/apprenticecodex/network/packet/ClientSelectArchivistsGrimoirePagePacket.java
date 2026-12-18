package jp.aquafactory.apprenticecodex.network.packet;

import io.redspace.ironsspellbooks.api.util.Utils;
import jp.aquafactory.apprenticecodex.ApprenticeCodex;
import jp.aquafactory.apprenticecodex.item.armor.ElementMaidenRobeSchoolPowerBonusEvents;
import jp.aquafactory.apprenticecodex.item.curios.archivistsgrimoire.ArchivistsGrimoire;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ClientSelectArchivistsGrimoirePagePacket(int page) implements CustomPacketPayload {
    public static final Type<ClientSelectArchivistsGrimoirePagePacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ApprenticeCodex.MODID, "client_select_archivists_grimoire_page"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientSelectArchivistsGrimoirePagePacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, ClientSelectArchivistsGrimoirePagePacket::page,
                    ClientSelectArchivistsGrimoirePagePacket::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientSelectArchivistsGrimoirePagePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sender) {
                packet.selectEquippedPage(sender);
            }
        });
    }

    public void selectEquippedPage(ServerPlayer player) {
        var stack = Utils.getPlayerSpellbookStack(player);
        if (stack == null || !(stack.getItem() instanceof ArchivistsGrimoire)) {
            return;
        }

        switch (ArchivistsGrimoire.selectPage(stack, page, player.registryAccess())) {
            case LOCKED -> showError(player, "ui.apprenticecodex.archivists_grimoire.invalid_swtich_locked");
            case NO_SCROLL -> showError(player, "ui.apprenticecodex.archivists_grimoire.invalid_no_scroll");
            case CHANGED -> ElementMaidenRobeSchoolPowerBonusEvents.refresh(player);
            case UNCHANGED -> { }
        }
    }

    private static void showError(ServerPlayer player, String translationKey) {
        player.displayClientMessage(Component.translatable(translationKey).withStyle(ChatFormatting.RED), true);
    }
}
