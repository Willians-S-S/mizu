package com.mizu.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnimeDetailsDto {
    private String imgUrl;
    private String format;
    private List<String> genres;
    private String author;
    private String director;
    private String studio;
    private String episodeType;
    private String qtdEpisodes;
    private Integer ovas;
    private Integer movies;
    private String year;
    private List<EpisodesDto> episodes;
}