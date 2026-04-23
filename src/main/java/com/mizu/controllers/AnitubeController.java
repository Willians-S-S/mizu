package com.mizu.controllers;

import com.mizu.dto.AnimeDetailsDto;
import com.mizu.dto.AnimeSeachDto;
import com.mizu.dto.EpisodesDto;
import com.mizu.services.AnitubeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
public class AnitubeController {

    private final String URL_BASE = "anitube";
    private final String URL_SEACH = URL_BASE + "/seach";
    private final String URL_DETAILS = URL_BASE + "/details";
    private final String URL_EPISODE = URL_BASE + "/episode";
    private final String URL_ALL_EPISODE = URL_EPISODE + "/all";

    private final AnitubeService anitubeService;

    @GetMapping(URL_SEACH)
    public ResponseEntity<List<AnimeSeachDto>> search(@RequestParam(name = "name") final String animeName) {
        return ResponseEntity.ok().body(anitubeService.seach(animeName));
    }

    @GetMapping(URL_DETAILS)
    public ResponseEntity<AnimeDetailsDto> details(@RequestParam(name = "id") final String id) {
        return ResponseEntity.ok().body(anitubeService.details(id));
    }

    @GetMapping(URL_EPISODE)
    public ResponseEntity<EpisodesDto> episode(@RequestParam(name = "id") final String id) {
        return ResponseEntity.ok().body(anitubeService.episode(id));
    }

    @GetMapping(URL_ALL_EPISODE)
    public ResponseEntity<List<EpisodesDto>> allEpisodes(@RequestBody final List<EpisodesDto> ids) {
        return ResponseEntity.ok().body(anitubeService.allEpisodes(ids));
    }


}
