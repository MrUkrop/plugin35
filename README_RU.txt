CustomMenuPlugin 1.6.1 — доработанный проект

СОДЕРЖИМОЕ
- plugin-project: полный Java-проект на основе исходников из CustomMenuPlugin_Updated_Source_1.21.11.zip;
- ResourcePack_CustomMenuPlugin_1.21.11.zip: ресурс-пак, предоставленный пользователем;
- .github/workflows/build.yml: автоматическая сборка JAR через GitHub Actions.

ВНЕСЁННЫЕ ИЗМЕНЕНИЯ
- Удалены повторяющиеся импорты NamespacedKey.
- Удалены повторные вызовы setItemModel в главном меню.
- Удалён дублирующий метод createButton в AuctionGui (одинаковая сигнатура не позволяла компиляцию).
- Для первых девяти варпов назначены модели custommenu:main_warps_0 ... custommenu:main_warps_8.
- Версия проекта и plugin.yml обновлены до 1.6.1.

СБОРКА
Требуется JDK 21 и Maven. В корне проекта выполните:
  mvn -B clean package
Готовый JAR появится в target/CustomMenuPlugin-1.6.1.jar.

Или загрузите содержимое папки plugin-project в корень GitHub-репозитория,
откройте вкладку Actions и запустите workflow Build CustomMenuPlugin 1.6.1.
Скачайте artifact CustomMenuPlugin-JAR.

ВАЖНО
В этом архиве нет нового собранного JAR. Среда подготовки не содержит Maven,
поэтому компиляция здесь не была выполнена. Старый JAR 1.5.0 не подменяет новую сборку.
После сборки проверьте плагин на тестовом сервере Paper 1.21.11.


ИЗМЕНЕНИЕ 1.6.2: Главное меню использует три большие картинки 3x3 слота.
Каждая кнопка собрана из 9 частей main_auction_0..8, main_donate_0..8,
main_warps_0..8. Нажатие на любую часть открывает соответствующее меню.
Это не одиночная иконка в одном слоте.
