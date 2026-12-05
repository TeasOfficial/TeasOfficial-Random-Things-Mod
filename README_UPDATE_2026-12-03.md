# 2026-12-03 时之沙漏禁用

本次更新针对 Dream Relics `1.0.3-forge+mc1.20.1` 的时之沙漏加入服务端兼容补丁。

## 原因

- 时之沙漏每 10 tick 遍历玩家周围半径内的全部方块。
- 每个坐标都会读取方块状态和方块实体，并可能触发同步区块加载。
- 服务器曾因此单个 tick 阻塞超过 60 秒并触发 `ServerHangWatchdog`。
- 即使降低半径或分摊扫描，该物品仍会持续产生较高的服务器开销。

## 修改内容

- 在 `accelerateBlockTicksAroundPlayer` 方法入口直接取消执行。
- 保留 Dream Relics 及其他遗物的全部功能。
- 时之沙漏物品仍然存在，但不能提供方块 tick 或方块实体加速。
- 客户端工具提示增加禁用原因说明。
- 仅在 Dream Relics `1.0.3.x` 存在时应用；未安装或版本不匹配时不应用。

## 部署

- 使用 `teasofficial-0.0.5.jar` 替换旧版 Teas Official Random Things。
- 不需要替换 Dream Relics 原始 JAR。
- 可在服务器 `dream_relics-loot.toml` 中将 `timeHourglassChance` 设为 `0.0`，
  防止玩家继续获得已被禁用的遗物。
- 更新后完全重启客户端和服务器。

## 验证目标

- 带 Dream Relics 时 Mixin 成功应用，装备时之沙漏不再执行方块扫描。
- 不带 Dream Relics 时服务器正常启动。
- 工具提示显示“服务器已禁用时间加速效果”及原因。
- 客户端和专用服务器均无 Mixin 注入失败。
