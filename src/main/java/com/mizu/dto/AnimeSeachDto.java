package com.mizu.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AnimeSeachDto {
    private String url;
    private String title;
    private String imageUrl;
    private String category;
}
