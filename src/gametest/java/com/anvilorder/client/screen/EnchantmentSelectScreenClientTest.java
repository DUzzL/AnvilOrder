package com.anvilorder.client.screen;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.AbstractSliderButton;
import com.mojang.blaze3d.platform.InputConstants;
import com.anvilorder.solver.CombineStep;
import com.anvilorder.solver.SolverResult;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class EnchantmentSelectScreenClientTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext ignored = context.worldBuilder().create()) {
            context.getInput().resizeWindow(854, 480);
            context.runOnClient(client -> {
                // Construct and display the actual mixin target to validate its injections.
                client.setScreenAndShow(new AnvilScreen(
                        new AnvilMenu(1, client.player.getInventory()),
                        client.player.getInventory(), Component.literal("Anvil")));
            });
            context.waitForScreen(AnvilScreen.class);
            context.waitTicks(2);
            context.runOnClient(client -> assertSlotWidgetsFollowLeftPos((AnvilScreen) client.gui.screen()));
            context.takeScreenshot("anvilorder-anvil-split-layout");
            context.runOnClient(client -> {
                AnvilGuidePanel panel = new AnvilGuidePanel();
                panel.width = 200;
                panel.height = 100;
                panel.setResult(new SolverResult(java.util.Collections.nCopies(10,
                        new CombineStep("Sword", "Book", 1, 7, 1)), 10, 70, 10, true));
                // Clicking below the vertical thumb must page down with SDL's left button.
                if (panel.mouseClicked(194, 70, InputConstants.MOUSE_BUTTON_RIGHT)) {
                    throw new AssertionError("Right click must not activate the scrollbar");
                }
                if (!panel.mouseClicked(194, 70, InputConstants.MOUSE_BUTTON_LEFT)) {
                    throw new AssertionError("Left click must activate the scrollbar");
                }
                try {
                    Field scroll = AnvilGuidePanel.class.getDeclaredField("scrollY");
                    scroll.setAccessible(true);
                    if (scroll.getDouble(panel) <= 0) {
                        throw new AssertionError("Left click did not scroll the guide panel");
                    }
                } catch (ReflectiveOperationException exception) {
                    throw new AssertionError(exception);
                }
            });
            context.setScreen(() -> new EnchantmentSelectScreen(
                    Component.translatable("screen.anvilorder.enchant_select"),
                    new ItemStack(Items.DIAMOND_SWORD),
                    null
            ));
            context.waitForScreen(EnchantmentSelectScreen.class);
            context.waitTicks(2);

            context.runOnClient(client -> {
                EnchantmentSelectScreen screen = (EnchantmentSelectScreen) client.gui.screen();
                setScroll(screen, 13.0);
            });
            context.waitTick();
            context.takeScreenshot("anvilorder-selection-clipped-scroll");

            context.runOnClient(client -> {
                EnchantmentSelectScreen screen = (EnchantmentSelectScreen) client.gui.screen();
                EnchantmentSelectScreen.EnchantSlot sweeping = slots(screen).stream()
                        .filter(slot -> "sweeping_edge".equals(slot.path))
                        .findFirst()
                        .orElseThrow(() -> new AssertionError("Sweeping Edge is missing from the sword selection"));

                if (sweeping.maxLvl != 3 || sweeping.slider == null) {
                    throw new AssertionError("Sweeping Edge must have a three-level slider");
                }

                setSliderValue(sweeping.slider, 1.0);
                if (sweeping.lvl != 3) {
                    throw new AssertionError("Slider did not update Sweeping Edge to level 3 in real time");
                }

                setScroll(screen, Math.max(0, (sweeping.index - 1) * 26.0));
            });
            context.waitTick();
            context.takeScreenshot("anvilorder-sweeping-edge-level-3");
        }
    }

    /** Slot widgets must move with the shifted anvil background, otherwise items render beside their slots. */
    @SuppressWarnings("unchecked")
    private static void assertSlotWidgetsFollowLeftPos(AnvilScreen screen) {
        try {
            Field leftPosField = AbstractContainerScreen.class.getDeclaredField("leftPos");
            leftPosField.setAccessible(true);
            int leftPos = leftPosField.getInt(screen);
            if (leftPos >= (screen.width - 176) / 2) {
                throw new AssertionError("Anvil GUI was not moved into the left half (leftPos=" + leftPos + ")");
            }

            Field groupsField = AbstractContainerScreen.class.getDeclaredField("slotGroups");
            groupsField.setAccessible(true);
            Field slotsField = SlotGroup.class.getDeclaredField("slots");
            slotsField.setAccessible(true);
            Field slotField = SlotWidget.class.getDeclaredField("slot");
            slotField.setAccessible(true);

            int checked = 0;
            for (SlotGroup group : (List<SlotGroup>) groupsField.get(screen)) {
                for (SlotWidget widget : (List<SlotWidget>) slotsField.get(group)) {
                    Slot slot = (Slot) slotField.get(widget);
                    int expectedX = leftPos + slot.x - 1;
                    if (widget.getX() != expectedX) {
                        throw new AssertionError("Slot widget at x=" + widget.getX()
                                + " does not match anvil background (expected x=" + expectedX + ")");
                    }
                    checked++;
                }
            }
            if (checked == 0) {
                throw new AssertionError("No anvil slot widgets found");
            }
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Could not inspect anvil slot widgets", exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<EnchantmentSelectScreen.EnchantSlot> slots(EnchantmentSelectScreen screen) {
        try {
            Field slots = EnchantmentSelectScreen.class.getDeclaredField("slots");
            slots.setAccessible(true);
            return (List<EnchantmentSelectScreen.EnchantSlot>) slots.get(screen);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Could not inspect enchantment slots", exception);
        }
    }

    private static void setScroll(EnchantmentSelectScreen screen, double amount) {
        try {
            Field scrollAmount = EnchantmentSelectScreen.class.getDeclaredField("scrollAmount");
            scrollAmount.setAccessible(true);
            scrollAmount.setDouble(screen, amount);

            Method updatePositions = EnchantmentSelectScreen.class.getDeclaredMethod("updateSlotPositions");
            updatePositions.setAccessible(true);
            updatePositions.invoke(screen);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Could not set the selection scroll position", exception);
        }
    }

    private static void setSliderValue(EnchantmentSelectScreen.LevSlider slider, double value) {
        try {
            Field sliderValue = AbstractSliderButton.class.getDeclaredField("value");
            sliderValue.setAccessible(true);
            sliderValue.setDouble(slider, value);

            Method applyValue = EnchantmentSelectScreen.LevSlider.class.getDeclaredMethod("applyValue");
            applyValue.setAccessible(true);
            applyValue.invoke(slider);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Could not move the enchantment level slider", exception);
        }
    }
}
