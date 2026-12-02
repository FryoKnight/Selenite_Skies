/*
 * Selenite Skies
 * Copyright (C) 2026 FryoKnight
 *
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.fryoknight.selenite_skies.mixin;

import com.fryoknight.selenite_skies.world.VirtualSky;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Removed `@Psedo` at the recommendation of user McArdellje
@Mixin(
    targets = "plus.dragons.createenchantmentindustry.common.fluids.experience.BlazeExperienceBlockEntity",
    remap = false
)
public abstract class BlazeExperienceBlockEntityMixin {

    // The lightning rod POI tag used by Create: Enchantment Industry.
    private static final TagKey<PoiType> LIGHTNING_ROD_POINT_OF_INTEREST_TYPES =
        TagKey.create(
            Registries.POINT_OF_INTEREST_TYPE,
            ResourceLocation.fromNamespaceAndPath("c", "lightning_rods")
        );

    // The persistent data key used by C:E:I to identify experience lightning.
    private static final String LIGHTNING_BOLT_EXPERIENCE_CHARGE_KEY =
        "ExperienceCharge";

    /*
     * Overrides the strike position calculation when Selenite Skies needs to modify the normal sky access rules.
     */
    @Inject(
        method = "getStrikePos",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void selenite_skies$getStrikePos(
        CallbackInfoReturnable<BlockPos> cir
    ) {

        // Get the BlockEntity instance being checked.
        BlockEntity blockEntity = (BlockEntity) (Object) this;

        Level level = blockEntity.getLevel();

        // Preserve the original method if the entity has no level.
        if (level == null) {
            return;
        }

        /*
         * Preserve C:EI's original behavior unless Selenite Skies needs to override the vanilla sky access calculation.
         *
         * This includes:
         * - Virtual sky dimensions.
         * - Dimensions where fluids and powdered snow are configured not to obstruct sky access.
         */
        if (!VirtualSky.shouldOverrideVanillaSkyCheck(level)) {
            return;
        }

        // Check sky access at the machine itself.
        BlockPos position = blockEntity.getBlockPos();

        boolean hasSkyAccess =
            VirtualSky.hasSkyAccess(level, position);

        // Grant or deny the special lightning position.
        cir.setReturnValue(
            hasSkyAccess ? position : null
        );
    }


    /*
     * Overrides lightning rod selection when Selenite Skies needs to modify the normal sky access rules.
     */
    @Inject(
        method = "strikeLightning",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void selenite_skies$strikeLightning(
        ServerLevel level,
        BlockPos strikePos,
        CallbackInfoReturnable<Boolean> cir
    ) {

        /*
         * Preserve the original method unless Selenite Skies needs to override vanilla sky access.
         */
        if (!VirtualSky.shouldOverrideVanillaSkyCheck(level)) {
            return;
        }

        // Create the lightning entity.
        var lightning = EntityType.LIGHTNING_BOLT.create(level);

        if (lightning == null) {
            cir.setReturnValue(false);
            return;
        }

        // Preserve C:E:I's special experience lightning marker.
        lightning.getPersistentData().putBoolean(
            LIGHTNING_BOLT_EXPERIENCE_CHARGE_KEY,
            true
        );

        /*
         * Find nearby lightning rods that have sufficient clearance.
         *
         * This preserves vanilla's WORLD_SURFACE behavior when no custom sky rules apply, while respecting virtual sky and the fluid obstruction configuration when they do.
         */
        var rodPos = level.getPoiManager().findAll(
            poi -> poi.is(LIGHTNING_ROD_POINT_OF_INTEREST_TYPES),

            pos -> VirtualSky.hasLightningRodClearance(level, pos),

            strikePos,
            128,
            PoiManager.Occupancy.ANY
        ).unordered().findAny();

        // Strike the selected rod, or the original strike position.
        lightning.moveTo(
            Vec3.atBottomCenterOf(
                rodPos.orElse(strikePos).above()
            )
        );

        level.addFreshEntity(lightning);

        // Preserve C:EI's original return behavior:
        // true means no lightning rod was found.
        cir.setReturnValue(rodPos.isEmpty());
    }

}