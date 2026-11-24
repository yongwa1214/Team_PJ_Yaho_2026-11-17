package com.example.yaho.application.map;

import com.example.yaho.application.map.model.NominatimResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MapService {

    private final NominatimClient nominatimClient;

    public List<NominatimResponseDto> searchAddress(String address) {

        return nominatimClient.search(
                address,
                "jsonv2",
                1,
                "yaho-app/1.0"
        );
    }
}