package com.ezvisuals;

import java.util.HashMap;
import java.util.Map;

/** Menu language: English or Russian. Texts without a translation stay in English. */
public final class Lang {
    private Lang() {}

    public static final Setting LANG = Setting.mode("lang", "Language", 0, "English", "Русский");
    private static final Map<String, String> RU = new HashMap<>();

    public static boolean ru() { return LANG.i() == 1; }

    public static String t(String s) {
        if (s == null || !ru()) return s;
        String r = RU.get(s);
        return r == null ? s : r;
    }

    private static void p(String en, String ru) { RU.put(en, ru); }

    static {
        // ---- menu ----
        p("Trails", "Трейлы"); p("Wings", "Крылья"); p("Angel", "Ангел"); p("Devil", "Демон"); p("Angel + Devil", "Ангел + Демон");
        p("Auto", "Авто"); p("Flap speed", "Скорость взмахов"); p("Idle flap", "Взмахи в покое"); p("Sparkle trail", "Искры за спиной");
        p("Transparent angel / devil wings on your back (third person) with a sparkle trail behind you", "Прозрачные крылья ангела / демона за спиной (вид от 3-го лица) и след из искр");
        p("Menu Background", "Фон меню"); p("Darken %", "Затемнение %");
        p("Replaces the default Minecraft panorama in the menus with the Ezvisuals picture", "Заменяет стандартную панораму Minecraft в меню картинкой Ezvisuals");
        p("GPS", "GPS"); p("Top compass", "Компас сверху"); p("World marker", "Метка в мире"); p("Beam", "Луч"); p("Screen-edge arrow", "Стрелка у края экрана");
        p("Auto-remove radius", "Авто-удаление (радиус)"); p("Green", "Зелёный");
        p("Built-in waypoint. Chat: .gps set <x> <z> or <x> <y> <z>, .gps delete. Shows a marker, beam and an arrow", "Встроенный GPS. Чат: .gps set <x> <z> или <x> <y> <z>, .gps delete. Показывает метку, луч и стрелку");
        p("Verity", "Верити");
        p("Combat", "Бой"); p("Movement", "Движение"); p("Visuals", "Визуалы"); p("HUD", "HUD");
        p("Optimize", "Оптимизация"); p("Binds", "Бинды"); p("Themes", "Темы"); p("regular", "обычная");
        p("Search", "Поиск"); p("Search...", "Поиск..."); p("Nothing found", "Ничего не найдено");
        p("Language", "Язык"); p("Menu language", "Язык меню");
        p("On", "Вкл"); p("Off", "Выкл");
        p("Reset settings", "Сбросить"); p("Open editor", "Открыть"); p("Move HUD blocks", "Перемещение HUD");
        p("Drag buffs, cooldowns, Disorient/Trap timers... Chat: .hud", "Двигай баффы, кулдауны, таймеры дезы и трапки... Чат: .hud");
        p("Command Binds", "Бинды команд"); p("Fast Swap Items", "Предметы быстрой замены");
        p("Key sends the command. Blocked during PvP if PvP Safe is on.", "Клавиша отправляет команду. Блокируется в PvP, если включена PvP-защита.");
        p("Item name or id part (trap, disorient...). The key puts the item into your hand.", "Название или часть id предмета (трап, дезор...). Клавиша берёт предмет в руку.");
        p("Use the item yourself after it is in your hand.", "Используй предмет сам, когда он в руке.");
        p("press key...", "нажми клавишу");
        p("Theme: ", "Тема: ");
        p("Theme colors apply to the menu and the HUD.", "Цвета темы применяются к меню и HUD.");
        p("Custom color", "Свой цвет"); p("Select the Custom theme above, then pick your color.", "Выбери тему Custom выше, затем свой цвет.");
        p("Menu fog", "Туман в меню"); p("Soft moving haze inside the window.", "Мягкая движущаяся дымка в окне.");
        p("Reset color & fog", "Сбросить цвет и туман"); p("Color & fog reset", "Цвет и туман сброшены");
        for (int i = 1; i <= 10; i++) { p("Command " + i, "Команда " + i); p("Swap " + i, "Замена " + i); }
        // gui style
        p("Hue", "Оттенок"); p("Saturation %", "Насыщенность %"); p("Brightness %", "Яркость %");
        p("Background tint %", "Оттенок фона %"); p("Background brightness %", "Яркость фона %");
        p("Fog in menu", "Туман в меню"); p("Fog intensity %", "Сила тумана %"); p("Fog clouds", "Облака тумана");
        p("Fog speed", "Скорость тумана"); p("Fog color", "Цвет тумана"); p("Fog over the content", "Туман над контентом");
        p("Accent", "Акцент"); p("Accent + Accent 2", "Акцент + Акцент 2");

        // ---- module names ----
        p("PvP Safe", "PvP-защита"); p("Fast Swap", "Быстрая замена"); p("Command Binds", "Бинды команд");
        p("Crystal Helper", "Помощник кристаллов"); p("Fake Player", "Фейк-игрок"); p("FT Helper", "FT помощник");
        p("Predictions", "Предсказания"); p("Full Bridge", "Авто-мост"); p("Zoom", "Зум"); p("Elytra Swap", "Свап элитры");
        p("Auto Sprint", "Авто-спринт"); p("Auto Shift", "Авто-шифт"); p("No Fire", "Без огня"); p("No Shake", "Без тряски");
        p("Player Glow", "Свечение игроков"); p("Armor Name Tags", "Неймтеги с бронёй"); p("Item Highlight", "Подсветка предметов");
        p("Weather FX", "Погодные эффекты"); p("Swimming Animation", "Анимация плавания"); p("Custom Worlds", "Свои миры");
        p("Fog Blur", "Размытие тумана"); p("Jump Circles", "Круги прыжка"); p("Hit Color", "Цвет удара");
        p("Kill Effect", "Эффект убийства"); p("Aspect Ratio", "Соотношение сторон"); p("Watermark", "Ватермарка");
        p("Armor HUD", "HUD брони"); p("Potion HUD", "HUD зелий"); p("Cooldowns", "Кулдауны");
        p("Disorient CD (Дезка)", "Таймер дезы"); p("Trap CD (Трапка)", "Таймер трапки"); p("Keystrokes", "Клавиши");
        p("Pearl Cam", "Камера жемчуга"); p("Media Player", "Медиаплеер"); p("Look Slots", "Слоты цели");
        p("Crosshair", "Прицел"); p("HUD Panels", "Панели HUD"); p("Performance Mode", "Режим производительности");
        p("Auto Quality", "Авто-качество");

        // ---- module descriptions ----
        p("Combat timer: shows if it is safe to log out, blocks command binds in combat", "Таймер боя: показывает, можно ли безопасно выйти, блокирует бинды команд в бою");
        p("Key puts the item (trap, disorient...) into your hand. You use it yourself. Set names in Binds tab", "Клавиша берёт предмет (трап, дезор...) в руку. Используешь его сам. Названия задаются во вкладке Бинды");
        p("Run /home /hub /darena etc. on a key. Set in Binds tab", "Выполняет /home /hub /darena и т.д. по клавише. Настройка во вкладке Бинды");
        p("Removes the delay for end crystals: hold right click to place them every tick, spam left click to break them with no miss delay. Not automatic, you still click yourself",
          "Убирает задержку на кристаллы: зажми ПКМ, чтобы ставить каждый тик, кликай ЛКМ, чтобы ломать без задержки после промаха. Не авто, кликаешь сам");
        p("A dummy player that only you can see. It strafes and jumps around you so you can train your aim. Left click it to hit",
          "Фейк-игрок, которого видишь только ты. Бегает и прыгает вокруг, чтобы тренировать аим. Бей его ЛКМ");
        p("Circle around you: plast (kelp), disorient (ender eye), freeze (snowball), crossbow. Potions: landing circle", "Круг вокруг тебя: пласт (ламинария), дезор (глаз эндера), снежок, арбалет. Зелья: круг падения");
        p("Trajectory of bow, crossbow, trident, pearl, snowball, potions", "Траектория лука, арбалета, трезубца, жемчуга, снежка, зелий");
        p("Auto places blocks at the edge while you walk (hold blocks)", "Сам ставит блоки у края, пока идёшь (держи блоки)");
        p("Zoom view. Click the bind button: left = set key, right = hold/toggle", "Приближение. Нажми на кнопку бинда: ЛКМ = клавиша, ПКМ = удержание/переключение");
        p("Key swaps your chestplate with an elytra from the hotbar and back. Click the bind button to set the key", "Клавиша меняет нагрудник на элитры из хотбара и обратно. Клавиша задаётся кнопкой бинда");
        p("Keeps you sprinting while moving forward", "Держит спринт при движении вперёд");
        p("Presses Shift (sneak) for you: hold it all the time or tap it. Bind a key on the button", "Нажимает Shift (присед) за тебя: удерживает или тапает. Клавиша задаётся на кнопке");
        p("Hides the fire overlay on your screen", "Скрывает огонь на экране");
        p("Disables the hurt camera shake", "Отключает тряску камеры при уроне");
        p("Outline glow on other players", "Контурное свечение других игроков");
        p("Name tags with HP, armor percent and equipment", "Неймтеги с HP, процентом брони и экипировкой");
        p("Colored highlight of swords, pickaxes, axes, bows, totems in hotbar", "Цветная подсветка мечей, кирок, топоров, луков, тотемов в хотбаре");
        p("Screen weather: rain, snow, space, halloween, autumn leaves. Pick the effect and tune it", "Погода на экране: дождь, снег, космос, хэллоуин, осенние листья. Выбери эффект и настрой");
        p("Position, rotation and size of your hands / sword / items (sliders)", "Положение, поворот и размер рук / меча / предметов (ползунки)");
        p("Custom sky color, time of day and fog (client side only)", "Свой цвет неба, время суток и туман (только у тебя)");
        p("Soft fog: far chunks dissolve into a haze. Set distance, softness, color and saturation", "Мягкий туман: дальние чанки растворяются в дымке. Дистанция, мягкость, цвет и насыщенность");
        p("Expanding ring under your feet every time you jump", "Расширяющееся кольцо под ногами при каждом прыжке");
        p("Colored flash box around the target you hit", "Цветная вспышка-рамка вокруг цели, по которой бьёшь");
        p("Effect on the enemy you are hitting: a transparent ghost or floating hearts. Pick style and color theme", "Эффект на враге, которого бьёшь: прозрачный призрак или летящие сердечки. Выбери стиль и цвет");
        p("When you kill an enemy: his transparent ghost flies into the sky, or a yellow vortex / evil dark vortex spins around him (Vortex is gold unless you pick another color)",
          "Когда убиваешь врага: его призрак улетает в небо, либо вокруг крутится жёлтый или тёмный вихрь (вихрь золотой, пока не выберешь другой цвет)");
        p("Stretches the game picture (1.33 = 4:3, 1.78 = 16:9)", "Растягивает картинку игры (1.33 = 4:3, 1.78 = 16:9)");
        p("Ezvisuals pill at the top center: ping, FPS (+ optional TPS, coords)", "Плашка Ezvisuals сверху по центру: пинг, FPS (+ TPS, координаты по желанию)");
        p("Armor durability percent (total and per piece). Movable", "Прочность брони в процентах (общая и по частям). Двигается");
        p("Active effects with remaining time. Movable", "Активные эффекты с оставшимся временем. Двигается");
        p("Item cooldowns from the whole inventory (pearl, chorus, totem...). Movable", "Кулдауны предметов из всего инвентаря (жемчуг, хорус, тотем...). Двигается");
        p("Separate movable timer for the disorient item. Pick the item in settings", "Отдельный двигаемый таймер для дезориентации. Предмет выбирается в настройках");
        p("Separate movable timer for the trap item. Pick the item in settings", "Отдельный двигаемый таймер для трапки. Предмет выбирается в настройках");
        p("Name, health bar, armor and distance of the enemy you hit. Movable", "Ник, здоровье, броня и дистанция врага, которого бьёшь. Двигается");
        p("W A S D, LMB / RMB with CPS and space bar on screen. Movable", "W A S D, ЛКМ / ПКМ с CPS и пробел на экране. Двигается");
        p("Top-right panel: when your ender pearl flies it shows a top-down view of the landing spot, distance and flight time. Movable", "Панель справа сверху: пока летит жемчуг, показывает вид сверху на точку падения, дистанцию и время полёта. Двигается");
        p("Equipment of the player you are looking at", "Экипировка игрока, на которого смотришь");
        p("Custom crosshair: style, size, gap, color", "Свой прицел: стиль, размер, зазор, цвет");
        p("Dark panels behind HUD blocks (off = clean text only)", "Тёмные панели за блоками HUD (выкл = только текст)");
        p("Lowers heavy video options for weak PCs, restores them when turned off", "Снижает тяжёлые настройки графики для слабых ПК, при выключении возвращает");
        p("Turns off Weather FX and name tags when FPS drops", "Отключает погодные эффекты и неймтеги, когда падает FPS");
        p("Music player. In-game files plays mp3 / wav from config/ezvisuals/music (chat: .music list / play / url). PC media controls Spotify, YouTube etc (Windows). Click the buttons while chat or inventory is open, or use the keys in Controls. Movable",
          "Музыкальный плеер. Внутриигровой режим играет mp3 / wav из config/ezvisuals/music (чат: .music list / play / url). Режим ПК управляет Spotify, YouTube и др. (Windows). Кнопки нажимаются при открытом чате или инвентаре, либо клавишами в управлении. Двигается");

        // ---- setting names ----
        p("Combat time (s)", "Время боя (с)"); p("Block commands in combat", "Блок команд в бою"); p("Show status", "Показывать статус");
        p("Search whole inventory", "Искать во всём инвентаре"); p("Show radius text", "Показывать радиус текстом");
        p("Potion radius (landing)", "Радиус зелья (падение)"); p("Plast radius", "Радиус пласта"); p("Disorientation radius", "Радиус дезориентации");
        p("Freeze snowball radius", "Радиус снежка-заморозки"); p("Crossbow radius", "Радиус арбалета");
        p("Bow", "Лук"); p("Crossbow", "Арбалет"); p("Trident", "Трезубец");
        p("Pearl / snowball / egg / potion", "Жемчуг / снежок / яйцо / зелье"); p("Landing marker + distance", "Метка падения + дистанция");
        p("Color", "Цвет"); p("Place delay (ticks)", "Задержка установки (тики)"); p("Only while sneaking", "Только в приседе");
        p("Swing hand", "Взмах рукой"); p("Zoom FOV", "FOV зума"); p("Mode", "Режим"); p("Tap delay (ticks)", "Задержка тапа (тики)");
        p("Only while moving", "Только в движении"); p("Max distance", "Макс. дистанция"); p("Show items", "Показывать предметы");
        p("Show HP", "Показывать HP"); p("Color fill", "Цветная заливка"); p("Pulse", "Пульсация"); p("Effect", "Эффект");
        p("Density", "Плотность"); p("Speed", "Скорость"); p("Particle size", "Размер частиц"); p("Screen tint", "Тонировка экрана");
        p("Show effect name on top", "Название эффекта сверху");
        p("Main hand X", "Основная рука X"); p("Main hand Y", "Основная рука Y"); p("Main hand Z", "Основная рука Z");
        p("Main tilt X", "Наклон осн. X"); p("Main turn Y", "Поворот осн. Y"); p("Main roll Z", "Крен осн. Z"); p("Main size", "Размер осн.");
        p("Off hand X", "Вторая рука X"); p("Off hand Y", "Вторая рука Y"); p("Off hand Z", "Вторая рука Z");
        p("Off tilt X", "Наклон втор. X"); p("Off turn Y", "Поворот втор. Y"); p("Off roll Z", "Крен втор. Z"); p("Off size", "Размер втор.");
        p("Preset", "Пресет"); p("Sky red %", "Небо красный %"); p("Sky green %", "Небо зелёный %"); p("Sky blue %", "Небо синий %");
        p("Custom time of day", "Своё время суток"); p("Time (0-24000)", "Время (0-24000)"); p("Tint fog", "Тонировать туман");
        p("Distance (blocks)", "Дистанция (блоки)"); p("Softness %", "Мягкость %");
        p("Custom red %", "Свой красный %"); p("Custom green %", "Свой зелёный %"); p("Custom blue %", "Свой синий %");
        p("Max radius", "Макс. радиус"); p("Duration (ms)", "Длительность (мс)"); p("Style", "Стиль"); p("Color theme", "Цветовая тема");
        p("Opacity %", "Прозрачность %"); p("Size", "Размер"); p("Show for (s)", "Показывать (с)");
        p("Fly height (blocks)", "Высота полёта (блоки)"); p("Soul sparks", "Искры души"); p("Show enemy name", "Показывать ник врага");
        p("Ratio (width / height)", "Соотношение (ширина / высота)");
        p("Ping", "Пинг"); p("FPS", "FPS"); p("TPS", "TPS"); p("Coordinates", "Координаты"); p("Nickname", "Ник");
        p("Layout", "Расположение"); p("Item", "Предмет"); p("Label", "Подпись"); p("Show READY", "Показывать READY");
        p("Show armor %", "Показывать броню %"); p("Show distance", "Показывать дистанцию");
        p("Mouse buttons", "Кнопки мыши"); p("Show CPS", "Показывать CPS"); p("Space bar", "Пробел"); p("Solid keys", "Сплошные клавиши");
        p("Also enemy pearls", "Ещё и чужие жемчуги"); p("Source", "Источник"); p("Volume buttons", "Кнопки громкости");
        p("Show when nothing plays", "Показывать, когда ничего не играет"); p("Gap", "Зазор"); p("Thickness", "Толщина");
        p("Expand when moving", "Расширять в движении"); p("Outline", "Обводка"); p("Hide vanilla crosshair", "Скрыть ванильный прицел");
        p("Particles", "Частицы"); p("Disable clouds", "Отключить облака"); p("Disable entity shadows", "Отключить тени сущностей");
        p("Fast graphics", "Быстрая графика"); p("Entity distance", "Дистанция сущностей"); p("No biome blend", "Без смешивания биомов");
        p("Min FPS", "Мин. FPS");
        // new modules
        p("No place delay", "Без задержки установки"); p("No hit delay", "Без задержки удара");
        p("Distance", "Дистанция"); p("Jumping", "Прыжки"); p("Armor and sword", "Броня и меч");
        p("Knockback on hit", "Отдача при ударе"); p("Hit counter", "Счётчик попаданий");


        // ---- v1.3: friends, colors, new GUI ----
        p("Friends", "Друзья"); p("Friends HUD", "HUD друзей"); p("Add a friend", "Добавить друга");
        p("Type a nickname and press Enter, or click a player below. Chat: .add friend nick", "Введи ник и нажми Enter или кликни по игроку ниже. Чат: .add friend ник");
        p("Nickname...", "Ник..."); p("Add", "Добавить"); p("Nearby players", "Игроки рядом"); p("nearby", "рядом"); p("not nearby", "не рядом");
        p("Friends get their own color in name tags and are skipped by hit effects.", "Друзья получают свой цвет в неймтегах и пропускаются эффектами ударов.");
        p("No friends yet. Use the field above or type .add friend nick in chat.", "Друзей пока нет. Используй поле выше или напиши в чат .add friend ник");
        p("Remove all", "Удалить всех"); p("Friend list cleared", "Список друзей очищен"); p("Friend added: ", "Друг добавлен: ");
        p("Friend removed: ", "Друг удалён: "); p("Already a friend", "Уже в друзьях"); p("Bad nickname", "Неверный ник"); p("That is you :)", "Это ты :)");
        p("Your friend list. Add / remove in chat: .add friend nick  /  .delete friend nick. Friends get their own color in name tags and are skipped by hit effects",
          "Список друзей. Добавить / удалить в чате: .add friend ник  /  .delete friend ник. Друзья получают свой цвет в неймтегах и пропускаются эффектами ударов");
        p("List of your friends that are near you. Movable. Add friends in chat: .add friend nick", "Список друзей рядом с тобой. Двигается. Добавить друга в чате: .add friend ник");
        p("Friend color", "Цвет друга"); p("Color in name tags", "Цвет в неймтегах"); p("[F] badge", "Значок [F]");
        p("No hit effects on friends", "Без эффектов ударов на друзьях"); p("Block hitting friends", "Блокировать удары по друзьям");
        p("Glass cards behind HUD blocks (off = clean text only)", "Стеклянные карточки за блоками HUD (выкл = только текст)");
        p("Accent line", "Акцентная линия"); p("Glow border", "Светящаяся рамка");
        p("Themes", "Темы"); p("Pick a ready color theme. It colors the menu and the HUD.", "Выбери готовую цветовую тему. Она красит меню и HUD.");
        p("Pick a quick color or type a HEX code. It switches to the Custom theme.", "Выбери быстрый цвет или введи HEX-код. Включится тема Custom.");
        p("Soft moving haze inside the window. Pick any color.", "Мягкая движущаяся дымка в окне. Выбери любой цвет.");
        p("Apply", "Применить"); p("Color applied", "Цвет применён"); p("Bad HEX", "Неверный HEX");
        p("Gradient shift", "Сдвиг градиента"); p("Custom fog hue", "Оттенок своего тумана"); p("Custom fog saturation %", "Насыщенность своего тумана %");
        p("Rainbow", "Радуга"); p("Theme blend", "Смесь темы");
        p("Red", "Красный"); p("Orange", "Оранжевый"); p("Gold", "Золотой"); p("Lime", "Лайм"); p("Green", "Зелёный"); p("Mint", "Мята");
        p("Cyan", "Голубой"); p("Azure", "Лазурный"); p("Blue", "Синий"); p("Indigo", "Индиго"); p("Purple", "Фиолетовый");
        p("Magenta", "Маджента"); p("Pink", "Розовый"); p("Rose", "Роза"); p("Gray", "Серый"); p("Black", "Чёрный");
        p("Pink", "Розовый"); p("Ocean", "Океан"); p("Toxic", "Токсик"); p("Ice", "Лёд"); p("Dawn", "Рассвет"); p("Aurora", "Аврора"); p("Lava", "Лава");
        p("Violet", "Фиолетовый"); p("Crimson", "Малиновый"); p("Emerald", "Изумруд"); p("Sakura", "Сакура"); p("Mono", "Моно");
        p("Orchid", "Орхидея"); p("Neon", "Неон"); p("Berry", "Ягода"); p("Blood", "Кровь"); p("Peach", "Персик"); p("Sky", "Небо");
        p("Midnight", "Полночь"); p("Coffee", "Кофе"); p("Steel", "Сталь"); p("Custom", "Свой");

        // ---- options ----
        p("All", "Все"); p("Blood", "Кровь"); p("Circle", "Круг"); p("Close", "Близко"); p("Cross", "Крест");
        p("Cross + Dot", "Крест + точка"); p("Custom", "Свой"); p("Decreased", "Уменьшено"); p("Dot", "Точка");
        p("Evil vortex", "Злой вихрь"); p("Far", "Далеко"); p("Ghost", "Призрак"); p("Gold", "Золото"); p("Hearts", "Сердечки");
        p("Hold", "Удержание"); p("Horizontal", "Горизонтально"); p("In-game files / links", "Файлы в игре / ссылки");
        p("Item name", "Название предмета"); p("Minimal", "Минимум"); p("Night", "Ночь"); p("PC media (Windows)", "Медиа ПК (Windows)");
        p("Rainbow", "Радуга"); p("Red", "Красный"); p("Silhouette", "Силуэт"); p("Sky (auto)", "Небо (авто)"); p("Sunset", "Закат");
        p("Tap", "Тап"); p("Theme", "Тема"); p("Vertical", "Вертикально"); p("Void", "Бездна"); p("Vortex", "Вихрь"); p("White", "Белый");
        p("Rain", "Дождь"); p("Snow", "Снег"); p("Space", "Космос"); p("Halloween", "Хэллоуин"); p("Autumn", "Осень");
        p("Ender Eye", "Глаз эндера"); p("Netherite Ingot", "Незеритовый слиток"); p("Phantom Membrane", "Мембрана фантома");
        p("Sugar", "Сахар"); p("Dried Kelp", "Сушёная ламинария"); p("Snowball", "Снежок"); p("Ender Pearl", "Жемчуг эндера");
        p("Chorus Fruit", "Плод хоруса"); p("Totem of Undying", "Тотем бессмертия"); p("Golden Apple", "Золотое яблоко");
        p("Ench. Golden Apple", "Зачар. золотое яблоко"); p("Fire Charge", "Огненный шар"); p("Wind Charge", "Заряд ветра");
        p("Firework Rocket", "Фейерверк"); p("Shield", "Щит");
    }
}
