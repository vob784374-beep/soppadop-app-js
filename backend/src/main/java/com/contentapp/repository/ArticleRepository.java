package com.contentapp.repository;

import com.contentapp.entity.Article;
import com.contentapp.entity.User;
import com.contentapp.entity.Content.ContentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    Page<Article> findByAuthor(User author, Pageable pageable);
    
    Page<Article> findByContentCategoryId(Long categoryId, Pageable pageable);
    
    @Query("SELECT a FROM Article a WHERE a.content.status = :status AND (:categoryId IS NULL OR a.content.category.id = :categoryId)")
    Page<Article> findByContentStatusAndCategory(@Param("status") ContentStatus status, 
                                          @Param("categoryId") Long categoryId, 
                                          Pageable pageable);
    
    @Query("SELECT a FROM Article a WHERE a.content.status = 'PUBLISHED' ORDER BY a.viewCount DESC")
    List<Article> findTopByViewCount(Pageable pageable);
    
    @Query("SELECT a FROM Article a WHERE a.content.status = 'PUBLISHED' ORDER BY a.createdAt DESC")
    List<Article> findLatestPublished(Pageable pageable);
    
    @Query("SELECT COUNT(a) FROM Article a WHERE a.content.status = :status")
    long countByContentStatus(ContentStatus status);
}