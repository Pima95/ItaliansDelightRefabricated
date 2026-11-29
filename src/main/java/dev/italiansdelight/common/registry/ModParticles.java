package dev.italiansdelight.common.registry;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegisterEvent;

public final class ModParticles {
    public static SimpleParticleType WHITE_BUBBLE_POP;
    private ModParticles() {}

    public static void onRegister(RegisterEvent event) {
        event.register(Registries.PARTICLE_TYPE, helper -> {
            WHITE_BUBBLE_POP = new SimpleParticleType(false);
            helper.register(ModRegistries.id("white_bubble_pop"), WHITE_BUBBLE_POP);
        });
    }
}
