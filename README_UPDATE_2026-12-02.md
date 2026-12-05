# 2026-12-02 RTS 蓝图修复

本次更新加入针对 RTS Building 1.1.8-beta2 的大型蓝图兼容修复。该修复由
Teas Official Random Things 提供，RTS Building 仍保持独立模组 ID 和原始
许可证，不复制或替换第三方模组源码。

## 兼容目标

- Minecraft：1.20.1
- Forge：47.3.33 及以上
- RTS Building：1.1.8-beta2 及以上
- Teas Official Random Things：0.0.4

## 问题原因

- 15777 方块蓝图的准备阶段需要在默认 32 工作单位/切片的预算下完成位置
  计算、排序和队列生成，耗时超过 30 秒。
- RTS 1.1.8-beta2 的异步蓝图任务没有在准备阶段刷新工作流活跃时间。
- 活跃任务保护按 workflow ID 查询持久任务，但异步蓝图初始 ID 为 `-1`，
  因而无法保护该任务。
- 30 秒 `WorkflowTimeout` 将仍在准备的任务误判为陈旧工作流并删除。

## 修复内容

- 仅当服务器加载 `rtsbuilding` 时启用兼容层。
- 每 10 tick 检查未暂停、未挂起且尚未产生放置结果的活动蓝图。
- 通过 RTS 的任务上下文确认工作流仍对应真实任务。
- 对确认仍存在的准备中蓝图刷新工作流活跃时间，避免被 30 秒清理器删除。
- 已经发生进度变化、进入资源等待、被暂停或完成的工作流不受额外保活影响。
- 未安装 RTS Building 时兼容层不执行任何操作。

## 部署说明

- 使用 `teasofficial-0.0.4.jar` 替换旧版 Teas Official Random Things。
- 客户端和服务器应使用相同的 Teas Official Random Things 版本。
- 保留现有 RTS Building 1.1.8-beta2，无需替换 RTS JAR。
- 更新前请备份服务器和世界存档。
- 更新后完全重启服务器，不要使用 `/reload`。
- 正常启动时应出现：

```text
[RTS-COMPAT] Enabled blueprint preparation heartbeat
```

## 验证结果

- `compileJava`：通过
- `clean build`：通过
- `reobfJar`：通过
- Forge 47.3.33 专用服务器：到达 `Done`
- RTS Building 1.1.8-beta2：正常加载
- 兼容层在生产专用服务器环境中初始化成功
- 未安装 RTS Building 时专用服务器可正常启动

完整 15777 方块蓝图仍需要在真实玩家客户端和备份世界中执行一次端到端
验证，重点确认工作流不再在 30 秒后出现 `Cleaned up 1 stale workflow(s)`。
