# 配置说明文档

## Docker Compose 与 Application.yml 配置对应关系

### Docker Compose 配置 (docker-compose.yml)

```yaml
services:
  elasticsearch:
    ports:
      - "9200:9200"              # 端口映射
    environment:
      - xpack.security.enabled=false   # 禁用安全认证
      - discovery.type=single-node     # 单节点模式
```

### Application.yml 配置

```yaml
elasticsearch:
  host: localhost               # 对应docker-compose端口映射
  port: 9200                    # 对应docker-compose的9200:9200
  username:                     # xpack.security.enabled=false，无需认证
  password:                     # xpack.security.enabled=false，无需认证
  connect-timeout: 10           # 连接超时10秒
  socket-timeout: 30            # 套接字超时30秒
```

## 配置项说明

### 必需配置

| 配置项 | 值 | 说明 |
|-------|-----|------|
| host | localhost | ES服务地址，对应docker-compose的端口映射 |
| port | 9200 | ES服务端口 |

### 可选配置

| 配置项 | 默认值 | 说明 |
|-------|--------|------|
| username | 空 | 用户名（docker-compose中已禁用认证） |
| password | 空 | 密码（docker-compose中已禁用认证） |
| connect-timeout | 10 | 连接超时时间（秒） |
| socket-timeout | 30 | 套接字超时时间（秒） |

## 网络架构

```
┌─────────────────────────────────────────────────┐
│              Docker Network                     │
│  ┌──────────────────────────────────────────┐  │
│  │   es-demo (Elasticsearch Container)     │  │
│  │   内部端口: 9200                         │  │
│  │   映射: 9200:9200                       │  │
│  └──────────────────────────────────────────┘  │
│                   ↑                            │
│                   │ 端口映射                    │
│                   ↓                            │
└─────────────────────────────────────────────────┘
                   │
                   ↓
        ┌─────────────────────┐
        │  Spring Boot应用     │
        │  localhost:9200     │
        │  (backend项目)      │
        └─────────────────────┘
```

## 安全配置说明

当前Docker Compose配置：
- `xpack.security.enabled=false` - 安全认证已禁用
- 无需用户名密码即可连接

**生产环境建议：**
1. 启用安全认证：`xpack.security.enabled=true`
2. 配置用户名密码
3. 使用HTTPS加密传输
4. 配置防火墙规则

## 启动顺序

1. **启动Elasticsearch**
   ```bash
   cd /Users/hubin5/Projects/es-demo
   docker-compose up -d
   ```

2. **验证ES健康状态**
   ```bash
   curl http://localhost:9200/_cluster/health
   ```

3. **启动Spring Boot应用**
   ```bash
   cd backend
   mvn spring-boot:run
   ```

4. **验证连接**
   访问: http://localhost:8080/api/documents/index

## 常见问题

### 1. 连接拒绝

**问题**: `java.net.ConnectException: Connection refused`

**解决方案**:
- 确认Docker容器已启动: `docker-compose ps`
- 检查端口映射: `docker port es-demo`
- 确认ES健康: `curl http://localhost:9200`

### 2. 连接超时

**问题**: `java.net.SocketTimeoutException: connect timed out`

**解决方案**:
- 增加 `connect-timeout` 配置值
- 检查防火墙设置
- 确认ES服务已完全启动（可能需要等待30-60秒）

### 3. 认证失败

**问题**: `401 Authentication Exception`

**解决方案**:
- 当前配置已禁用认证，不应出现此问题
- 如果修改了docker-compose启用认证，需在application.yml中配置username和password

## 环境变量配置（可选）

如需通过环境变量配置，可创建 `application-local.yml`:

```yaml
elasticsearch:
  host: ${ES_HOST:localhost}
  port: ${ES_PORT:9200}
  username: ${ES_USERNAME:}
  password: ${ES_PASSWORD:}
```

启动时指定环境变量:
```bash
export ES_HOST=localhost
export ES_PORT=9200
mvn spring-boot:run
```
