package com.shioh.sengoku.system;

import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class StealthCritCooldownManager {
    private static final StealthCritCooldownManager INSTANCE = new StealthCritCooldownManager();
    private final Map<String, Long> lastUsed = new HashMap<>();

    private StealthCritCooldownManager() {
    }

    public static StealthCritCooldownManager getInstance() {
        return INSTANCE;
    }

    /**
     * Backstab/stealth bonus is only allowed while the target has not noticed the attacker and is
     * not already in combat. Checking the target's current target / last attacker (not just the
     * attacking player) closes the co-op exploit where a boss fighting player A could always be
     * backstabbed by player B. A mob that is targeting anyone, or was hurt by any living entity,
     * counts as aware/in combat and cannot be backstabbed until it leaves combat.
     */
    public static boolean isInCombatOrAware(Mob target) {
        if (target == null) {
            return false;
        }
        return target.getTarget() != null
            || target.getLastHurtByMob() != null
            || target.getKillCredit() != null;
    }

    /**
     * A backstab only counts when the attacker is behind the target's body. Head yaw is
     * deliberately not used: a cow/animal can turn its head to look at the player while its
     * body and hitbox still face away (or vice versa, a turned head made a front-facing animal
     * look like a backstab target). Body yaw is what the model and hitbox use.
     */
    public static boolean isBehindTarget(Player player, LivingEntity target) {
        if (player == null || target == null) {
            return false;
        }
        double dx = player.getX() - target.getX();
        double dz = player.getZ() - target.getZ();
        float yaw = (target instanceof Mob ? target.yBodyRot : target.getYRot()) * (float)(Math.PI / 180.0);
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        return dx * forwardX + dz * forwardZ < 0.0;
    }

    private String key(Player attacker, LivingEntity target) {
        return attacker.getUUID().toString() + "|" + target.getUUID().toString();
    }

    public synchronized boolean tryConsume(Player attacker, LivingEntity target, long cooldownTicks) {
        if (attacker == null || target == null || attacker.level().isClientSide()) {
            return false;
        }
        // These stealth rules used to live in the sjw_fixes addon; they are fixes of the
        // Sengoku Jidai stealth system, so they belong to the original mod itself.
        if (!isBehindTarget(attacker, target)) {
            return false;
        }
        if (target instanceof Mob mob && (isInCombatOrAware(mob) || WeaponBlockGoal.isPoiseBroken(mob))) {
            return false;
        }
        long now = attacker.level().getGameTime();
        String k = this.key(attacker, target);
        Long prev = this.lastUsed.get(k);
        if (prev != null && now - prev < cooldownTicks) {
            return false;
        }
        this.lastUsed.put(k, now);
        return true;
    }

    public synchronized void cleanup(long currentTick, long maxAgeTicks) {
        this.lastUsed.entrySet().removeIf(e -> currentTick - e.getValue() > maxAgeTicks);
    }
}
