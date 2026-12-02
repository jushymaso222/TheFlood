package com.jushymaso222.theflood.elite.drops.boon.effect;

import com.jushymaso222.theflood.TheFlood;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BoonEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(
                    ForgeRegistries.MOB_EFFECTS,
                    TheFlood.MOD_ID
            );


    public static final RegistryObject<MobEffect> BOON_HOARDERS =
            EFFECTS.register(
                    "boon_hoarders",
                    () ->
                            new BoonStatusEffect(
                                    0xE6C94A
                            )
            );


    public static final RegistryObject<MobEffect> BOON_ATTACK =
            EFFECTS.register(
                    "boon_attack",
                    () ->
                            new BoonStatusEffect(
                                    0xD94A4A
                            )
            );


    public static final RegistryObject<MobEffect> BOON_DEFENSE =
            EFFECTS.register(
                    "boon_defense",
                    () ->
                            new BoonStatusEffect(
                                    0x4A7ED9
                            )
            );


    public static final RegistryObject<MobEffect> BOON_TRANQUILITY =
            EFFECTS.register(
                    "boon_tranquility",
                    () ->
                            new BoonStatusEffect(
                                    0x55D98B
                            )
            );

    public static final RegistryObject<MobEffect> BOON_MIMIC_SPIKED =
                EFFECTS.register(
                        "spiked",
                        () ->
                                new BoonStatusEffect(
                                        0x58A6FF
                                )
                );


        public static final RegistryObject<MobEffect> BOON_MIMIC_SHIFTING =
                EFFECTS.register(
                        "shifting",
                        () ->
                                new BoonStatusEffect(
                                        0xFFA24C
                                )
                );


        public static final RegistryObject<MobEffect> BOON_MIMIC_UNDYING =
                EFFECTS.register(
                        "undying",
                        () ->
                                new BoonStatusEffect(
                                        0x62D68B
                                )
                );


        public static final RegistryObject<MobEffect> BOON_MIMIC_FRENZIED =
                EFFECTS.register(
                        "frenzied",
                        () ->
                                new BoonStatusEffect(
                                        0xFF5A5A
                                )
                );


        public static final RegistryObject<MobEffect> BOON_MIMIC_COMMANDER =
                EFFECTS.register(
                        "commander",
                        () ->
                                new BoonStatusEffect(
                                        0xB06CFF
                                )
                );


    private BoonEffects() {
    }


    public static void register(
            IEventBus eventBus
    ) {
        EFFECTS.register(
                eventBus
        );
    }
}