package com.ice.eslearn.elastic.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import com.ice.eslearn.elastic.model.ArticleDocument;
import com.ice.eslearn.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文档服务类（示例）
 *
 * @author Ice
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final ElasticsearchClient elasticsearchClient;

    private static final String ARTICLE_INDEX = "articles";

    /**
     * 创建索引
     */
    public Boolean createIndex() {
        try {
            CreateIndexResponse response = elasticsearchClient.indices()
                .create(c -> c.index(ARTICLE_INDEX));
            log.info("索引创建成功: {}", response.index());
            return true;
        } catch (IOException e) {
            log.error("创建索引失败", e);
            throw new BizException("创建索引失败: " + e.getMessage());
        }
    }

    /**
     * 添加文档
     */
    public String indexDocument(ArticleDocument document) {
        try {
            IndexResponse response = elasticsearchClient.index(i -> i
                .index(ARTICLE_INDEX)
                .id(document.getId())
                .document(document)
            );
            log.info("文档索引成功: {}", response.id());
            return response.id();
        } catch (IOException e) {
            log.error("索引文档失败", e);
            throw new BizException("索引文档失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID获取文档
     */
    public ArticleDocument getDocument(String id) {
        try {
            GetResponse<ArticleDocument> response = elasticsearchClient.get(
                g -> g.index(ARTICLE_INDEX).id(id),
                ArticleDocument.class
            );

            if (response.found()) {
                return response.source();
            } else {
                throw new BizException("文档不存在: " + id);
            }
        } catch (IOException e) {
            log.error("获取文档失败", e);
            throw new BizException("获取文档失败: " + e.getMessage());
        }
    }

    /**
     * 删除文档
     */
    public Boolean deleteDocument(String id) {
        try {
            DeleteResponse response = elasticsearchClient.delete(
                d -> d.index(ARTICLE_INDEX).id(id)
            );
            log.info("文档删除成功: {}", response.id());
            return true;
        } catch (IOException e) {
            log.error("删除文档失败", e);
            throw new BizException("删除文档失败: " + e.getMessage());
        }
    }

    /**
     * 批量索引文档
     */
    public Boolean bulkIndex(List<ArticleDocument> documents) {
        try {
            List<BulkOperation> operations = documents.stream()
                .map(doc -> BulkOperation.of(b -> b
                    .index(idx -> idx
                        .index(ARTICLE_INDEX)
                        .id(doc.getId())
                        .document(doc)
                    )
                ))
                .collect(Collectors.toList());

            BulkResponse response = elasticsearchClient.bulk(
                b -> b.index(ARTICLE_INDEX).operations(operations)
            );

            if (response.errors()) {
                log.error("批量索引存在错误");
                return false;
            }

            log.info("批量索引成功，总数: {}", documents.size());
            return true;
        } catch (IOException e) {
            log.error("批量索引失败", e);
            throw new BizException("批量索引失败: " + e.getMessage());
        }
    }

    /**
     * 简单搜索
     */
    public List<ArticleDocument> search(String keyword) {
        try {
            SearchResponse<ArticleDocument> response = elasticsearchClient.search(
                s -> s
                    .index(ARTICLE_INDEX)
                    .query(q -> q
                        .multiMatch(m -> m
                            .fields("title", "content")
                            .query(keyword)
                        )
                    ),
                ArticleDocument.class
            );

            return response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
        } catch (IOException e) {
            log.error("搜索失败", e);
            throw new BizException("搜索失败: " + e.getMessage());
        }
    }
}
