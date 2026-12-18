package jp.aquafactory.apprenticecodex.network.packet;

import io.redspace.ironsspellbooks.api.util.Utils;
import jp.aquafactory.apprenticecodex.item.armor.ElementMaidenRobeSchoolPowerBonusEvents;
import jp.aquafactory.apprenticecodex.item.curios.archivistsgrimoire.ArchivistsGrimoire;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ClientSelectArchivistsGrimoirePagePacket(int page) {
    public static void encode(ClientSelectArchivistsGrimoirePagePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.page());
    }

    public static ClientSelectArchivistsGrimoirePagePacket decode(FriendlyByteBuf buffer) {
        return new ClientSelectArchivistsGrimoirePagePacket(buffer.readVarInt());
    }

    public static void handle(ClientSelectArchivistsGrimoirePagePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        var context = contextSupplier.get();
        context.enqueueWork(() -> {
            var sender = context.getSender();
            if (sender != null) {
                packet.selectEquippedPage(sender);
            }
        });
        context.setPacketHandled(true);
    }

    public void selectEquippedPage(ServerPlayer player) {
        var stack = Utils.getPlayerSpellbookStack(player);
        if (stack == null || !(stack.getItem() instanceof ArchivistsGrimoire)) {
            return;
        }

        switch (ArchivistsGrimoire.selectPage(stack, page)) {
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
