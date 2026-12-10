package com.gramess.mfaauth.ui.about;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;

import com.gramess.mfaauth.BuildConfig;
import com.gramess.mfaauth.R;
import com.gramess.mfaauth.databinding.ActivityAboutBinding;
import com.gramess.mfaauth.databinding.ItemInfoHeaderBinding;
import com.gramess.mfaauth.databinding.ItemInfoRowBinding;
import com.gramess.mfaauth.ui.base.BaseActivity;
import com.gramess.mfaauth.util.DeviceUtil;

public class AboutActivity extends BaseActivity
{
    private ActivityAboutBinding binding;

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
        fillRow(binding.rowVersionCode.getRoot(), R.string.label_version_code, String.valueOf(BuildConfig.VERSION_CODE));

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
}
