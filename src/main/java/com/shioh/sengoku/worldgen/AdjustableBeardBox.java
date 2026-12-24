package com.shioh.sengoku.worldgen;

import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class AdjustableBeardBox {
    public final BoundingBox box;
    public final int radius;
    public final float beardStrength;
    public final float carveStrength;

    public AdjustableBeardBox(BoundingBox box, int radius, float beardStrength, float carveStrength) {
        this.box = box;
        this.radius = Math.max(1, radius);
        this.beardStrength = beardStrength;
        this.carveStrength = carveStrength;
    }

    public double computeContribution(int x, int y, int z) {
        int dx = x < this.box.minX() ? this.box.minX() - x : (x > this.box.maxX() ? x - this.box.maxX() : 0);
        int dz = z < this.box.minZ() ? this.box.minZ() - z : (z > this.box.maxZ() ? z - this.box.maxZ() : 0);
        boolean isOutside = dx > 0 || dz > 0;
        double horizontalFactor;
        if (isOutside) {
            if (dx > this.radius || dz > this.radius) {
                return 0.0;
            }

            double outsideDistanceSq = (double)dx * dx + (double)dz * dz;
            double radiusSq = (double)this.radius * this.radius;
            if (outsideDistanceSq >= radiusSq) {
                return 0.0;
            }

            double outsideDistance = Math.sqrt(outsideDistanceSq);
            double t = outsideDistance / this.radius;
            horizontalFactor = Math.exp(-t * t * 4.0);
        } else {
            int distanceToEdge = Math.min(Math.min(x - this.box.minX(), this.box.maxX() - x), Math.min(z - this.box.minZ(), this.box.maxZ() - z));
            double interiorT = Math.min(1.0, (double)distanceToEdge / this.radius);
            horizontalFactor = Math.exp(-interiorT * interiorT * 2.0);
        }

        int verticalDelta = y - this.box.maxY();
        double verticalFalloff = Math.exp(-Math.abs(verticalDelta) * 0.2);
        double finalStrength = horizontalFactor * verticalFalloff;
        return this.beardStrength * finalStrength - this.carveStrength * finalStrength;
    }
}
