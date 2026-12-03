package com.example.meituanmenu;

import java.util.ArrayList;
import java.util.List;

/** 仿美团外卖菜单数据模型：分类、菜品与右侧列表分组行 */
public final class MenuModels {

    private MenuModels() {}

    public static class Category {
        public final int id;
        public final String name;
        public final String subtitle;
        public final int iconRes; // 0 表示无图标

        public Category(int id, String name, String subtitle, int iconRes) {
            this.id = id;
            this.name = name;
            this.subtitle = subtitle;
            this.iconRes = iconRes;
        }
    }

    public static class Dish {
        public final int id;
        public final int categoryId;
        public final String name;
        public final String desc;
        public final String sales;
        public final String badge;
        public final boolean yellowBadge;
        public final String discountTag;
        public final double price;
        public final double originPrice;
        public final int imageRes;

        public Dish(int id, int categoryId, String name, String desc, String sales,
                    String badge, boolean yellowBadge, String discountTag,
                    double price, double originPrice, int imageRes) {
            this.id = id;
            this.categoryId = categoryId;
            this.name = name;
            this.desc = desc;
            this.sales = sales;
            this.badge = badge;
            this.yellowBadge = yellowBadge;
            this.discountTag = discountTag;
            this.price = price;
            this.originPrice = originPrice;
            this.imageRes = imageRes;
        }
    }

    public static class RightRow {
        public static final int TYPE_SECTION = 0;
        public static final int TYPE_DISH = 1;

        public final int type;
        public final int categoryIndex;
        public final Category category;
        public final Dish dish;

        public static RightRow section(int catIdx, Category cat) {
            return new RightRow(TYPE_SECTION, catIdx, cat, null);
        }

        public static RightRow dish(int catIdx, Dish dish) {
            return new RightRow(TYPE_DISH, catIdx, null, dish);
        }

        private RightRow(int type, int categoryIndex, Category category, Dish dish) {
            this.type = type;
            this.categoryIndex = categoryIndex;
            this.category = category;
            this.dish = dish;
        }
    }

    public static List<Category> createCategories() {
        List<Category> list = new ArrayList<>();
        list.add(new Category(0, "热销榜", "大家都在点", R.drawable.ic_fire));
        list.add(new Category(1, "超值套餐", "单人管饱", R.drawable.ic_discount));
        list.add(new Category(2, "招牌盖饭", "现炒热锅", 0));
        list.add(new Category(3, "经典面食", "劲道手工面", 0));
        list.add(new Category(4, "风味小菜", "下饭必点", 0));
        list.add(new Category(5, "冰爽饮品", "解腻清爽", 0));
        return list;
    }

    public static List<Dish> createDishes() {
        List<Dish> list = new ArrayList<>();
        // 0: 热销榜
        list.add(new Dish(101, 0, "招牌秘制黄焖鸡米饭",
                "精选三黄鸡腿肉配香菇土豆，汤汁拌饭一绝",
                "月售 2860  好评度 99%", "热销No.1", false, "7.8折 限1份",
                22.8, 29.0, R.drawable.dish_hmj));
        list.add(new Dish(102, 0, "香辣酥骨排骨饭",
                "软烂脱骨猪肋排，微辣焦香配东北五常米",
                "月售 1642  好评度 98%", "店长推荐", true, "满减可用",
                26.8, 32.0, R.drawable.dish_paigu));
        list.add(new Dish(103, 0, "浓汤番茄牛腩饭",
                "新疆熟番茄慢炖大块牛腩，酸甜开胃老少皆宜",
                "月售 1420  好评度 98%", "", false, "人气必点",
                28.5, 34.0, R.drawable.dish_niunan));

        // 1: 超值套餐
        list.add(new Dish(201, 1, "单人超值霸王套餐",
                "招牌黄焖鸡 + 卤蛋 + 香酥鸡翅2只 + 冰柠檬茶",
                "月售 1985  好评度 99%", "超值7折", false, "立省¥11.2",
                31.8, 43.0, R.drawable.combo_set));

        // 2: 招牌盖饭
        list.add(new Dish(301, 2, "经典宫保鸡丁盖饭",
                "鲜嫩鸡丁配香脆花生米，糊辣荔枝口超下饭",
                "月售 986  好评度 97%", "", false, "满减可用",
                21.0, 25.0, R.drawable.dish_gongbao));
        list.add(new Dish(302, 2, "老成都鱼香肉丝饭",
                "黑木耳胡萝卜配精瘦肉丝，酸甜微辣分量足",
                "月售 874  好评度 96%", "", false, "",
                20.5, 24.0, R.drawable.dish_yuxiang));

        // 3: 经典面食
        list.add(new Dish(401, 3, "秘制红烧牛肉面",
                "大块卤牛腱子配爽滑拉面与鲜嫩油菜",
                "月售 1130  好评度 98%", "回头客多", true, "免费加面",
                24.0, 28.0, R.drawable.dish_niuroumian));

        // 4: 风味小菜
        list.add(new Dish(501, 4, "香酥奥尔良炸鸡翅（4只）",
                "外皮金黄酥脆，内里鲜嫩爆汁，配甜辣蘸酱",
                "月售 1265  好评度 98%", "", false, "加购特惠",
                14.9, 18.0, R.drawable.dish_jichi));
        list.add(new Dish(502, 4, "爽脆酸辣土豆丝",
                "手工现切细丝猛火爆炒，清脆爽口极解腻",
                "月售 792  好评度 97%", "", false, "",
                12.0, 15.0, R.drawable.dish_tudousi));

        // 5: 冰爽饮品
        list.add(new Dish(601, 5, "暴打香水柠檬茶（大杯）",
                "现捶广东香水柠檬配醇香红茶，清爽解腻",
                "月售 1540  好评度 99%", "冰爽推荐", true, "第2杯半价",
                9.9, 14.0, R.drawable.drink_ningmeng));
        list.add(new Dish(602, 5, "古法冰镇桂花酸梅汤",
                "乌梅山楂甘草慢熬6小时，冰凉生津开胃",
                "月售 918  好评度 98%", "", false, "",
                7.9, 10.0, R.drawable.drink_suanmei));
        return list;
    }
}
