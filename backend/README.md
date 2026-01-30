# ES Learn Backend

基于 Spring Boot 3.5.9 + Elasticsearch 8.18.8 的学习项目

## 技术栈

- Java 21
- Spring Boot 3.5.9
- Elasticsearch 8.18.8
- Maven

## 项目结构

```
com.ice.eslearn
├── EsLearnApplication              # 主启动类
├── shared                           # 共享组件
│   ├── api
│   │   ├── ApiResponse              # 统一响应结构
│   │   └── PageResponse             # 分页响应结构
│   └── exception
│       ├── BizException             # 业务异常
│       └── GlobalExceptionHandler  # 全局异常处理
└── elastic                          # ES相关
    ├── config
    │   └── ElasticsearchConfig      # ES配置
    ├── controller
    │   └── DocumentController       # 文档操作示例
    ├── dto                          # 数据传输对象
    │   ├── request
    │   └── response
    ├── model
    │   └── ArticleDocument          # 文章文档实体
    ├── service
    │   └── DocumentService          # 文档服务
    └── support                      # 支持类
```

## 快速开始

### 方式一：使用启动脚本（推荐）

**Linux/macOS:**
```bash
cd /Users/hubin5/Projects/es-demo
./start.sh
```

**Windows:**
```cmd
cd C:\Users\hubin5\Projects\es-demo
start.bat
```

启动脚本会自动：
1. 检查Docker环境
2. 启动Elasticsearch和Kibana
3. 等待ES就绪
4. 启动Spring Boot应用

### 方式二：手动启动

#### 1. 启动Elasticsearch

确保ES已通过Docker启动：

```bash
cd /Users/hubin5/Projects/es-demo
docker-compose up -d
```

#### 2. 验证ES状态

```bash
curl http://localhost:9200/_cluster/health
```

#### 3. 编译项目

```bash
cd backend
mvn clean install
```

#### 4. 运行项目

```bash
mvn spring-boot:run
```

或直接运行主类：
```
EsLearnApplication
```

### 停止服务

**Linux/macOS:**
```bash
./stop.sh
```

**Windows:**
```cmd
stop.bat
```

### 4. 测试API

#### 创建索引
```bash
curl -X POST http://localhost:8080/api/documents/index
```

#### 添加文档
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "id": "1",
    "title": "Elasticsearch入门",
    "content": "这是一篇关于Elasticsearch的入门文章",
    "author": "Ice",
    "category": "技术",
    "tags": ["elasticsearch", "搜索"],
    "createTime": 1737456000000,
    "updateTime": 1737456000000
  }'
```

#### 搜索文档
```bash
curl "http://localhost:8080/api/documents/search?keyword=Elasticsearch"
```

#### 获取文档
```bash
curl http://localhost:8080/api/documents/1
```

## 配置说明

`application.yml` 已根据 docker-compose.yml 配置完成：

```yaml
elasticsearch:
  host: localhost                 # 对应docker-compose的端口映射 9200:9200
  port: 9200                      # 对应docker-compose中ports配置
  username:                       # docker-compose中 xpack.security.enabled=false
  password:                       # docker-compose中 xpack.security.enabled=false
  connect-timeout: 10            # 连接超时10秒
  socket-timeout: 30             # 套接字超时30秒
```

详细的配置说明请参考：[CONFIG.md](../CONFIG.md)

## 下一步开发建议

### 功能扩展

1. **IndexController** - 索引管理
   - 创建/删除索引
   - 查看索引映射
   - 索引设置管理

2. **SearchController** - 高级搜索
   - 复杂查询（bool、match、range等）
   - 分页排序
   - 高亮显示
   - 聚合统计

3. **AggregateController** - 聚合分析
   - Terms聚合
   - Date Histogram
   - Metric聚合

4. **Support类**
   - EsQueryBuilder - 查询构建器
   - EsResponseMapper - 响应映射器
   - EsConstants - 常量定义

### DTO完善

创建完整的Request/Response DTO：

```java
// request/
- IndexCreateRequest.java
- DocumentUpsertRequest.java
- BulkUpsertRequest.java
- SearchRequest.java
- AggregateRequest.java

// response/
- IndexInfoResponse.java
- DocumentGetResponse.java
- SearchHitResponse.java
- SearchResponse.java
- AggregateResponse.java
```

## 参考资料

- [Elasticsearch Java Client](https://www.elastic.co/guide/en/elasticsearch/client/java-api-client/current/index.html)
- [Spring Boot官方文档](https://spring.io/projects/spring-boot)
