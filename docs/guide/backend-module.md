# 二次开发（上）：后端模块

本指南以**资产台账**为例，带你在仓库中新增独立业务模块 `asset-ledger`（Java 包名 `com.example.asset`），完成建表、分页查询与新增接口。开始前请先按[本地开发](local-development.md)跑通前后端联调。

完成后将得到以下文件结构：

```text
asset-ledger/
├── pom.xml
└── src/main/
    ├── java/com/example/asset/
    │   ├── controller/AssetController.java
    │   ├── dto/CreateAssetRequest.java
    │   ├── entity/Asset.java
    │   ├── mapper/AssetMapper.java
    │   └── service/AssetService.java
    └── resources/mapper/
        └── AssetMapper.xml          # 仅编写自定义 SQL 时需要
pig-boot/src/main/resources/db/migration/
└── V2__create_asset_ledger.sql
```

> [!IMPORTANT]
> 本仓库在 Maven `validate` 阶段强制执行 Checkstyle：**禁止声明 `record`、嵌套类型（含匿名类）和 `var`**，自定义 SQL 必须写在 XML 中。下文示例均已按规范编写，细节见[开发约定](conventions.md)。

## 1. 创建并挂载 Maven 模块

在仓库根目录新建 `asset-ledger/pom.xml`，继承根 POM。核心依赖的版本均由 [pig-common-bom](../../pig-common/pig-common-bom/pom.xml) 和 Spring Boot 统一管理，`lombok` 也会从根 POM 继承：

```xml
<!-- asset-ledger/pom.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.pig4cloud</groupId>
        <artifactId>pig</artifactId>
        <version>4.2.0</version>
    </parent>

    <artifactId>asset-ledger</artifactId>
    <packaging>jar</packaging>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot4-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.pig4cloud</groupId>
            <artifactId>pig-common-data</artifactId>
        </dependency>
        <dependency>
            <groupId>com.pig4cloud</groupId>
            <artifactId>pig-common-security</artifactId>
        </dependency>
    </dependencies>
</project>
```

在仓库根目录 [pom.xml](../../pom.xml) 的 `<modules>` 中登记新模块，让 Maven 参与构建：

```xml
<!-- pom.xml -->
<modules>
    <module>pig-auth</module>
    <module>pig-upms</module>
    <module>pig-common</module>
    <module>pig-visual</module>
    <module>asset-ledger</module>
    <module>pig-boot</module>
</modules>
```

在 [pig-boot/pom.xml](../../pig-boot/pom.xml) 的 `<dependencies>` 中引入该模块，让单体入口在运行时加载它：

```xml
<!-- pig-boot/pom.xml -->
<dependency>
    <groupId>com.pig4cloud</groupId>
    <artifactId>asset-ledger</artifactId>
    <version>${project.version}</version>
</dependency>
```

## 2. 扩展包扫描范围

由于业务代码使用了自有包名 `com.example.asset`，需要在 [PigBootApplication.java](../../pig-boot/src/main/java/com/pig4cloud/pig/PigBootApplication.java) 中显式声明组件与 Mapper 扫描范围，同时保留底座包 `com.pig4cloud.pig` 和既有启用注解：

```java
// pig-boot/src/main/java/com/pig4cloud/pig/PigBootApplication.java
package com.pig4cloud.pig;

import com.pig4cloud.pig.common.datasource.annotation.EnableDynamicDataSource;
import com.pig4cloud.pig.common.security.annotation.EnablePigResourceServer;
import com.pig4cloud.pig.common.swagger.annotation.EnableOpenApi;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableDynamicDataSource
@EnableOpenApi
@EnablePigResourceServer
@SpringBootApplication(scanBasePackages = { "com.pig4cloud.pig", "com.example.asset" })
@MapperScan(basePackages = { "com.pig4cloud.pig", "com.example.asset.mapper" }, annotationClass = Mapper.class)
public class PigBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(PigBootApplication.class, args);
    }

}
```

## 3. 新增建表迁移脚本

先确认 [pig-boot/src/main/resources/db/migration](../../pig-boot/src/main/resources/db/migration/) 中当前最大版本号，再用下一个未占用版本创建脚本（下文以 `V2` 为例）：

```sql
-- pig-boot/src/main/resources/db/migration/V2__create_asset_ledger.sql
CREATE TABLE asset_ledger (
    asset_id BIGINT NOT NULL COMMENT '资产 ID',
    asset_code VARCHAR(64) NOT NULL COMMENT '资产编号',
    asset_name VARCHAR(128) NOT NULL COMMENT '资产名称',
    PRIMARY KEY (asset_id),
    UNIQUE KEY uk_asset_ledger_code (asset_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资产台账';
```

> [!TIP]
> 如果你打算一口气完成前端接入，可以先暂缓重启后端，在[下一篇](frontend-page.md#4-初始化菜单与按钮权限)把菜单 SQL 直接追加到同一个 `V2__create_asset_ledger.sql` 中再统一执行迁移。

## 4. 编写实体、请求对象与 Mapper

### 实体类

仓库默认主键策略为 `auto`，使用雪花 ID 时显式指定 `IdType.ASSIGN_ID`：

```java
// asset-ledger/src/main/java/com/example/asset/entity/Asset.java
package com.example.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("asset_ledger")
public class Asset {

    @TableId(value = "asset_id", type = IdType.ASSIGN_ID)
    private Long assetId;

    private String assetCode;

    private String assetName;

}
```

### 新增请求 DTO

使用顶层 POJO 配合 Bean Validation 校验输入。参数不合法时，仓库内置的 `GlobalBizExceptionHandler` 会自动拦截 `MethodArgumentNotValidException` 并返回 `R.failed(...)`：

```java
// asset-ledger/src/main/java/com/example/asset/dto/CreateAssetRequest.java
package com.example.asset.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateAssetRequest {

    @NotBlank(message = "资产编号不能为空")
    @Size(max = 64, message = "资产编号不能超过 64 个字符")
    private String assetCode;

    @NotBlank(message = "资产名称不能为空")
    @Size(max = 128, message = "资产名称不能超过 128 个字符")
    private String assetName;

}
```

### Mapper 接口（与可选 XML）

基础分页和插入直接复用 MyBatis-Plus 的 `BaseMapper<Asset>`：

```java
// asset-ledger/src/main/java/com/example/asset/mapper/AssetMapper.java
package com.example.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.asset.entity.Asset;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AssetMapper extends BaseMapper<Asset> {

}
```

后续需要自定义 SQL 时，在 `asset-ledger/src/main/resources/mapper/AssetMapper.xml` 编写（不要建更深子目录，[application.yml](../../pig-boot/src/main/resources/application.yml) 默认扫描 `classpath*:/mapper/*Mapper.xml`）：

```xml
<!-- asset-ledger/src/main/resources/mapper/AssetMapper.xml（按需创建） -->
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.example.asset.mapper.AssetMapper">

    <select id="selectByCode" resultType="com.example.asset.entity.Asset">
        SELECT asset_id, asset_code, asset_name
        FROM asset_ledger
        WHERE asset_code = #{assetCode}
    </select>

</mapper>
```

复杂查询可对照仓库已有实现：[SysPostMapper.java](../../pig-upms/pig-upms-biz/src/main/java/com/pig4cloud/pig/admin/mapper/SysPostMapper.java) 与 [SysPostMapper.xml](../../pig-upms/pig-upms-biz/src/main/resources/mapper/SysPostMapper.xml)。

## 5. 编写 Service 与 Controller

### Service

分页查询按 `asset_id` 升序保证顺序稳定；新增写入依赖数据库唯一索引 `uk_asset_ledger_code` 兜底并发重复：

```java
// asset-ledger/src/main/java/com/example/asset/service/AssetService.java
package com.example.asset.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.asset.dto.CreateAssetRequest;
import com.example.asset.entity.Asset;
import com.example.asset.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetMapper assetMapper;

    public IPage<Asset> pageAssets(Page<Asset> page, String keyword) {
        return assetMapper.selectPage(page,
                Wrappers.<Asset>lambdaQuery()
                    .like(StringUtils.hasText(keyword), Asset::getAssetName, keyword)
                    .orderByAsc(Asset::getAssetId));
    }

    public Asset createAsset(CreateAssetRequest request) {
        Asset asset = new Asset();
        asset.setAssetCode(request.getAssetCode().trim());
        asset.setAssetName(request.getAssetName().trim());
        assetMapper.insert(asset);
        return asset;
    }

}
```

### Controller

应用上下文前缀 `server.servlet.context-path` 已经配置为 `/admin`，因此 `@RequestMapping("/assets")` 暴露的完整接口为：

| 操作 | 完整请求路径 | 权限标识 |
| --- | --- | --- |
| 分页查看台账 | `GET /admin/assets/page?current=1&size=10&keyword=` | `asset_ledger_view` |
| 新增资产 | `POST /admin/assets` | `asset_ledger_add` |

响应统一包装为 [R&lt;T&gt;](../../pig-common/pig-common-core/src/main/java/com/pig4cloud/pig/common/core/util/R.java)，遇到唯一索引冲突时返回清晰提示：

```java
// asset-ledger/src/main/java/com/example/asset/controller/AssetController.java
package com.example.asset.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.asset.dto.CreateAssetRequest;
import com.example.asset.entity.Asset;
import com.example.asset.service.AssetService;
import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.HasPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/assets")
public class AssetController {

    private final AssetService assetService;

    @GetMapping("/page")
    @HasPermission("asset_ledger_view")
    public R<IPage<Asset>> page(Page<Asset> page, @RequestParam(required = false) String keyword) {
        return R.ok(assetService.pageAssets(page, keyword));
    }

    @PostMapping
    @HasPermission("asset_ledger_add")
    public R<Asset> create(@Valid @RequestBody CreateAssetRequest request) {
        try {
            return R.ok(assetService.createAsset(request));
        }
        catch (DuplicateKeyException ex) {
            return R.failed("资产编号已存在");
        }
    }

}
```

更多注解（如 OpenAPI 文档与 `@SysLog` 操作日志）可参考 [SysPostController.java](../../pig-upms/pig-upms-biz/src/main/java/com/pig4cloud/pig/admin/controller/SysPostController.java)。

## 6. 校验格式与编译

在仓库根目录执行格式化与编译，确认模块依赖和 Checkstyle 一次通过：

```sh
mvn -B -ntp spring-javaformat:apply
mvn -B -ntp -pl asset-ledger,pig-boot -am validate test-compile
```

出现 `BUILD SUCCESS` 说明后端模块已正确接入单体工程。

## 进阶：跨模块复用与数据范围

- **读取系统字典**：因为所有模块同进程运行，直接注入 `pig-upms-api` 暴露的 [DictLookup](../../pig-upms/pig-upms-api/src/main/java/com/pig4cloud/pig/admin/api/service/DictLookup.java) 即可，避免直接依赖 `pig-upms-biz`：

  ```java
  private final DictLookup dictLookup;

  public List<SysDictItem> listAssetStatuses() {
      List<SysDictItem> items = dictLookup.getDictByType("asset_status").getData();
      return items != null ? items : Collections.emptyList();
  }
  ```

- **数据权限范围**：若业务要求按部门或创建人隔离资产，把过滤和归属校验统一收口在 `AssetService`，确保分页、详情、修改与导出共用同一规则。

---

[← 本地开发](local-development.md) · [二次开发（下）：前端页面与权限 →](frontend-page.md)
