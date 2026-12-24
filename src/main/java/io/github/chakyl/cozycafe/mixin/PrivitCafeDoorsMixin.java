package io.github.chakyl.cozycafe.mixin;

import dev.slarrties.privit.common.region.rule.Rule;
import io.github.chakyl.cozycafe.blockentities.CafeManagerBlockEntity;
import io.github.chakyl.cozycafe.util.CafeLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Inside an open cafe's Privit claim:
 * - Doors and fence gates are usable by guests and NPC customers alike, whatever the claim's own rules say.
 * - Containers are usable by the cafe's waiters (and owner) while the shift is open, so staff can take food to serve.
 * When the cafe is closed, Privit's own region rules apply as usual. Trapdoors stay under Privit's rules.
 */
@Mixin(targets = "dev.slarrties.privit.server.region.protection.RegionPermissionChecker", remap = false)
public abstract class PrivitCafeDoorsMixin {
    @Inject(method = "isAllowed(Ljava/util/UUID;Ldev/slarrties/privit/common/region/rule/Rule;Lnet/minecraft/core/BlockPos;Lnet/minecraft/server/level/ServerLevel;)Z",
            at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private static void cozyrestaurant$cafeDoorsAlwaysOpen(UUID player, Rule rule, BlockPos pos, ServerLevel level, CallbackInfoReturnable<Boolean> cir) {
        if (level == null || pos == null) return;
        if (rule == Rule.INTERACT_WITH_DOORS || rule == Rule.INTERACT_WITH_FENCE_GATES) {
            CafeManagerBlockEntity cafe = CafeLookup.cafeAt(level, pos);
            if (cafe != null && cafe.isOpen()) cir.setReturnValue(true);
            return;
        }
        if (rule == Rule.INTERACT_WITH_CONTAINERS && player != null) {
            CafeManagerBlockEntity cafe = CafeLookup.cafeAt(level, pos);
            if (cafe != null && cafe.isOpen() && (cafe.isWaiter(player) || cafe.isOwner(player))) {
                cir.setReturnValue(true);
            }
        }
    }
}
