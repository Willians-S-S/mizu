package com.mizu.services;

import com.microsoft.playwright.*;
import com.mizu.dto.AnimeDetailsDto;
import com.mizu.dto.AnimeSeachDto;
import com.mizu.dto.EpisodesDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RequiredArgsConstructor
@Service
public class AnitubeService {

    private final Browser browser;
    private final Browser.NewContextOptions contextOptions;

    private final String URL = "https://www.anitube.zip";

    public List<AnimeSeachDto> seach(final  String animeName) {
        try (BrowserContext context = browser.newContext(contextOptions)) {
            Page page = context.newPage();

            String link = URL + "/?s=" + animeName.replace(" ", "+");
            page.navigate(link);

            List<Locator> animes = page.locator(".aniItem").all();

            return animes.stream().map(anime -> {
                Locator a = anime.locator("a");
                Locator img = a.locator("img");

                return AnimeSeachDto.builder()
                        .title(a.getAttribute("title"))
                        .url(a.getAttribute("href"))
                        .category(a.locator(".aniCC").innerText())
                        .imageUrl(img.getAttribute("src")).build();
            }).toList();
        }
    }

    public AnimeDetailsDto details(final String id) {
        try (BrowserContext context = browser.newContext(contextOptions)) {
            Page page = context.newPage();

            String link = URL + "/video/" + id;

            page.navigate(link);

            Locator anime = page.locator("#anime");

            List<Locator> infos = anime.locator(".boxAnimeSobreLinha").all();

            AnimeDetailsDto animeDetailsDto = new AnimeDetailsDto();
            animeDetailsDto.setImgUrl(anime.locator("#capaAnime")
                    .locator("img")
                    .getAttribute("src"));

            animeDetailsDto.setFormat(infos.get(0).innerText().replace("Formato: ", ""));
            animeDetailsDto.setGenres(Arrays.stream(infos.get(1).innerText()
                    .replace("Gênero: ", "").split(",")).toList());
            animeDetailsDto.setAuthor(infos.get(2).innerText().replace("Autor: ", ""));
            animeDetailsDto.setDirector(infos.get(3).innerText().replace("Diretor: ", ""));
            animeDetailsDto.setStudio(infos.get(4).innerText().replace("Estúdio: ", ""));
            animeDetailsDto.setEpisodeType(infos.get(5).innerText().replace("Tipo de Episódio: ", ""));
            animeDetailsDto.setQtdEpisodes(infos.get(6).innerText().replace("Episódios: ", ""));
            animeDetailsDto.setYear(infos.get(7).innerText().replace("Ano: ", ""));

            List<Locator> episodes = page.locator(".pagAniListaContainer a").all();

            animeDetailsDto.setEpisodes(episodes.stream().map(a -> {
                String idAnime = a.getAttribute("href")
                                .replace("https://www.anitube.zip/video/","")
                                .replace("/", "");
                String title = a.getAttribute("title");
                return new EpisodesDto(idAnime, title);
            }).toList());

            return animeDetailsDto;
        }
    }

    public EpisodesDto episode(final String id) {
        try (BrowserContext context = browser.newContext(contextOptions)) {
            Page page = context.newPage();

            EpisodesDto episodesDto = new EpisodesDto();

            page.onRequest(req -> {
                if (req.url().contains("m3u8")) {
                    episodesDto.setId(req.url());
                }
            });

            String link = URL + "/video/" + id;
            page.navigate(link);
            page.waitForTimeout(1000);

            String title = page.locator("h1").innerText();
            episodesDto.setTitle(title);

            return episodesDto;
        }
    }

    public EpisodesDto episodeThread(final String id) {

        try (Playwright playwright = Playwright.create();
             Browser browser = playwright.chromium().launch(
                     new BrowserType.LaunchOptions()
                             .setHeadless(true)
             );
             BrowserContext context = browser.newContext(contextOptions)) {

            Page page = context.newPage();

            EpisodesDto episodesDto = new EpisodesDto();

            final String[] m3u8Url = {null};

            page.onRequest(req -> {
                if (req.url().contains("m3u8")) {
                    m3u8Url[0] = req.url();
                }
            });

            String link = URL + "/video/" + id;

            page.navigate(link);

            page.waitForSelector("h1");

            for (int i = 0; i < 10 && m3u8Url[0] == null; i++) {
                page.waitForTimeout(200);
            }

            episodesDto.setId(m3u8Url[0]);
            episodesDto.setTitle(page.locator("h1").innerText());

            return episodesDto;

        } catch (Exception e) {
            System.err.println("Erro ao processar id " + id + ": " + e.getMessage());
            return null;
        }
    }

    public List<EpisodesDto> allEpisodes(final List<EpisodesDto> ids) {
        ExecutorService executor = Executors.newFixedThreadPool(7);
        try {

            List<CompletableFuture<EpisodesDto>> futures = ids.stream()
                    .map(id ->
                            CompletableFuture
                                    .supplyAsync(() -> episodeThread(id.getId()), executor))
                    .toList();

            return futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

        } finally {
            executor.shutdown();
        }
    }
}
