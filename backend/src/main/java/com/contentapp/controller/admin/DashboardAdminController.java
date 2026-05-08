package com.contentapp.controller.admin;

import com.contentapp.dto.ApiResponse;
import com.contentapp.dto.DashboardDTO.*;
import com.contentapp.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardAdminController {
    
    private final DashboardService dashboardService;
    
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStats>> getStats() {
        DashboardStats stats = dashboardService.getStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/recent-activity")
    public ResponseEntity<ApiResponse<List<RecentActivity>>> getRecentActivity() {
        List<RecentActivity> activity = dashboardService.getRecentActivity();
        return ResponseEntity.ok(ApiResponse.success(activity));
    }
    
    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<List<PopularArticle>>> getPopularArticles() {
        List<PopularArticle> articles = dashboardService.getPopularArticles();
        return ResponseEntity.ok(ApiResponse.success(articles));
    }
}