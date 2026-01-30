package com.ice.eslearn.elastic.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品文档实体（items 索引）
 *
 * <p>
 * 对应 {@code EsTest.MAPPING_TEMPLATE} 中的 mappings.properties。
 * 该项目目前使用 Elasticsearch Java API Client（{@code ElasticsearchClient}）直接序列化/反序列化，
 * 所以这里保持为简单 POJO（不引入 Spring Data Elasticsearch 的 @Document 等注解）。
 * </p>
 *
 * @author Ice
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemDocument {

    /**
     * 商品ID（keyword）
     */
    private String id;

    /**
     * 商品名称（text, analyzer=ik_max_word）
     */
    private String name;

    /**
     * 价格（integer）
     */
    private Integer price;

    /**
     * 库存（integer）
     */
    private Integer stock;

    /**
     * 图片地址（keyword，index=false）
     */
    private String image;

    /**
     * 分类（keyword）
     */
    private String category;

    /**
     * 品牌（keyword）
     */
    private String brand;

    /**
     * 销量（integer）
     */
    private Integer sold;

    /**
     * 评论数（integer，index=false）
     */
    private Integer commentCount;

    /**
     * 是否广告（boolean）
     */
    private Boolean isAD;

    /**
     * 更新时间（date）
     *
     * <p>与 {@link com.ice.eslearn.elastic.model.ArticleDocument} 一致，使用 epoch millis 存储/传输。</p>
     */
    private Long updateTime;
}
