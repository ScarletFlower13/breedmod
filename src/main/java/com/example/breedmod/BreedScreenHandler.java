package com.example.breedmod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.SlotActionType;

/** 点击拦截：玩家只能点我们的按钮，不能拿走界面里的物品。 */
public final class BreedScreenHandler extends GenericContainerScreenHandler {

    private final BreedGui gui;

    public BreedScreenHandler(int syncId, PlayerInventory playerInventory, BreedGui gui) {
        super(ScreenHandlerType.GENERIC_9X3, syncId, playerInventory, gui.inventory(), BreedMod.config.rows);
        this.gui = gui;
    }

    @Override
    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        if (slotIndex < 0 || slotIndex >= BreedMod.config.rows * 9) {
            return;
        }
        if (slotIndex == BreedMod.config.parent1Slot) {
            gui.cycleParent(1);
        } else if (slotIndex == BreedMod.config.parent2Slot) {
            gui.cycleParent(2);
        } else if (slotIndex == BreedMod.config.confirmSlot) {
            gui.confirm();
        }
        sendContentUpdates();
    }
}
