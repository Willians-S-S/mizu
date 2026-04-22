package com.mizu.controllers;

import com.mizu.services.AnitubeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class AnitubeController {

    private final String URL_BASE = "anitube";
    private final String URL_SEACH = URL_BASE + "/seach";

    private final AnitubeService anitubeService;

    @GetMapping(URL_SEACH)
    public ResponseEntity<Void> search(@RequestParam(name = "name") final String animeName) {
        anitubeService.seach(animeName);
        return ResponseEntity.ok().build();
    }

}
