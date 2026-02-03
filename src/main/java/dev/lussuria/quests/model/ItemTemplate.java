package dev.lussuria.quests.model;

import dev.lussuria.quests.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class ItemTemplate {
    private final Material material;
    private final int amount;
    private final String name;
    private final List<String> lore;
    private final Set<ItemFlag> flags;
    private final Integer customModelData;

    public ItemTemplate(Material material, int amount, String name, List<String> lore, Set<ItemFlag> flags, Integer customModelData) {
        this.material = material;
        this.amount = amount;
        this.name = name;
        this.lore = lore == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(lore));
        this.flags = flags == null ? Collections.emptySet() : Collections.unmodifiableSet(flags);
        this.customModelData = customModelData;
    }

    public static ItemTemplate fromConfig(ConfigurationSection section) {
        if (section == null) {
            return new ItemTemplate(Material.STONE, 1, null, Collections.emptyList(), Collections.emptySet(), null);
        }
        String materialName = section.getString("material", "STONE");
        Material material = Material.matchMaterial(materialName == null ? "STONE" : materialName);
        if (material == null) {
            material = Material.STONE;
        }
        int amount = Math.max(1, section.getInt("amount", 1));
        String name = section.getString("name", null);
        List<String> lore = section.getStringList("lore");
        List<String> flagNames = section.getStringList("flags");
        Set<ItemFlag> flags = flagNames == null ? Collections.emptySet() : flagNames.stream()
            .map(flag -> {
                try {
                    return ItemFlag.valueOf(flag.trim().toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException ignored) {
                    return null;
                }
            })
            .filter(flag -> flag != null)
            .collect(Collectors.toSet());
        Integer customModelData = section.contains("custom-model-data") ? section.getInt("custom-model-data") : null;
        return new ItemTemplate(material, amount, name, lore, flags, customModelData);
    }

    public ItemStack build(Function<String, String> placeholderFn) {
        ItemStack stack = new ItemStack(material, amount);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (name != null && !name.isBlank()) {
                String resolved = placeholderFn == null ? name : placeholderFn.apply(name);
                meta.setDisplayName(TextUtil.color(resolved));
            }
            if (lore != null && !lore.isEmpty()) {
                List<String> resolvedLore = lore.stream()
                    .map(line -> placeholderFn == null ? line : placeholderFn.apply(line))
                    .map(TextUtil::color)
                    .collect(Collectors.toList());
                meta.setLore(resolvedLore);
            }
            if (customModelData != null && customModelData > 0) {
                meta.setCustomModelData(customModelData);
            }
            if (flags != null && !flags.isEmpty()) {
                meta.addItemFlags(flags.toArray(new ItemFlag[0]));
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
