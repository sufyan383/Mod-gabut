package com.gabut;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.Function;

public class GabutMod implements ModInitializer {
    public static Item GULING;
    public static Item TONGKAT_TNT;
    public static Item PEDANG_KUPU;
    public static Item JAM_WEKER;
    public static Item KAOS_KAKI;
    public static EntityType<KaosKakiProjectile> KAOS_KAKI_TERBANG;
    public static EntityType<GulingProjectile> GULING_TERBANG;
    public static EntityType<TntProjectile> TNT_TERBANG;
    public static final SimpleParticleType KUPU_KUPU = FabricParticleTypes.simple();

    @Override
    public void onInitialize() {
        JamWekerItem.registerTanda();
        GULING_TERBANG = entity("guling_terbang",
                EntityType.Builder.<GulingProjectile>of(GulingProjectile::new, MobCategory.MISC));
        TNT_TERBANG = entity("tnt_terbang",
                EntityType.Builder.<TntProjectile>of(TntProjectile::new, MobCategory.MISC));
        GULING = item("guling", GulingItem::new, new Item.Properties().stacksTo(1));
        TONGKAT_TNT = item("tongkat_tnt", TntStickItem::new, new Item.Properties().stacksTo(1));
        KAOS_KAKI_TERBANG = entity("kaos_kaki_terbang",
                EntityType.Builder.<KaosKakiProjectile>of(KaosKakiProjectile::new, MobCategory.MISC));
        PEDANG_KUPU = item("pedang_kupu", PedangKupuItem::new, new Item.Properties().sword(ToolMaterial.IRON, 3.0f, -2.4f));
        JAM_WEKER = item("jam_weker", JamWekerItem::new, new Item.Properties().stacksTo(1));
        KAOS_KAKI = item("kaos_kaki", KaosKakiItem::new, new Item.Properties().stacksTo(16));
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("kupu_kupu"), KUPU_KUPU);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> {
            tab.accept(GULING);
            tab.accept(TONGKAT_TNT);
            tab.accept(PEDANG_KUPU);
            tab.accept(JAM_WEKER);
            tab.accept(KAOS_KAKI);
        });
    }

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("gabut", name);
    }

    private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> entity(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
                builder.sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(2).build(key));
    }
}
