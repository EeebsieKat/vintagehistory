package net.eeebsiekat.vintagehistory.sound;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, VintageHistory.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_AMBIENT = sound("entity.velociraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_HURT = sound("entity.velociraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_DEATH = sound("entity.velociraptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_HISS = sound("entity.velociraptor.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_BITE = sound("entity.velociraptor.bite");

    public static final DeferredHolder<SoundEvent, SoundEvent> MUDCAT_AMBIENT = sound("entity.mudcat.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUDCAT_HURT = sound("entity.mudcat.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUDCAT_DEATH = sound("entity.mudcat.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUDCAT_EAT = sound("entity.mudcat.eat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUDCAT_EXPEL = sound("entity.mudcat.expel");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, name)));
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}