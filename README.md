# Spark108-Fixes

Spark108-Fixes исправляет ошибки сторонних модов для Minecraft 1.21.1 и NeoForge 21.1.248. Работает на клиенте и выделенном сервере.

| Мод | Версия | Исправление |
| --- | --- | --- |
| [Tinkers’ Construct](https://github.com/SlimeKnights/TinkersConstruct) · [неофициальный порт для NeoForge](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct-unofficial-port-neoforge/files/10180896) | 3.11.2 | Устраняет разрыв соединения при синхронизации модификаторов экипировки. Исправляет текстуры расплава и топлива в интерфейсе плавильни. Расплав остаётся видимым, когда контроллер выходит из кадра. |
| [Forestry Community Edition](https://www.curseforge.com/minecraft/mc-mods/forestry-community-edition/files/10157833) | 3.0.0-alpha10 | Исправляет поворот блоков и двигателей в [WorldEdit](https://github.com/EngineHub/WorldEdit). |
| [Gravitation Suite Refactored](https://www.curseforge.com/minecraft/mc-mods/gravitation-suite-refactored/files/9525840) | 1.0.5-1.21.1 | Адаптирует вызовы API и рецепты снаряжения к IC2 21.1.0. |
| [Advanced Solar Panels Refactored](https://www.curseforge.com/minecraft/mc-mods/advanced-solar-panels-refactored/files/9660971) | 1.1.9-1.21.1 | Адаптирует вызовы API и рецепты солнечных панелей и других устройств к IC2 21.1.0. |
| [Skyblock Builder](https://github.com/ChaoticTrials/SkyblockBuilder) | 21.1.36 | При цикле в порядке генерации объектов биомов использует стабильный порядок. При удалении острова через [Spark108-SkyBlockGUI](https://github.com/Spark108-NeoForgeMods/Spark108-SkyBlockGUI) перемещает игроков на спавн и сохраняет их позиции. |
| [Infiniverse](https://www.curseforge.com/minecraft/mc-mods/infiniverse) | 2.0.1.0 | При включённых отдельных измерениях островов откладывает выгрузку до ухода игроков и освобождения чанков. Передаёт измерения в очередь Infiniverse без принудительного сохранения в серверном тике. |

## Совместимость

Все моды в таблице необязательны. Spark108-Fixes проверяет их идентификаторы и версии перед подключением миксинов. Исправления отрисовки плавильни действуют только на клиенте.

Исправления островов работают при наличии Skyblock Builder и [LibX](https://github.com/ModdingX/LibX). Если установлен отдельный Spark108-SkyblockFixes, дублирующие обработчики и миксины отключаются. При переходе на Spark108-SkyBlockGUI 1.1.0 отдельный мод больше не требуется.

Gravitation Suite и Advanced Solar Panels требуют [IndustrialCraft 2 Refactored](https://github.com/neo-industrial-mc/IC2R). Для версии 21.1.0 с идентификатором `ic2` Spark108-Fixes регистрирует вспомогательный мод `ic2r` до проверки зависимостей NeoForge. Это происходит только при наличии хотя бы одного поддерживаемого дополнения и отсутствии мода с идентификатором `ic2r`.

## Сборка

Для сборки требуется JDK 21. Команда `./gradlew build` запускает тесты и создаёт JAR в `build/libs`.
