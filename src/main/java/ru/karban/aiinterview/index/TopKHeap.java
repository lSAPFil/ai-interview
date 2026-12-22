package ru.karban.aiinterview.index;

final class TopKHeap {

    private final double[] distances;
    private final int[] rowIds;

    private int size;

    TopKHeap(int capacity) {
        distances = new double[capacity];
        rowIds = new int[capacity];
    }

    void offer(int rowId, double distance) {
        if (size < rowIds.length) {
            int index = size++;
            rowIds[index] = rowId;
            distances[index] = distance;

            siftUp(index);
            return;
        }

        if (compare(distance, rowId, distances[0], rowIds[0]) < 0) {
            rowIds[0] = rowId;
            distances[0] = distance;
            siftDown(0);
        }
    }

    double worstDistance() {
        return size < rowIds.length
                ? Double.POSITIVE_INFINITY
                : distances[0];
    }

    int[] toSortedArray() {
        int[] result = new int[size];

        for (int i = result.length - 1; i >= 0; i--) {
            result[i] = rowIds[0];

            size--;

            if (size > 0) {
                rowIds[0] = rowIds[size];
                distances[0] = distances[size];
                siftDown(0);
            }
        }

        return result;
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;

            if (!isWorse(index, parent)) {
                break;
            }

            swap(index, parent);
            index = parent;
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = index * 2 + 1;
            int right = left + 1;
            int worst = index;

            if (left < size && isWorse(left, worst)) {
                worst = left;
            }

            if (right < size && isWorse(right, worst)) {
                worst = right;
            }

            if (worst == index) {
                return;
            }

            swap(index, worst);
            index = worst;
        }
    }

    private boolean isWorse(int first, int second) {
        return compare(
                distances[first], rowIds[first],
                distances[second], rowIds[second]
        ) > 0;
    }

    private static int compare(
            double firstDistance, int firstId,
            double secondDistance, int secondId
    ) {
        int result = Double.compare(firstDistance, secondDistance);

        return result != 0
                ? result
                : Integer.compare(firstId, secondId);
    }

    private void swap(int first, int second) {
        double distance = distances[first];
        distances[first] = distances[second];
        distances[second] = distance;

        int rowId = rowIds[first];
        rowIds[first] = rowIds[second];
        rowIds[second] = rowId;
    }
}