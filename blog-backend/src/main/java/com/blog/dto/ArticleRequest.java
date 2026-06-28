package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 文章创建/更新请求
 */
public class ArticleRequest {

    @NotBlank(message = "文章标题不能为空")
    @Size(min = 1, max = 200, message = "标题长度为1-200字符")
    private String title;

    @NotBlank(message = "文章正文不能为空")
    private String content;

    @Size(max = 500, message = "摘要长度不能超过500字符")
    private String summary;

    @Size(max = 50, message = "分类长度不能超过50字符")
    private String category;

    @Size(max = 500, message = "封面图片URL长度不能超过500字符")
    private String coverImage;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
}
