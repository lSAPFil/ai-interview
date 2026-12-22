package ru.karban.aiinterview.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.karban.aiinterview.service.NearestPlacesService;

    @RestController
    @RequiredArgsConstructor
    @RequestMapping("/api/v1/places")
    public class PlacesController {

        private final NearestPlacesService nearestPlacesService;

        @GetMapping("/nearest")
        public int[] findNearest(
                @RequestParam("lat") double lat,
                @RequestParam("lan") double lan
        ) {
            if (!Double.isFinite(lat) || lat < -90 || lat > 90
                    || !Double.isFinite(lan) || lan < -180 || lan > 180) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid coordinates"
                );
            }

            return nearestPlacesService.findNearest(lat, lan);
        }
    }
