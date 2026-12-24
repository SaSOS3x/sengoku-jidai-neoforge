# Patch notes — Sengoku Jidai NeoForge (Round 8, 2026-12-24)

## Round 8

- **Kodama и Tanuki возвращены к оригинальной/ванильной логике.** Mixins `KodamaAllayHurtMixin`
  и `TanukiPandaHurtByTargetGoalMixin` удалены; Kodama снова игнорирует урон от игрока, давшего
  предмет; Tanuki снова кусает один раз и отстаёт. Автотест проверяет восстановленную ваниль.
- **Мутационный автотест поиска структур через `/locate`** (`SengokuStructureAutoTest`):
  3 этапа — overworld (58), nether (10), end (12), всего 80 проверок. Запуск:
  `-Dsengoku.autotest.structures=1`; отчёт `sengoku-structure-locate-report.txt`.
  Ждёт только реальную команду `locate structure <id>`; 4 orphan-определения
  (`minecraft:desert_pyramid`, `minecraft:jungle_pyramid`, `shioh:clearing`, `shioh:mansion`),
  не входящие ни в один `structure_set` (так же в оригинале 2.1.5), отмечены в отчёте.
  Singleplayer: **80/80 PASS**. Dedicated server RCON (`tools/test_structure_locate.py`):
  **80/80 PASS**.
- **Сборка:** `sengoku-2.1.5+mc1.21.1.jar`, SHA-256
  `5F0E67515429FD7FAC00B4F036D042321F4DFB8A5524805E0B3CA0C2F3F48E61`.
- **Тесты:** `tools/work/autotest-round8-run*.txt`, `tools/work/structure-locate-singleplayer-report-round8.txt`,
  `tools/work/structure-locate-server-report.txt`.

## Round 7 (сохранено; Kodama/Tanuki отменены)

- Umi Bōzu, призванный игроком, снова сражается днём.
- Keneo: без ложного alert; подбирает только золотые слитки.
- Исправлена прочность железных инструментов/оружия (согласованы полоска, лут, поломка; 2×).
- Backstab: цель должна быть вне боя; тело вместо головы для направления.
- Сон/респавн: `sengoku:fallback_spawn` сохраняется, ошибка `Failed to serialize data attachment null` ушла.
- Пропатченные addon-jar'ы: `limbdamage` (кровотечение сквозь парри без урона в стойку) и
  `sjw_fixes` (backstab body yaw) — см. `DIFFS/limbdamage`, `DIFFS/sj-mamoru-addon`.

## Проверка

См. `ROUND8_FIX_REPORT.md` в корне проекта и `tools/work/structure-locate-singleplayer-report-round8.txt`.
