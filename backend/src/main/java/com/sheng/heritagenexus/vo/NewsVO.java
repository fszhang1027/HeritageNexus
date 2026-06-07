package com.sheng.heritagenexus.vo;

import lombok.Data;

@Data
public class NewsVO {
    private Integer id;
    private String title;
    private String introduce;
    private String content;
    private String img;
    private String time;
    private Integer views;
}
