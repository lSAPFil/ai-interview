package ru.karban.aiinterview.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.karban.aiinterview.data.PlaceData;
import ru.karban.aiinterview.data.PlaceDataLoader;
import ru.karban.aiinterview.index.BruteForceIndex;
import ru.karban.aiinterview.index.KdTreeIndex;
import ru.karban.aiinterview.index.PlaceSearchIndex;

import java.io.IOException;
import java.util.Arrays;

@Slf4j
@Service
public class NearestPlacesServiceImpl implements NearestPlacesService {

    private static final int LIMIT = 100;

    private final PlaceSearchIndex index;

    public NearestPlacesServiceImpl(
            PlaceDataLoader loader,
            @Value("${places.verify-index:false}") boolean verifyIndex
    ) throws IOException {
        long startedAt = System.nanoTime();

        PlaceData data = loader.load();

        log.info("Loaded {} places", data.size());

        this.index = new KdTreeIndex(data);

        log.info("Index built in {} ms",
                (System.nanoTime() - startedAt) / 1_000_000);

        if (verifyIndex) {
            verify(data);
        }
    }

    @Override
    public int[] findNearest(double lat, double lan) {
        return search(index, lat, lan);
    }

    private static int[] search(
            PlaceSearchIndex index,
            double lat,
            double lan
    ) {
        double latitude = Math.toRadians(lat);
        double longitude = Math.toRadians(lan);

        double cosLatitude = Math.cos(latitude);

        return index.findNearest(
                cosLatitude * Math.cos(longitude),
                cosLatitude * Math.sin(longitude),
                Math.sin(latitude),
                LIMIT
        );
    }

    private void verify(PlaceData data) {
        PlaceSearchIndex reference = new BruteForceIndex(data);

        double[][] queries = {
                {55.7558260, 37.6173000},
                {0, 0},
                {90, 0},
                {-90, 0},
                {0, 180},
                {0, -180}
        };

        for (double[] query : queries) {
            int[] actual = search(index, query[0], query[1]);
            int[] expected = search(reference, query[0], query[1]);

            if (!Arrays.equals(actual, expected)) {
                throw new IllegalStateException(
                        "Index verification failed: "
                                + Arrays.toString(query)
                );
            }
        }

        log.info("Index verification passed: {} queries", queries.length);
    }
}