package ru.karban.aiinterview.index;

import ru.karban.aiinterview.data.PlaceData;

public final class BruteForceIndex implements PlaceSearchIndex {

    private final PlaceData data;

    public BruteForceIndex(PlaceData data) {
        this.data = data;
    }

    @Override
    public int[] findNearest(double x, double y, double z, int limit) {
        if (limit <= 0 || limit > data.size()) {
            throw new IllegalArgumentException("Invalid limit");
        }

        TopKHeap heap = new TopKHeap(limit);

        double[] px = data.x();
        double[] py = data.y();
        double[] pz = data.z();

        for (int row = 0; row < data.size(); row++) {
            double distance = SquaredDistance.between(
                    x, y, z,
                    px[row], py[row], pz[row]
            );

            heap.offer(row, distance);
        }

        return heap.toSortedArray();
    }
}