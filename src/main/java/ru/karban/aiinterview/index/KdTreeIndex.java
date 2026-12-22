package ru.karban.aiinterview.index;

import ru.karban.aiinterview.data.PlaceData;

import java.util.concurrent.ThreadLocalRandom;

public final class KdTreeIndex implements PlaceSearchIndex {

    private final double[] x;
    private final double[] y;
    private final double[] z;
    private final int[] rowIds;

    public KdTreeIndex(PlaceData data) {
        this.x = data.x();
        this.y = data.y();
        this.z = data.z();
        this.rowIds = data.rowIds();

        build(0, rowIds.length - 1, 0);
    }

    private void build(int left, int right, int axis) {
        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        select(left, right, middle, coordinates(axis));

        int nextAxis = (axis + 1) % 3;

        build(left, middle - 1, nextAxis);
        build(middle + 1, right, nextAxis);
    }

    private void select(
            int left,
            int right,
            int target,
            double[] coordinates
    ) {
        while (left < right) {
            int i = left;
            int j = right;

            int pivot = rowIds[
                    ThreadLocalRandom.current().nextInt(left, right + 1)
                    ];

            while (i <= j) {
                while (i <= j
                        && compareRows(rowIds[i], pivot, coordinates) < 0) {
                    i++;
                }

                while (i <= j
                        && compareRows(rowIds[j], pivot, coordinates) > 0) {
                    j--;
                }

                if (i <= j) {
                    int temp = rowIds[i];
                    rowIds[i] = rowIds[j];
                    rowIds[j] = temp;

                    i++;
                    j--;
                }
            }

            if (target <= j) {
                right = j;
            } else if (target >= i) {
                left = i;
            } else {
                return;
            }
        }
    }

    private int compareRows(int first, int second, double[] coordinates) {
        int result = Double.compare(
                coordinates[first],
                coordinates[second]
        );

        return result != 0
                ? result
                : Integer.compare(first, second);
    }

    private double[] coordinates(int axis) {
        return switch (axis) {
            case 0 -> x;
            case 1 -> y;
            default -> z;
        };
    }

    @Override
    public int[] findNearest(
            double queryX,
            double queryY,
            double queryZ,
            int limit
    ) {
        if (limit <= 0 || limit > rowIds.length) {
            throw new IllegalArgumentException("Invalid limit");
        }

        TopKHeap heap = new TopKHeap(limit);

        search(
                0, rowIds.length - 1, 0,
                queryX, queryY, queryZ, heap
        );

        return heap.toSortedArray();
    }

    private void search(
            int left,
            int right,
            int axis,
            double queryX,
            double queryY,
            double queryZ,
            TopKHeap heap
    ) {
        if (left > right) {
            return;
        }

        int middle = left + (right - left) / 2;
        int rowId = rowIds[middle];

        double distance = SquaredDistance.between(
                queryX, queryY, queryZ,
                x[rowId], y[rowId], z[rowId]
        );

        heap.offer(rowId, distance);

        double delta = switch (axis) {
            case 0 -> queryX - x[rowId];
            case 1 -> queryY - y[rowId];
            default -> queryZ - z[rowId];
        };

        int nextAxis = (axis + 1) % 3;

        if (delta <= 0) {
            search(left, middle - 1, nextAxis,
                    queryX, queryY, queryZ, heap);

            if (delta * delta <= heap.worstDistance()) {
                search(middle + 1, right, nextAxis,
                        queryX, queryY, queryZ, heap);
            }
        } else {
            search(middle + 1, right, nextAxis,
                    queryX, queryY, queryZ, heap);

            if (delta * delta <= heap.worstDistance()) {
                search(left, middle - 1, nextAxis,
                        queryX, queryY, queryZ, heap);
            }
        }
    }
}