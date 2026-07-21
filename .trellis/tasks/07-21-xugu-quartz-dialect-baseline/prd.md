# Xugu Quartz dialect baseline

## Goal

在 `E:\Work\java\Quartz` 建成独立的虚谷 Quartz 方言框架（非 Quartz fork），基线对齐开源仓 `v2.3.2-xugu`，功能覆盖 Quartz 2.3.2 JDBC JobStore 全表面，并以可回归矩阵保证质量高于原 fork。

## Requirements

- 独立 Maven 多模块：`dialect` + `demo-spring-boot` + `contracts` + `docs`
- GAV：`com.xugu:xugu-quartz-dialect:2.3.2`；入口 `com.xugu.quartz.XuguDelegate`
- 提供 `tables_xugu.sql`（与 `v2.3.2-xugu` 对齐）；**不修改/不 vendoring 上游 Quartz 源码**
- 三层测试：单元（默认必过）、真库集成（gated）、用户路径（demo）
- SSOT 回归矩阵：每条能力可复跑；基线零 unexplained `gap`
- 功能覆盖：Job/Trigger 全类型/Calendar/暂停恢复/执行/Misfire/集群锁/JobStore 模式/配置契约/demo 用户路径

## Acceptance Criteria

- [ ] 设计文档已评审通过：`docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md`
- [ ] 实现满足该设计 §10 Acceptance checklist（含真库 live PASS → `covered-live`；当前入口覆盖已闭环，live 仍待 DB）
- [x] `contracts/quartz-xugu-regression-baseline.md` 覆盖设计 §4 全部域且可回归（Task 14：40 `covered` + 2 `negative-only`；**0 `gap`**；未发明 `covered-live`）

## Notes

- Design SSOT: `docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md`（副本：`design.md`）
- 参考：`E:\Work\java\hibernate-test`、`E:\Work\java\shardingsphere-dialect-xugu`
- 上游基线：https://github.com/Xugu-Open-Source/quartz/releases/tag/v2.3.2-xugu
- Trellis specs reshaped for dialect library: `.trellis/spec/backend/` (active), `.trellis/spec/frontend/` (N/A)
- Elevate matrix rows to `covered-live` only after `XUGU_RUN_IT=true` / `-Dxugu.run.integration=true` PASS on real XuguDB
