package com.reliquias;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public enum Relic {
    GUERREIRO("guerreiro", "<gradient:#ff5555:#aa0000><bold>Relíquia do Guerreiro", Material.NETHERITE_SWORD,
            "Segurando: Força I", "Espada lendária de batalha."),
    CACADOR("cacador", "<gradient:#55ff55:#00aa00><bold>Relíquia do Caçador", Material.BOW,
            "Flechas deixam o alvo brilhando por 10s."),
    INVISIBILIDADE("invisibilidade", "<gradient:#aaaaaa:#ffffff><bold>Relíquia da Invisibilidade", Material.PHANTOM_MEMBRANE,
            "Botão direito: invisível por 60s", "(esconde a armadura). Recarga: 3 min."),
    NETHER("nether", "<gradient:#ff8800:#aa2200><bold>Relíquia do Nether", Material.NETHERITE_SCRAP,
            "Segurando: Resistência ao Fogo."),
    ELYTRA("elytra", "<gradient:#aa55ff:#5555ff><bold>Relíquia da Elytra", Material.ELYTRA,
            "Inquebrável.", "Vestindo: sem dano de queda."),
    GRAVETO("graveto", "<gradient:#ffaa00:#ffff55><bold>Graveto da Repulsão", Material.STICK,
            "Bater em alguém o arremessa longe."),
    PICARETA("picareta", "<gradient:#55ffff:#0088ff><bold>Relíquia da Picareta", Material.NETHERITE_PICKAXE,
            "Segurando: Pressa II."),
    CLAVA("clava", "<gradient:#ffffff:#888888><bold>Relíquia da Clava", Material.MACE,
            "Segurando: sem dano de queda."),
    CARGA_DE_VENTO("carga_de_vento", "<gradient:#aaffff:#ffffff><bold>Carga de Vento Infinita", Material.WIND_CHARGE,
            "Nunca acaba.", "Te lança mais alto."),
    TOTEM("totem", "<gradient:#ffff55:#ffaa00><bold>Totem Relíquia", Material.TOTEM_OF_UNDYING,
            "Não gasta ao salvar você.", "Recarga: 5 min."),
    ENDER_PILL("ender_pill", "<gradient:#aa00aa:#ff55ff><bold>Ender Pill", Material.ENDER_EYE,
            "Botão direito: teleporta para um lugar seguro.", "A cada 15 usos fica bloqueada por 10 min."),
    ESCUDO("escudo", "<gradient:#00aaaa:#00ffaa><bold>Escudo Sônico", Material.SHIELD,
            "Ao bloquear um golpe, solta o", "ataque sônico do Warden no agressor."),
    ESPIAO("espiao", "<gradient:#777777:#bbbbbb><bold>Biscoito do Espião", Material.COOKIE,
            "Ao comer, fica minúsculo por 5 min."),
    FAZENDEIRO("fazendeiro", "<gradient:#55ff55:#ffaa00><bold>Calça do Fazendeiro", Material.LEATHER_LEGGINGS,
            "Vestindo: Herói da Vila infinito.", "Proteção de netherite.");

    public static final NamespacedKey KEY = NamespacedKey.fromString("reliquias:relic");
    public static final NamespacedKey PILL_USES = NamespacedKey.fromString("reliquias:pill_uses");
    public static final NamespacedKey PILL_LOCK = NamespacedKey.fromString("reliquias:pill_lock");

    public final String id;
    private final String title;
    private final Material material;
    private final String[] lore;

    Relic(String id, String title, Material material, String... lore) {
        this.id = id;
        this.title = title;
        this.material = material;
        this.lore = lore;
    }

    public ItemStack create() {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<!italic>" + title));
        List<Component> lines = new ArrayList<>();
        for (String s : lore) {
            lines.add(mm.deserialize("<!italic><gray>" + s));
        }
        meta.lore(lines);

        switch (this) {
            case GUERREIRO -> {
                e(meta, Enchantment.SHARPNESS, 7);
                e(meta, Enchantment.FIRE_ASPECT, 2);
                e(meta, Enchantment.LOOTING, 3);
                e(meta, Enchantment.SWEEPING_EDGE, 3);
            }
            case CACADOR -> {
                e(meta, Enchantment.POWER, 6);
                e(meta, Enchantment.FLAME, 1);
                e(meta, Enchantment.INFINITY, 1);
            }
            case ELYTRA -> e(meta, Enchantment.PROTECTION, 4);
            case PICARETA -> {
                e(meta, Enchantment.EFFICIENCY, 10);
                e(meta, Enchantment.FORTUNE, 3);
            }
            case CLAVA -> {
                e(meta, Enchantment.DENSITY, 5);
                e(meta, Enchantment.BREACH, 4);
                e(meta, Enchantment.WIND_BURST, 3);
                e(meta, Enchantment.FIRE_ASPECT, 2);
            }
            case ESCUDO -> e(meta, Enchantment.UNBREAKING, 3);
            case FAZENDEIRO -> {
                e(meta, Enchantment.PROTECTION, 4);
                // calça de couro com os status da calça de netherite
                addStat(meta, Attribute.ARMOR, 6.0, "armor");
                addStat(meta, Attribute.ARMOR_TOUGHNESS, 3.0, "toughness");
                addStat(meta, Attribute.KNOCKBACK_RESISTANCE, 0.1, "knockback");
                if (meta instanceof LeatherArmorMeta leather) {
                    leather.setColor(Color.fromRGB(0x55AA33));
                }
            }
            default -> { }
        }

        // todas são inquebráveis; sem encantamentos reais, fica só o brilho visual
        meta.setUnbreakable(true);
        if (meta.getEnchants().isEmpty()) {
            meta.setEnchantmentGlintOverride(true);
        }

        meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    private static void addStat(ItemMeta meta, Attribute attribute, double amount, String name) {
        meta.addAttributeModifier(attribute, new AttributeModifier(
                NamespacedKey.fromString("reliquias:fazendeiro_" + name),
                amount, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.LEGS));
    }

    private static void e(ItemMeta meta, Enchantment ench, int level) {
        meta.addEnchant(ench, level, true);
    }

    /** Descobre qual relíquia é o item (ou null). */
    public static Relic of(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer().get(KEY, PersistentDataType.STRING);
        return id == null ? null : byId(id);
    }

    public static Relic byId(String id) {
        for (Relic r : values()) {
            if (r.id.equalsIgnoreCase(id)) return r;
        }
        return null;
    }
}
