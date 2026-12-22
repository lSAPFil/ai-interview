package ru.karban.aiinterview.data;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class PlaceDataLoader {

    private final Path coordsPath;

    public PlaceDataLoader(@Value("${places.data-dir}") String dataDir) {
        this.coordsPath = Path.of(dataDir, "coords.txt");
    }

    public PlaceData load() throws IOException {
        int size = countRows();

        if (size < 100) {
            throw new IllegalStateException(
                    "The dataset must contain at least 100 places"
            );
        }

        double[] x = new double[size];
        double[] y = new double[size];
        double[] z = new double[size];
        int[] rowIds = new int[size];

        try (BufferedReader reader = Files.newBufferedReader(coordsPath)) {
            String line = reader.readLine();

            if (isHeader(line)) {
                line = reader.readLine();
            }

            int row = 0;

            while (line != null) {
                if (row >= size) {
                    throw new IllegalStateException(
                            "Dataset changed during loading"
                    );
                }

                parseCoordinates(line, row, x, y, z);
                rowIds[row] = row;

                row++;
                line = reader.readLine();
            }

            if (row != size) {
                throw new IllegalStateException(
                        "Dataset changed during loading"
                );
            }
        }

        return new PlaceData(x, y, z, rowIds);
    }

    private int countRows() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(coordsPath)) {
            String firstLine = reader.readLine();

            if (firstLine == null) {
                return 0;
            }

            int count = isHeader(firstLine) ? 0 : 1;

            while (reader.readLine() != null) {
                count++;
            }

            return count;
        }
    }

    private boolean isHeader(String line) {
        return line != null
                && "coords".equalsIgnoreCase(line.strip());
    }

    private void parseCoordinates(
            String line,
            int row,
            double[] x,
            double[] y,
            double[] z
    ) {
        int separator = line.indexOf(',');

        if (separator <= 0
                || line.indexOf(',', separator + 1) != -1) {
            throw new IllegalArgumentException(
                    "Invalid coordinate format at row " + row
            );
        }

        double lat = Double.parseDouble(
                line.substring(0, separator)
        );

        double lan = Double.parseDouble(
                line.substring(separator + 1)
        );

        if (!Double.isFinite(lat) || lat < -90 || lat > 90
                || !Double.isFinite(lan) || lan < -180 || lan > 180) {
            throw new IllegalArgumentException(
                    "Invalid coordinates at row " + row
            );
        }

        double latitude = Math.toRadians(lat);
        double longitude = Math.toRadians(lan);

        double cosLatitude = Math.cos(latitude);

        x[row] = cosLatitude * Math.cos(longitude);
        y[row] = cosLatitude * Math.sin(longitude);
        z[row] = Math.sin(latitude);
    }
}