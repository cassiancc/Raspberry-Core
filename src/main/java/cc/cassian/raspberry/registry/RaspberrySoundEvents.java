package cc.cassian.raspberry.registry;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static cc.cassian.raspberry.RaspberryMod.MOD_ID;
import static cc.cassian.raspberry.RaspberryMod.locate;

public class RaspberrySoundEvents {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MOD_ID);

    public static final RegistryObject<SoundEvent> ASHBALL_THROW = register("entity.ashball.throw");
    public static final RegistryObject<SoundEvent> ROSE_GOLD_BOMB_THROW = register("entity.rose_gold_bomb.throw");
    public static final RegistryObject<SoundEvent> CRUNCHY_FRUIT_SOUNDS = register("entity.crunchy_fruit.eat");
    public static final RegistryObject<SoundEvent> SOFT_FRUIT_SOUNDS = register("entity.soft_fruit.eat");
    public static final RegistryObject<SoundEvent> DRIED_KELP_SOUNDS = register("entity.dried_kelp.eat");
    public static final RegistryObject<SoundEvent> STEW_SOUNDS = register("entity.stew.eat");
    public static final RegistryObject<SoundEvent> VEGETABLE_SOUNDS = register("entity.vegetable.eat");

    public static final RegistryObject<SoundEvent> SILVER_HIT = register("entity.player.attack.silver_hit");
    public static final RegistryObject<SoundEvent> GRAPPLING_HOOK_TIGHTEN = register("entity.player.grappling_hook.tighten");

    public static final RegistryObject<SoundEvent> COPPER_EQUIP = register("item.armor.equip_copper");

    public static final RegistryObject<SoundEvent> BLOCK_CYCLE = register("event.raspberry.block_cycle");
    public static final RegistryObject<SoundEvent> WEATHER_CYCLE = register("event.raspberry.weather_cycle");

    public static final RegistryObject<SoundEvent> ITEM_VAULT_OPEN = register("block.item_vault.open");

    public static final RegistryObject<SoundEvent> MARSHMALLOW_SIZZLE = register("item.marshmallow.sizzle");
    public static final RegistryObject<SoundEvent> MARSHMALLOW_CARAMELIZE = register("item.marshmallow.caramelize");
    public static final RegistryObject<SoundEvent> MARSHMALLOW_CHAR = register("item.marshmallow.char");

    private static RegistryObject<SoundEvent> register(String key) {
        return SOUNDS.register(key, ()-> new SoundEvent(locate(key)));
    }
}
