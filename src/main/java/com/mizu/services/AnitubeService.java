package com.mizu.services;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.mizu.dto.AnimeSeachDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class AnitubeService {

    private final Browser browser;
    private final Browser.NewContextOptions contextOptions;

    private final String URL = "https://www.anitube.zip/?s=%s";

    public List<AnimeSeachDto> seach(final  String animeName) {
        try (BrowserContext context = browser.newContext(contextOptions)) {
            Page page = context.newPage();

            String link = String.format(URL, animeName.replace(" ", "+"));
            page.navigate(link);

            List<Locator> animes = page.locator(".aniItem").all();

            List<AnimeSeachDto> animeSeachDtos = animes.stream().map(anime -> {
                Locator a = anime.locator("a");
                Locator img = a.locator("img");

                return AnimeSeachDto.builder()
                        .title(a.getAttribute("title"))
                        .url(a.getAttribute("href"))
                        .category(a.locator(".aniCC").innerText())
                        .imageUrl(img.getAttribute("src")).build();
            }).toList();

            return animeSeachDtos;
        }
    }
}
