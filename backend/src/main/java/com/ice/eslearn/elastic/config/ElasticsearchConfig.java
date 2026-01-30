package com.ice.eslearn.elastic.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch配置类
 *
 * @author Ice
 * @version 1.0.0
 */
@Configuration
public class ElasticsearchConfig {

    @Value("${elasticsearch.host}")
    private String host;

    @Value("${elasticsearch.port}")
    private int port;

    @Value("${elasticsearch.username:}")
    private String username;

    @Value("${elasticsearch.password:}")
    private String password;

    @Value("${elasticsearch.connect-timeout:10}")
    private int connectTimeout;

    @Value("${elasticsearch.socket-timeout:30}")
    private int socketTimeout;

    @Bean
    public RestClient restClient() {
        org.elasticsearch.client.RestClientBuilder builder = RestClient.builder(new HttpHost(host, port, "http"));

        // 配置超时时间
        builder.setRequestConfigCallback(requestConfigBuilder -> requestConfigBuilder
            .setConnectTimeout(connectTimeout * 1000)  // 转换为毫秒
            .setSocketTimeout(socketTimeout * 1000)    // 转换为毫秒
        );

        // 如果配置了用户名和密码，则添加认证
        if (username != null && !username.isEmpty()) {
            var credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(
                AuthScope.ANY,
                new UsernamePasswordCredentials(username, password)
            );
            builder.setHttpClientConfigCallback(httpClientBuilder ->
                httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider)
            );
        }

        return builder.build();
    }

    @Bean
    public ElasticsearchClient elasticsearchClient() {
        RestClientTransport transport = new RestClientTransport(
            restClient(),
            new JacksonJsonpMapper()
        );
        return new ElasticsearchClient(transport);
    }
}
