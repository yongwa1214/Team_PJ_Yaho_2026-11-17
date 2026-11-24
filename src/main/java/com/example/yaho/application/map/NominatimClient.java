package com.example.yaho.application.map;

import com.example.yaho.application.map.model.NominatimResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(
        name = "nominatimClient",
        url = "${map.nominatim.url}"
)
public interface NominatimClient {

    @GetMapping("/search")
    List<NominatimResponseDto> search(
            @RequestParam("q") String query,
            @RequestParam("format") String format,
            @RequestParam("limit") int limit,
            @RequestHeader("User-Agent") String userAgent
    );
}