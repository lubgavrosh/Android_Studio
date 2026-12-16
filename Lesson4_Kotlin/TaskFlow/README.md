# TaskFlow Pro (Kotlin + Jetpack Compose)

Застосунок для керування завданнями проєкту (лабораторна, Zadanie 2).

## Як запустити
1. Android Studio → File → Open → папка `TaskFlow`.
2. Дочекайся Gradle Sync (wrapper створиться автоматично).
3. Запусти на емуляторі/телефоні (minSdk 24).

## Реалізовано
- `data class ProjectTask`, `enum class TaskPriority` (LOW, MEDIUM, HIGH), `enum class TaskStatus` (TODO, IN_PROGRESS, DONE)
- додавання завдань; порожня назва заборонена (повідомлення про помилку)
- зміна статусу завдання
- кількість виконаних, сума балів виконаних, відсоток виконаних
- фільтр за статусом (+ «Wszystkie»)
- бонус: видалення завдання, 3 стартових приклади
