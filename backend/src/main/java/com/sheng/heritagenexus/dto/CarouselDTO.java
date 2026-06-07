package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CarouselDTO {

    private Integer id;

    private Integer heritageId;

    private String img;
}
