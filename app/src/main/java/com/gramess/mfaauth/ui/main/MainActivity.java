package com.gramess.mfaauth.ui.main;

import android.Manifest;
import android.bluetooth.le.ScanRecord;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.util.AppActivity;
import com.gramess.mfaauth.util.AppContext;
import com.gramess.mfaauth.util.AvatarColors;
import com.gramess.mfaauth.util.SoundPlayer;
import com.gramess.mfaauth.widget.Toast;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.databinding.ActivityMainBinding;
import com.gramess.mfaauth.util.TotpUtil;

public class MainActivity extends AppCompatActivity
{
    private ActivityMainBinding binding;
    private MfaTokenViewModel viewModel;
    private MfaTokenAdapter adapter;

    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<ScanOptions> scanLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        setupViewModel();
        setupScanLauncher();
        setupPermissionLauncher();
        setupFab();
        setupSwipeToDelete();
    }

    private void setupRecyclerView()
    {
        adapter = new MfaTokenAdapter(code -> AppContext.copyToClipboard("mfa", code));
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupViewModel()
    {
        viewModel = new ViewModelProvider(this).get(MfaTokenViewModel.class);
        viewModel.getAllTokens().observe(this, tokens -> {
            adapter.setTokens(tokens);

            if(tokens.isEmpty())
            {
                binding.textEmpty.setVisibility(View.VISIBLE);
                binding.recyclerView.setVisibility(View.GONE);
            }
            else
            {
                binding.textEmpty.setVisibility(View.GONE);
                binding.recyclerView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupScanLauncher()
    {
        scanLauncher = registerForActivityResult(new ScanContract(), result -> {
            if(result.getContents() == null)
            {
                Toast.show("扫描已取消");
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
                Toast.show("需要相机权限才能扫描二维码");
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
    }

    private void launchScanner()
    {
        ScanOptions options = new ScanOptions();
        options.setPrompt("将MFA二维码放入框内");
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
            viewModel.insert(token);

            Toast.show("令牌已添加");
        }
        else
        {
            Toast.show("无效的MFA二维码");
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

        new AlertDialog.Builder(this)      // 对话框构建器（必须用 Activity 上下文）
                .setMessage(R.string.dialog_confirm_delete)  // 正文："确定要删除该条记录吗？"
                .setCancelable(false)  // 禁止点击外部关闭，防止滑动状态卡死
                .setNegativeButton(R.string.action_cancel, (d, w) -> {
                    // 关键点：如果用户取消，必须刷新这个 item，让滑开的卡片弹回原位
                    adapter.notifyItemChanged(position);
                })
                .setPositiveButton(R.string.action_confirm,       // 确定按钮
                        (d, w) -> {                  // 点确定→删除
                            viewModel.delete(record);
                            SoundPlayer.play(R.raw.delete);
                        })
                .setOnDismissListener(d -> adapter.startUpdating()) // 弹窗关闭后恢复刷新
                .show();                               // 显示对话框
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        adapter.startUpdating();
    }

    @Override
    protected void onPause()
    {
        super.onPause();
        adapter.stopUpdating();
    }
}
