package com.example.newsfeedpage;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.newsfeedpage.databinding.ActivityMainBinding;
import com.example.newsfeedpage.databinding.ItemNewsBinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 实验二：仿今日头条信息流
 * <p>
 * 布局：根布局用 FrameLayout 承载“内容 + 悬浮回到顶部按钮”，
 * 内容区用 LinearLayout 自上而下排列搜索栏、频道栏、列表、底部导航。
 * 交互：频道切换过滤列表、ToggleButton 关注、热榜换一换、滚动显示回到顶部。
 */
public class MainActivity extends AppCompatActivity {

    private final int[] tabIds = {R.id.tab_recommend, R.id.tab_video, R.id.tab_image,
            R.id.tab_hot, R.id.tab_ent};
    private final int[] tabTextIds = {R.id.tv_tab_recommend, R.id.tv_tab_video,
            R.id.tv_tab_image, R.id.tv_tab_hot, R.id.tv_tab_ent};
    private final int[] indicatorIds = {R.id.ind_recommend, R.id.ind_video,
            R.id.ind_image, R.id.ind_hot, R.id.ind_ent};

    private ActivityMainBinding binding;
    private final List<NewsItem> allNews = new ArrayList<>();
    private final List<String> hotTitles = new ArrayList<>();
    private int currentChannel = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fitSystemBars();
        initData();
        initTabs();
        renderHotList();
        renderFeed();
        initActions();
    }

    /** 顶部搜索栏延伸到状态栏下面，底部让出导航栏高度 */
    private void fitSystemBars() {
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(true);

        final int topBarPaddingTop = binding.topBar.getPaddingTop();

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, 0, bars.right, bars.bottom);
            binding.topBar.setPadding(
                    binding.topBar.getPaddingLeft(),
                    topBarPaddingTop + bars.top,
                    binding.topBar.getPaddingRight(),
                    binding.topBar.getPaddingBottom());
            return insets;
        });
    }

    /** 新闻数据：标题、来源、评论数、时间、配图、是否视频、是否热点、是否娱乐、导语 */
    private void initData() {
        allNews.add(new NewsItem("习近平主持亚太经合组织第三十三次领导人非正式会议并发表重要讲话",
                "新华社", "2.1万评", "25分钟前", 2, new int[]{R.drawable.news_8}, false, true, false,
                "11月19日上午，亚太经合组织第三十三次领导人非正式会议在韩国庆州举行。国家主席习近平出席会议并发表重要讲话，围绕构建亚太共同体提出一系列主张。"));
        allNews.add(new NewsItem("各地餐企齐行动，杜绝餐饮浪费",
                "央视新闻客户端", "9884评", "6小时前", 1, new int[]{R.drawable.news_1}, false, true, false,
                "近日，多地餐饮企业联合发起“光盘行动”倡议，通过推出小份菜、按需点餐、主动提供打包服务等方式减少浪费。"));
        allNews.add(new NewsItem("花菜有人焯水，有人直接炒，都错了，看饭店大厨如何做",
                "味美食记", "18评", "刚刚", 3, new int[]{R.drawable.news_2, R.drawable.news_1, R.drawable.news_10}, false, false, false,
                "花菜下锅前到底要不要焯水？饭店大厨给出的答案是：先焯后炒，既能去掉生涩味，又能保持脆嫩的口感。"));
        allNews.add(new NewsItem("睡觉时，双脚突然蹬一下，有踩空感，像从高楼坠落，是咋回事？",
                "民福康健康", "78评", "1小时前", 1, new int[]{R.drawable.news_3}, false, false, false,
                "很多人都有过这样的经历：刚要睡着，身体突然一抖，像踩空一样。医生解释，这属于“入睡抽动”，多数情况下是正常的生理现象。"));
        allNews.add(new NewsItem("实拍外卖小哥砸开小吃店的卷帘门救火，灭火后淡定继续送外卖",
                "生活小记", "678评", "2小时前", 1, new int[]{R.drawable.news_10}, true, true, false,
                "监控画面显示，小吃店后厨突然起火，路过的外卖骑手停下车，用随身工具砸开卷帘门协助灭火，随后继续送餐。"));
        allNews.add(new NewsItem("风调雨顺果实大丰收：果农喜上眉梢，8块一斤抢购难",
                "禾木报告", "189评", "3小时前", 1, new int[]{R.drawable.news_5}, false, false, false,
                "今年气候适宜，果园迎来大丰收，果农忙着采摘分拣，收购价稳定在每斤 8 元左右，仍供不应求。"));
        allNews.add(new NewsItem("国产大飞机 C919 再添新航线，累计运送旅客突破 300 万人次",
                "央视新闻", "4321评", "1小时前", 1, new int[]{R.drawable.news_6}, false, true, false,
                "国产大飞机 C919 新增多条航线，累计运送旅客突破 300 万人次，运营保障体系日趋成熟。"));
        allNews.add(new NewsItem("秋冬穿搭指南：一件大衣的七种搭配，通勤也能很高级",
                "时尚芭莎", "96评", "4小时前", 1, new int[]{R.drawable.news_7}, false, false, true,
                "一件版型利落的大衣，可以覆盖通勤、约会等多种场合。本文整理了七种容易上手的搭配方式，照着穿就不容易出错。"));
        allNews.add(new NewsItem("演唱会门票秒空，加价三倍仍一票难求，平台回应将打击黄牛",
                "娱乐前线", "562评", "5小时前", 1, new int[]{R.drawable.news_4}, false, true, true,
                "多场热门演唱会门票开售即空，二级市场加价明显。平台表示将升级实名购票与退票机制，打击黄牛倒票。"));

        Collections.addAll(hotTitles,
                "习近平出席亚太经合组织领导人非正式会议",
                "APEC 会议通过《庆州宣言》",
                "构建亚太共同体的中国贡献",
                "国产大飞机 C919 再添新航线",
                "多地气温骤降，羽绒服销量翻倍",
                "年轻人开始流行“反向旅游”");
    }

    /** 频道切换 */
    private void initTabs() {
        for (int i = 0; i < tabIds.length; i++) {
            final int index = i;
            findViewById(tabIds[i]).setOnClickListener(v -> switchChannel(index));
        }
        switchChannel(0);
    }

    private void switchChannel(int index) {
        currentChannel = index;
        for (int i = 0; i < tabIds.length; i++) {
            boolean selected = (i == index);
            TextView tab = findViewById(tabTextIds[i]);
            tab.setTextColor(ContextCompat.getColor(this,
                    selected ? R.color.brand_red : R.color.text_primary));
            tab.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
            tab.setTextSize(selected ? 16 : 15);
            findViewById(indicatorIds[i]).setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        }
        renderFeed();
        binding.svFeed.scrollTo(0, 0);
        binding.btnTop.setVisibility(View.GONE);
    }

    /** 按当前频道过滤，并把 item_news 逐条填进 LinearLayout */
    private void renderFeed() {
        LinearLayout container = binding.feedContainer;
        while (container.getChildCount() > 2) {   // 保留关注卡片与热榜卡片
            container.removeViewAt(container.getChildCount() - 1);
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        int count = 0;
        for (NewsItem item : allNews) {
            if (!matches(item)) {
                continue;
            }
            ItemNewsBinding itemBinding = ItemNewsBinding.inflate(inflater, container, false);
            itemBinding.tvTitle.setText(item.title);
            itemBinding.tvSource.setText(item.source);
            itemBinding.tvComment.setText(item.comment);
            itemBinding.tvTime.setText(item.time);
            itemBinding.thumbBox.setVisibility(item.style == 1 ? View.VISIBLE : View.GONE);
            itemBinding.ivHero.setVisibility(item.style == 2 ? View.VISIBLE : View.GONE);
            itemBinding.galleryRow.setVisibility(item.style == 3 ? View.VISIBLE : View.GONE);

            if (item.style == 1) {
                itemBinding.ivThumb.setImageResource(item.images[0]);
                itemBinding.ivPlay.setVisibility(item.hasVideo ? View.VISIBLE : View.GONE);
            } else {
                itemBinding.ivPlay.setVisibility(View.GONE);
            }
            if (item.style == 2) {
                itemBinding.ivHero.setImageResource(item.images[0]);
            }
            if (item.style == 3) {
                itemBinding.ivG1.setImageResource(item.images[0]);
                itemBinding.ivG2.setImageResource(item.images[1]);
                itemBinding.ivG3.setImageResource(item.images[2]);
            }
            itemBinding.getRoot().setOnClickListener(v -> openDetail(item));
            container.addView(itemBinding.getRoot());
            count++;
        }

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText(R.string.empty_feed);
            empty.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            empty.setTextSize(13);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(40), 0, dp(40));
            container.addView(empty);
        }
    }

    private boolean matches(NewsItem item) {
        switch (currentChannel) {
            case 1:
                return item.hasVideo;
            case 2:
                return item.style != 0;
            case 3:
                return item.hot;
            case 4:
                return item.ent;
            default:
                return true;
        }
    }

    /** 热榜列表：名次 + 标题 + 「热/新」标识，前三名用红色 */
    private void renderHotList() {
        LinearLayout container = binding.hotContainer;
        container.removeAllViews();
        for (int i = 0; i < hotTitles.size(); i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(7), 0, dp(7));

            TextView rank = new TextView(this);
            rank.setText(String.valueOf(i + 1));
            rank.setTextSize(13);
            rank.setTypeface(null, Typeface.BOLD);
            rank.setTextColor(ContextCompat.getColor(this,
                    i < 3 ? R.color.brand_red : R.color.text_tertiary));

            TextView title = new TextView(this);
            title.setText(hotTitles.get(i));
            title.setTextSize(13);
            title.setMaxLines(1);
            title.setEllipsize(TextUtils.TruncateAt.END);
            title.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

            row.addView(rank, new LinearLayout.LayoutParams(dp(18), LinearLayout.LayoutParams.WRAP_CONTENT));
            row.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            String tag = i == 0 ? "热" : (i == 1 ? "新" : (i == 3 ? "热" : ""));
            if (!tag.isEmpty()) {
                TextView badge = new TextView(this);
                badge.setText(tag);
                badge.setTextSize(9);
                badge.setTextColor(ContextCompat.getColor(this, R.color.brand_red));
                badge.setBackgroundResource(R.drawable.bg_badge_hot);
                badge.setPadding(dp(3), 0, dp(3), 0);
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                bp.setMarginStart(dp(5));
                row.addView(badge, bp);
            }
            container.addView(row);
        }
    }

    private void initActions() {
        // ToggleButton：关注 / 已关注
        binding.tbFollow.setOnCheckedChangeListener((buttonView, isChecked) ->
                Toast.makeText(this, isChecked ? R.string.toast_followed : R.string.toast_unfollowed,
                        Toast.LENGTH_SHORT).show());

        // 热榜换一换
        binding.tvHotRefresh.setOnClickListener(v -> {
            Collections.rotate(hotTitles, -1);
            renderHotList();
        });

        // 滚动超过一定距离才显示“回到顶部”
        binding.svFeed.setOnScrollChangeListener((v, scrollX, scrollY, oldX, oldY) -> {
            boolean show = scrollY > dp(400);
            if (show && binding.btnTop.getVisibility() != View.VISIBLE) {
                binding.btnTop.setVisibility(View.VISIBLE);
                binding.btnTop.setAlpha(0f);
                binding.btnTop.animate().alpha(1f).setDuration(160).start();
            } else if (!show && binding.btnTop.getVisibility() == View.VISIBLE) {
                binding.btnTop.setVisibility(View.GONE);
            }
        });

        binding.btnTop.setOnClickListener(v -> binding.svFeed.smoothScrollTo(0, 0));

        // 底部导航：本实验只做首页，其它入口给个提示
        binding.navHome.setOnClickListener(v -> binding.svFeed.smoothScrollTo(0, 0));
        binding.navVideo.setOnClickListener(v -> toastNav(getString(R.string.nav_video)));
        binding.navMall.setOnClickListener(v -> toastNav(getString(R.string.nav_mall)));
        binding.navMine.setOnClickListener(v -> toastNav(getString(R.string.nav_mine)));
    }

    /** 点击列表项 → 打开对应标题的详情页 */
    private void openDetail(NewsItem item) {
        Intent intent = new Intent(this, NewsDetailActivity.class);
        intent.putExtra(NewsDetailActivity.EXTRA_TITLE, item.title);
        intent.putExtra(NewsDetailActivity.EXTRA_SOURCE, item.source);
        intent.putExtra(NewsDetailActivity.EXTRA_TIME, item.time);
        intent.putExtra(NewsDetailActivity.EXTRA_COMMENT, item.comment);
        intent.putExtra(NewsDetailActivity.EXTRA_LEAD, item.lead);
        intent.putExtra(NewsDetailActivity.EXTRA_IMAGE, item.style == 0 ? 0 : item.images[0]);
        intent.putExtra(NewsDetailActivity.EXTRA_VIDEO, item.hasVideo);
        startActivity(intent);
    }

    private void toastNav(String name) {
        Toast.makeText(this, getString(R.string.toast_nav, name), Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return (int) (getResources().getDisplayMetrics().density * value + 0.5f);
    }

    /** 一条新闻的数据结构 */
    private static class NewsItem {
        final String title;
        final String source;
        final String comment;
        final String time;
        final int style;        // 0 无图 1 右图 2 大图 3 三图
        final int[] images;
        final boolean hasVideo;
        final boolean hot;
        final boolean ent;
        final String lead;

        NewsItem(String title, String source, String comment, String time,
                 int style, int[] images, boolean hasVideo, boolean hot, boolean ent, String lead) {
            this.title = title;
            this.source = source;
            this.comment = comment;
            this.time = time;
            this.style = style;
            this.images = images;
            this.hasVideo = hasVideo;
            this.hot = hot;
            this.ent = ent;
            this.lead = lead;
        }
    }
}
