package com.sheng.heritagenexus.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class HeritageVO {

    private Integer id;
    private String name;
    private String img;
    private Integer classifyId;
    private String classifyName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;
    private String introduce;
    private String content;
    private Integer views;
}
