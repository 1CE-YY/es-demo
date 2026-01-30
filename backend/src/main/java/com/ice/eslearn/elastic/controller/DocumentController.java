package com.ice.eslearn.elastic.controller;

import com.ice.eslearn.elastic.model.ArticleDocument;
import com.ice.eslearn.elastic.service.DocumentService;
import com.ice.eslearn.common.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文档控制器（示例）
 *
 * @author Ice
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    /**
     * 创建索引
     */
    @PostMapping("/index")
    public ApiResponse<Boolean> createIndex() {
        return ApiResponse.success(documentService.createIndex());
    }

    /**
     * 添加文档
     */
    @PostMapping
    public ApiResponse<String> indexDocument(@RequestBody ArticleDocument document) {
        String id = documentService.indexDocument(document);
        return ApiResponse.success("文档索引成功", id);
    }

    /**
     * 获取文档
     */
    @GetMapping("/{id}")
    public ApiResponse<ArticleDocument> getDocument(@PathVariable String id) {
        return ApiResponse.success(documentService.getDocument(id));
    }

    /**
     * 删除文档
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> deleteDocument(@PathVariable String id) {
        return ApiResponse.success(documentService.deleteDocument(id));
    }

    /**
     * 批量索引
     */
    @PostMapping("/bulk")
    public ApiResponse<Boolean> bulkIndex(@RequestBody List<ArticleDocument> documents) {
        return ApiResponse.success(documentService.bulkIndex(documents));
    }

    /**
     * 搜索文档
     */
    @GetMapping("/search")
    public ApiResponse<List<ArticleDocument>> search(@RequestParam String keyword) {
        return ApiResponse.success(documentService.search(keyword));
    }
}
