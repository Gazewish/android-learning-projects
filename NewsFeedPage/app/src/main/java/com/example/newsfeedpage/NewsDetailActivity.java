package com.example.newsfeedpage;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.newsfeedpage.databinding.ActivityNewsDetailBinding;

/**
 * 新闻详情页：接收列表页传来的标题、来源、时间、评论数、导语和配图，
 * 展示成一篇完整的图文新闻。
 */
public class NewsDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_SOURCE = "extra_source";
    public static final String EXTRA_TIME = "extra_time";
    public static final String EXTRA_COMMENT = "extra_comment";
    public static final String EXTRA_LEAD = "extra_lead";
    public static final String EXTRA_IMAGE = "extra_image";
    public static final String EXTRA_VIDEO = "extra_video";

    private ActivityNewsDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityNewsDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fitSystemBars();
        bindData();
        initActions();
    }

    private void fitSystemBars() {
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(true);

        final int topPadding = binding.detailTopBar.getPaddingTop();
        final int bottomPadding = binding.detailBottomBar.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, 0, bars.right, 0);
            binding.detailTopBar.setPadding(
                    binding.detailTopBar.getPaddingLeft(),
                    topPadding + bars.top,
                    binding.detailTopBar.getPaddingRight(),
                    binding.detailTopBar.getPaddingBottom());
            binding.detailBottomBar.setPadding(
                    binding.detailBottomBar.getPaddingLeft(),
                    binding.detailBottomBar.getPaddingTop(),
                    binding.detailBottomBar.getPaddingRight(),
                    bottomPadding + bars.bottom);
            return insets;
        });
    }

    private void bindData() {
        Intent intent = getIntent();
        String title = intent.getStringExtra(EXTRA_TITLE);
        String source = intent.getStringExtra(EXTRA_SOURCE);
        String time = intent.getStringExtra(EXTRA_TIME);
        String comment = intent.getStringExtra(EXTRA_COMMENT);
        String lead = intent.getStringExtra(EXTRA_LEAD);
        int imageRes = intent.getIntExtra(EXTRA_IMAGE, 0);
        boolean video = intent.getBooleanExtra(EXTRA_VIDEO, false);

        binding.tvDetailTitle.setText(title);
        binding.tvBarSource.setText(source);
        binding.tvDetailSource.setText(source);
        binding.tvDetailTime.setText(time);
        binding.tvDetailComment.setText(comment);

        if (imageRes != 0) {
            binding.ivDetailImage.setImageResource(imageRes);
        } else {
            binding.ivDetailImage.setVisibility(View.GONE);
        }
        binding.ivDetailPlay.setVisibility(video ? View.VISIBLE : View.GONE);

        String body = (lead == null ? "" : lead)
                + "\n\n" + getString(R.string.detail_para_2, source)
                + "\n\n" + getString(R.string.detail_para_3)
                + "\n\n" + getString(R.string.detail_para_4);
        binding.tvDetailBody.setText(body);
        binding.tvDetailEditor.setText(R.string.detail_editor);
    }

    private void initActions() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnShare.setOnClickListener(v -> toast(R.string.toast_share));
        binding.btnShareBottom.setOnClickListener(v -> toast(R.string.toast_share));
        binding.btnStar.setOnClickListener(v -> toast(R.string.toast_star));
        binding.tvWriteComment.setOnClickListener(v -> toast(R.string.toast_comment));
        binding.ivDetailPlay.setOnClickListener(v -> toast(R.string.toast_video_play));
    }

    private void toast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }
}
