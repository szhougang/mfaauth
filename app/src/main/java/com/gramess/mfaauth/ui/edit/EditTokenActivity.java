package com.gramess.mfaauth.ui.edit;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.databinding.ActivityEditTokenBinding;
import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.service.MfaTokenService;
import com.gramess.mfaauth.ui.base.BaseActivity;
import com.gramess.mfaauth.util.AppContext;
import com.gramess.mfaauth.util.TotpUtil;
import com.gramess.mfaauth.widget.Toast;
import com.gramess.mfaauth.zxing.QrCode;

/**
 * 【编辑令牌页】长按列表项进入，可修改名称与颁发者。
 * <p>
 * 通过 Intent extra 传入令牌 id，异步加载后回填表单；
 * 保存后直接 update（Room），主页面 onResume 时会重新加载列表。
 */
public class EditTokenActivity extends BaseActivity
{
    public final static String EXTRA_TOKEN_ID = "extra_token_id";

    private ActivityEditTokenBinding binding;
    private MfaTokenService mfaTokenService;

    /** 当前编辑的令牌；onCreate 后由异步回调填充（null 表示尚未回填） */
    private MfaToken token;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        binding = ActivityEditTokenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        applyPrimaryStatusBar(binding.appBar, binding.toolbar);

        mfaTokenService = new ViewModelProvider(this).get(MfaTokenService.class);

        int id = getIntent().getIntExtra(EXTRA_TOKEN_ID, -1);
        if(id <= 0)
        {
            finish();
            return;
        }

        // 异步加载：仅首次回调回填表单（token != null 说明已回填，忽略后续回调）
        mfaTokenService.getTokenById(id, t -> AppContext.post(() -> {
            if(isFinishing() || isDestroyed())
            {
                return;
            }
            if(t == null)
            {
                finish();
                return;
            }

            if(token == null)
            {
                token = t;
                binding.etName.setText(token.getName());
                binding.etAccount.setText(token.getAccount() == null ? "" : token.getAccount());
                binding.etIssuer.setText(token.getIssuer() == null ? "" : token.getIssuer());
                binding.etSort.setText(String.valueOf(token.getSort()));
            }

            Bitmap code = QrCode.encode(TotpUtil.bindQrCode(token.getSecret(), token.getAccount(), token.getIssuer()));
            if(code != null)
            {
                binding.ivQrcode.setImageBitmap(code);
            }
        }));

        binding.btnSave.setOnClickListener(v -> doSave());
    }

    private void doSave()
    {
        if(token == null)
        {
            return;
        }

        String name = getText(binding.etName);
        String account = getText(binding.etAccount);
        String issuer = getText(binding.etIssuer);

        if(name.isEmpty())
        {
            binding.etName.requestFocus();
            Toast.show(R.string.msg_name_empty);
            return;
        }

        token.setName(name);
        token.setAccount(account.isEmpty() ? null : account);
        token.setIssuer(issuer.isEmpty() ? null : issuer);

        // 排序值：解析失败（空/非法）按默认 100 处理
        try
        {
            token.setSort(Integer.parseInt(getText(binding.etSort)));
        }
        catch(NumberFormatException ignored)
        {
            token.setSort(100);
        }

        token.setUpdatedAt(System.currentTimeMillis());
        mfaTokenService.update(token);

        hideKeyboard();
        Toast.show(R.string.msg_edit_success, this::finish);
    }

    private void hideKeyboard()
    {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        View focus = getCurrentFocus();
        if(imm != null && focus != null)
        {
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
    }

    private String getText(EditText et)
    {
        Editable e = et.getText();
        return e == null ? "" : e.toString().trim();
    }
}
