package com.example.yaho.application.map;

import com.example.yaho.application.map.model.NominatimResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/map")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;

    @GetMapping("/search")
    public List<NominatimResponseDto> searchAddress(
            @RequestParam String address
    ) {
        return mapService.searchAddress(address);
    }
}