package com.gramess.mfaauth.ui.main;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.OnBackPressedDispatcher;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.databinding.ActivityMainBinding;
import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.service.MfaTokenService;
import com.gramess.mfaauth.ui.about.AboutActivity;
import com.gramess.mfaauth.ui.base.BaseActivity;
import com.gramess.mfaauth.ui.edit.EditTokenActivity;
import com.gramess.mfaauth.util.AppContext;
import com.gramess.mfaauth.util.AvatarColors;
import com.gramess.mfaauth.util.SoundPlayer;
import com.gramess.mfaauth.util.TotpUtil;
import com.gramess.mfaauth.widget.Dialog;
import com.gramess.mfaauth.widget.Toast;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.List;

public class MainActivity extends BaseActivity
{
    /** 「再按一次退出」的时间窗口（毫秒）：与 Toast.LENGTH_SHORT 的显示时长对齐，约 2 秒 */
    private final static long EXIT_INTERVAL_MILLIS = 2000L;

    /**
     * 上次按下返回键的时间戳（{@link System#currentTimeMillis()}）。
     * <p>
     * 用途：判断两次返回是否落在 {@link #EXIT_INTERVAL_MILLIS} 窗口内。
     * 用 0 表示「尚未按过」，因此第一次按下时差值必然远超窗口，一定是提示而不是退出。
     */
    private long lastBackTime = 0L;

    private ActivityMainBinding binding;
    private MfaTokenService mfaTokenService;
    private MfaTokenAdapter adapter;

    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<ScanOptions> scanLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        // 防止截屏
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        applyPrimaryStatusBar(binding.appBar, binding.toolbar);

        setupRecyclerView();
        setupViewModel();
        setupScanLauncher();
        setupPermissionLauncher();
        setupFab();
        setupSwipeToDelete();
        setupBackPressed();
    }

    private void setupRecyclerView()
    {
        adapter = new MfaTokenAdapter();
        adapter.setOnClickListener(code -> AppContext.copyToClipboard("mfa", code));
        adapter.setOnLongClickListener(token -> {
            Intent intent = new Intent(this, EditTokenActivity.class);
            intent.putExtra(EditTokenActivity.EXTRA_TOKEN_ID, token.getId());
            startActivity(intent);
        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupViewModel()
    {
        mfaTokenService = new ViewModelProvider(this).get(MfaTokenService.class);
        refreshTokens();
    }

    /**
     * 从数据库重新加载令牌列表并刷新界面
     * （loadTokens 回调在后台线程，UI 更新需切回主线程）
     */
    private void refreshTokens()
    {
        mfaTokenService.loadTokens(() -> AppContext.post(this::applyTokens));
    }

    private void applyTokens()
    {
        List<MfaToken> tokens = mfaTokenService.getAllTokens();
        adapter.submitList(tokens);

        if(tokens.isEmpty())
        {
            adapter.stopUpdating();                    // 没有令牌 → 停掉每秒一次的空跑
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.recyclerView.setVisibility(View.GONE);
        }
        else
        {
            adapter.startUpdating();
            binding.tvEmpty.setVisibility(View.GONE);
            binding.recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void setupScanLauncher()
    {
        scanLauncher = registerForActivityResult(new ScanContract(), result -> {
            if(result.getContents() == null)
            {
                Toast.show(R.string.scan_cancelled);
            }
            else
            {
                onScanResult(result.getContents());
            }
        });
    }

    private void setupPermissionLauncher()
    {
        cameraPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if(granted)
            {
                launchScanner();
            }
            else
            {
                Toast.show(R.string.camera_permission_denied);
            }
        });
    }

    private void setupFab()
    {
        binding.fabScan.setOnClickListener(v -> {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
            {
                launchScanner();
            }
            else
            {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        binding.fabScan.setOnLongClickListener(v -> {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        });
    }

    private void launchScanner()
    {
        ScanOptions options = new ScanOptions();
        options.setPrompt(getString(R.string.scan_hint));
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setBarcodeImageEnabled(false);
        scanLauncher.launch(options);
    }

    private void onScanResult(String content)
    {
        // Parse otpauth:// URI
        String[] tokenInfo = TotpUtil.parseOtpauthUri(content);

        if(tokenInfo != null)
        {
            String name = tokenInfo[0];
            String account = tokenInfo[1];
            String secret = tokenInfo[2];
            String issuer = tokenInfo[3];

            // Create and save token（随机分配头像颜色）
            MfaToken token = new MfaToken(name, account, secret, issuer);
            token.setAvatarColor(AvatarColors.random());
            mfaTokenService.insert(token, this::refreshTokens);

            Toast.show(R.string.token_added);
        }
        else
        {
            Toast.show(R.string.invalid_qr_code);
        }
    }

    /**
     * 配置左滑删除
     */
    private void setupSwipeToDelete()
    {
        // 滑动时露出的红色背景
        ColorDrawable background = new ColorDrawable(Color.parseColor("#F44336"));
        // 滑动时露出的删除图标
        Drawable deleteIcon = ContextCompat.getDrawable(AppContext.getContext(), R.drawable.ic_delete);
        if(deleteIcon != null)
        {
            deleteIcon.setTint(Color.WHITE); // 图标设为白色
        }

        // 只允许向左滑 (ItemTouchHelper.LEFT)
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target)
            {
                return false; // 不支持拖拽排序
            }

            // 在滑动过程中绘制红色背景和删除图标
            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive)
            {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
                View itemView = viewHolder.itemView;

                if(dX < 0) // 向左滑动时绘制
                {
                    // 画红色背景
                    background.setBounds(itemView.getRight() + (int) dX, itemView.getTop(), itemView.getRight(), itemView.getBottom());
                    background.draw(c);

                    // 画删除图标
                    if(deleteIcon != null)
                    {
                        int iconMargin = (itemView.getHeight() - deleteIcon.getIntrinsicHeight()) / 2;
                        int iconTop = itemView.getTop() + iconMargin;
                        int iconBottom = iconTop + deleteIcon.getIntrinsicHeight();
                        int iconLeft = itemView.getRight() - iconMargin - deleteIcon.getIntrinsicWidth();
                        int iconRight = itemView.getRight() - iconMargin;
                        deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                        deleteIcon.draw(c);
                    }
                }
                else
                {
                    background.setBounds(0, 0, 0, 0);
                }
            }

            // 滑动松手后触发
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction)
            {
                int position = viewHolder.getBindingAdapterPosition();
                MfaToken record = position == RecyclerView.NO_POSITION ? null : adapter.getTokenAt(position);
                if(record != null)
                {
                    // 调用确认删除弹窗，并将 position 传进去
                    confirmDelete(record, position);
                }
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(binding.recyclerView);
    }

    /**
     * 修改：删除单条弹窗（加入了 position，用于取消时恢复列表状态）
     *
     * @param record   要删除的数据
     * @param position 当前数据在列表中的位置（用于取消时 notifyItemChanged）
     */
    private void confirmDelete(MfaToken record, int position)
    {
        // 关键点：暂停倒计时刷新。
        // 每秒一次的 notifyItemChanged 会重置 ItemTouchHelper 的滑动状态，
        // 导致刚滑开的卡片立刻弹回（"停不住"）。弹窗期间必须停掉。
        adapter.stopUpdating();
        Dialog.confirm(null, getString(R.string.dialog_confirm_delete_token), getString(R.string.action_confirm), getString(R.string.action_cancel), () -> {
            mfaTokenService.delete(record, this::refreshTokens);
            SoundPlayer.play(R.raw.delete);
            adapter.startUpdating();
        }, () -> {
            // 关键点：如果用户取消，必须刷新这个 item，让滑开的卡片弹回原位
            adapter.notifyItemChanged(position);
            adapter.startUpdating();
        });
    }

    /**
     * 【再按一次退出】注册返回键拦截。
     * <p>
     * 用 {@link OnBackPressedDispatcher} 而不是重写 {@code onBackPressed()}：
     * 后者在 Android 13（API 33）起已被废弃，且在手势导航下表现不一致。
     * <p>
     * 行为分三种：
     * <ol>
     *   <li>不在「扫描」Tab → 先切回扫描 Tab（用户预期是"回首页"，不是"退出"）；</li>
     *   <li>已在扫描 Tab，且距上次返回超过 2 秒 → 弹 Toast 提示，不退出；</li>
     *   <li>已在扫描 Tab，且距上次返回不足 2 秒 → 真正退出。</li>
     * </ol>
     * 三种情况都会消费掉本次返回事件，系统不会自行退出 Activity。
     */
    private void setupBackPressed()
    {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed()
            {
                long now = System.currentTimeMillis();
                if(now - lastBackTime < EXIT_INTERVAL_MILLIS)
                {
                    // 情况 3：窗口内二次按下 → 真退出
                    finish();
                    return;
                }

                // 情况 2：首次按下 → 提示，并记录时间戳
                lastBackTime = now;
                Toast.show(R.string.main_exit_confirm);
            }
        });
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        adapter.startUpdating();
        // 编辑页可能改过数据（无 LiveData 自动刷新），回来时重新加载
        refreshTokens();
    }

    @Override
    protected void onPause()
    {
        super.onPause();
        adapter.stopUpdating();
    }
}
