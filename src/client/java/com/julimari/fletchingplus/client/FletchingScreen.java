package com.julimari.fletchingplus.client;

import com.julimari.fletchingplus.FletchingMenu;
import com.julimari.fletchingplus.FletchingMenu.ArrowEnchantment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import net.minecraft.ChatFormatting;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FletchingScreen extends AbstractContainerScreen<FletchingMenu> {

    private static final int TEXT = 0xFFC6C6C6;
    private static final int CHOICE_X = 104;
    private static final int CHOICE_Y = 21;
    private static final int CHOICE_W = 94;
    private static final int CHOICE_H = 20;
    private static final int CHOICE_COLUMN_STEP = 99;
    private static final int CHOICE_ROW_STEP = 22;
    private static final int NAV_X = 272;
    private static final int NAV_Y = 195;
    private static final int NAV_SIZE = 24;

    private ArrowEnchantment selection = ArrowEnchantment.PIERCING;
    private final List<ChoiceButton> choiceButtons = new ArrayList<>();
    private EditBox quantityBox;
    private Button enchantButton;
    private PageButton pageButton;
    private boolean normalizingQuantity;

    private final ItemStack bookIcon = new ItemStack(Items.ENCHANTED_BOOK);
    private final ItemStack arrowIcon = new ItemStack(Items.ARROW);

    // Each icon is loaded once per screen.
    private final Map<String, List<PixelRun>> emblems = new HashMap<>();
    private record PixelRun(int x, int y, int width, int color) {}

    // These illustrative stacks are drawn, not put into real slots.
    private final ItemStack regularIcon =
            PotionContents.createItemStack(Items.POTION, Potions.WATER);
    private final ItemStack splashIcon =
            PotionContents.createItemStack(Items.SPLASH_POTION, Potions.WATER);
    private final ItemStack lingeringIcon =
            PotionContents.createItemStack(Items.LINGERING_POTION, Potions.WATER);

    private int lastSlotPage = -1;

    public FletchingScreen(FletchingMenu menu, Inventory inventory,
                           Component title) {
        super(menu, inventory, title, FletchingMenu.WIDTH, FletchingMenu.HEIGHT);
        this.inventoryLabelX = FletchingMenu.INVENTORY_X;
        this.inventoryLabelY = FletchingMenu.INVENTORY_Y - 12;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        int x = leftPos;
        int y = topPos;

        drawPanel(graphics, x, y);

        // Recessed inventory and recipe slots use the actual menu coordinates.
        for (Slot slot : menu.slots) {
            if (slot.isActive()) {
                drawSlot(graphics, x + slot.x, y + slot.y);
            }
        }

        if (isEnchantPage()) {
            drawEnchantmentPage(graphics, x, y, mouseX, mouseY);
            return;
        }

        // Section headings and dividing line.
        drawSectionTitle(graphics, Component.translatable("gui.fletching.assembly"),
                x + 8, y + 21, 65, mouseX, mouseY);
        drawSectionTitle(graphics, Component.translatable("gui.fletching.tipping"),
                x + 104, y + 21, 150, mouseX, mouseY);

        graphics.fill(x + 92, y + 20, x + 93, y + 128, 0xFF999999);
        graphics.fill(x + 93, y + 20, x + 94, y + 128, 0xFFE5E5E5);

        // Assembly: the four emblems sit to the left of the four slots.
        drawEmblem(graphics, "flint", Items.FLINT, x + 26,
                y + FletchingMenu.FLINT_Y);
        drawEmblem(graphics, "stick", Items.STICK, x + 26,
                y + FletchingMenu.STICK_Y);
        drawEmblem(graphics, "feather", Items.FEATHER, x + 26,
                y + FletchingMenu.FEATHER_Y);
        drawEmblem(graphics, "arrow", Items.ARROW, x + 26,
                y + FletchingMenu.ASSEMBLY_OUTPUT_Y);

        drawPlus(graphics, x + FletchingMenu.ASSEMBLY_X + 8, y + 54);
        drawPlus(graphics, x + FletchingMenu.ASSEMBLY_X + 8, y + 79);
        drawDownArrow(graphics, x + FletchingMenu.ASSEMBLY_X + 8, y + 104);

        // Potion capacity legend: these are capacities, not quantity ranges.
        graphics.outline(x + 101, y + 33, 194, 25, 0xFF949494);
        drawCapacity(graphics, regularIcon, FletchingMenu.REGULAR_POTION_LIMIT,
                x + 105, y + 37);
        drawCapacity(graphics, splashIcon, FletchingMenu.SPLASH_POTION_LIMIT,
                x + 166, y + 37);
        drawCapacity(graphics, lingeringIcon, FletchingMenu.LINGERING_POTION_LIMIT,
                x + 231, y + 37);

        // Tipping: arrows + potion + charcoal -> tipped arrows.
        drawPlus(graphics, x + 140, y + 76);
        drawPlus(graphics, x + 190, y + 76);
        drawRightArrow(graphics, x + 244, y + 76);

        // Emblems underneath the slots.
        drawEmblem(graphics, "arrow", Items.ARROW, x + FletchingMenu.ARROWS_X, y + 87);
        drawEmblem(graphics, "potion", Items.POTION, x + FletchingMenu.POTION_X, y + 87);
        drawEmblem(graphics, "charcoal", Items.CHARCOAL, x + FletchingMenu.CHARCOAL_X, y + 87);
        drawEmblem(graphics, "tipped_arrow_base", Items.TIPPED_ARROW,
                x + FletchingMenu.TIPPING_OUTPUT_X, y + 87);

        // Mundane cleansing diagram: no extra inventory slots.
        drawEmblem(graphics, "tipped_arrow_base",
                Items.TIPPED_ARROW, x + 108, y + 111);
        drawPlus(graphics, x + 140, y + 119);
        drawEmblem(graphics, "mundane_potion",
                Items.POTION, x + 158, y + 111);
        graphics.text(font, Component.translatable("gui.fletching.mundane"),
                x + 180, y + 116, TEXT, false);
        drawInfo(graphics, x + 226, y + 115, 7, mouseX, mouseY);
        drawRightArrow(graphics, x + 244, y + 119);
        drawEmblem(graphics, "arrow", Items.ARROW, x + 270, y + 111);
    }

    private boolean isEnchantPage() {
        return menu.getPage() == FletchingMenu.PAGE_ENCHANTMENT;
    }

    @Override
    protected void init() {
        String previousQuantity = quantityBox == null ? "1" : quantityBox.getValue();
        super.init();
        lastSlotPage = menu.getPage();
        choiceButtons.clear();

        quantityBox = new EditBox(font, leftPos + 53, topPos + 84,
                37, 17, Component.translatable("gui.fletching.enchant.quantity"));
        quantityBox.setMaxLength(3);
        quantityBox.setValue(previousQuantity);
        quantityBox.setResponder(this::normalizeQuantity);
        addRenderableWidget(quantityBox);

        enchantButton = Button.builder(Component.translatable("gui.fletching.enchant.button"),
                        button -> requestEnchant())
                .bounds(leftPos + 8, topPos + 104, 86, 20).build();
        addRenderableWidget(enchantButton);

        ArrowEnchantment[] choices = ArrowEnchantment.values();
        for (int i = 0; i < choices.length; i++) {
            ChoiceButton choice = new ChoiceButton(choices[i],
                    leftPos + CHOICE_X + i % 2 * CHOICE_COLUMN_STEP,
                    topPos + CHOICE_Y + i / 2 * CHOICE_ROW_STEP);
            choiceButtons.add(choice);
            addRenderableWidget(choice);
        }

        pageButton = new PageButton(leftPos + NAV_X, topPos + NAV_Y);
        addRenderableWidget(pageButton);
        syncWidgets();
    }

    private int experienceLevel() {
        return minecraft.player == null ? 0 : minecraft.player.experienceLevel;
    }

    private int enteredQuantity() {
        if (quantityBox == null || quantityBox.getValue().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(quantityBox.getValue());
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private void normalizeQuantity(String value) {
        if (normalizingQuantity || quantityBox == null) {
            return;
        }

        int max = menu.getMaxEnchantable(selection);
        String clean = value.replaceAll("[^0-9]", "");
        String adjusted;
        if (max == 0) {
            adjusted = "0";
        } else if (clean.isEmpty()) {
            adjusted = "";
        } else {
            int requested = Integer.parseInt(clean);
            adjusted = Integer.toString(Math.min(max, Math.max(1, requested)));
        }

        if (!adjusted.equals(value)) {
            normalizingQuantity = true;
            try {
                quantityBox.setValue(adjusted);
            } finally {
                normalizingQuantity = false;
            }
        }
    }

    private void selectEnchantment(ArrowEnchantment choice) {
        selection = choice;
        normalizeQuantity(quantityBox.getValue());
        syncWidgets();
    }

    private void syncWidgets() {
        if (quantityBox == null || enchantButton == null || pageButton == null) {
            return;
        }

        int currentPage = menu.getPage();

        if (currentPage != lastSlotPage) {
            updateSlotWidgets();
            lastSlotPage = currentPage;
        }

        boolean enchanting = isEnchantPage();
        int max = menu.getMaxEnchantable(selection);
        boolean levelMet = experienceLevel() >= FletchingMenu.REQUIRED_LEVEL;

        quantityBox.setVisible(enchanting);
        quantityBox.active = enchanting && max > 0;
        quantityBox.setEditable(enchanting && max > 0);
        if ((!enchanting || max == 0) && quantityBox.isFocused()) {
            setFocused(null);
            quantityBox.setFocused(false);
        }
        if (enchanting) {
            normalizeQuantity(quantityBox.getValue());
        }

        enchantButton.setVisible(enchanting);
        enchantButton.active = enchanting && levelMet
                && enteredQuantity() > 0 && enteredQuantity() <= max;

        for (ChoiceButton choice : choiceButtons) {
            choice.setVisible(enchanting);
            choice.active = enchanting && levelMet
                    && menu.getMaxEnchantable(choice.choice) > 0;
        }

        pageButton.setMessage(Component.translatable(enchanting
                ? "gui.fletching.page.fletching" : "gui.fletching.page.enchantment"));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        syncWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // Typing numbers in the edit box must not trigger hotbar swaps.
        if (isEnchantPage() && quantityBox != null && quantityBox.isFocused()
                && !event.isEscape() && !event.isCycleFocus()) {
            quantityBox.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }

    private void requestEnchant() {
        if (!isEnchantPage() || experienceLevel() < FletchingMenu.REQUIRED_LEVEL) {
            return;
        }
        int amount = enteredQuantity();
        if (amount < 1 || amount > menu.getMaxEnchantable(selection)) {
            return;
        }
        requestButton(FletchingMenu.enchantButtonId(selection, amount));
    }

    private void togglePage() {
        requestButton(isEnchantPage()
                ? FletchingMenu.PAGE_FLETCHING : FletchingMenu.PAGE_ENCHANTMENT);
    }

    private void requestButton(int buttonId) {
        if (minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
        }
    }

    private int enchantInfoX() {
        return leftPos + titleLabelX + font.width(
                Component.translatable("gui.fletching.enchantment")
                        .withStyle(ChatFormatting.BOLD)) + 5;
    }

    private void drawEnchantmentPage(GuiGraphicsExtractor g, int x, int y,
                                     int mouseX, int mouseY) {
        drawInfo(g, enchantInfoX(), y + titleLabelY - 1, 9, mouseX, mouseY);

        // An original pixel-style open book.
        drawOpenBook(g, x + 25, y + 23);
        g.text(font, Component.translatable("gui.fletching.enchant.arrows"),
                x + 19, y + 73, TEXT, false);
        g.text(font, Component.translatable("gui.fletching.enchant.lapis"),
                x + 63, y + 73, TEXT, false);
        g.text(font, Component.translatable("gui.fletching.enchant.quantity"),
                x + 8, y + 88, TEXT, false);

        int max = menu.getMaxEnchantable(selection);
        int cost = enteredQuantity() * selection.lapisCost();
        int level = experienceLevel();
        g.text(font, Component.translatable("gui.fletching.enchant.maximum", max),
                x + 104, y + 112, TEXT, false);
        g.text(font, Component.translatable("gui.fletching.enchant.total_cost", cost),
                x + 159, y + 112, 0xFF9AB7F6, false);
        g.text(font, Component.translatable("gui.fletching.enchant.level",
                        level, FletchingMenu.REQUIRED_LEVEL),
                x + 237, y + 112,
                level >= FletchingMenu.REQUIRED_LEVEL ? 0xFF9ACA70 : 0xFFE58A8A,
                false);

        String statusKey = switch (menu.getEnchantStatus()) {
            case FletchingMenu.STATUS_SUCCESS ->
                    "gui.fletching.enchant.status.success";

            case FletchingMenu.STATUS_SUCCESS_XP_SPENT ->
                    "gui.fletching.enchant.status.success_xp";

            case FletchingMenu.STATUS_NO_ROOM ->
                    "gui.fletching.enchant.status.no_room";

            case FletchingMenu.STATUS_REQUIREMENTS ->
                    "gui.fletching.enchant.status.requirements";

            case FletchingMenu.STATUS_MISSING_ENCHANTMENT ->
                    "gui.fletching.enchant.status.missing";

            default -> null;
        };

        if (statusKey != null) {
            boolean success =
                    menu.getEnchantStatus() == FletchingMenu.STATUS_SUCCESS
                            || menu.getEnchantStatus() == FletchingMenu.STATUS_SUCCESS_XP_SPENT;

            g.text(font, Component.translatable(statusKey),
                    x + 131, y + 123,
                    success ? 0xFF9ACA70 : 0xFFE58A8A,
                    false);
        }
    }

    private void drawOpenBook(GuiGraphicsExtractor g, int x, int y) {
        // Cover, angled page edges, paper, spine and writing marks.
        g.fill(x, y + 4, x + 50, y + 24, 0xFF2C222E);
        g.fill(x + 1, y + 3, x + 49, y + 22, 0xFF785B77);
        g.fill(x + 3, y + 1, x + 23, y + 19, 0xFFD5C49D);
        g.fill(x + 27, y + 1, x + 47, y + 19, 0xFFE7D8B6);
        g.fill(x + 23, y + 4, x + 27, y + 22, 0xFFA99478);
        g.fill(x + 7, y, x + 21, y + 3, 0xFFD5C49D);
        g.fill(x + 29, y, x + 43, y + 3, 0xFFE7D8B6);
        g.fill(x + 3, y + 19, x + 23, y + 21, 0xFFAD987A);
        g.fill(x + 27, y + 19, x + 47, y + 21, 0xFFAB9678);
        for (int i = 0; i < 3; i++) {
            g.fill(x + 6, y + 6 + i * 4, x + 20, y + 7 + i * 4, 0xFF9B876B);
            g.fill(x + 30, y + 6 + i * 4, x + 44, y + 7 + i * 4, 0xFFA59072);
        }
        g.fill(x + 25, y + 14, x + 27, y + 25, 0xFF9C526F);
    }

    private final class ChoiceButton extends Button {
        private final ArrowEnchantment choice;

        ChoiceButton(ArrowEnchantment choice, int x, int y) {
            super(x, y, CHOICE_W, CHOICE_H,
                    Component.translatable(choice.translationKey()),
                    button -> FletchingScreen.this.selectEnchantment(choice),
                    DEFAULT_NARRATION);
            this.choice = choice;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g) {
            int x = getX();
            int y = getY();
            boolean selected = choice == selection;
            boolean highlight = active && (isHovered() || isFocused());

            int fill = !active ? 0xFF4B4B4B
                    : selected ? 0xFF51425E : 0xFF39313F;
            if (highlight) {
                fill = selected ? 0xFF665375 : 0xFF51465C;
            }

            int rim = !active ? 0xFF696969
                    : selected ? 0xFFC8AD73 : highlight ? 0xFFA58CB7 : 0xFF75617F;

            g.fill(x, y, x + CHOICE_W, y + CHOICE_H, fill);
            g.outline(x, y, CHOICE_W, CHOICE_H, rim);
            g.fill(x + 1, y + 1, x + CHOICE_W - 1, y + 2,
                    !active ? 0xFF626262 : 0xFF887293);
            g.fill(x + 1, y + CHOICE_H - 2, x + CHOICE_W - 1,
                    y + CHOICE_H - 1, 0xFF25222B);

            int nameColor = !active ? 0xFF9B9B9B : 0xFFF0DFB3;
            g.text(font, Component.translatable(choice.translationKey()),
                    x + 4, y + 6, nameColor, false);

            // Lapis dot and per-arrow cost.
            int lapisColor = active ? 0xFF91ADF4 : 0xFF888888;
            g.fill(x + 75, y + 8, x + 78, y + 11, lapisColor);
            g.fill(x + 76, y + 7, x + 77, y + 12, lapisColor);
            g.text(font, Integer.toString(choice.lapisCost()), x + 83, y + 6,
                    lapisColor, false);
        }
    }

    private final class PageButton extends Button {
        PageButton(int x, int y) {
            super(x, y, NAV_SIZE, NAV_SIZE,
                    Component.translatable("gui.fletching.page.enchantment"),
                    button -> FletchingScreen.this.togglePage(), DEFAULT_NARRATION);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g) {
            int x = getX();
            int y = getY();
            g.fill(x, y, x + NAV_SIZE, y + NAV_SIZE,
                    (isHovered() || isFocused()) ? 0xFF68616C : 0xFF515151);
            g.outline(x, y, NAV_SIZE, NAV_SIZE,
                    (isHovered() || isFocused()) ? 0xFFD5C4E4 : 0xFF888888);
            g.fill(x + 1, y + NAV_SIZE - 2, x + NAV_SIZE - 1,
                    y + NAV_SIZE - 1, 0xFF252525);
            // The navigation icon deliberately remains full-color.
            g.fakeItem(isEnchantPage() ? arrowIcon : bookIcon, x + 4, y + 4);
        }
    }

    private void drawPanel(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF404040);

        g.outline(x, y, imageWidth, imageHeight, 0xFF181818);

        g.fill(x + 1, y + 1,
                x + imageWidth - 1, y + 3, 0xFF777777);

        g.fill(x + 1, y + 1,
                x + 3, y + imageHeight - 1, 0xFF777777);

        g.fill(x + 1, y + imageHeight - 3,
                x + imageWidth - 1, y + imageHeight - 1, 0xFF202020);

        g.fill(x + imageWidth - 3, y + 1,
                x + imageWidth - 1, y + imageHeight - 1, 0xFF202020);
    }

    private void drawSlot(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x - 1, y - 1,
                x + 17, y + 17, 0xFF777777);

        g.fill(x - 1, y - 1,
                x + 16, y + 16, 0xFF222222);

        g.fill(x, y,
                x + 16, y + 16, 0xFF585858);
    }

    private void drawSectionTitle(GuiGraphicsExtractor g, Component title,
                                  int x, int y, int infoX, int mouseX, int mouseY) {
        g.text(font, title, x, y, TEXT, false);
        drawInfo(g, leftPos + infoX, y - 1, 9, mouseX, mouseY);
    }

    // Pixel-art information circles, with a smaller one for mundane potions.
    private void drawInfo(GuiGraphicsExtractor g, int x, int y, int size,
                          int mouseX, int mouseY) {
        boolean hovered = contains(x, y, size, size, mouseX, mouseY);
        int border = hovered ? 0xFFFFFFFF : 0xFF555555;
        int center = hovered ? 0xFF555555 : 0xFF838383;
        g.fill(x + 2, y, x + size - 2, y + size, border);
        g.fill(x, y + 2, x + size, y + size - 2, border);
        g.fill(x + 1, y + 1, x + size - 1, y + size - 1, border);
        g.fill(x + 2, y + 1, x + size - 2, y + size - 1, center);
        g.fill(x + 1, y + 2, x + size - 1, y + size - 2, center);
        int middle = x + size / 2;
        g.fill(middle, y + 2, middle + 1, y + 3, 0xFFFFFFFF);
        g.fill(middle, y + 4, middle + 1, y + size - 1, 0xFFFFFFFF);
    }

    private void drawCapacity(
            GuiGraphicsExtractor g,
            ItemStack icon,
            int limit,
            int x,
            int y
    ) {
        String textureName = "potion";

        if (icon.is(Items.SPLASH_POTION)) {
            textureName = "splash_potion";
        } else if (icon.is(Items.LINGERING_POTION)) {
            textureName = "lingering_potion";
        }

        drawEmblem(g, textureName, icon.getItem(), x, y);

        g.text(
                font,
                Component.translatable("gui.fletching.capacity", limit),
                x + 17, y + 4, TEXT, false
        );
    }

    private void drawPlus(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x - 3, y, x + 4, y + 1, TEXT);
        g.fill(x, y - 3, x + 1, y + 4, TEXT);
    }

    private void drawRightArrow(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x - 7, y, x + 5, y + 1, TEXT);
        for (int i = 0; i < 5; i++) {
            g.fill(x + i, y - 4 + i, x + i + 1, y - 3 + i, TEXT);
            g.fill(x + i, y + 4 - i, x + i + 1, y + 5 - i, TEXT);
        }
    }

    private void drawDownArrow(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y - 3, x + 1, y + 4, TEXT);
        for (int i = 0; i < 4; i++) {
            g.fill(x - 3 + i, y + i, x - 2 + i, y + 1 + i, TEXT);
            g.fill(x + 3 - i, y + i, x + 4 - i, y + 1 + i, TEXT);
        }
    }

    private void drawEmblem(GuiGraphicsExtractor g, String textureName,
                            Item fallback, int x, int y) {
        List<PixelRun> runs = emblems.computeIfAbsent(textureName, this::loadEmblem);
        if (runs.isEmpty()) {
            // A missing or unusual resource-pack texture must not crash the GUI.
            g.fakeItem(new ItemStack(fallback), x, y);
            return;
        }

        for (PixelRun run : runs) {
            g.fill(x + run.x(), y + run.y(), x + run.x() + run.width(),
                    y + run.y() + 1, run.color());
        }
    }

    // Generate muted item emblems from the installed resources.
    private List<PixelRun> loadEmblem(String name) {
        String textureName = name.equals("mundane_potion")
                ? "potion"
                : name;

        Identifier id = Identifier.fromNamespaceAndPath(
                "minecraft", "textures/item/" + textureName + ".png");

        var resource = minecraft.getResourceManager().getResource(id);

        if (resource.isEmpty()) {
            return List.of();
        }

        try (var stream = resource.get().open()) {
            BufferedImage image = ImageIO.read(stream);

            if (image == null) {
                return List.of();
            }

            // Restore the colored tipped arrow head.
            if (name.equals("tipped_arrow_base")) {
                image = addTintedLayer(
                        image, "tipped_arrow_head", 0x72D04C);
            }

            // Restore the colored potion liquid.
            if (name.equals("potion")
                    || name.equals("splash_potion")
                    || name.equals("lingering_potion")
                    || name.equals("mundane_potion")) {

                int potionColor = new PotionContents(
                        name.equals("mundane_potion")
                                ? Potions.WATER
                                : Potions.HEALING
                ).getColor();

                image = addTintedLayer(
                        image,
                        "potion_overlay",
                        potionColor
                );
            }

            int[] pixels = new int[16 * 16];

            // Emblem appearance settings.
            float saturation = 0.45f;
            float opacity = 0.85f;

            for (int py = 0; py < 16; py++) {
                for (int px = 0; px < 16; px++) {

                    int argb = image.getRGB(
                            px * image.getWidth() / 16,
                            py * image.getHeight() / 16);

                    int alpha = (argb >>> 24) & 255;
                    int red = (argb >>> 16) & 255;
                    int green = (argb >>> 8) & 255;
                    int blue = argb & 255;

                    // Calculate grayscale reference.
                    int gray = (299 * red + 587 * green
                            + 114 * blue) / 1000;

                    // Preserve some of the original color.
                    int fadedRed = (int) (
                            gray + (red - gray) * saturation);

                    int fadedGreen = (int) (
                            gray + (green - gray) * saturation);

                    int fadedBlue = (int) (
                            gray + (blue - gray) * saturation);

                    int fadedAlpha = (int) (alpha * opacity);

                    pixels[py * 16 + px] = fadedAlpha == 0 ? 0
                            : fadedAlpha << 24
                            | fadedRed << 16
                            | fadedGreen << 8
                            | fadedBlue;
                }
            }

            // Merge adjacent equal-color pixels to reduce draw calls.
            List<PixelRun> runs = new ArrayList<>();

            for (int py = 0; py < 16; py++) {
                int px = 0;

                while (px < 16) {
                    int color = pixels[py * 16 + px];
                    int start = px++;

                    while (px < 16
                            && pixels[py * 16 + px] == color) {
                        px++;
                    }

                    if (color != 0) {
                        runs.add(
                                new PixelRun(start, py, px - start, color)
                        );
                    }
                }
            }

            return List.copyOf(runs);

        } catch (IOException exception) {
            return List.of();
        }
    }

    private BufferedImage addTintedLayer(
            BufferedImage base,
            String layerName,
            int tint
    ) throws IOException {

        Identifier id = Identifier.fromNamespaceAndPath(
                "minecraft", "textures/item/" + layerName + ".png");

        var resource = minecraft.getResourceManager().getResource(id);

        if (resource.isEmpty()) {
            return base;
        }

        try (var stream = resource.get().open()) {

            BufferedImage layer = ImageIO.read(stream);

            if (layer == null) {
                return base;
            }

            BufferedImage combined = new BufferedImage(
                    16, 16, BufferedImage.TYPE_INT_ARGB);

            // Draw the tinted layer.
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {

                    int argb = layer.getRGB(
                            x * layer.getWidth() / 16,
                            y * layer.getHeight() / 16);

                    int alpha = (argb >>> 24) & 255;

                    int red = ((argb >>> 16) & 255)
                            * ((tint >>> 16) & 255) / 255;

                    int green = ((argb >>> 8) & 255)
                            * ((tint >>> 8) & 255) / 255;

                    int blue = (argb & 255)
                            * (tint & 255) / 255;

                    combined.setRGB(x, y,
                            alpha << 24
                                    | red << 16
                                    | green << 8
                                    | blue);
                }
            }

            // Draw the original base texture over the tinted layer.
            var canvas = combined.createGraphics();

            try {
                canvas.drawImage(base, 0, 0, 16, 16, null);
            } finally {
                canvas.dispose();
            }

            return combined;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        syncWidgets();
        super.extractRenderState(graphics);

        if (contains(leftPos + NAV_X, topPos + NAV_Y,
                NAV_SIZE, NAV_SIZE, mouseX, mouseY)) {
            showInfo(graphics, isEnchantPage() ? "gui.fletching.page.fletching"
                    : "gui.fletching.page.enchantment", mouseX, mouseY);
            return;
        }

        if (isEnchantPage()) {
            if (contains(enchantInfoX(), topPos + titleLabelY - 1, 9, 9,
                    mouseX, mouseY)) {
                showInfo(graphics, "gui.fletching.info.enchantment", mouseX, mouseY);
                return;
            }
            // Hover descriptions are shown even on disabled enchantment choices.
            for (ChoiceButton choice : choiceButtons) {
                if (contains(choice.getX(), choice.getY(), CHOICE_W, CHOICE_H,
                        mouseX, mouseY)) {
                    showEnchantInfo(graphics, choice.choice, mouseX, mouseY);
                    return;
                }
            }
            return;
        }

        // An information tooltip is queued after the normal GUI is drawn.
        if (contains(leftPos + 65, topPos + 20, 9, 9, mouseX, mouseY)) {
            showInfo(graphics, "gui.fletching.info.assembly", mouseX, mouseY);
        } else if (contains(leftPos + 150, topPos + 20, 9, 9, mouseX, mouseY)) {
            showInfo(graphics, "gui.fletching.info.tipping", mouseX, mouseY);
        } else if (contains(leftPos + 224, topPos + 113, 11, 11, mouseX, mouseY)) {
            // The visible circle is tiny; the hover target is slightly larger.
            showInfo(graphics, "gui.fletching.info.mundane", mouseX, mouseY);
        }
    }

    private void showEnchantInfo(GuiGraphicsExtractor graphics, ArrowEnchantment choice,
                                 int mouseX, int mouseY) {
        int wrap = Math.min(210, Math.max(80, width - 24));
        var lines = new ArrayList<>(font.split(
                Component.translatable(choice.translationKey())
                        .withStyle(ChatFormatting.GOLD), wrap));
        lines.addAll(font.split(Component.translatable(choice.descriptionKey()), wrap));
        lines.addAll(font.split(Component.translatable("gui.fletching.enchant.per_arrow",
                choice.lapisCost()).withStyle(ChatFormatting.GRAY), wrap));
        graphics.setTooltipForNextFrame(font, lines, mouseX, mouseY);
    }

    private void showInfo(GuiGraphicsExtractor graphics, String key,
                          int mouseX, int mouseY) {
        Component text = Component.translatable(key);
        graphics.setTooltipForNextFrame(font,
                font.split(text, Math.min(210, Math.max(80, width - 24))),
                mouseX, mouseY);
    }

    private static boolean contains(int x, int y, int width, int height,
                                    int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width
                && mouseY >= y && mouseY < y + height;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        graphics.text(
                font,
                (isEnchantPage() ? Component.translatable("gui.fletching.enchantment")
                        : title.copy()).withStyle(ChatFormatting.BOLD),
                titleLabelX,
                titleLabelY,
                0xFFF2F2F2,
                false
        );

        graphics.text(
                font,
                playerInventoryTitle,
                inventoryLabelX,
                inventoryLabelY,
                TEXT,
                false
        );
    }
}
