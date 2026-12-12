package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 意见反馈
 * @author 张福生
 * @version 1.0
 * @data 2026/1/23 16:24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Feedback {
    //  主键
    private Integer id;
    //  用户 ID
    private Integer userId;
    //  反馈标题
    private String title;
    //  反馈内容
    private String content;
    //  反馈图片
    private String img;
    //  发布时间
    private LocalDateTime time;
    //  反馈回复
    private String answer;
    //  用户昵称 (关联字段)
    private String userName;
}
