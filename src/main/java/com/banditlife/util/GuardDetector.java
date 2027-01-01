package com.banditlife.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraftforge.registries.ForgeRegistries;

public class GuardDetector {

    public static boolean isKingdomGuard(Entity entity) {
        if (!(entity instanceof LivingEntity)) return false;

        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (key != null) {
            String path = key.getPath().toLowerCase();
            String namespace = key.getNamespace().toLowerCase();
            if (namespace.contains("kingdom") || path.contains("guard") || path.contains("knight") || path.contains("soldier")) {
                return true;
            }
        }

        String customName = entity.getName().getString().toLowerCase();
        if (customName.contains("варт") || customName.contains("guard") || customName.contains("капітан") || customName.contains("captain")) {
            return true;
        }

        return entity instanceof IronGolem || entity instanceof Vindicator || entity instanceof Pillager;
    }

    public static boolean isGuardCaptain(Entity entity) {
        if (!isKingdomGuard(entity)) return false;
        String name = entity.getName().getString().toLowerCase();
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        String path = key != null ? key.getPath().toLowerCase() : "";
        return name.contains("капітан") || name.contains("captain") || path.contains("captain") || entity instanceof IronGolem;
    }
}
