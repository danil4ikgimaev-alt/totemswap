package totemswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class TotemSwap implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.totemswap.swap", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_5,
                KeyBinding.Category.create(Identifier.of("totemswap", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) swap(client);
        });
    }

    private void swap(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;

        // В руке тотем -> берём сферу, иначе -> берём тотем
        Item wanted = client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
                ? Items.PLAYER_HEAD : Items.TOTEM_OF_UNDYING;

        var handler = client.player.playerScreenHandler;
        // 9..44: инвентарь и хотбар
        for (int slot = 9; slot <= 44; slot++) {
            if (handler.getSlot(slot).getStack().isOf(wanted)) {
                // кнопка 40 = обмен со второй рукой
                client.interactionManager.clickSlot(
                        handler.syncId, slot, 40, SlotActionType.SWAP, client.player);
                return;
            }
        }
        client.player.sendMessage(Text.literal(
                wanted == Items.PLAYER_HEAD ? "Нет сферы" : "Нет тотема"), true);
    }
}
