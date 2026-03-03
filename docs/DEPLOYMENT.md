# 模型服务体验平台 - 部署指南

## 环境要求

### 必需环境

- **JDK**: 17 或更高版本
- **Maven**: 3.6+ (用于构建)
- **操作系统**: Windows / Linux / macOS

### 端口要求

- 默认端口: `8080`
- H2数据库控制台: `8080/h2-console`

---

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd model-platform
```

### 2. 构建项目

```bash
mvn clean package -DskipTests
```

### 3. 运行应用

```bash
java -jar target/model-platform-1.0.0.jar
```

### 4. 访问应用

- 应用首页: http://localhost:8080
- H2控制台: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/model-platform`
  - 用户名: `sa`
  - 密码: (空)

---

## 配置说明

### application.yml 配置项

```yaml
# 服务器配置
server:
  port: 8080

# 数据库配置 (H2)
spring:
  datasource:
    url: jdbc:h2:file:./data/model-platform
    username: sa
    password:

# 加密密钥 (生产环境请修改)
encryption:
  secret-key: YourSecretKeyHere

# 外部API超时配置
external-api:
  timeout:
    connect: 30000
    read: 60000
```

### 环境变量配置

生产环境建议通过环境变量配置敏感信息：

```bash
# Linux/macOS
export ENCRYPTION_SECRET_KEY=your-production-secret-key
export SERVER_PORT=8080

# Windows
set ENCRYPTION_SECRET_KEY=your-production-secret-key
set SERVER_PORT=8080
```

---

## 生产部署

### 方式一: 直接运行JAR

```bash
# 构建
mvn clean package -DskipTests

# 运行 (后台运行)
nohup java -jar target/model-platform-1.0.0.jar > app.log 2>&1 &
```

### 方式二: Systemd服务 (Linux)

1. 创建服务文件 `/etc/systemd/system/model-platform.service`:

```ini
[Unit]
Description=Model Service Platform
After=network.target

[Service]
Type=simple
User=app
WorkingDirectory=/opt/model-platform
ExecStart=/usr/bin/java -jar model-platform-1.0.0.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

2. 启动服务:

```bash
sudo systemctl daemon-reload
sudo systemctl enable model-platform
sudo systemctl start model-platform
```

### 方式三: Docker部署

1. 创建Dockerfile:

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/model-platform-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

2. 构建并运行:

```bash
# 构建
docker build -t model-platform:1.0.0 .

# 运行
docker run -d -p 8080:8080 -v ./data:/app/data --name model-platform model-platform:1.0.0
```

---

## 数据备份

### H2数据库备份

```bash
# 备份数据文件
cp -r ./data ./data-backup-$(date +%Y%m%d)

# 或使用H2脚本导出
java -cp h2.jar org.h2.tools.Script -url jdbc:h2:file:./data/model-platform -user sa -script backup.sql
```

### 定时备份脚本

```bash
#!/bin/bash
# backup.sh
BACKUP_DIR="/backup/model-platform"
DATE=$(date +%Y%m%d_%H%M%S)

mkdir -p $BACKUP_DIR
cp -r ./data $BACKUP_DIR/data_$DATE

# 保留最近7天的备份
find $BACKUP_DIR -name "data_*" -mtime +7 -exec rm -rf {} \;
```

---

## 健康检查

### 应用健康检查

```bash
# 检查应用是否运行
curl http://localhost:8080/api/channels

# 检查H2数据库连接
curl http://localhost:8080/h2-console
```

### JVM监控

```bash
# 查看Java进程
jps -l

# 查看JVM状态
jstat -gc <pid>
jstat -gcutil <pid>
```

---

## 常见问题

### 1. 端口被占用

```bash
# 查看端口占用
netstat -tlnp | grep 8080

# 或修改端口
java -jar target/model-platform-1.0.0.jar --server.port=8081
```

### 2. 数据库连接失败

确保data目录有写入权限：
```bash
mkdir -p ./data
chmod 755 ./data
```

### 3. 内存不足

调整JVM内存参数：
```bash
java -Xms512m -Xmx1024m -jar target/model-platform-1.0.0.jar
```

---

## 性能优化建议

### JVM参数优化

```bash
java -Xms512m \
     -Xmx1024m \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar target/model-platform-1.0.0.jar
```

### 连接池配置

如需更高并发，可切换到MySQL/PostgreSQL并配置连接池：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/model_platform
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
```

---

## 安全建议

1. **修改默认密钥**: 生产环境必须修改`encryption.secret-key`
2. **关闭H2控制台**: 设置`spring.h2.console.enabled=false`
3. **使用HTTPS**: 配置SSL证书
4. **限制访问**: 使用防火墙限制端口访问
5. **定期备份**: 设置自动备份任务