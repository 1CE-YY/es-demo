# ES Demo - Elasticsearch 学习项目

基于 Docker + Spring Boot 3.5.9 + Elasticsearch 8.18.8 的完整学习项目

## 项目概览

本项目包含：
- ✅ Elasticsearch 8.18.8 (Docker部署)
- ✅ Kibana 8.18.8 (Docker部署)
- ✅ IK分词器 8.18.8 (中文分词)
- ✅ Spring Boot 3.5.9 后端应用
- ✅ 完整的项目骨架和示例代码

## 技术栈

| 组件 | 版本 | 说明 |
|-----|------|------|
| Elasticsearch | 8.18.8 | 搜索引擎 |
| Kibana | 8.18.8 | 数据可视化 |
| IK分词器 | 8.18.8 | 中文分词插件 |
| Spring Boot | 3.5.9 | Web框架 |
| Java | 21 | 开发语言 |
| Maven | 3.x | 构建工具 |

## 项目结构

```
es-demo/
├── docker-compose.yml              # Docker Compose配置
├── Dockerfile.es                   # Elasticsearch自定义镜像
├── .env                           # 环境变量配置
├── start.sh / start.bat           # 启动脚本
├── stop.sh / stop.bat             # 停止脚本
├── CONFIG.md                      # 配置详细说明
├── elasticsearch/
│   └── data/                      # ES数据目录
├── kibana/
│   └── data/                      # Kibana数据目录
└── backend/                       # Spring Boot后端项目
    ├── pom.xml
    ├── README.md
    └── src/
        └── main/
            ├── java/com/ice/eslearn/
            └── resources/
                └── application.yml
```

## 快速开始

### 一键启动（推荐）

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

### 手动启动

#### 1. 启动Elasticsearch和Kibana

```bash
cd /Users/hubin5/Projects/es-demo
docker-compose up -d
```

#### 2. 验证ES状态

```bash
# 检查ES健康状态
curl http://localhost:9200/_cluster/health?pretty

# 验证IK分词器
curl -X POST 'http://localhost:9200/_analyze' \
  -H 'Content-Type: application/json' \
  -d '{"analyzer": "ik_max_word", "text": "中华人民共和国国歌"}'
```

#### 3. 启动Spring Boot应用

```bash
cd backend
mvn spring-boot:run
```

## 访问地址

| 服务 | 地址 | 说明 |
|-----|------|------|
| Elasticsearch | http://localhost:9200 | 搜索引擎API |
| Kibana | http://localhost:5601 | 可视化界面 |
| Spring Boot | http://localhost:8080 | 后端服务 |

## API示例

### 创建索引
```bash
curl -X POST http://localhost:8080/api/documents/index
```

### 添加文档
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "id": "1",
    "title": "Elasticsearch入门教程",
    "content": "这是一篇关于Elasticsearch的入门教程",
    "author": "Ice",
    "category": "技术",
    "tags": ["elasticsearch", "搜索引擎"],
    "createTime": 1737456000000,
    "updateTime": 1737456000000
  }'
```

### 搜索文档
```bash
curl "http://localhost:8080/api/documents/search?keyword=Elasticsearch"
```

### 获取文档
```bash
curl http://localhost:8080/api/documents/1
```

## 配置说明

本项目已根据 `docker-compose.yml` 配置好所有相关文件：

- ✅ ElasticsearchConfig.java - 自动读取配置
- ✅ application.yml - ES连接配置
- ✅ 超时配置 - 连接/读取超时
- ✅ 日志配置 - DEBUG级别

详细配置说明请查看：[CONFIG.md](CONFIG.md)

## 常用命令

### Docker操作

```bash
# 启动服务
docker-compose up -d

# 查看状态
docker-compose ps

# 查看日志
docker-compose logs -f elasticsearch
docker-compose logs -f kibana

# 停止服务
docker-compose down

# 停止并删除数据
docker-compose down -v
```

### Maven操作

```bash
cd backend

# 编译
mvn clean install

# 运行
mvn spring-boot:run

# 打包
mvn clean package
```

## 后端开发

详细的开发文档请查看：[backend/README.md](backend/README.md)

### 项目结构

```
com.ice.eslearn
├── shared/                        # 共享组件
│   ├── api/                       # API响应封装
│   └── exception/                 # 异常处理
└── elastic/                       # ES相关
    ├── config/                    # 配置类
    ├── controller/                # 控制器
    ├── dto/                       # 数据传输对象
    ├── model/                     # 实体模型
    ├── service/                   # 业务服务
    └── support/                   # 支持类
```

## 学习路径

1. **基础操作** - 索引、文档CRUD
2. **搜索进阶** - 各种查询方式
3. **聚合分析** - 数据统计分析
4. **性能优化** - 索引设计、查询优化

## 故障排查

### ES无法启动

```bash
# 检查日志
docker-compose logs elasticsearch

# 确认数据目录权限
chmod 777 elasticsearch/data
```

### Kibana无法连接

```bash
# 等待ES完全启动（30-60秒）
curl http://localhost:9200/_cluster/health
```

### Spring Boot连接失败

```bash
# 确认ES已启动
curl http://localhost:9200

# 检查端口占用
lsof -i :9200
lsof -i :8080
```

## 参考资料

- [Elasticsearch官方文档](https://www.elastic.co/guide/en/elasticsearch/reference/current/index.html)
- [infinilabs/analysis-ik](https://github.com/infinilabs/analysis-ik)
- [Spring Boot官方文档](https://spring.io/projects/spring-boot)

## License

MIT License
