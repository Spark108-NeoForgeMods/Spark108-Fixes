# Spark108-Fixes

Spark108-Fixes исправляет ошибки сторонних модов для Minecraft 1.21.1 и NeoForge 21.1.248. Работает на клиенте и выделенном сервере.

| Мод | Версия | Исправление |
| --- | --- | --- |
| [What Are They Up To (WATUT)](https://www.curseforge.com/minecraft/mc-mods/what-are-they-up-to) | 1.21.0-1.2.7 | Клиент пропускает повреждённые или неполные кадры интерфейса и продолжает показывать следующие кадры без зависания игры. |
| [Ex Compressum](https://www.curseforge.com/minecraft/mc-mods/ex-compressum) | 21.1.16.0 | Воронки, трубы и шины импорта могут забирать только готовую продукцию из выходных слотов обоих автоматических компрессоров. Загрузка ингредиентов и ручное извлечение из меню сохранены. |
| [WorldEdit](https://github.com/EngineHub/WorldEdit) | 7.3.8 | Сервер отправляет события выделения только клиентам, которые поддерживают канал `worldedit:cui`. Команды вроде `//sel` работают без WorldEdit CUI, а Spark108-Core по-прежнему показывает выделение по своему каналу. |
| [Tinkers’ Construct](https://github.com/SlimeKnights/TinkersConstruct) · [неофициальный порт для NeoForge](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct-unofficial-port-neoforge/files/10180896) | 3.11.2 | Устраняет разрыв соединения при синхронизации модификаторов экипировки. Исправляет текстуры расплава и топлива в интерфейсе плавильни. Расплав остаётся видимым, когда контроллер выходит из кадра. |
| [Forestry Community Edition](https://www.curseforge.com/minecraft/mc-mods/forestry-community-edition/files/10157833) | 3.0.0-alpha10 | Исправляет поворот блоков и двигателей в [WorldEdit](https://github.com/EngineHub/WorldEdit). |
| [Gravitation Suite Refactored](https://www.curseforge.com/minecraft/mc-mods/gravitation-suite-refactored/files/9525840) | 1.0.5-1.21.1 | Адаптирует вызовы API и рецепты снаряжения к IC2 21.1.0. |
| [Advanced Solar Panels Refactored](https://www.curseforge.com/minecraft/mc-mods/advanced-solar-panels-refactored/files/9660971) | 1.1.9-1.21.1 | Адаптирует вызовы API и рецепты солнечных панелей и других устройств к IC2 21.1.0. |

## Совместимость

Все моды в таблице необязательны. Spark108-Fixes проверяет их идентификаторы и версии перед подключением миксинов. Исправления WATUT и отрисовки плавильни действуют только на клиенте.

Для WATUT поддерживаются одиночные и разбитые на пакеты кадры RGBA. Максимальная длина стороны составляет 8192 пикселя, а площадь ограничена 8192 × 4320 пикселей. Настройки показа интерфейсов сохраняются.

Исправление компрессоров работает на стороне сервера при наличии Ex Compressum и [Balm](https://www.curseforge.com/minecraft/mc-mods/balm). В одиночной игре его применяет встроенный сервер. Другие механизмы сохраняют прежние правила выдачи.

Gravitation Suite и Advanced Solar Panels требуют [IndustrialCraft 2 Refactored](https://github.com/neo-industrial-mc/IC2R). Для версии 21.1.0 с идентификатором `ic2` Spark108-Fixes регистрирует вспомогательный мод `ic2r` до проверки зависимостей NeoForge. Это происходит только при наличии хотя бы одного поддерживаемого дополнения и отсутствии мода с идентификатором `ic2r`.

## Сборка

Для сборки требуется JDK 21. Команда `./gradlew build` запускает тесты и создаёт JAR в `build/libs`.
