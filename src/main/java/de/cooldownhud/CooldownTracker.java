package de.cooldownhud;

import java.util.Map;
import net.minecraft.resources.Identifier;

/** Wird per Mixin an ItemCooldowns angehängt. */
public interface CooldownTracker {
    /** Wert: {verbleibende Ticks, Gesamtdauer in Ticks} */
    Map<Identifier, int[]> cooldownhud$getActive();
}
