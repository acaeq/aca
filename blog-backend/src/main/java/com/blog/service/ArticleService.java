package com.blog.service;

import com.blog.dto.ArticleRequest;
import com.blog.model.Article;
import com.blog.model.ArticleStatus;
import com.blog.model.User;
import com.blog.repository.ArticleRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章服务 - 核心业务逻辑
 * 实现完整的文章生命周期管理：草稿 → 待审核 → 已发布 → 已归档
 * 体现角色协作：普通用户只能管理自己的文章，管理员可管理所有文章
 */
@Service
public class ArticleService {

    private final ArticleRepository articleRepository;

    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    /**
     * 创建文章（业务起点）
     * 权限：普通用户和管理员均可创建
     *
     * @param request 文章内容
     * @param author  当前登录用户（作者）
     * @return 新创建的文章（状态为"草稿"）
     */
    public Article createArticle(ArticleRequest request, User author) {
        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        article.setCategory(request.getCategory());
        article.setCoverImage(request.getCoverImage());
        article.setAuthor(author);
        article.setStatus(ArticleStatus.DRAFT); // 业务起点：草稿状态

        return articleRepository.save(article);
    }

    /**
     * 编辑文章（仅草稿和待审核状态可编辑）
     * 权限：仅作者本人
     */
    public Article updateArticle(Long articleId, ArticleRequest request, User currentUser) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        // 权限检查：只有作者本人可以编辑
        if (!article.getAuthor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("无权编辑他人的文章");
        }

        // 业务规则：只有"草稿"和"待审核"状态可以编辑
        if (article.getStatus() != ArticleStatus.DRAFT
                && article.getStatus() != ArticleStatus.PENDING_REVIEW) {
            throw new RuntimeException("当前状态不允许编辑文章");
        }

        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        article.setCategory(request.getCategory());
        article.setCoverImage(request.getCoverImage());

        return articleRepository.save(article);
    }

    /**
     * 提交审核
     * 状态流转：草稿 → 待审核
     * 权限：仅作者本人
     */
    public Article submitForReview(Long articleId, User currentUser) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        // 权限检查：只有作者本人可以提交
        if (!article.getAuthor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("无权操作他人的文章");
        }

        // 业务规则约束：只有"草稿"状态可以提交审核
        if (!ArticleStatus.DRAFT.canTransitionTo(ArticleStatus.PENDING_REVIEW)) {
            throw new RuntimeException("当前状态不允许提交审核");
        }

        article.setStatus(ArticleStatus.PENDING_REVIEW);
        return articleRepository.save(article);
    }

    /**
     * 审核通过并发布
     * 状态流转：待审核 → 已发布
     * 权限：仅管理员
     */
    public Article approveArticle(Long articleId, User admin) {
        // 权限检查：只有管理员可以审核
        if (!"ROLE_ADMIN".equals(admin.getRole())) {
            throw new RuntimeException("无权执行审核操作");
        }

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        // 业务规则：只有"待审核"状态可以发布
        if (!ArticleStatus.PENDING_REVIEW.canTransitionTo(ArticleStatus.PUBLISHED)) {
            throw new RuntimeException("当前状态不允许发布");
        }

        article.setStatus(ArticleStatus.PUBLISHED);
        article.setReviewer(admin);
        article.setPublishedAt(LocalDateTime.now());
        return articleRepository.save(article);
    }

    /**
     * 审核驳回（退回草稿）
     * 状态流转：待审核 → 草稿
     * 权限：仅管理员
     */
    public Article rejectArticle(Long articleId, User admin, String comment) {
        if (!"ROLE_ADMIN".equals(admin.getRole())) {
            throw new RuntimeException("无权执行审核操作");
        }

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        if (!ArticleStatus.PENDING_REVIEW.canTransitionTo(ArticleStatus.DRAFT)) {
            throw new RuntimeException("当前状态不允许驳回");
        }

        article.setStatus(ArticleStatus.DRAFT);
        article.setReviewer(admin);
        article.setReviewComment(comment);
        return articleRepository.save(article);
    }

    /**
     * 归档文章（业务终点）
     * 状态流转：已发布 → 已归档
     * 权限：作者本人或管理员
     */
    public Article archiveArticle(Long articleId, User currentUser) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        // 权限检查：作者本人或管理员
        boolean isAuthor = article.getAuthor().getId().equals(currentUser.getId());
        boolean isAdmin = "ROLE_ADMIN".equals(currentUser.getRole());
        if (!isAuthor && !isAdmin) {
            throw new RuntimeException("无权归档他人的文章");
        }

        // 业务规则：只有"已发布"状态可以归档
        if (!ArticleStatus.PUBLISHED.canTransitionTo(ArticleStatus.ARCHIVED)) {
            throw new RuntimeException("当前状态不允许归档");
        }

        article.setStatus(ArticleStatus.ARCHIVED);
        article.setArchivedAt(LocalDateTime.now());
        return articleRepository.save(article);
    }

    /**
     * 重新发布（从归档恢复）
     * 状态流转：已归档 → 已发布
     * 权限：管理员
     */
    public Article republishArticle(Long articleId, User admin) {
        if (!"ROLE_ADMIN".equals(admin.getRole())) {
            throw new RuntimeException("无权执行此操作");
        }

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        if (!ArticleStatus.ARCHIVED.canTransitionTo(ArticleStatus.PUBLISHED)) {
            throw new RuntimeException("当前状态不允许重新发布");
        }

        article.setStatus(ArticleStatus.PUBLISHED);
        article.setPublishedAt(LocalDateTime.now());
        return articleRepository.save(article);
    }

    /**
     * 获取单篇文章详情
     */
    public Article getArticleById(Long articleId) {
        return articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
    }

    /**
     * 获取当前用户的文章列表
     * 权限：普通用户只能看到自己的文章
     */
    public List<Article> getMyArticles(User currentUser) {
        return articleRepository.findByAuthorOrderByCreatedAtDesc(currentUser);
    }

    /**
     * 获取当前用户特定状态的文章
     */
    public List<Article> getMyArticlesByStatus(User currentUser, ArticleStatus status) {
        return articleRepository.findByAuthorAndStatusOrderByUpdatedAtDesc(currentUser, status);
    }

    /**
     * 获取公开文章列表（已发布状态）
     * 无需登录即可访问
     */
    public List<Article> getPublishedArticles() {
        return articleRepository.findByStatusOrderByPublishedAtDesc(ArticleStatus.PUBLISHED);
    }

    /**
     * 按分类获取公开文章
     */
    public List<Article> getPublishedArticlesByCategory(String category) {
        return articleRepository.findByCategoryAndStatusOrderByPublishedAtDesc(category, ArticleStatus.PUBLISHED);
    }

    /**
     * 管理员获取所有文章
     */
    public List<Article> getAllArticles() {
        return articleRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * 管理员获取待审核文章
     */
    public List<Article> getPendingReviewArticles() {
        return articleRepository.findByStatusOrderByUpdatedAtDesc(ArticleStatus.PENDING_REVIEW);
    }

    /**
     * 删除文章
     * 权限：仅作者本人可删除自己的"草稿"文章
     */
    public void deleteArticle(Long articleId, User currentUser) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        if (!article.getAuthor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("无权删除他人的文章");
        }

        if (article.getStatus() != ArticleStatus.DRAFT) {
            throw new RuntimeException("只能删除草稿状态的文章");
        }

        articleRepository.delete(article);
    }
}
