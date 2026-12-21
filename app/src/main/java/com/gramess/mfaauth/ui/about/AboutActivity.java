package com.gramess.mfaauth.ui.about;

import android.Manifest;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.gramess.mfaauth.BuildConfig;
import com.gramess.mfaauth.R;
import com.gramess.mfaauth.databinding.ActivityAboutBinding;
import com.gramess.mfaauth.databinding.ItemInfoHeaderBinding;
import com.gramess.mfaauth.databinding.ItemInfoRowBinding;
import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.ui.base.BaseActivity;
import com.gramess.mfaauth.util.ApkInstaller;
import com.gramess.mfaauth.util.AppContext;
import com.gramess.mfaauth.util.AvatarColors;
import com.gramess.mfaauth.util.DeviceUtil;
import com.gramess.mfaauth.util.Logger;
import com.gramess.mfaauth.util.PermissionUtil;
import com.gramess.mfaauth.util.TotpUtil;
import com.gramess.mfaauth.widget.Downloader;
import com.gramess.mfaauth.widget.Toast;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class AboutActivity extends BaseActivity
{
    private ActivityAboutBinding binding;

    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<ScanOptions> scanLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        applyPrimaryStatusBar(binding.appBar, binding.toolbar);

        // 填充信息行
        fillInfoRows();

        setupScanLauncher();
        setupPermissionLauncher();
    }

    /**
     * 填充信息卡片里的所有行。onCreate 初始化和 onRefreshInfo 重新加载都共用这个方法，
     * 避免两处维护同样的字段赋值逻辑。
     */
    private void fillInfoRows()
    {
        // ===== 分组一：应用信息 =====
        setHeader(binding.headerApp.getRoot(), R.string.header_app_info);
        fillRow(binding.rowAppName.getRoot(), R.string.label_app_name, getString(R.string.app_name));
        fillRow(binding.rowPackage.getRoot(), R.string.label_package, getPackageName());
        fillRow(binding.rowVersionName.getRoot(), R.string.label_version_name, BuildConfig.VERSION_NAME);

        // ===== 分组二：系统信息 =====
        setHeader(binding.headerSystem.getRoot(), R.string.header_system_info);
        fillRow(binding.rowMinSdk.getRoot(), R.string.label_min_sdk, DeviceUtil.getVersionName(BuildConfig.MIN_SDK_VERSION));
        fillRow(binding.rowTargetSdk.getRoot(), R.string.label_target_sdk, DeviceUtil.getVersionName(BuildConfig.TARGET_SDK_VERSION));
        fillRow(binding.rowSystemSdk.getRoot(), R.string.label_system_sdk, DeviceUtil.getSystemVersion());

        // ===== 分组三：设备信息 =====
        setHeader(binding.headerDevice.getRoot(), R.string.header_device_info);
        fillRow(binding.rowManufacturer.getRoot(), R.string.label_manufacturer, DeviceUtil.getManufacturer());
        fillRow(binding.rowDeviceBrand.getRoot(), R.string.label_device_brand, DeviceUtil.getBrand());
        fillRow(binding.rowModel.getRoot(), R.string.label_model, DeviceUtil.getModel());
        fillRow(binding.rowCpuAbi.getRoot(), R.string.label_cpu_abi, DeviceUtil.getCpuAbi());

        // ===== 分组五：构建信息 =====
        setHeader(binding.headerBuild.getRoot(), R.string.header_build_info);
        fillRow(binding.rowBuildWith.getRoot(), R.string.label_build_with, "Gradle " + BuildConfig.GRADLE_VERSION + " / AGP " + BuildConfig.AGP_VERSION);
        fillRow(binding.rowBuildType.getRoot(), R.string.label_build_type, BuildConfig.BUILD_TYPE);
        fillRow(binding.rowBuildTime.getRoot(), R.string.label_build_time, BuildConfig.BUILD_TIME);

        binding.rowVersionName.getRoot().setOnClickListener(v -> {
            if(PermissionUtil.hasPermission(Manifest.permission.CAMERA))
            {
                launchScanner();
            }
            else
            {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });
    }

    /**
     * 填充分组标题
     */
    private void setHeader(View headerRoot, int titleResId)
    {
        ItemInfoHeaderBinding headerBinding = ItemInfoHeaderBinding.bind(headerRoot);
        headerBinding.tvHeader.setText(titleResId);
    }

    /**
     * 往一行里填标签和值（rowRoot=行的根View）
     */
    private void fillRow(View rowRoot, int titleResId, String value)
    {
        ItemInfoRowBinding rowBinding = ItemInfoRowBinding.bind(rowRoot);  // 绑定这一行
        rowBinding.tvTitle.setText(titleResId);        // 填左侧标签
        rowBinding.tvValue.setText(value);             // 填右侧值
    }

    private void setupScanLauncher()
    {
        scanLauncher = registerForActivityResult(new ScanContract(), result -> {
            if(result.getContents() != null)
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

    private void launchScanner()
    {
        ScanOptions options = new ScanOptions();
        options.setPrompt(getString(R.string.scan_qr_code));
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setBarcodeImageEnabled(false);
        scanLauncher.launch(options);
    }

    private void onScanResult(String content)
    {
        Logger.info("{}", content);
        Downloader.start(this, content, new Downloader.Callback() {
            @Override
            public void success(@NonNull Uri uri)
            {
                AppContext.runOnUiThread(() -> ApkInstaller.install(uri));
            }

            @Override
            public void error(@NonNull String message)
            {
                Logger.warn("{}", message);
                Toast.show(getString(R.string.msg_download_failed_format, message));
            }
        });
    }
}
