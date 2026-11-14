/*
 * SPDX-FileCopyrightText: 2026 Leafia
 * SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
 * SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0
 *
 * Copyright (C) 2026 movblock. All rights reserved.
 * Copyright (C) 2026 Leafia. All rights reserved.
 *
 * Licensed under the PolyForm Shield License 1.0.0.
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://polyformproject.org/licenses/shield/1.0.0/
 *
 * or in the LICENSE file in this repository.
 *
 * Required Notice: Copyright 2026 Leafia (https://github.com/ntmleafia)
 * Required Notice: Copyright 2026 movblock <admin@movblock.mov> (https://github.com/mlbv)
 */

package com.leafia.client.render;

import com.hbm.client.weapon.GunClientState;
import com.hbm.items.weapon.sedna.GunBaseNTItem;
import com.hbm.render.item.weapon.sedna.GunAnimationChannels;
import com.hbm.render.item.weapon.sedna.GunRenderDefinition;
import com.hbm.render.item.weapon.sedna.GunRenderState;
import com.hbm.render.item.weapon.sedna.RestBody;
import com.hbm.render.item.weapon.sedna.WeaponItemRenderer;
import com.hbm.util.GameTime;
import com.leafia.client.AMRifleClientState;
import com.leafia.items.weapon.AMRifleItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;

public final class AMRifleRenderer extends WeaponItemRenderer {
    private AMRifleMeshes meshes;
    private GunRenderDefinition body;

    public void install(AMRifleMeshes meshes) {
        this.meshes = meshes;
        body =
                GunRenderDefinition.on(Rig.RIG)
                        .shift(0, 0, .875)
                        .either(
                                r -> AMRifleItem.hasScope(r.stack()),
                                s ->
                                        s.aim(
                                                -1.5F * .8F,
                                                -1.5F * .8F,
                                                2.5F * .8F,
                                                0,
                                                -8.375 / 8D,
                                                1.2),
                                s -> s.aim(-1.5F * .8F, -1.5F * .8F, 2.5F * .8F, 0, -7.25 / 8D, 1))
                        .body()
                        .when(
                                r -> !(AMRifleItem.hasScope(r.stack()) && r.steadyAim()),
                                rifle ->
                                        rifle.size(.3125)
                                                .hinge(0, -1, -6, Axis.XP, Rig.DRAW)
                                                .slideZ(Rig.KICK)
                                                .custom(
                                                        d ->
                                                                common(
                                                                        d.stack(),
                                                                        d.pose(),
                                                                        d.collector(),
                                                                        d.light(),
                                                                        d.frame().getPartialTick(),
                                                                        (float) d.get(Rig.CHARGE)),
                                                        (r, pose, target) -> {
                                                            var base =
                                                                    AMRifleFrames.common(
                                                                            new Matrix4f(pose));
                                                            float fan =
                                                                    AMRifleClientState.state(
                                                                                    r.stack())
                                                                            .angle(partial());
                                                            for (int index = 0;
                                                                    index
                                                                            < AMRifleMeshes.NAMES
                                                                                    .length;
                                                                    index++)
                                                                if (visible(r.stack(), index))
                                                                    target.part(
                                                                            AMRifleFrames.part(
                                                                                    new Matrix4f(
                                                                                            base),
                                                                                    index,
                                                                                    fan,
                                                                                    0),
                                                                            meshes.meshes[index],
                                                                            meshes.ids[index],
                                                                            meshes.textures[index]);
                                                        })
                                                .custom(AMRifleRenderer::flash, null))
                        .build();
    }

    public static float partial() {
        var client = Minecraft.getInstance();
        return client.gameRenderer
                .mainCamera()
                .getCameraEntityPartialTicks(client.getDeltaTracker());
    }

    @Override
    protected float getTurnMagnitude(ItemStack stack) {
        return GunBaseNTItem.getIsAiming(stack) ? 2.5F : -.25F;
    }

    @Override
    public float getViewFOV(ItemStack stack, float fov) {
        float aim = GunClientState.getHandAim();
        return fov * (1 - aim * (AMRifleItem.hasScope(stack) ? 7 / 8F : .2F));
    }

    @Override
    public void setupFirstPerson(GunRenderState frame, PoseStack pose) {
        body.setupFirstPerson(frame, pose);
    }

    @Override
    public void renderFirstPerson(
            GunRenderState frame, PoseStack pose, SubmitNodeCollector collector, int light) {
        body.renderFirstPerson(frame, pose, collector, light);
    }

    private static void flash(GunRenderDefinition.Drawing d) {
        long fired = AMRifleClientState.state(d.stack()).firedAt(),
                elapsed = GameTime.now() - fired;
        if (fired != Long.MIN_VALUE && elapsed >= 0 && elapsed < 150) {
            var pose = d.pose();
            pose.pushPose();
            pose.translate(0, 1.5, 12);
            pose.mulPose((Quaternionfc) Axis.YP.rotationDegrees(90));
            renderLaserFlash(d.collector(), pose, fired, 150, 1.5, 0xff0000);
            pose.translate(0, 0, -.25);
            renderLaserFlash(d.collector(), pose, fired, 150, .75, 0xff8000);
            pose.popPose();
        }
    }

    public void common(
            ItemStack stack,
            PoseStack pose,
            SubmitNodeCollector collector,
            int light,
            float partial,
            float charge) {
        pose.pushPose();
        pose.translate(0, .5, -1.5);
        float fan = AMRifleClientState.state(stack).angle(partial);
        for (int index = 0; index < AMRifleMeshes.NAMES.length; index++) {
            if (!visible(stack, index)) continue;
            pose.pushPose();
            pose.mulPose(AMRifleFrames.part(new Matrix4f(), index, fan, charge));
            meshes.submit(index, pose, collector, light);
            pose.popPose();
        }
        pose.popPose();
    }

    public static boolean visible(ItemStack stack, int index) {
        return switch (index) {
            case 2 -> AMRifleItem.hasScope(stack);
            case 5 -> !AMRifleItem.hasRefractor(stack);
            case 6 -> AMRifleItem.hasRefractor(stack);
            default -> true;
        };
    }

    @Override
    public void restBody(ItemStack stack, RestBody target) {
        body.restBody(stack, target);
    }

    @Override
    public GunAnimationChannels rig() {
        return Rig.RIG;
    }

    private static final class Rig {
        static final GunAnimationChannels RIG = new GunAnimationChannels();
        static final GunAnimationChannels.Scalar DRAW = RIG.x("EQUIP");
        static final GunAnimationChannels.Scalar KICK = RIG.z("RECOIL");
        static final GunAnimationChannels.Scalar CHARGE = RIG.z("CHARGE");

        static {
            RIG.carries("COUNT", "CYCLE");
        }
    }
}
