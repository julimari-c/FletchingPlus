package com.julimari.fletchingplus;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;

import net.minecraft.util.Prediction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class FletchingMenu extends AbstractContainerMenu {

    // Shared layout coordinates for the client and server.
    public static final int WIDTH = 304;
    public static final int HEIGHT = 222;
    public static final int INVENTORY_X = (WIDTH - 162) / 2 + 1;
    public static final int INVENTORY_Y = 140;

    public static final int ASSEMBLY_X = 55;
    public static final int FLINT_Y = 34;
    public static final int STICK_Y = 59;
    public static final int FEATHER_Y = 84;
    public static final int ASSEMBLY_OUTPUT_Y = 109;

    public static final int TIPPING_Y = 68;
    public static final int ARROWS_X = 108;
    public static final int POTION_X = 158;
    public static final int CHARCOAL_X = 208;
    public static final int TIPPING_OUTPUT_X = 270;

    // Same inventory coordinates on both pages; only recipe slots change.
    public static final int PAGE_FLETCHING = 0;
    public static final int PAGE_ENCHANTMENT = 1;
    public static final int ENCHANT_ARROWS_X = 24;
    public static final int ENCHANT_LAPIS_X = 64;
    public static final int ENCHANT_INPUT_Y = 54;
    public static final int REQUIRED_LEVEL = 30;

    public static final int STATUS_NONE = 0;
    public static final int STATUS_SUCCESS = 1;
    public static final int STATUS_NO_ROOM = 2;
    public static final int STATUS_REQUIREMENTS = 3;
    public static final int STATUS_MISSING_ENCHANTMENT = 4;

    private static final int ARROW_OUTPUT = 6;
    private static final int FIRST_ENCHANT_BUTTON = 2;
    private static final int MAX_ENCHANT_AMOUNT = 64;

    // This order matches the two-column layout, left to right on each row.
    public enum ArrowEnchantment {
        PIERCING("piercing", 2),
        RECLAMATION("reclamation", 2),
        REINFORCED("reinforced", 2),
        AERODYNAMIC("aerodynamic", 3),
        INCENDIARY("incendiary", 2),
        WEALTHY("wealthy", 3),
        WEIGHTED("weighted", 2),
        INFUSED("infused", 3);

        private final String id;
        private final int lapisCost;

        ArrowEnchantment(String id, int lapisCost) {
            this.id = id;
            this.lapisCost = lapisCost;
        }

        public String id() { return id; }
        public int lapisCost() { return lapisCost; }

        public ResourceKey<Enchantment> key() {
            return ResourceKey.create(Registries.ENCHANTMENT, Fletching.id(id));
        }

        public String translationKey() {
            return "enchantment.fletching." + id;
        }

        public String descriptionKey() {
            return "gui.fletching.enchant.description." + id;
        }
    }

    public static final int REGULAR_POTION_LIMIT = 6;
    public static final int SPLASH_POTION_LIMIT = 10;
    public static final int LINGERING_POTION_LIMIT = 15;
    public static final int MUNDANE_POTION_LIMIT = 64;
    public static final int STATUS_SUCCESS_XP_SPENT = 5;

    // Menu slot indices, not indices inside each SimpleContainer.
    private static final int INPUT_START = 0;
    private static final int CRAFT_INPUT_END = 6;
    private static final int ENCHANT_INPUT_START = 6;
    private static final int INPUT_END = 8;
    private static final int ASSEMBLY_OUTPUT = 8;
    private static final int TIPPING_OUTPUT = 9;
    private static final int INVENTORY_START = 10;
    private static final int INVENTORY_END = 37;
    private static final int HOTBAR_START = 37;
    private static final int HOTBAR_END = 46;

    private final DataSlot page = DataSlot.standalone();
    private final DataSlot enchantStatus = DataSlot.standalone();

    private final SimpleContainer assemblyInputs = createInputs();
    private final SimpleContainer tippingInputs = createInputs();

    private final SimpleContainer enchantInputs = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            FletchingMenu.this.slotsChanged(this);
        }
    };

    private final ResultContainer assemblyOutput = new ResultContainer();
    private final ResultContainer tippingOutput = new ResultContainer();

    private final ContainerLevelAccess access;

    private SimpleContainer createInputs() {
        return new SimpleContainer(3) {
            @Override
            public void setChanged() {
                super.setChanged();
                FletchingMenu.this.slotsChanged(this);
            }
        };
    }

    // Client constructor.
    public FletchingMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    // Server constructor.
    public FletchingMenu(int containerId, Inventory inventory,
                         ContainerLevelAccess access) {
        super(Fletching.FLETCHING_MENU, containerId);
        this.access = access;

        addDataSlot(page);
        addDataSlot(enchantStatus);

        // Each page has a contiguous input range. Shift-click searches
        // only the currently visible page, never an output slot.
        addInput(assemblyInputs, 0, ASSEMBLY_X, FLINT_Y,
                stack -> stack.is(Items.FLINT));
        addInput(assemblyInputs, 1, ASSEMBLY_X, STICK_Y,
                stack -> stack.is(Items.STICK));
        addInput(assemblyInputs, 2, ASSEMBLY_X, FEATHER_Y,
                stack -> stack.is(Items.FEATHER));

        addInput(tippingInputs, 0, ARROWS_X, TIPPING_Y,
                stack -> stack.is(Items.ARROW) || stack.is(Items.TIPPED_ARROW));
        addInput(tippingInputs, 1, POTION_X, TIPPING_Y,
                stack -> getPotionLimit(stack) > 0);
        addInput(tippingInputs, 2, CHARCOAL_X, TIPPING_Y,
                stack -> stack.is(Items.CHARCOAL));

        addInput(enchantInputs, 0, ENCHANT_ARROWS_X, ENCHANT_INPUT_Y,
                FletchingMenu::isUnenchantedArrow);
        addInput(enchantInputs, 1, ENCHANT_LAPIS_X, ENCHANT_INPUT_Y,
                stack -> stack.is(Items.LAPIS_LAZULI));

        addOutput(assemblyOutput, ASSEMBLY_X, ASSEMBLY_OUTPUT_Y, true);
        addOutput(tippingOutput, TIPPING_OUTPUT_X, TIPPING_Y, false);

        addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
    }

    private void addInput(SimpleContainer container, int index, int x, int y,
                          Predicate<ItemStack> accepts) {
        addSlot(new Slot(container, index, x, y, Slot.Section.INPUT) {
            @Override
            public boolean isActive() {
                return container == enchantInputs
                        ? getPage() == PAGE_ENCHANTMENT
                        : getPage() == PAGE_FLETCHING;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isActive() && accepts.test(stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return isActive() && super.mayPickup(player);
            }
        });
    }

    private void addOutput(ResultContainer container, int x, int y,
                           boolean assembly) {
        addSlot(new Slot(container, 0, x, y, Slot.Section.RESULT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean isActive() {
                return getPage() == PAGE_FLETCHING;
            }

            @Override
            public boolean mayPickup(Player player) {
                return isActive() && super.mayPickup(player);
            }

            @Override
            public boolean isFake() {
                return true;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                if (assembly) {
                    consumeAssemblyIngredients();
                } else {
                    consumeTippingIngredients(player);
                }
            }
        });
    }

    private ItemStack calculateAssemblyResult() {
        if (assemblyInputs.getItem(0).is(Items.FLINT)
                && assemblyInputs.getItem(1).is(Items.STICK)
                && assemblyInputs.getItem(2).is(Items.FEATHER)) {
            return new ItemStack(Items.ARROW, ARROW_OUTPUT);
        }
        return ItemStack.EMPTY;
    }

    // Preserve the enchantment explicitly across regular/tipped conversions.
    private ItemStack convertArrow(ItemStack source, Item target, int count) {
        ItemStack result = source.transmuteCopy(target, count);
        var enchantments = source.get(DataComponents.ENCHANTMENTS);
        if (enchantments != null) {
            result.set(DataComponents.ENCHANTMENTS, enchantments);
        }
        return result;
    }

    private boolean isInfused(ItemStack arrows) {
        var enchantments = arrows.get(DataComponents.ENCHANTMENTS);
        return enchantments != null && enchantments.keySet().stream()
                .anyMatch(enchantment -> enchantment.is(ArrowEnchantment.INFUSED.key()));
    }

    // Only a potion payload with exactly one actual effect is eligible
    // for the additional infusion. This prevents duplicate and third effects.
    private MobEffectInstance getOnlyEffect(PotionContents contents) {
        if (contents == null) {
            return null;
        }

        MobEffectInstance only = null;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            if (only != null) {
                return null;
            }
            only = effect;
        }
        return only;
    }

    private ItemStack calculateTippingResult() {
        ItemStack arrows = tippingInputs.getItem(0);
        ItemStack potion = tippingInputs.getItem(1);

        int limit = getPotionLimit(potion);
        if (arrows.isEmpty() || limit == 0) {
            return ItemStack.EMPTY;
        }

        PotionContents contents = potion.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return ItemStack.EMPTY;
        }

        // Mundane removes every potion effect and the saved primary potion.
        // Keep the arrow's enchantment, without requiring charcoal.
        if (contents.is(Potions.MUNDANE)) {
            if (!arrows.is(Items.TIPPED_ARROW)) {
                return ItemStack.EMPTY;
            }

            int count = Math.min(arrows.getCount(), MUNDANE_POTION_LIMIT);
            ItemStack result = convertArrow(arrows, Items.ARROW, count);
            result.remove(DataComponents.POTION_CONTENTS);
            result.remove(Fletching.PRIMARY_POTION);
            return result;
        }

        // Both initial tipping and additional infusion consume one charcoal.
        if (!tippingInputs.getItem(2).is(Items.CHARCOAL)) {
            return ItemStack.EMPTY;
        }

        // Preserve the existing effectless-potion behavior for the first tip.
        if (contents.potion().isEmpty() && !contents.hasEffects()) {
            return ItemStack.EMPTY;
        }

        int count = Math.min(arrows.getCount(), limit);

        // First application works for ordinary and enchanted regular arrows.
        if (arrows.is(Items.ARROW)) {
            ItemStack result = convertArrow(arrows, Items.TIPPED_ARROW, count);
            result.remove(Fletching.PRIMARY_POTION);
            result.set(DataComponents.POTION_CONTENTS, contents);
            return result;
        }

        // Only Infused can add another effect to an already tipped arrow.
        // The saved primary component also prevents applying a third effect.
        if (!arrows.is(Items.TIPPED_ARROW) || !isInfused(arrows)
                || arrows.get(Fletching.PRIMARY_POTION) != null) {
            return ItemStack.EMPTY;
        }

        PotionContents original = arrows.get(DataComponents.POTION_CONTENTS);
        MobEffectInstance first = getOnlyEffect(original);
        MobEffectInstance second = getOnlyEffect(contents);

        // Reject empty/multi-effect payloads and different strengths or
        // durations of the same effect. Both effect types must be distinct.
        if (first == null || second == null
                || first.getEffect().equals(second.getEffect())) {
            return ItemStack.EMPTY;
        }

        // No item conversion is needed here: it is already a tipped arrow.
        // Copy the full stack components (including Infused) and original data.
        ItemStack result = arrows.copyWithCount(count);
        result.set(Fletching.PRIMARY_POTION, original);
        result.set(DataComponents.POTION_CONTENTS,
                original.withEffectAdded(new MobEffectInstance(second)));
        return result;
    }

    private static int getPotionLimit(ItemStack potion) {
        if (potion.is(Items.POTION)) {
            return REGULAR_POTION_LIMIT;
        }
        if (potion.is(Items.SPLASH_POTION)) {
            return SPLASH_POTION_LIMIT;
        }
        if (potion.is(Items.LINGERING_POTION)) {
            return LINGERING_POTION_LIMIT;
        }
        return 0;
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);

        // Recalculate only the affected recipe, on the server.
        if (container == assemblyInputs) {
            access.execute((level, pos) ->
                    assemblyOutput.setItem(0, calculateAssemblyResult()));
        } else if (container == tippingInputs) {
            access.execute((level, pos) ->
                    tippingOutput.setItem(0, calculateTippingResult()));
        } else if (container == enchantInputs) {
            access.execute((level, pos) -> enchantStatus.set(STATUS_NONE));
        }
    }

    private void consumeAssemblyIngredients() {
        access.execute((level, pos) -> {
            if (calculateAssemblyResult().isEmpty()) {
                return;
            }

            assemblyInputs.removeItem(0, 1);
            assemblyInputs.removeItem(1, 1);
            assemblyInputs.removeItem(2, 1);

            assemblyOutput.setItem(0, calculateAssemblyResult());
        });
    }

    private void consumeTippingIngredients(Player player) {
        access.execute((level, pos) -> {
            ItemStack result = calculateTippingResult();

            if (result.isEmpty()) {
                return;
            }

            ItemStack potion = tippingInputs.getItem(1);

            PotionContents contents =
                    potion.get(DataComponents.POTION_CONTENTS);

            boolean mundane = contents != null
                    && contents.is(Potions.MUNDANE);

            boolean returnBottle = potion.is(Items.POTION);

            // Consume the ingredients.
            tippingInputs.removeItem(0, result.getCount());
            tippingInputs.removeItem(1, 1);

            if (!mundane) {
                tippingInputs.removeItem(2, 1);
            }

            // Return one glass bottle for each regular potion consumed.
            if (returnBottle) {
                player.getInventory().placeItemBackInInventory(
                        new ItemStack(Items.GLASS_BOTTLE),
                        Prediction.SERVER_ONLY
                );
            }

            tippingOutput.setItem(0, calculateTippingResult());
        });
    }

    public int getPage() {
        return page.get();
    }

    public int getEnchantStatus() {
        return enchantStatus.get();
    }

    private static boolean isUnenchantedArrow(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.is(Items.ARROW) || stack.is(Items.TIPPED_ARROW))
                && !stack.isEnchanted();
    }

    public int getMaxEnchantable(ArrowEnchantment enchantment) {
        ItemStack arrows = enchantInputs.getItem(0);
        ItemStack lapis = enchantInputs.getItem(1);
        if (!isUnenchantedArrow(arrows) || !lapis.is(Items.LAPIS_LAZULI)) {
            return 0;
        }

        return Math.min(MAX_ENCHANT_AMOUNT,
                Math.min(arrows.getCount(), lapis.getCount() / enchantment.lapisCost()));
    }

    // Encode the choice and quantity together.
    public static int enchantButtonId(ArrowEnchantment enchantment, int amount) {
        if (amount < 1 || amount > MAX_ENCHANT_AMOUNT) {
            throw new IllegalArgumentException("Invalid enchantment amount");
        }
        return FIRST_ENCHANT_BUTTON
                + enchantment.ordinal() * MAX_ENCHANT_AMOUNT + amount - 1;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!(player instanceof ServerPlayer) || !stillValid(player)
                || player.isSpectator()) {
            return false;
        }

        if (buttonId == PAGE_FLETCHING || buttonId == PAGE_ENCHANTMENT) {
            access.execute((level, pos) -> {
                page.set(buttonId);
                enchantStatus.set(STATUS_NONE);
                broadcastChanges();
            });
            return true;
        }

        int encoded = buttonId - FIRST_ENCHANT_BUTTON;
        ArrowEnchantment[] choices = ArrowEnchantment.values();
        if (getPage() != PAGE_ENCHANTMENT || buttonId < FIRST_ENCHANT_BUTTON
                || encoded >= choices.length * MAX_ENCHANT_AMOUNT) {
            return false;
        }

        ArrowEnchantment choice = choices[encoded / MAX_ENCHANT_AMOUNT];
        int amount = encoded % MAX_ENCHANT_AMOUNT + 1;

        access.execute((level, pos) -> {
            if (player.experienceLevel < REQUIRED_LEVEL
                    || amount > getMaxEnchantable(choice)) {
                enchantStatus.set(STATUS_REQUIREMENTS);
                broadcastChanges();
                return;
            }

            var enchantment = level.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .get(choice.key()).orElse(null);
            if (enchantment == null) {
                enchantStatus.set(STATUS_MISSING_ENCHANTMENT);
                broadcastChanges();
                return;
            }

            // Copy the original stack, preserving its potion and other components.
            ItemStack result = enchantInputs.getItem(0).copyWithCount(amount);
            result.enchant(enchantment, 1);

            // Plan every inventory placement before consuming anything.
            List<InventoryPlacement> placements = planInventoryInsertion(result);
            if (placements.isEmpty()) {
                enchantStatus.set(STATUS_NO_ROOM);
                broadcastChanges();
                return;
            }

            enchantInputs.removeItem(0, amount);
            enchantInputs.removeItem(1, amount * choice.lapisCost());

            for (InventoryPlacement placement : placements) {
                placement.slot().setByPlayer(placement.stack());
            }

            // Each successful transaction has a 25% chance
            // of consuming one experience level.
            boolean lostLevel = level.getRandom().nextInt(4) == 0;

            if (lostLevel) {
                player.giveExperienceLevels(-1);
            }

            enchantStatus.set(lostLevel
                    ? STATUS_SUCCESS_XP_SPENT
                    : STATUS_SUCCESS);

            broadcastChanges();
        });
        return true;
    }

    private record InventoryPlacement(Slot slot, ItemStack stack) {}

    // First merge identical stacks, then use empty inventory slots. No changes
    // occur unless the entire result can be placed.
    private List<InventoryPlacement> planInventoryInsertion(ItemStack stack) {
        List<InventoryPlacement> placements = new ArrayList<>();
        int remaining = stack.getCount();

        for (int pass = 0; pass < 2; pass++) {
            for (int i = INVENTORY_START; i < HOTBAR_END && remaining > 0; i++) {
                Slot target = slots.get(i);
                ItemStack existing = target.getItem();
                if (!target.mayPlace(stack)) {
                    continue;
                }

                boolean empty = existing.isEmpty();
                if (pass == 0 && (empty
                        || !ItemStack.isSameItemSameComponents(existing, stack))) {
                    continue;
                }
                if (pass == 1 && !empty) {
                    continue;
                }

                int capacity = target.getMaxStackSize(stack)
                        - (empty ? 0 : existing.getCount());
                int moved = Math.min(remaining, Math.max(0, capacity));
                if (moved == 0) {
                    continue;
                }

                placements.add(new InventoryPlacement(target,
                        stack.copyWithCount((empty ? 0 : existing.getCount()) + moved)));
                remaining -= moved;
            }
        }

        return remaining == 0 ? placements : List.of();
    }

    // A hidden slot isn't a valid destination even for a modified client.
    @Override
    public void clicked(int slotIndex, int buttonNum, ContainerInput input,
                        Player player) {
        if (slotIndex >= 0 && slotIndex < slots.size()
                && !slots.get(slotIndex).isActive()) {
            return;
        }
        super.clicked(slotIndex, buttonNum, input, player);
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return slot.isActive() && super.canDragTo(slot);
    }

    private boolean canFitInInventory(ItemStack stack) {
        int remaining = stack.getCount();

        for (int i = INVENTORY_START; i < HOTBAR_END; i++) {
            Slot target = slots.get(i);
            ItemStack existing = target.getItem();

            if (!target.mayPlace(stack)) {
                continue;
            }

            int maximum = target.getMaxStackSize(stack);

            if (existing.isEmpty()) {
                remaining -= maximum;
            } else if (ItemStack.isSameItemSameComponents(existing, stack)) {
                remaining -= Math.max(0, maximum - existing.getCount());
            }

            if (remaining <= 0) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return target.isActive()
                && target.container != assemblyOutput
                && target.container != tippingOutput
                && super.canTakeItemForPickAll(carried, target);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, Blocks.FLETCHING_TABLE);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }

        Slot slot = slots.get(index);
        if (!slot.isActive() || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index == ASSEMBLY_OUTPUT || index == TIPPING_OUTPUT) {
            ItemStack expected = index == ASSEMBLY_OUTPUT
                    ? calculateAssemblyResult()
                    : calculateTippingResult();

            // Reject stale results and require room for a whole batch.
            if (expected.isEmpty()
                    || expected.getCount() != stack.getCount()
                    || !ItemStack.isSameItemSameComponents(expected, stack)
                    || !canFitInInventory(stack)) {
                return ItemStack.EMPTY;
            }

            if (!moveItemStackTo(stack, INVENTORY_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < INPUT_END) {
            // Ingredient slot -> player inventory.
            if (!moveItemStackTo(stack, INVENTORY_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            // Inventory -> an appropriate ingredient slot on the current page.
            int start = getPage() == PAGE_ENCHANTMENT ? ENCHANT_INPUT_START : INPUT_START;
            int end = getPage() == PAGE_ENCHANTMENT ? INPUT_END : CRAFT_INPUT_END;
            if (!moveItemStackTo(stack, start, end, false)) {
                // If no ingredient accepts it, swap inventory/hotbar.
                if (index < HOTBAR_START) {
                    if (!moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!moveItemStackTo(
                        stack, INVENTORY_START, INVENTORY_END, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        slot.onTake(player, original);
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> {
            clearContainer(player, assemblyInputs);
            clearContainer(player, tippingInputs);
            clearContainer(player, enchantInputs);
        });
    }
}
