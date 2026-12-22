package ru.karban.aiinterview.index;

public interface PlaceSearchIndex {

    int[] findNearest(double x, double y, double z, int limit);
}