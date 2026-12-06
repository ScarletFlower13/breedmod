package com.example.breedmod;

import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * 繁殖界面：27 格箱子，两个父母槽 + 确认槽，其余填填充物。
 * 第一阶段只做选择与校验，产蛋在第二阶段。
 */
public final class BreedGui {

    private final ServerPlayerEntity player;
    private final SimpleInventory inventory;
    private final List<Pokemon> party = new ArrayList<>();

    private int parent1 = -1;
    private int parent2 = -1;

    public BreedGui(ServerPlayerEntity player) {
        this.player = player;
        this.inventory = new SimpleInventory(BreedMod.config.rows * 9);
        PlayerPartyStore store = PlayerExtensionsKt.party(player);
        for (int i = 0; i < store.size(); i++) {
            Pokemon pokemon = store.get(i);
            if (pokemon != null) {
                party.add(pokemon);
            }
        }
    }

    public ServerPlayerEntity player() {
        return player;
    }

    public SimpleInventory inventory() {
        return inventory;
    }

    public void open() {
        rebuild();
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> new BreedScreenHandler(syncId, playerInventory, this),
                Text.literal(BreedMod.config.title)));
    }

    /** 点击父母槽：在队伍里循环切换。 */
    public void cycleParent(int which) {
        if (party.isEmpty()) {
            player.sendMessage(Text.literal("你的队伍里没有宝可梦。"), false);
            return;
        }
        if (which == 1) {
            parent1 = nextIndex(parent1, parent2);
        } else {
            parent2 = nextIndex(parent2, parent1);
        }
        rebuild();
    }

    private int nextIndex(int current, int other) {
        if (party.size() == 1) {
            return 0;
        }
        int next = current + 1;
        if (next >= party.size()) {
            next = 0;
        }
        if (next == other) {
            next = next + 1 >= party.size() ? 0 : next + 1;
        }
        return next;
    }

    /** 校验并（第二阶段）产蛋。 */
    public void confirm() {
        if (parent1 < 0 || parent2 < 0) {
            player.sendMessage(Text.literal("请先选择两只宝可梦。"), false);
            return;
        }
        Pokemon first = party.get(parent1);
        Pokemon second = party.get(parent2);

        String problem = BreedingRules.validate(first, second);
        if (problem != null) {
            player.sendMessage(Text.literal(problem), false);
            return;
        }

        player.sendMessage(Text.literal("校验通过：" + name(first) + " × " + name(second) + "（产蛋逻辑将在第二阶段加入）"), false);
        player.closeHandledScreen();
    }

    private static String name(Pokemon pokemon) {
        return pokemon.getSpecies().getName();
    }

    public void rebuild() {
        int size = BreedMod.config.rows * 9;
        Item filler = fillerItem();
        for (int i = 0; i < size; i++) {
            inventory.setStack(i, new ItemStack(filler));
        }

        inventory.setStack(BreedMod.config.parent1Slot, parentStack(parent1, "父方 1"));
        inventory.setStack(BreedMod.config.parent2Slot, parentStack(parent2, "父方 2"));

        ItemStack confirm = new ItemStack(Items.LIME_CONCRETE);
        confirm.set(DataComponentTypes.CUSTOM_NAME, Text.literal("§a确认繁殖"));
        inventory.setStack(BreedMod.config.confirmSlot, confirm);
    }

    private ItemStack parentStack(int index, String label) {
        if (index < 0 || index >= party.size()) {
            ItemStack empty = new ItemStack(Items.LIGHT_GRAY_DYE);
            empty.set(DataComponentTypes.CUSTOM_NAME, Text.literal("§7" + label + "：点击选择"));
            return empty;
        }
        Pokemon pokemon = party.get(index);
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        stack.set(DataComponentTypes.CUSTOM_NAME,
                Text.literal("§b" + label + "：" + name(pokemon) + " Lv." + pokemon.getLevel()));
        return stack;
    }

    private static Item fillerItem() {
        Identifier id = Identifier.tryParse(BreedMod.config.fillerItem);
        if (id == null) {
            return Items.GRAY_STAINED_GLASS_PANE;
        }
        Item item = Registries.ITEM.get(id);
        return item == Items.AIR ? Items.GRAY_STAINED_GLASS_PANE : item;
    }
}
