package com.ice.eslearn;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import co.elastic.clients.json.JsonData;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ice.eslearn.common.exception.BizException;
import com.ice.eslearn.elastic.model.ItemDocument;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@SpringBootTest
public class EsTest {

    static final String MAPPING_TEMPLATE = "{\n" +
            "  \"mappings\": {\n" +
            "    \"properties\": {\n" +
            "      \"id\": {\n" +
            "        \"type\": \"keyword\"\n" +
            "      },\n" +
            "      \"name\":{\n" +
            "        \"type\": \"text\",\n" +
            "        \"analyzer\": \"ik_max_word\"\n" +
            "      },\n" +
            "      \"price\":{\n" +
            "        \"type\": \"integer\"\n" +
            "      },\n" +
            "      \"stock\":{\n" +
            "        \"type\": \"integer\"\n" +
            "      },\n" +
            "      \"image\":{\n" +
            "        \"type\": \"keyword\",\n" +
            "        \"index\": false\n" +
            "      },\n" +
            "      \"category\":{\n" +
            "        \"type\": \"keyword\"\n" +
            "      },\n" +
            "      \"brand\":{\n" +
            "        \"type\": \"keyword\"\n" +
            "      },\n" +
            "      \"sold\":{\n" +
            "        \"type\": \"integer\"\n" +
            "      },\n" +
            "      \"commentCount\":{\n" +
            "        \"type\": \"integer\",\n" +
            "        \"index\": false\n" +
            "      },\n" +
            "      \"isAD\":{\n" +
            "        \"type\": \"boolean\"\n" +
            "      },\n" +
            "      \"updateTime\":{\n" +
            "        \"type\": \"date\"\n" +
            "      }\n" +
            "    }\n" +
            "  }\n" +
            "}";

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Test
    public void createIndexTest() {
        try {
            CreateIndexResponse response = elasticsearchClient.indices()
                    .create(c -> c.index("items")
                            .withJson(new StringReader(MAPPING_TEMPLATE))
                    );
            log.info("索引创建成功: {}", response.index());
        } catch (Exception e) {
            log.error("创建索引失败", e);
            throw new BizException("创建索引失败: " + e.getMessage());
        }
    }

    @Test
    public void deleteIndexTest() {
        try {
            elasticsearchClient.indices().delete(d -> d.index("items"));
            log.info("索引删除成功");
        } catch (Exception e) {
            log.error("删除索引失败", e);
            throw new BizException("删除索引失败: " + e.getMessage());
        }
    }

    @Test
    public void testExistIndex() {
        try {
            boolean exists = elasticsearchClient.indices().exists(e -> e.index("items")).value();
            log.info("索引是否存在: {}", exists);
        } catch (Exception e) {
            log.error("检查索引是否存在失败", e);
            throw new BizException("检查索引是否存在失败: " + e.getMessage());
        }
    }

    @Test
    public void testAddDocument() {
        try {
            ItemDocument item = ItemDocument.builder()
                    .id("1")
                    .name("测试商品")
                    .price(100)
                    .stock(50)
                    .image("http://example.com/image.jpg")
                    .category("电子产品")
                    .brand("测试品牌")
                    .sold(10)
                    .commentCount(5)
                    .isAD(false)
                    .build();

            IndexRequest<ItemDocument> request = IndexRequest.of(i -> i
                    .index("items")
                    .id(item.getId())
                    .document(item)
            );

            elasticsearchClient.index(request);
            log.info("文档添加成功: {}", item.getId());
        } catch (Exception e) {
            log.error("添加文档失败", e);
            throw new BizException("添加文档失败: " + e.getMessage());
        }
    }

    @Test
    public void testGetDocument() {
        try {
            GetResponse<ItemDocument> response = elasticsearchClient.get(g -> g
                    .index("items")
                    .id("1"), ItemDocument.class);
            if (response.found()) {
                ItemDocument item = response.source();
                ObjectMapper mapper = new ObjectMapper();
                String itemJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(item);
                log.info("获取到的文档: {}", itemJson);
            } else {
                log.info("文档未找到");
            }
        } catch (Exception e) {
            log.error("获取文档失败", e);
            throw new BizException("获取文档失败: " + e.getMessage());
        }
    }

    @Test
    public void testDeleteDocument() {
        try {
            elasticsearchClient.delete(d -> d
                    .index("items")
                    .id("1"));
            log.info("文档删除成功: {}", "1");
        } catch (Exception e) {
            log.error("删除文档失败", e);
            throw new BizException("删除文档失败: " + e.getMessage());
        }
    }

    @Test
    public void testUpdateDocument() {
        try {
            // 创建只包含需要更新字段的文档对象
            ItemDocument updateDoc = ItemDocument.builder()
                    .price(150)
                    .stock(30)
                    .build();

            elasticsearchClient.update(u -> u
                    .index("items")
                    .id("1")
                    .doc(updateDoc), ItemDocument.class);
            log.info("文档更新成功: {}", "1");
        } catch (Exception e) {
            log.error("更新文档失败", e);
            throw new BizException("更新文档失败: " + e.getMessage());
        }
    }

    @Test
    public void testBulkInsertDocuments() {
        try {
            // 构建批量操作列表
            List<BulkOperation> operations = new ArrayList<>();

            for (int i = 2; i <= 10; i++) {
                ItemDocument item = ItemDocument.builder()
                        .id(String.valueOf(i))
                        .name("测试商品" + i)
                        .price(100 + i)
                        .stock(50 + i)
                        .image("http://example.com/image" + i + ".jpg")
                        .category("电子产品")
                        .brand("测试品牌")
                        .sold(10 + i)
                        .commentCount(5 + i)
                        .isAD(i % 2 == 0)
                        .build();

                // 创建批量操作
                BulkOperation operation = BulkOperation.of(b -> b
                        .index(idx -> idx
                                .index("items")
                                .id(item.getId())
                                .document(item)
                        )
                );

                operations.add(operation);
            }

            // 执行批量操作
            BulkResponse response = elasticsearchClient.bulk(b -> b.operations(operations));

            // 检查是否有错误
            if (response.errors()) {
                log.error("批量插入部分文档失败");
                response.items().forEach(item -> {
                    if (item.error() != null) {
                        log.error("文档 {} 插入失败: {}", item.id(), item.error().reason());
                    }
                });
            } else {
                log.info("批量插入成功，共插入 {} 个文档", operations.size());
            }
        } catch (Exception e) {
            log.error("批量添加文档失败", e);
            throw new BizException("批量添加文档失败: " + e.getMessage());
        }
    }

    @Test
    public void testSearchDocument() {
        try {
            // 构建查询条件
            Query matchQuery = Query.of(q -> q
                    .match(m -> m
                            .field("name")
                            .query("测试商品")
                    )
            );

            Query termQuery = Query.of(q -> q
                    .term(t -> t
                            .field("category")
                            .value("电子产品")
                    )
            );

            // 使用 NumberRangeQuery 构建数值范围查询
            Query rangeQuery = Query.of(q -> q
                    .range(r -> r
                            .number(nr -> nr
                                    .field("price")
                                    .gte(100.0)
                                    .lte(150.0)
                            )
                    )
            );

            // 组合查询
            Query boolQuery = Query.of(q -> q
                    .bool(b -> b
                            .must(matchQuery)
                            .filter(termQuery, rangeQuery)
                    )
            );

            // 构建搜索请求
            SearchRequest searchRequest = SearchRequest.of(s -> s
                    .index("items")
                    .query(boolQuery)
                    .from(0)
                    .size(10)
                    .sort(sort -> sort
                            .field(f -> f
                                    .field("price")
                                    .order(SortOrder.Desc)
                            )
                    )
                    .highlight(h -> h
                            .fields("name", hf -> hf
                                    .preTags("<em>")
                                    .postTags("</em>")
                            )
                    )
            );

            // 执行搜索
            SearchResponse<ItemDocument> response = elasticsearchClient.search(searchRequest, ItemDocument.class);

            // 处理搜索结果
            log.info("总命中数: {}", response.hits().total().value());
            log.info("本次返回数量: {}", response.hits().hits().size());

            ObjectMapper mapper = new ObjectMapper();
            response.hits().hits().forEach(hit -> {
                try {
                    ItemDocument item = hit.source();
                    String itemJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(item);
                    log.info("文档ID: {}", hit.id());
                    log.info("文档内容: {}", itemJson);

                    // 输出高亮结果
                    if (hit.highlight() != null && hit.highlight().containsKey("name")) {
                        log.info("高亮名称: {}", hit.highlight().get("name"));
                    }
                } catch (Exception e) {
                    log.error("处理搜索结果失败", e);
                }
            });

        } catch (Exception e) {
            log.error("搜索文档失败", e);
            throw new BizException("搜索文档失败: " + e.getMessage());
        }
    }

}
