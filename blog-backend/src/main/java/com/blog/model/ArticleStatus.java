package com.blog.model;

/**
 * 文章状态枚举
 * 体现完整业务生命周期：草稿 → 待审核 → 已发布 → 已归档
 */
public enum ArticleStatus {
    /** 草稿 - 业务起点：作者创建文章后的初始状态 */
    DRAFT("草稿"),

    /** 待审核 - 作者提交后等待管理员审核 */
    PENDING_REVIEW("待审核"),

    /** 已发布 - 管理员审核通过后发布 */
    PUBLISHED("已发布"),

    /** 已归档 - 业务终点：文章不再展示 */
    ARCHIVED("已归档");

    private final String description;

    ArticleStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 判断是否可以流转到目标状态
     * 业务规则约束：只有完成上一步才能进入下一步
     */
    public boolean canTransitionTo(ArticleStatus target) {
        return switch (this) {
            case DRAFT -> target == PENDING_REVIEW || target == ARCHIVED;
            case PENDING_REVIEW -> target == DRAFT || target == PUBLISHED;
            case PUBLISHED -> target == ARCHIVED;
            case ARCHIVED -> target == PUBLISHED;
        };
    }
}
