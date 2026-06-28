package com.blog.controller;

import com.blog.dto.ApiResponse;
import com.blog.dto.ArticleRequest;
import com.blog.model.Article;
import com.blog.model.ArticleStatus;
import com.blog.model.User;
import com.blog.service.ArticleService;
import com.blog.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文章控制器 - RESTful API
 * 体现完整业务生命周期和角色协作
 */
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final UserService userService;

    public ArticleController(ArticleService articleService, UserService userService) {
        this.articleService = articleService;
        this.userService = userService;
    }

    /**
     * 从请求头中解析当前登录用户
     */
    private User getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return userService.getCurrentUser(token);
    }

    // ==================== 公开接口（无需登录） ====================

    /**
     * 获取所有已发布文章（公开列表）
     * GET /api/articles
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Article>>> getPublishedArticles() {
        List<Article> articles = articleService.getPublishedArticles();
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    /**
     * 按分类获取已发布文章
     * GET /api/articles?category=技术
     */
    @GetMapping(params = "category")
    public ResponseEntity<ApiResponse<List<Article>>> getPublishedArticlesByCategory(
            @RequestParam String category) {
        List<Article> articles = articleService.getPublishedArticlesByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    /**
     * 获取单篇文章详情
     * GET /api/articles/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Article>> getArticleById(@PathVariable Long id) {
        try {
            Article article = articleService.getArticleById(id);
            return ResponseEntity.ok(ApiResponse.success(article));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    // ==================== 需要登录的接口 ====================

    /**
     * 创建文章（业务起点：草稿状态）
     * POST /api/articles
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Article>> createArticle(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ArticleRequest request) {
        try {
            User currentUser = getCurrentUser(authHeader);
            Article article = articleService.createArticle(request, currentUser);
            return ResponseEntity.ok(ApiResponse.success("文章创建成功（草稿状态）", article));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 编辑文章（仅草稿和待审核状态可编辑）
     * PUT /api/articles/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Article>> updateArticle(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id,
            @Valid @RequestBody ArticleRequest request) {
        try {
            User currentUser = getCurrentUser(authHeader);
            Article article = articleService.updateArticle(id, request, currentUser);
            return ResponseEntity.ok(ApiResponse.success("文章更新成功", article));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 提交审核（草稿 → 待审核）
     * POST /api/articles/{id}/submit
     */
    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<Article>> submitForReview(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        try {
            User currentUser = getCurrentUser(authHeader);
            Article article = articleService.submitForReview(id, currentUser);
            return ResponseEntity.ok(ApiResponse.success("文章已提交审核", article));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 审核通过（待审核 → 已发布）
     * POST /api/articles/{id}/approve
     * 权限：仅管理员
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Article>> approveArticle(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        try {
            User admin = getCurrentUser(authHeader);
            Article article = articleService.approveArticle(id, admin);
            return ResponseEntity.ok(ApiResponse.success("文章已发布", article));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 审核驳回（待审核 → 草稿）
     * POST /api/articles/{id}/reject
     * 权限：仅管理员
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Article>> rejectArticle(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            User admin = getCurrentUser(authHeader);
            String comment = body.getOrDefault("comment", "");
            Article article = articleService.rejectArticle(id, admin, comment);
            return ResponseEntity.ok(ApiResponse.success("文章已驳回", article));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 归档文章（已发布 → 已归档）业务终点
     * POST /api/articles/{id}/archive
     */
    @PostMapping("/{id}/archive")
    public ResponseEntity<ApiResponse<Article>> archiveArticle(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        try {
            User currentUser = getCurrentUser(authHeader);
            Article article = articleService.archiveArticle(id, currentUser);
            return ResponseEntity.ok(ApiResponse.success("文章已归档", article));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 重新发布（已归档 → 已发布）
     * POST /api/articles/{id}/republish
     * 权限：仅管理员
     */
    @PostMapping("/{id}/republish")
    public ResponseEntity<ApiResponse<Article>> republishArticle(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        try {
            User admin = getCurrentUser(authHeader);
            Article article = articleService.republishArticle(id, admin);
            return ResponseEntity.ok(ApiResponse.success("文章已重新发布", article));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 获取我的文章列表（当前用户的所有文章）
     * GET /api/articles/my
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Article>>> getMyArticles(
            @RequestHeader("Authorization") String authHeader) {
        try {
            User currentUser = getCurrentUser(authHeader);
            List<Article> articles = articleService.getMyArticles(currentUser);
            return ResponseEntity.ok(ApiResponse.success(articles));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 获取我的草稿列表
     * GET /api/articles/my/drafts
     */
    @GetMapping("/my/drafts")
    public ResponseEntity<ApiResponse<List<Article>>> getMyDrafts(
            @RequestHeader("Authorization") String authHeader) {
        try {
            User currentUser = getCurrentUser(authHeader);
            List<Article> articles = articleService.getMyArticlesByStatus(currentUser, ArticleStatus.DRAFT);
            return ResponseEntity.ok(ApiResponse.success(articles));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 删除文章（仅草稿状态）
     * DELETE /api/articles/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteArticle(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        try {
            User currentUser = getCurrentUser(authHeader);
            articleService.deleteArticle(id, currentUser);
            return ResponseEntity.ok(ApiResponse.success("文章已删除", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    // ==================== 管理员接口 ====================

    /**
     * 管理员获取所有文章（含所有状态）
     * GET /api/articles/admin/all
     */
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<Article>>> getAllArticles(
            @RequestHeader("Authorization") String authHeader) {
        try {
            User admin = getCurrentUser(authHeader);
            if (!"ROLE_ADMIN".equals(admin.getRole())) {
                return ResponseEntity.status(403).body(ApiResponse.forbidden("无权访问"));
            }
            List<Article> articles = articleService.getAllArticles();
            return ResponseEntity.ok(ApiResponse.success(articles));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }

    /**
     * 管理员获取待审核文章
     * GET /api/articles/admin/pending
     */
    @GetMapping("/admin/pending")
    public ResponseEntity<ApiResponse<List<Article>>> getPendingArticles(
            @RequestHeader("Authorization") String authHeader) {
        try {
            User admin = getCurrentUser(authHeader);
            if (!"ROLE_ADMIN".equals(admin.getRole())) {
                return ResponseEntity.status(403).body(ApiResponse.forbidden("无权访问"));
            }
            List<Article> articles = articleService.getPendingReviewArticles();
            return ResponseEntity.ok(ApiResponse.success(articles));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
        }
    }
}
