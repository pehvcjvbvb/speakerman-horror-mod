package com.speakerman.horrormod;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(SpeakermanHorrorMod.MODID)
public class SpeakermanHorrorMod {
    public static final String MODID = "speakermanhorrormod";

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);

    public static final RegistryObject<SoundEvent> BOSS_SPAWN_SOUND =
            SOUNDS.register("boss_spawn", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "boss_spawn")));

    public static final RegistryObject<SoundEvent> BOSS_SHOOT_SOUND =
            SOUNDS.register("boss_shoot", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "boss_shoot")));

    public static final RegistryObject<EntityType<SpeakermanBossEntity>> SPEAKERMAN_BOSS =
            ENTITIES.register("speakerman_boss", () -> EntityType.Builder.of(SpeakermanBossEntity::new, MobCategory.MONSTER)
                    .sized(1.8f, 3.2f)
                    .clientTrackingRange(64)
                    .build("speakerman_boss"));

    public SpeakermanHorrorMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(modEventBus);
        SOUNDS.register(modEventBus);
        modEventBus.addListener(this::registerAttributes);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(SPEAKERMAN_BOSS.get(), SpeakermanBossEntity.createAttributes().build());
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            EntityRenderers.register(SPEAKERMAN_BOSS.get(), SpeakermanBossRenderer::new);
        }
    }
}
