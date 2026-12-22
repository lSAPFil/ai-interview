package ru.karban.aiinterview.data;

public record PlaceData(
        double[] x,
        double[] y,
        double[] z,
        int[] rowIds
) {

    public int size() {
        return rowIds.length;
    }
}