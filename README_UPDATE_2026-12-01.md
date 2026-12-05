# 2026-12-01 兼容性更新

本次更新将整合包统一到 Farmer's Delight 1.3.4 依赖体系，修复由旧版附属
API、实体模型注册失败以及重复内嵌库版本引发的客户端和服务器崩溃。

## 兼容目标

- Minecraft：1.20.1
- Forge：47.3.33 及以上
- Farmer's Delight：1.20.1-1.3.4

## 修复内容

- 修复 PasterDream 研钵液体槽引发的服务器崩溃。
- 修复 My Nether's Delight 粉顶菇催生时读取空气 `lit` 属性导致的崩溃。
- 修复模组初始化失败后，实体模型层无法注册并显示
  `Missing layer definitions` 的客户端崩溃。
- 修复 Ars Delight 与 L2 Modular Block 之间的 `final` 方法冲突，
  使 `JellyBlock` 可以正常加载。
- 修复 Dungeon's Delight 末地熔炉调用已删除的 Farmer's Delight
  物品工具方法所引发的服务器崩溃。
- 修复 Ender's Delight 末地熔炉调用相同已删除 API 所引发的服务器崩溃。
- 修复 Farmer's Delight 升级至 1.3.4 后多个附属模组的兼容问题。

## 模组版本变更

| 模组 | 旧版本 | 新版本 |
| --- | --- | --- |
| PasterDream: Reborn | 0.9.0-beta2 | 1.0.0-fix1 |
| Farmer's Delight | 1.2.8 | 1.3.4 |
| My Nether's Delight | 0.1.8 | 1.10.4-backport.1 |
| Miner's Delight | 1.2.3 | 1.4.5-backport |
| Nature's Delight | 1.12 | 1.13.1 |
| Jaden's Nether Expansion Delight | 1.0.4 | 1.0.4a |
| Youkai's Homecoming | 2.6.9 | 2.7.3 |
| Delight o' Flight | 1.3.3 | 1.4.3 |
| Twilight's Flavors & Delight | 2.1.1 | 2.2.9 |
| Ars Delight | 1.2.1 | 1.2.2 |
| Ender's Delight | 1.1.3 | 1.1.4 |
| Dungeon's Delight | 1.2.10 | 1.3.2 |
| Enigmatic Delicacy | 1.0.1 | 1.0.3（内部版本 1.0.2） |
| L2 Library | 旧版构建 | 2.5.7 |
| Teas Official Random Things | 旧版构建 | 0.0.3 |

本次更新还刷新了 Jade、Cosmopolitan、Spear Backport 和 RTS Building 的兼容
构建，并将 Cosmopolitan 替换为适用于 Farmer's Delight 1.3.1 以上版本的
发布文件。

## 技术说明

- 在 Teas Official Random Things 中加入范围受控的 Access Transformer
  兼容补丁。
- 该补丁仅移除 `DelegateBlockImpl.isPathfindable` 的 `final` 标志，
  不复制第三方模组源码。
- Ars Delight、L2 Library 和 Youkai's Homecoming 继续保持独立模组 ID，
  并由 Teas Official Random Things 添加可选版本约束。
- Forge 依赖范围调整为 `[47,)`，兼容 Forge 47.3.33 及后续 47.x 版本。
- 第三方模组、代码和美术资源仍遵循各自原始许可证。

## 升级注意事项

- 更新前请完整备份服务器、客户端和世界存档。
- 使用新版本替换旧 JAR，不要同时保留同一模组的多个版本。
- 客户端和服务器必须更新到相同版本。
- 更新后请完全重启服务器，不要使用 `/reload` 代替重启。
- 如果服务器在本次更新前已经崩溃，请同时保留旧世界备份和对应崩溃报告。
- 启动完成后，应确认日志中没有 `NoSuchMethodError`、
  `IncompatibleClassChangeError`、Mixin 注入失败或
  `Missing layer definitions`。

## 验证结果

- 项目 `compileJava`：通过
- 项目 `processResources`：通过
- 项目 `jar`：通过
- 项目 `reobfJar`：通过
- Access Transformer 已包含在发布 JAR 中
- 发布 JAR 的 Forge 依赖范围已确认为 `[47,)`

完整客户端与服务器仍需在统一替换全部模组后进行运行时验证。
