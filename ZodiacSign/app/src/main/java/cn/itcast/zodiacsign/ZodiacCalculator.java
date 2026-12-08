package cn.itcast.zodiacsign;

/**
 * 星座判断、日期合法性校验与星象档案工具类
 */
public final class ZodiacCalculator {

    public static final class ZodiacProfile {
        public final String name;
        public final String englishName;
        public final String dateRange;
        public final String element;
        public final String rulingPlanet;
        public final String luckyColor;
        public final String[] traits;
        public final String summary;

        public ZodiacProfile(
                String name,
                String englishName,
                String dateRange,
                String element,
                String rulingPlanet,
                String luckyColor,
                String[] traits,
                String summary
        ) {
            this.name = name;
            this.englishName = englishName;
            this.dateRange = dateRange;
            this.element = element;
            this.rulingPlanet = rulingPlanet;
            this.luckyColor = luckyColor;
            this.traits = traits;
            this.summary = summary;
        }
    }

    private static final int[] MAX_DAYS_PER_MONTH = {
            31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31
    };

    /**
     * 每月星座分界日：当 day < SPLIT_DAYS[month - 1] 时取 PROFILES[month - 1]，
     * 否则取 PROFILES[month]。
     */
    private static final int[] SPLIT_DAYS = {
            20, 19, 21, 20, 21, 22, 23, 23, 23, 24, 23, 22
    };

    private static final ZodiacProfile CAPRICORN = new ZodiacProfile(
            "摩羯座", "CAPRICORN", "12.22 - 01.19", "土象星座", "土星", "深海蓝",
            new String[]{"沉稳务实", "意志坚定", "目标清晰"},
            "冷静理性、脚踏实地，擅长用长期主义与自律把宏伟蓝图一步步化为现实。"
    );

    private static final ZodiacProfile[] PROFILES = {
            CAPRICORN,
            new ZodiacProfile(
                    "水瓶座", "AQUARIUS", "01.20 - 02.18", "风象星座", "天王星", "星河青",
                    new String[]{"独立思辨", "创意十足", "前卫通透"},
                    "思维跳脱且富有远见，善于打破常规边界，在人群中散发独特的理性魅力。"
            ),
            new ZodiacProfile(
                    "双鱼座", "PISCES", "02.19 - 03.20", "水象星座", "海王星", "月光紫",
                    new String[]{"细腻温柔", "想象丰富", "共情力强"},
                    "内心丰盈而浪漫，对色彩、艺术与情绪有着敏锐直觉，总能予人温暖慰藉。"
            ),
            new ZodiacProfile(
                    "白羊座", "ARIES", "03.21 - 04.19", "火象星座", "火星", "赤焰红",
                    new String[]{"热忱果敢", "行动力强", "率真明朗"},
                    "自带破局先锋的蓬勃朝气，面对未知从不怯场，以赤诚与速度点燃全场。"
            ),
            new ZodiacProfile(
                    "金牛座", "TAURUS", "04.20 - 05.20", "土象星座", "金星", "翡翠绿",
                    new String[]{"稳重可靠", "审美出众", "笃定从容"},
                    "注重品质与秩序，拥有令人安心的定力与耐心，擅长在慢节奏中沉淀丰硕成果。"
            ),
            new ZodiacProfile(
                    "双子座", "GEMINI", "05.21 - 06.21", "风象星座", "水星", "晨曦黄",
                    new String[]{"机敏灵动", "表达流畅", "好奇善学"},
                    "对世界永远保持旺盛求知欲，思维敏捷、妙语连珠，能迅速适应多变场景。"
            ),
            new ZodiacProfile(
                    "巨蟹座", "CANCER", "06.22 - 07.22", "水象星座", "月亮", "珍珠白",
                    new String[]{"温润体贴", "重情守诺", "直觉敏锐"},
                    "外柔内刚且极具守护意识，擅长营造归属感，在细节处流露深沉而真诚的关怀。"
            ),
            new ZodiacProfile(
                    "狮子座", "LEO", "07.23 - 08.22", "火象星座", "太阳", "曜石金",
                    new String[]{"自信耀眼", "大气坦荡", "自带气场"},
                    "如正午骄阳般慷慨炽热，天生具备凝聚力与领导风范，敢于承担也乐于照亮他人。"
            ),
            new ZodiacProfile(
                    "处女座", "VIRGO", "08.23 - 09.22", "土象星座", "水星", "冷雾灰",
                    new String[]{"条理清晰", "精益求精", "洞察入微"},
                    "崇尚高效与极致细节，具备出色的逻辑拆解力，总能把复杂事务打理得井井有条。"
            ),
            new ZodiacProfile(
                    "天秤座", "LIBRA", "09.23 - 10.23", "风象星座", "金星", "云霞粉",
                    new String[]{"优雅平衡", "温和得体", "审美敏锐"},
                    "追求和谐与美感，善于倾听不同立场并巧妙协调分歧，举手投足尽显从容分寸。"
            ),
            new ZodiacProfile(
                    "天蝎座", "SCORPIO", "10.24 - 11.22", "水象星座", "冥王星", "暗夜紫",
                    new String[]{"专注深邃", "洞察力强", "韧性极佳"},
                    "内心笃定且极具穿透力，认准目标便全力以赴，在逆境中往往展现惊人爆发力。"
            ),
            new ZodiacProfile(
                    "射手座", "SAGITTARIUS", "11.23 - 12.21", "火象星座", "木星", "晴空蓝",
                    new String[]{"自由豁达", "乐观开朗", "热爱探索"},
                    "心怀远方与星辰大海，坦率幽默且富有冒险精神，总能在探索中收获全新视野。"
            ),
            CAPRICORN
    };

    private ZodiacCalculator() {
    }

    public static boolean isValidDate(int month, int day) {
        if (month < 1 || month > 12) {
            return false;
        }
        return day >= 1 && day <= MAX_DAYS_PER_MONTH[month - 1];
    }

    public static int getMaxDayOfMonth(int month) {
        if (month < 1 || month > 12) {
            return 0;
        }
        return MAX_DAYS_PER_MONTH[month - 1];
    }

    public static ZodiacProfile getZodiacProfile(int month, int day) {
        if (!isValidDate(month, day)) {
            throw new IllegalArgumentException("Invalid birth date: " + month + "-" + day);
        }
        int index = day < SPLIT_DAYS[month - 1] ? month - 1 : month;
        return PROFILES[index];
    }

    public static String getZodiacSign(int month, int day) {
        return getZodiacProfile(month, day).name;
    }
}
