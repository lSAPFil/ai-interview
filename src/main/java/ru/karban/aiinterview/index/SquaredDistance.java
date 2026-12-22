package ru.karban.aiinterview.index;

final class SquaredDistance {

    private SquaredDistance() {
    }

    static double between(
            double x1, double y1, double z1,
            double x2, double y2, double z2
    ) {
        double dx = x1 - x2;
        double dy = y1 - y2;
        double dz = z1 - z2;

        return dx * dx + dy * dy + dz * dz;
    }
}