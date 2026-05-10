# 构建阶段
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# 复制Maven配置文件(使用阿里云镜像加速)
COPY settings.xml /root/.m2/settings.xml

# 复制POM文件
COPY pom.xml .

# 下载依赖(使用阿里云镜像,速度更快)
RUN mvn dependency:resolve -B

# 复制源代码并构建
COPY src ./src
RUN mvn package -DskipTests -B

# 运行阶段
FROM eclipse-temurin:17-jre
WORKDIR /app

# 复制构建产物
COPY --from=build /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]
