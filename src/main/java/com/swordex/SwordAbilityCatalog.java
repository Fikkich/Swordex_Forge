package com.swordex;

/** Player-facing names and exact descriptions for all one hundred abilities. */
public final class SwordAbilityCatalog {
    private static final String[] NAMES = split("""
            Светлячок|Лечебная искра|Порыв бегуна|Воздушный толчок|Огнетушитель|Полевой паёк|Зрение совы|Жабры странника|Липкий круг|Зов урожая|
            Огненный след|Кольцо инея|Ядовитое дыхание|Паутинная клетка|Прыжок ветра|Малый огненный шар|Морозный снаряд|Короткий скачок|Щит оруженосца|Ремонтный импульс|
            Небесная игла|Призыв дождя|Разгон облаков|Верный волк|Рой защитников|Страж из железа|Клыки земли|Жар лавы|Подрывная волна|Магнит Бездны|
            Огненное кольцо|Ледяная стена|Снежный караул|Костяной стрелок|Зелёный прилив|Круг очищения|Обмен местами|Часовая вязь|Покров фантома|Каменная кожа|
            Цепная молния|Грозовой фронт|Залп пламени|Воронка ветра|Земляной разлом|Ледяная тюрьма|Кровавый обмен|Охотничья метка|Фениксово сердце|Страж глубин|
            Метеоритная искра|Град молний|Тройной голем|Драконов залп|Чёрная дыра|Скачок сквозь строй|Остановка стаи|Великое очищение|Источник жизни|Аура маяка|
            Шторм клинков|Вулканический дождь|Полярная ночь|Чумной круг|Громовой таран|Призрачная армия|Изумрудный договор|Печать бессмертия|Портал домой|Переплавка боли|
            Железный легион|Небесная буря|Лавовый шторм|Ледниковый взрыв|Гравитационный колодец|Парад големов|Дыхание дракона|Сфера времени|Солнечное возрождение|Маяк войны|
            Суд молний|Падение звёзд|Адский горизонт|Абсолютный ноль|Сингулярность|Марш титанов|Конец ночи|Перемотка судьбы|Корона стихий|Разлом измерений|
            Апокалипсис|Генезис|Трансцендентность|Имперский приказ|Доминион|Катаклизм|Создание мира|Разрушение мира|Сто миров|Абсолют Swordex
            """);

    private static final String[] DESCRIPTIONS = split("""
            ПКМ: подсвечивает существ рядом на 8 сек.|ПКМ: восстанавливает 3 здоровья.|ПКМ: даёт Скорость I на 8 сек.|ПКМ: мягко отталкивает ближайших врагов.|ПКМ: тушит владельца и ближайший огонь.|ПКМ: восстанавливает 4 единицы голода.|ПКМ: даёт ночное зрение на 30 сек.|ПКМ: даёт подводное дыхание на 30 сек.|ПКМ: замедляет врагов вокруг на 5 сек.|ПКМ: ускоряет рост растений вокруг.|
            ПКМ: оставляет короткую дорожку огня.|ПКМ: замораживает ближайших врагов.|ПКМ: отравляет существ в малом радиусе.|ПКМ: сильно замедляет выбранную цель.|ПКМ: подбрасывает владельца вперёд и вверх.|ПКМ: выпускает малый взрывной огненный шар.|ПКМ: поражает цель морозом и уроном.|ПКМ: переносит владельца на 6 блоков вперёд.|ПКМ: даёт Поглощение II на 12 сек.|ПКМ: немного чинит меч ценой опыта.|
            ПКМ: бьёт выбранную цель одной молнией.|ПКМ: включает дождь на 2 минуты.|ПКМ: очищает небо и прекращает грозу.|ПКМ: призывает приручённого волка-защитника.|ПКМ: призывает рой пчёл против выбранной цели.|ПКМ: раз в минуту призывает железного голема.|ПКМ: подбрасывает и ранит врагов по линии.|ПКМ: стреляет сгустком жара лавы.|ПКМ: создаёт безопасную для владельца ударную волну.|ПКМ: притягивает существ и предметы вокруг.|
            ПКМ: зажигает кольцо вокруг владельца.|ПКМ: поднимает перед владельцем стену льда.|ПКМ: призывает двух снежных големов.|ПКМ: призывает скелета, атакующего выбранную цель.|ПКМ: лечит союзников и ускоряет растения.|ПКМ: снимает отрицательные эффекты с союзников.|ПКМ: меняется местами с выбранной целью.|ПКМ: резко замедляет всех врагов вокруг.|ПКМ: даёт невидимость и скорость.|ПКМ: даёт Сопротивление II и замедление.|
            ПКМ: молния перескакивает между пятью врагами.|ПКМ: вызывает короткую грозу и случайные молнии.|ПКМ: выпускает три огненных шара веером.|ПКМ: подбрасывает и разбрасывает большую группу врагов.|ПКМ: наносит урон и ломает строй врагов по линии.|ПКМ: заключает цель и соседей в сильный мороз.|ПКМ: тратит здоровье и наносит тройной урон вокруг.|ПКМ: подсвечивает цель и увеличивает урон по ней.|ПКМ: спасает от малого здоровья, лечит и поджигает врагов.|ПКМ: призывает железного и двух снежных стражей.|
            ПКМ: запускает мощный взрывной метеор.|ПКМ: вызывает дождь молний вокруг выбранной цели.|ПКМ: призывает трёх железных големов.|ПКМ: выпускает пять огненных шаров.|ПКМ: стягивает врагов в точку и наносит урон.|ПКМ: телепортируется за цель и отбрасывает строй.|ПКМ: полностью останавливает ближайших врагов.|ПКМ: снимает все отрицательные эффекты и лечит союзников.|ПКМ: создаёт мощную лечебную волну.|ПКМ: даёт союзникам набор эффектов маяка.|
            ПКМ: рассекает всех врагов вокруг серией ударов.|ПКМ: обрушивает вокруг взрывные огненные сгустки.|ПКМ: замораживает, ослепляет и ослабляет врагов.|ПКМ: накладывает яд, слабость и иссушение.|ПКМ: молниеносно бросает владельца вперёд.|ПКМ: призывает отряд скелетов против цели.|ПКМ: превращает опыт в лечение и поглощение.|ПКМ: даёт Тотемное спасение на критическом здоровье.|ПКМ: переносит владельца к точке возрождения.|ПКМ: превращает полученный урон в силу и регенерацию.|
            ПКМ: призывает пять железных големов.|ПКМ: включает грозу и создаёт двенадцать молний.|ПКМ: выпускает девять огненных шаров.|ПКМ: наносит огромный морозный урон вокруг.|ПКМ: притягивает врагов, затем взрывает центр.|ПКМ: призывает железных и снежных защитников.|ПКМ: создаёт широкую волну драконьего огня.|ПКМ: останавливает врагов и ускоряет союзников.|ПКМ: полностью лечит и даёт второй шанс.|ПКМ: усиливает союзников всеми боевыми эффектами.|
            ПКМ: поражает до двадцати врагов молниями.|ПКМ: вызывает серию небесных взрывов.|ПКМ: создаёт стену огня и залп метеоров.|ПКМ: почти полностью останавливает и замораживает врагов.|ПКМ: собирает всех врагов в точку и сокрушает их.|ПКМ: призывает десять железных големов.|ПКМ: прекращает ночь, лечит союзников и обжигает врагов.|ПКМ: возвращает здоровье и телепортирует из опасности.|ПКМ: одновременно вызывает огонь, лёд, ветер и молнию.|ПКМ: телепортирует врагов в центр разрушительного разлома.|
            ПКМ: гроза, огненный залп и массовый урон.|ПКМ: лечит, насыщает и создаёт отряд защитников.|ПКМ: даёт полёт-прыжок, скорость, силу и неуязвимость.|ПКМ: заставляет всех врагов замереть и упасть на колени.|ПКМ: подчиняет поле боя притяжением и цепными молниями.|ПКМ: вызывает двадцать небесных ударов и взрывов.|ПКМ: создаёт безопасную область, лечит союзников и строит защиту.|ПКМ: уничтожает строй врагов серией мощных взрывов.|ПКМ: призывает легион големов и стихийный шторм.|ПКМ: абсолютная способность: время, гроза, метеоры, лечение и легион.
            """);
    private static final String[] NAMES_EN = split("""
            Firefly|Healing Spark|Runner's Gust|Air Push|Extinguisher|Field Ration|Owl Sight|Wanderer's Gills|Sticky Circle|Harvest Call|
            Fire Trail|Frost Ring|Poison Breath|Web Prison|Wind Leap|Lesser Fireball|Frost Bolt|Short Blink|Squire's Shield|Repair Pulse|
            Sky Needle|Call Rain|Clear Skies|Faithful Wolf|Guardian Swarm|Iron Guardian|Earth Fangs|Lava Heat|Blast Wave|Void Magnet|
            Fire Circle|Ice Wall|Snow Guard|Bone Archer|Green Tide|Cleansing Circle|Position Swap|Time Bind|Phantom Veil|Stone Skin|
            Chain Lightning|Storm Front|Flame Volley|Wind Vortex|Earth Rift|Ice Prison|Blood Exchange|Hunter's Mark|Phoenix Heart|Deep Guard|
            Meteor Spark|Lightning Rain|Triple Golem|Dragon Volley|Black Hole|Blink Through Ranks|Pack Stasis|Greater Cleanse|Life Spring|Beacon Aura|
            Blade Storm|Volcanic Rain|Polar Night|Plague Circle|Thunder Charge|Phantom Army|Emerald Pact|Immortality Seal|Home Portal|Pain Forge|
            Iron Legion|Celestial Storm|Lava Storm|Glacial Burst|Gravity Well|Golem Parade|Dragon Breath|Time Sphere|Solar Rebirth|War Beacon|
            Lightning Judgment|Falling Stars|Infernal Horizon|Absolute Zero|Singularity|Titan March|End of Night|Fate Rewind|Elemental Crown|Dimensional Rift|
            Apocalypse|Genesis|Transcendence|Imperial Order|Dominion|Cataclysm|World Creation|World Destruction|Hundred Worlds|Absolute Swordex
            """);
    private static final String[] DESCRIPTIONS_EN = split("""
            RMB: reveals nearby creatures for 8 seconds.|RMB: restores 3 health.|RMB: grants Speed I for 8 seconds.|RMB: gently pushes nearby enemies away.|RMB: extinguishes the wielder and nearby fire.|RMB: restores 4 hunger points.|RMB: grants Night Vision for 30 seconds.|RMB: grants Water Breathing for 30 seconds.|RMB: slows nearby enemies for 5 seconds.|RMB: rapidly grows nearby plants.|
            RMB: leaves a short trail of fire.|RMB: freezes nearby enemies.|RMB: poisons creatures in a small radius.|RMB: heavily slows the selected target.|RMB: launches the wielder forward and upward.|RMB: fires a small explosive fireball.|RMB: damages and freezes the selected target.|RMB: teleports 6 blocks forward.|RMB: grants Absorption II for 12 seconds.|RMB: repairs the sword slightly at the cost of XP.|
            RMB: strikes the selected target with lightning.|RMB: starts rain for 2 minutes.|RMB: clears rain and thunder.|RMB: summons a tamed guardian wolf.|RMB: summons bees against the selected target.|RMB: summons an iron golem once per minute.|RMB: damages and launches enemies along a line.|RMB: fires a concentrated blast of lava heat.|RMB: creates a shockwave harmless to the wielder.|RMB: pulls nearby creatures and items inward.|
            RMB: ignites a ring around the wielder.|RMB: raises a packed-ice wall ahead.|RMB: summons two snow golems.|RMB: summons skeletons against the selected target.|RMB: heals allies and grows plants.|RMB: removes effects from nearby allies.|RMB: swaps places with the selected target.|RMB: nearly stops every nearby enemy.|RMB: grants invisibility and speed.|RMB: grants Resistance II with a movement penalty.|
            RMB: lightning chains through five enemies.|RMB: starts a storm with random lightning strikes.|RMB: fires three fireballs in a fan.|RMB: launches a large group of enemies away.|RMB: tears through an enemy line.|RMB: imprisons a group in extreme frost.|RMB: spends health to deal triple area damage.|RMB: reveals and severely weakens a target.|RMB: heals the wielder and surrounds them with fire.|RMB: summons iron and snow guardians.|
            RMB: launches a powerful explosive meteor.|RMB: rains lightning around the selected target.|RMB: summons three iron golems.|RMB: fires five explosive fireballs.|RMB: pulls enemies together and damages the center.|RMB: blinks behind a target and scatters its formation.|RMB: completely stops nearby enemies.|RMB: clears effects and heals nearby allies.|RMB: creates a powerful healing wave.|RMB: grants allies a full beacon effect set.|
            RMB: strikes every nearby enemy repeatedly.|RMB: drops explosive fireballs around the wielder.|RMB: freezes, blinds and weakens enemies.|RMB: applies poison, weakness and wither.|RMB: hurls the wielder forward with lightning force.|RMB: summons a skeleton squad against a target.|RMB: converts experience into healing and absorption.|RMB: grants powerful emergency regeneration and resistance.|RMB: performs a long-range escape teleport.|RMB: turns pain into strength and regeneration.|
            RMB: summons five iron golems.|RMB: starts a storm and calls twelve lightning strikes.|RMB: fires nine explosive fireballs.|RMB: deals massive freezing damage in an area.|RMB: pulls enemies inward, then detonates the center.|RMB: summons a mixed iron and snow guard.|RMB: unleashes dragon fire and withering energy.|RMB: stops enemies while empowering allies.|RMB: fully heals and grants a powerful second chance.|RMB: empowers allies with every major combat effect.|
            RMB: strikes up to twenty enemies with lightning.|RMB: calls a sequence of explosions from the sky.|RMB: creates a fire ring and meteor volley.|RMB: nearly stops and fully freezes enemies.|RMB: crushes all nearby enemies into one point.|RMB: summons ten iron golems.|RMB: ends the night, heals allies and burns enemies.|RMB: restores health and retreats from danger.|RMB: combines fire, frost, wind and lightning.|RMB: pulls enemies into a devastating dimensional rift.|
            RMB: combines thunder, fire volleys and mass damage.|RMB: heals, feeds and summons a guardian army.|RMB: grants a super leap, speed, strength and resistance.|RMB: forces every nearby enemy into total stasis.|RMB: controls the battlefield with gravity and chain lightning.|RMB: calls twenty heavenly strikes and explosions.|RMB: creates protection, healing and a guardian force.|RMB: destroys enemy formations with massive explosions.|RMB: summons a golem legion and elemental storm.|RMB: ultimate power: time, thunder, meteors, healing and a legion.
            """);

    private SwordAbilityCatalog() {}

    public static String name(int index) {
        return SwordexLanguage.isEnglish() ? NAMES_EN[index] : NAMES[index];
    }

    public static String description(int index) {
        return (SwordexLanguage.isEnglish() ? DESCRIPTIONS_EN[index] : DESCRIPTIONS[index])
                + SwordexLanguage.text(" Перезарядка: ", " Cooldown: ")
                + SwordAbilities.cooldownSeconds(index)
                + SwordexLanguage.text(" сек.", " sec.");
    }

    private static String[] split(String value) {
        String[] result = value.replace("\r", "").replace("\n", "").split("\\|");
        for (int i = 0; i < result.length; i++) result[i] = result[i].trim();
        if (result.length != 100) {
            throw new IllegalStateException("Swordex requires exactly 100 ability texts, got " + result.length);
        }
        return result;
    }
}
