package com.blog.config;

import com.blog.model.Article;
import com.blog.model.ArticleStatus;
import com.blog.model.User;
import com.blog.repository.ArticleRepository;
import com.blog.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 数据初始化器 - 创建默认管理员账户和示例数据
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(UserRepository userRepository, ArticleRepository articleRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

                // 创建管理员账户
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setEmail("admin@blog.com");
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);

                // 创建普通用户
                User user = new User();
                user.setUsername("user");
                user.setPassword(encoder.encode("user123"));
                user.setEmail("user@blog.com");
                user.setRole("ROLE_USER");
                userRepository.save(user);

                // 创建示例文章
                Article article1 = new Article();
                article1.setTitle("欢迎使用个人博客系统");
                article1.setContent("这是一个基于 Spring Boot + Vue.js 的个人博客系统。\n\n"
                        + "## 功能特性\n\n"
                        + "- 用户注册/登录\n"
                        + "- 文章管理（创建/编辑/删除）\n"
                        + "- 文章审核流程（草稿→待审核→已发布→归档）\n"
                        + "- 权限控制（普通用户/管理员）\n\n"
                        + "## 文章生命周期\n\n"
                        + "1. **草稿** - 作者创建文章\n"
                        + "2. **待审核** - 作者提交审核\n"
                        + "3. **已发布** - 管理员审核通过\n"
                        + "4. **已归档** - 文章归档保存");
                article1.setSummary("博客系统的功能介绍和使用说明");
                article1.setCategory("公告");
                article1.setAuthor(admin);
                article1.setStatus(ArticleStatus.PUBLISHED);
                article1.setReviewer(admin);
                article1.setPublishedAt(java.time.LocalDateTime.now());
                articleRepository.save(article1);

                Article article2 = new Article();
                article2.setTitle("Spring Boot 入门教程");
                article2.setContent("## Spring Boot 简介\n\n"
                        + "Spring Boot 是 Spring 框架的扩展，它简化了 Spring 应用的初始搭建和开发过程。\n\n"
                        + "## 核心特性\n\n"
                        + "- 自动配置\n"
                        + "- 起步依赖\n"
                        + "- Actuator 监控\n"
                        + "- 嵌入式服务器\n\n"
                        + "## 快速开始\n\n"
                        + "```java\n"
                        + "@SpringBootApplication\n"
                        + "public class Application {\n"
                        + "    public static void main(String[] args) {\n"
                        + "        SpringApplication.run(Application.class, args);\n"
                        + "    }\n"
                        + "}\n"
                        + "```");
                article2.setSummary("Spring Boot 框架入门指南");
                article2.setCategory("技术");
                article2.setAuthor(admin);
                article2.setStatus(ArticleStatus.PUBLISHED);
                article2.setReviewer(admin);
                article2.setPublishedAt(java.time.LocalDateTime.now());
                articleRepository.save(article2);

                System.out.println("========== 数据初始化完成 ==========");
                System.out.println("管理员账户: admin / admin123");
                System.out.println("普通用户:   user  / user123");
            }
        };
    }
}
