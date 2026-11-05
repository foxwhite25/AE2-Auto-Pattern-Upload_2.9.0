# Changelog

All notable changes to this fork are documented here. The upstream history is kept below.

## [1.1.3-gtnh2.9.0] - 2026-11-05

GTNH 2.9.0 (Minecraft 1.7.10) port of AE2 Auto Pattern Upload 1.1.3.

### Added
- GTNH 2.9.0 build target: RetroFuturaGradle 1.4.2 with 1.7.10 mappings, against AE2 (Unofficial),
  AE2FC, NEI, CodeChickenCore and GTNHLib taken from the GTNH 2.9.0 instance (`libs/`).
- GregTech ME Crafting Input Bus / Buffer support: providers are resolved through
  `getMetaTileEntity()` because those machines implement `ICraftingProvider` on the GregTech meta tile,
  not on the grid node's machine object.
- Recipe name mappings with add / reload / delete, persisted in
  `config/ae2_auto_pattern_upload/recipe_names.json`.
- Provider selection GUI with search, paging and free-slot display.
- `F` key handler that copies the hovered item name into the AE2 search box (NEI/HEI).
- GitHub Actions workflow that builds the mod and publishes a Release on `v*` tags.

### Changed
- Upload packet, provider list packet and provider GUI reworked for the 1.7.10 AE2 API.
- AE2FC fluid encoded patterns are accepted as uploadable patterns.

### Notes
- The source tree is a CFR decompilation of the GTNH 2.9.0 release jar, kept functionally identical to
  the shipped build; `mod_version` stays `1.1.3` so the port is traceable to upstream.

## [1.1.3] - 2026-04-23

### Added
- Added support for uploading patterns to part-form ME interfaces
- 新增对 part 形式 ME 接口的样板上传支持

### Changed
- Adapted F-key search integration for HEI compatibility
- 调整 F 键搜索功能以适配 HEI

### Fixed
- Fixed a server-side network packet calling client-only classes
- Fixed upload exceptions when one or more target interfaces were already full
- 修复服务端网络包错误调用客户端专用类的问题
- 修复目标接口存在已满接口时上传样板出现异常的问题

## [1.0.0] - 2023-09-15

### Added
- This is a default template changelog that follows the [KeepAChangelog Convention](https://keepachangelog.com/en/1.1.0/)
