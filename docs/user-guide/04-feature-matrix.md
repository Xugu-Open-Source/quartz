# 04 — Feature matrix

Row-level truth for Quartz **2.3.2 JDBC JobStore** on XuguDB lives in one place:

**[`contracts/quartz-xugu-regression-baseline.md`](../../contracts/quartz-xugu-regression-baseline.md)** (SSOT)

Do not duplicate matrix status in this guide. Update the contract file when wiring or promoting rows.

| Status | Meaning |
|---|---|
| `covered` | Automated entrypoint exists |
| `covered-live` | Live gated IT/demo **PASS** on real XuguDB |
| `known-limit-documented` | Wired or limited with documented evidence |
| `gap` | Missing entrypoint or live proof |
| `negative-only` | Explicit non-support — must not claim |

### Explicit non-claims (`Q_NEG_*`)

| matrix_id | Non-claim |
|---|---|
| `Q_NEG_001` | **RAMJobStore** is not supported / not claimed |
| `Q_NEG_002` | **Terracotta** JobStore is not supported / not claimed |

See also contract §5 and [05 — Troubleshooting](05-troubleshooting.md).

How to run the suite: [03 — Verify](03-verify.md).
