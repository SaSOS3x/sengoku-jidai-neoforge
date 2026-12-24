# Sengoku Jidai — NeoForge 1.21.1 fork: различия с оригиналом (Round 7)

База: оригинальный Sengoku Jidai 2.1.5 (Fabric) / декомпилированный `reference/decompiled-2.1.5`.
Этот файл описывает **поведенческие отличия раунда 7** от оригинала; общепортные отличия
(NeoForge API, регистрация, рендер и т.п.) описаны в `TASKS.md`, `MODULES.md`,
`tools/work/PORTING_STATE.md`.

## 1. Umi Bōzu, призванный игроком, больше не «просто смотрит» днём

**Оригинал:** все боевые цели (`DetectPlayerGoal`, `PursueAndAttackGoal`, `RiseToBossSurfaceGoal`,
`BeamBoatGoal`, `SinkToFloorGoal`) выключаются при `level.isDay()`, а `DetectPlayerGoal` днём
сбрасывает цель. Естественно заспавненный ночной босс днём спит; `/summon` или яйцо призыва днём
оставляли только `LookAtPlayerGoal` — «смотрит и ничего не делает».

**Наш форк:** `UmiBozuEntity.finalizeSpawn(...)` ставит сущности тег `sengoku_summoned_aggressive`,
если `MobSpawnType` — `COMMAND`, `SPAWN_EGG`, `MOB_SUMMONED` или `DISPENSER`. Тег сохраняется в NBT.
Все 10 проверок `isDay()` заменены на `sengoku$isDaytimeDormant()` = `!summoned && level.isDay()`.
Призванный босс теперь днём получает цель, издаёт alert, поднимается со дна, преследует, бьёт
(12 урона + отбрасывание), накладывает Slowness проклятием и использует beam по лодке. Естественный
спавн (`NATURAL`, `UmiBozuSpawner`) сохраняет оригинальный цикл день/ночь. Creative/spectator
по-прежнему игнорируются (как в оригинале).

Файл: `src/main/java/com/shioh/sengoku/entity/UmiBozuEntity.java`.

## 2–3. Tanuki (Panda) и Kodama (Allay): возвращено ванильное поведение (Round 8)

**Round 7** временно менял: у неагрессивной панды продолжался бой после первого укуса
(`TanukiPandaHurtByTargetGoalMixin`), а Kodama можно было ранить после подарка
(`KodamaAllayHurtMixin`).

**Round 8 (по просьбе пользователя) — откат к оригиналу/ванили:**

- `TanukiPandaHurtByTargetGoalMixin` и `KodamaAllayHurtMixin` **удалены**; записи убраны из
  `sengoku.mixins.json`. Tanuki снова кусает один раз и отстаёт (vanilla `Panda.didBite`),
  Kodama снова неуязвима для игрока, давшего ей предмет (vanilla `Allay.hurt` / `LIKED_PLAYER`).
- `SengokuAutoTest` проверяет именно восстановленную ваниль:
  «Kodama (Allay) ignores damage from liked player (vanilla logic restored)» и
  «Tanuki stops after first bite (vanilla logic restored)» — оба PASS.
- Изменения Round 7 в этих двух местах отменены; различий с оригиналом по Tanuki/Kodama больше нет.

## 4. Keneo (ванильный Piglin, команда `keneo`): alert и подбор предметов

### 4a. Ложный `enemy_alert`

**Оригинал:** `MobInvisibilityTargetMixin.sengoku$spawnAlertParticle` на `Mob.setTarget` играет
`sengoku:enemy_alert` и частицу для любого `Monster`, не проверяя, что цель действительно
установлена. `Piglin` — `Monster`, но его `getTarget()` читает brain-память `ATTACK_TARGET`;
`setTarget` пишет только legacy-поле `target`. Нейтральный Keneo получал восклицательный знак
и звук, хотя не собирался атаковать.

**Наш форк:** в начале `sengoku$spawnAlertParticle` (после `target == null` ветки) добавлено
`if (self.getTarget() != target) return;`. Обычные монстры с полевым `target` не затронуты;
мозговые пиглины без реального `ATTACK_TARGET` alert не получают. Настоящая агрессия пиглина
в brain alert не проходила и раньше.

Файл: `src/main/java/com/shioh/sengoku/mixin/MobInvisibilityTargetMixin.java`.

### 4b. Keneo подбирает только золотые слитки

**Оригинал/ваниль:** пиглины подбирают всё из `#minecraft:piglin_loved` (включая золотую броню и
шлем), золотые самородки, еду и лучшую экипировку. Наш ресурспак также добавляет в тег
`sengoku:golden_*` оружие. Поэтому Keneo подбирал золотое кабуто/броню.

**Наш форк (осознанное отличие от ванили):** mixin `KeneoPiglinPickupMixin` на
`Piglin.wantsToPickUp(ItemStack)` (единая точка входа `Mob.pickUpLoot` и brain
`NearestItemSensor`). Если `getTeam()` пиглина — команда `keneo` (её выдаёт `shioh:tick2`
всем пиглинам, кроме Datsueba), то для любого предмета, кроме `Items.GOLD_INGOT`, возвращается
`false`. Золотые слитки проходят обычные проверки (mobGriefing, canPickUpLoot, offhand,
инвентарь). Пиглины вне команды `keneo` (Datsueba) сохраняют ванильное поведение.

Файл: `src/main/java/com/shioh/sengoku/mixin/KeneoPiglinPickupMixin.java` (новый),
`resources/sengoku.mixins.json`.

## 5. Прочность железных инструментов/оружия: исправлена только несогласованность

**Оригинальная идея Fabric-мода:** железные `TieredItem` имеют 2× прочность. В порте это делал
`IronToolDurabilityMixin` через `@Inject(ItemStack.getMaxDamage, RETURN)`: `getMaxDamage()`
возвращал 500 вместо 250. Но в NeoForge 1.21.1:

- `ItemStack.getMaxDamage()` → `Item.getMaxDamage(stack)` (`IItemExtension` default) → читает
  компонент `MAX_DAMAGE` (250);
- `Item.getBarWidth()` / `getBarColor()` вызывают `Item.getMaxDamage(stack)` напрямую (250);
- `SetItemDamageFunction` (лут), `hurtAndBreak`, anvil, экипировка мобов используют
  `ItemStack.getMaxDamage()` (был 500).

Итог: предмет ломался на 500, лут писал `damage` относительно 500, а полоска/цвет считали от
250 → на половине прочности полоска была пустой/красной, сундуковые/лутовые предметы выглядели
«убитыми», кирка при добыче показывала неверную прочность.

**Наш форк:** тот же множитель 2× для `TieredItem` с `Tiers.IRON` перенесён в единственный
источник истины — `IItemExtension.getMaxDamage(ItemStack)` (mixin `IronToolDurabilityMixin`
теперь `@Mixin(IItemExtension.class)` и инжектит default-метод). `ItemStack.getMaxDamage`,
`Item.getMaxDamage`, полоска, цвет, `set_damage`, ограничение урона и порог поломки теперь
согласованно дают 500. Намерение (2× железо) не изменилось; ванильные iron-инструменты и
`sengoku:iron_*` (Tamahagane) покрыты.

**Важно:** старый boost в `ItemStack.getMaxDamage` убран; если вернуть его вместе с новым —
получится 1000. Компонент `minecraft:max_damage` по-прежнему читается как 250 (это нормально;
эффективный максимум — 500).

Файл: `src/main/java/com/shioh/sengoku/mixin/IronToolDurabilityMixin.java`.

## 6. Backstab: цель должна быть вне боя; удар в спину — по телу, а не по голове

**Оригинал:** `MeleeWeaponHitMixin` (Tanto/one-shot и обычный stealth-крит) и `KunaiEntity`
проверяли `mob.getTarget() == player || mob.getLastHurtByMob() == player` — только «против
этого игрока». Если босс вёл бой с напарником, второй игрок всё равно считался невидимым и
получал криты в спину. Кроме того, `sjw_fixes` (0.20.0) проверял только `getYHeadRot()`,
поэтому корова/животное с повёрнутой головой могло получить backstab, хотя тело/хитбокс
смотрели на игрока.

**Наш форк (оригинальный мод):**

- В `StealthCritCooldownManager` добавлен `isInCombatOrAware(Mob)`: цель в бою/замечена, если
  `getTarget() != null || getLastHurtByMob() != null || getKillCredit() != null` (последнее
  покрывает последнего игрока-атакующего в 1.21.1; публичного `getLastHurtByPlayer()` нет).
- `MeleeWeaponHitMixin` (оба места: Tanto-путь и обычный stealth) и `KunaiEntity` используют
  этот helper вместо сравнения только с текущим игроком. Теперь backstab невозможен, пока
  цель вообще в бою (в том числе с союзником), и после первого полученного удара.

**Наш форк (Round 9 / R8-4 — перенесено из sjw_fixes в оригинальный мод):**
`StealthCritCooldownManager.tryConsume` теперь сам проверяет:

- `isBehindTarget(attacker, target)` — направление по **body yaw** (`Mob.yBodyRot`, fallback
  `getYRot()`), а не `getYHeadRot()`;
- `isInCombatOrAware(mob)` и `WeaponBlockGoal.isPoiseBroken(mob)` — цель в бою / со сломанной
  стойкой не получает stealth-крит.

 Поэтому backstab-правила работают **без sjw_fixes**; пропатченный `sjw_fixes`-миксин
`sjw$onlyFromBehind` (body yaw + inCombat) до R8-5 остаётся временно и дублирует те же
проверки. После R8-5 его надо убрать из аддона. `SengokuAutoTest` проверяет напрямую
`StealthCritCooldownManager.isBehindTarget` и `tryConsume` (front/behind/aware) — 27 проверок.

Файлы: `system/StealthCritCooldownManager.java`, `mixin/MeleeWeaponHitMixin.java`,
`entity/KunaiEntity.java`.

## 7. Сон/респавн: вложение сохраняется, ошибка `Failed to serialize data attachment null` ушла

**Оригинал:** `FALLBACK_SPAWN` (`GlobalPos`) — вложение NeoForge для точки возврата.

**Было в порте:** `ModAttachments` регистрировал `AttachmentType` через `RegisterEvent`, но в
production-режиме (NeoForge 21.1.268) тип не получал ключ в `NeoForgeRegistries.ATTACHMENT_TYPES`
(валидация в `AttachmentHolder` только dev-only). Сон выглядел работающим, но при сохранении
игрока в лог шло `Failed to serialize data attachment null. Skipping.`, а `sengoku:fallback_spawn`
не попадал в playerdata (потеря точки возврата).

**Наш форк:** регистрация переведена на `DeferredRegister<AttachmentType<?>>` (как у LimbDamage)
в `ModAttachments`, вызов `ModAttachments.register(modBus)` в конструкторе `SengokuNeoForge`.
`FALLBACK_SPAWN` присваивается в supplier при регистрации. Проверено: `playerdata/*.dat`
содержит `neoforge:attachments` → `sengoku:fallback_spawn`; в логе нет ошибок сериализации.

Файлы: `util/ModAttachments.java`, `SengokuNeoForge.java`.

## 8. Автотест-хук (инертен без JVM-флага)

Добавлен `SengokuAutoTest` (`src/main/java/com/shioh/sengoku/autotest/SengokuAutoTest.java`).
Без `-Dsengoku.autotest=1` класс ничего не делает. С флагом после входа игрока строит каменную
платформу на y=200 в обычном мире (не superflat — структуры/деревья не мешают), отключает
вмешательство мобов, прогоняет проверки и пишет `sengoku-autotest-report.txt`.

## Итог: файлы, изменённые в оригинальном форке

1. `SengokuNeoForge.java` (регистрация вложений)
2. `util/ModAttachments.java` (DeferredRegister)
3. `entity/UmiBozuEntity.java` (призванный днём босс)
4. `entity/KunaiEntity.java` (awareness helper)
5. `system/StealthCritCooldownManager.java` (isInCombatOrAware)
6. `mixin/MeleeWeaponHitMixin.java` (awareness helper)
7. `mixin/MobInvisibilityTargetMixin.java` (alert only for real target)
8. `mixin/IronToolDurabilityMixin.java` (IItemExtension boost)
9. `mixin/KeneoPiglinPickupMixin.java` (новый; Keneo подбирает только золотые слитки)
10. `resources/sengoku.mixins.json` (+1 новый миксин; Tanuki/Kodama убраны в Round 8)
11. `autotest/SengokuAutoTest.java` (новый, тестовый хук; 24 проверки, включая ванильные Tanuki/Kodama)
12. `autotest/SengokuStructureAutoTest.java` (новый, /locate-тест структур: ow/nether/end)
13. `resources/sengoku_structure_locate_manifest.json` (ожидаемые структуры)
14. `tools/build_structure_manifest.py`, `tools/test_structure_locate.py` (вне jar; генератор и RCON-тест)

Примечание: `TanukiPandaHurtByTargetGoalMixin.java` и `KodamaAllayHurtMixin.java` удалены в Round 8.
