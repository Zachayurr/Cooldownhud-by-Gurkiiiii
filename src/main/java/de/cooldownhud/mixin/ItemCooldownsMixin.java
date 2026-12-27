package de.cooldownhud.mixin;

import de.cooldownhud.CooldownTracker;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemCooldowns.class)
public class ItemCooldownsMixin implements CooldownTracker {
    @Unique
    private final Map<Identifier, int[]> cooldownhud$active = new LinkedHashMap<>();

    @Inject(method = "addCooldown(Lnet/minecraft/resources/Identifier;I)V", at = @At("HEAD"))
    private void cooldownhud$add(Identifier group, int ticks, CallbackInfo ci) {
        cooldownhud$active.put(group, new int[] {ticks, ticks});
    }

    @Inject(method = "removeCooldown", at = @At("HEAD"))
    private void cooldownhud$remove(Identifier group, CallbackInfo ci) {
        cooldownhud$active.remove(group);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void cooldownhud$tick(CallbackInfo ci) {
        cooldownhud$active.values().removeIf(v -> --v[0] <= 0);
    }

    @Override
    public Map<Identifier, int[]> cooldownhud$getActive() {
        return cooldownhud$active;
    }
}
