package com.blog.repository;

import com.blog.model.Article;
import com.blog.model.ArticleStatus;
import com.blog.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 文章数据访问层
 */
@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** 查询某作者的所有文章 */
    List<Article> findByAuthorOrderByCreatedAtDesc(User author);

    /** 查询某作者特定状态的文章 */
    List<Article> findByAuthorAndStatusOrderByUpdatedAtDesc(User author, ArticleStatus status);

    /** 查询所有已发布文章（公开列表） */
    List<Article> findByStatusOrderByPublishedAtDesc(ArticleStatus status);

    /** 查询所有待审核文章（管理员可见） */
    List<Article> findByStatusOrderByUpdatedAtDesc(ArticleStatus status);

    /** 按分类查询已发布文章 */
    List<Article> findByCategoryAndStatusOrderByPublishedAtDesc(String category, ArticleStatus status);

    /** 管理员查询所有文章 */
    List<Article> findAllByOrderByCreatedAtDesc();
}
