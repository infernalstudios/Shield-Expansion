package org.infernalstudios.shieldexp.init;

import com.google.common.base.Suppliers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShieldItem;
import org.infernalstudios.shieldexp.platform.Services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class ItemsInit {
    public static final List<Supplier<ShieldItem>> SHIELDS = new ArrayList<>();

    public static final Supplier<ShieldItem> WOODEN_SHIELD = registerShield("wooden_shield", 55);
    public static final Supplier<ShieldItem> GOLDEN_SHIELD = registerShield("golden_shield", 32);
    public static final Supplier<ShieldItem> IRON_SHIELD = registerShield("iron_shield", 165);
    public static final Supplier<ShieldItem> DIAMOND_SHIELD = registerShield("diamond_shield", 363);
    public static final Supplier<ShieldItem> NETHERITE_SHIELD = registerShield("netherite_shield", 607);
    public static final Supplier<ShieldItem> PARAGON_SHIELD = registerShield("paragon_shield", 640);
    public static final Supplier<ShieldItem> GRIEFER_SHIELD = registerShield("griefer_shield", 282);

    public static Supplier<ShieldItem> registerShield(String id, int durability) {
        if (id.equals("paragon_shield") && !Services.PLATFORM.isModLoaded("miningmaster"))
            return null;
        if (id.equals("griefer_shield") && !Services.PLATFORM.isModLoaded("savage_and_ravage"))
            return null;

        Item.Properties properties = new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("shieldexp", id)))
                .durability(durability)
                .repairable(ItemTags.WOODEN_TOOL_MATERIALS)
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .dispensed(DispenseBehaviorIds.EQUIPMENT)
                // Item-only mode retains the vanilla five-tick delay. The normal-mode
                // instant-blocking mixin bypasses this delay to preserve immediate parries.
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
                        0.25F, 1,
                        List.of(new BlocksAttacks.DamageReduction(90, Optional.empty(), 0, 1)),
                        new BlocksAttacks.ItemDamageFunction(3, 1, 1),
                        Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                        Optional.of(SoundEvents.SHIELD_BLOCK), Optional.of(SoundEvents.SHIELD_BREAK)))
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK);
        if (id.equals("netherite_shield")) properties.fireResistant();

        Supplier<ShieldItem> shield = Suppliers.memoize(() -> new ShieldItem(properties));

        Services.REGISTRY.registerItem(id, (Supplier<Item>) (Supplier<?>) shield);

        SHIELDS.add(shield);
        return shield;
    }

    public static void init() {
    }
}