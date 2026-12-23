package com.invitation.api.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HomeTemplateDto {

    private Long id;
    private String code;
    private String name;
    private String tagline;
    private String poster;
    private BigDecimal price;
    private String[] tags;
    private String[] colors;
    private String[] features;
    private String badge;
    private Long views;
    private String publicBaseUrl;
    private String entryFile;
    private JsonNode preview;
}
