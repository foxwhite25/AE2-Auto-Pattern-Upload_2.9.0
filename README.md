# AE2 Auto Pattern Upload — GTNH 2.9.0 port

## 此fork为适配GTNH2.9.0原生AE流体版本，同时添加对样板输入总成的支持

**Unofficial 1.7.10 build of [GaLicn/AE2-Auto-Pattern-Upload](https://github.com/GaLicn/AE2-Auto-Pattern-Upload) 1.1.3, adapted to GregTech: New Horizons 2.9.0.**

AE2 Auto Pattern Upload adds a one-click upload button to the AE2 Pattern Terminal and sends the encoded
pattern straight to a connected pattern provider, so you no longer have to move patterns by hand.

This repository is a fork of the upstream project for the **GTNH 2.9.0** (Minecraft 1.7.10) stack:
Applied Energistics 2 (Unofficial), AE2FC, NEI/HEI and GTNHLib.

> 中文说明见文末。

## Features

- **One-click upload** — the Pattern Terminal gets an extra button; the encoded pattern is routed to a
  provider on the same AE2 network.
- **Provider picker** — a searchable, paged list of providers on the network, showing free slots per
  provider. Useful when the network exposes dozens of interfaces / buses.
- **Automatic single-target upload** — when the picker would offer only one provider with free pattern
  slots (including after the recipe-name search filter), the pattern is uploaded there directly and
  the picker is skipped.
- **Recipe name mappings** — map a recipe keyword to a provider name and search it later. Mappings are
  stored in `config/ae2_auto_pattern_upload/recipe_names.json`, with Add / Reload / Delete buttons and a
  chat feedback for every operation.
- **GregTech meta-tile providers** — ME Crafting Input Bus / Buffer expose `ICraftingProvider` on the
  GregTech meta tile rather than on the grid node's machine object, so the provider resolver unwraps
  `getMetaTileEntity()` before checking the AE2 API.
- **AE2FC fluid patterns** — fluid encoded patterns are accepted as uploadable inputs.
- **F-key search** — while hovering an item in an AE2 GUI, pressing `F` copies its display name into the
  AE2 search box (NEI/HEI container input handler).

## Requirements

- GregTech: New Horizons **2.9.0** (Minecraft 1.7.10, Forge)
- Applied Energistics 2 (Unofficial), the AE2 build shipped with GTNH 2.9.0
- Optional: AE2FC (fluid patterns), NEI/HEI (F-key search and recipe transfer), GTNHLib

## Installation

1. Download the jar from the **Releases** tab.
2. Drop it into `mods/` of your GTNH 2.9.0 instance.
3. Launch the game. The upload button appears in the AE2 Pattern Terminal.

## Building

```bash
./gradlew build
# -> build/libs/ae2_auto_pattern_upload-1.1.3.jar
```

- Gradle 8.12 / JDK 21 is required to run the build; the mod itself targets Java 8.
- The compile-time dependencies used by GTNH 2.9.0 are vendored in `libs/`
  (`appliedenergistics2`, `ae2fc`, `nei`, `codechickencore`, `gtnhlib`) and are consumed through
  RetroFuturaGradle's `rfg.deobf(files(...))`, so the build does not depend on a specific GTNH maven
  snapshot. Replace them with the jars of your own GTNH 2.9.0 instance if you build against a different
  pack build.

Tagging `v*` runs `.github/workflows/release.yml`, which builds the mod and publishes a GitHub Release
with the jar attached.

## Notes and limitations

- The source tree was reconstructed by decompiling the GTNH 2.9.0 release jar with CFR, then cleaned up
  into a normal Gradle project. Decompiler artefacts (generic signatures, synthetic members, leftover
  CFR header comments) may look unusual; the code is the code that ships in the release jar.
- `mod_version` intentionally stays at `1.1.3` so the mod is traceable to its upstream version; the
  GTNH port is versioned by the release tag (`v1.1.3-gtnh2.9.0`).
- Only tested against GTNH 2.9.0. Other GTNH versions may have different AE2 internals.
- `root_package` stays `com.example` while the code lives in `com.gali.*`; the generated `Tags` class is
  therefore emitted under `com.example` and is unused by the mod code.

## Credits and license

- Original mod, design and code: **GaLi** — <https://github.com/GaLicn/AE2-Auto-Pattern-Upload>
- GTNH 1.7.10 port and 2.9.0 update: **NOOB2RUSH**
- Licensed under the MIT license, see [LICENSE](LICENSE).

---

## 中文说明

这是 [GaLi 的 AE2 Auto Pattern Upload](https://github.com/GaLicn/AE2-Auto-Pattern-Upload) 1.1.3 的
**GTNH 2.9.0（Minecraft 1.7.10）非官方移植版**。

在 AE2 样板终端里编码好样板后，直接点上传按钮就能送到网络中的样板供应器，不用手动搬样板。

- **一键上传**：样板终端多一个按钮，样板自动投递到同一 AE2 网络中的供应器。
- **供应器选择界面**：带搜索、分页、空闲槽位显示，网络里供应器很多时也能快速定位。
- **单一目标自动上传**：如果选择界面（包括配方名搜索过滤后）只剩一个有空余样板槽的供应器，直接上传，不再弹出选择界面。
- **配方名映射**：给供应器起一个易记的名字并保存映射，支持添加 / 重载 / 删除，数据存在
  `config/ae2_auto_pattern_upload/recipe_names.json`。
- **支持格雷 ME 合成输入总线/缓存**：这类机器的 `ICraftingProvider` 在 meta tile 上，模组会先
  `getMetaTileEntity()` 再判断。
- **支持 AE2FC 流体样板**。
- **F 键搜索**：鼠标悬停物品时按 `F`，把物品名填进 AE2 搜索框。

安装：把 Release 里的 jar 丢进 GTNH 2.9.0 整合包的 `mods/` 目录即可。

构建：`./gradlew build`，需要 JDK 21 + Gradle 8.12；GTNH 2.9.0 的编译依赖已经放在 `libs/` 里，
换成自己整合包里的对应 jar 也可以。

说明：源码是用 CFR 反编译 GTNH 2.9.0 的发布 jar 后还原成 Gradle 工程的，`mod_version` 保持
`1.1.3`，移植版本用 tag（`v1.1.3-gtnh2.9.0`）区分。目前只在 GTNH 2.9.0 上测试过。

原模组作者 **GaLi**，移植 **NOOB2RUSH**，MIT 协议。
