# Sengoku Jidai — NeoForge 1.21.1

NeoForge-порт для Minecraft 1.21.1 мода **Sengoku Jidai** — японского оверхаула эпохи Сэнгоку,
изначально созданного для Fabric автором **tannerstaheli88-dev**. Мод добавляет японское оружие и
броню, самураев и ёкаев, боссов, биомы, структуры и генерацию мира, а также систему стойки и
парирования.

Этот репозиторий — NeoForge-порт. **English version:** [README.md](README.md).

## Ветки

| Ветка | Назначение |
|---|---|
| `main` | **Оригинальный baseline NeoForge-порта** — без фиксов Mamoru и отчётов раундов. Отсюда собирается неизменённый порт. |
| `mamoru` | **Фиксы и изменения NeoForge-порта** (активная ветка). Один фикс — один коммит, где возможно. Файлы `DIFFERENCES.md` и `PATCH_NOTES.md` в этой ветке описывают отличия от оригинала и от `main`. |
| `mai` | Зарезервирована под исходный оригинальный мод (Fabric); заполняется отдельно. |

Фиксы и изменения отправляйте в `mamoru`; `main` не трогаем, чтобы не ломать оригинал.

## Требования

- Minecraft **1.21.1**
- NeoForge **21.1.x** (разработка на 21.1.264; также проверено на TLauncher/NeoForge 21.1.268)
- Java **21**
- Опциональные моды: `sjw_client` (клиентский HUD/визуал), `limbdamage` (система конечностей),
  `sj_mamoru_addon`, `sjw_skills`, Better Combat, Distant Horizons, Lithostitched и др.

## Сборка

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
.\gradlew.bat build --console=plain --no-daemon
```

Jar появится в `build/libs/sengoku-2.1.5+mc1.21.1.jar` (~497 МБ, мод включает свои ассеты и
музыку). Скопируйте его в `mods/` инстанса вместе с остальными модами сборки.

## Примечания

- В ветке `mamoru` сейчас лежат фиксы NeoForge-порта (Umi Bōzu, Keneo, прочность железа,
  сохранение вложений, автотесты `/locate` и т.д.). См.
  `DIFFERENCES.md` и `PATCH_NOTES.md` в этой ветке.
- Backstab/осведомлённость — логика аддона, она живёт в `sj_mamoru_addon` (`dev`), а не в этом моде.
- Оригинальный дизайн, ассеты, датапаки и генерация мира принадлежат проекту **Sengoku Jidai**;
  лицензия/кредиты — в `LICENSE` и в апстрим-репозитории.
- В ветке `mamoru` также есть инертный тестовый хук (`SengokuAutoTest`, `SengokuStructureAutoTest`);
  он запускается только при `-Dsengoku.autotest=1` / `-Dsengoku.autotest.structures=1`.
