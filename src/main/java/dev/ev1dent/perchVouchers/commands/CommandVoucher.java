package dev.ev1dent.perchVouchers.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import dev.ev1dent.perchVouchers.VouchersMain;
import dev.ev1dent.perchVouchers.utils.ConfigManager;
import dev.ev1dent.perchVouchers.utils.ItemStackBuilder;
import dev.ev1dent.perchVouchers.utils.Utils;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import net.kyori.adventure.text.Component;
import net.strokkur.commands.annotations.Command;
import net.strokkur.commands.annotations.Description;
import net.strokkur.commands.annotations.Executes;
import net.strokkur.commands.annotations.Executor;
import net.strokkur.commands.annotations.Literal;
import net.strokkur.commands.annotations.Permission;
import net.strokkur.commands.annotations.arguments.IntArg;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;

@Command("perchvouchers")
@Permission("perchvouchers.use")
@Description("gives voucher")
final class CommandVoucher {

    @SuppressWarnings("UnstableApiUsage")
    private static final SimpleCommandExceptionType INVALID_ITEM = new SimpleCommandExceptionType(MessageComponentSerializer.message().serialize(
        Component.text("You are not holding a valid item!")
    ));

    private VouchersMain voucherPlugin() {
        return VouchersMain.getPlugin(VouchersMain.class);
    }

    private final ConfigManager configManager = new ConfigManager();
    private final Utils Utils = new Utils();

    /**
     * This command is currently broken because of incorrect literal passing
     */
    @Executes("give")
    void giveTool(CommandSender sender, @Executor Player player, @Literal("tool") String $tool, @IntArg(min = 1) int amount) {
        give(sender, player, "tool", amount);
    }

    @Executes("give")
    void giveArmor(CommandSender sender, @Executor Player player, @Literal("armor") String $armor, @IntArg(min = 1) int amount) {
        give(sender, player, "armor", amount);
    }

    void give(CommandSender sender, Player player, String type, int amount) {
        for (int i = 0; i < amount; i++) {
            ItemStack tool = switch (type) {
                case "tool" -> new ItemStackBuilder()
                    .setDisplayName(voucherPlugin().toolItemName)
                    .setLore(voucherPlugin().toolItemLore)
                    .setItemType("tool")
                    .build();
                case "armor" -> new ItemStackBuilder()
                    .setDisplayName(voucherPlugin().armorItemName)
                    .setLore(voucherPlugin().armorItemLore)
                    .setItemType("armor")
                    .build();
                default -> throw new UnsupportedOperationException("Literal of type " + type + " does not exist");
            };

            HashMap<Integer, ItemStack> hashMap = player.getInventory().addItem(tool);
            if (!hashMap.isEmpty()) {
                player.getWorld().dropItem(player.getLocation(), tool);
            }
        }

        sender.sendMessage(Utils.formatMM(String.format("<green>Successfully gave %s %s %s voucher(s)", player.getName(), amount, type)));
    }

    @Executes("reload")
    void reload(CommandSender sender) {
        sender.sendMessage(Utils.formatMM("<green>Reloading config..."));
        configManager.loadConfig();
    }

    @Executes("set guidebook")
    void setGuidebook(CommandSender sender, @Executor Player player) throws CommandSyntaxException {
        boolean success = player.getInventory().getItemInMainHand().editPersistentDataContainer(container -> {
            if (container.has(voucherPlugin().getGuideBookKey(), PersistentDataType.BOOLEAN)) {
                sender.sendMessage(Utils.formatMM("<red>This item is already a guide!"));
            } else {
                container.set(voucherPlugin().getGuideBookKey(), PersistentDataType.BOOLEAN, true);
            }
        });

        if (!success) {
            throw INVALID_ITEM.create();
        }
    }

    @Executes("set unbreakable")
    void setUnbreakable(CommandSender sender, @Executor Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();

        if (meta.isUnbreakable()) {
            sender.sendMessage(Utils.formatMM("<red>This item is already unbreakable!"));
            return;
        }

        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        sender.sendMessage(Utils.formatMM("<green>Successfully made item unbreakable!"));
    }

    @Executes("set unbreakable false")
    void setBreakable(CommandSender sender, @Executor Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();

        if (!meta.isUnbreakable()) {
            sender.sendMessage(Utils.formatMM("<red>This item is already breakable!"));
            return;
        }

        meta.setUnbreakable(false);
        item.setItemMeta(meta);
        sender.sendMessage(Utils.formatMM("<green>Successfully made item breakable!"));
    }
}