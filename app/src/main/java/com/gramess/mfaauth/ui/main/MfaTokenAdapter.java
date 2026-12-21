package com.gramess.mfaauth.ui.main;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.databinding.ItemMfaTokenBinding;
import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.listener.OnClickListener;
import com.gramess.mfaauth.util.AppContext;
import com.gramess.mfaauth.util.ItemDiffer;
import com.gramess.mfaauth.util.TotpUtil;

import java.util.List;

public class MfaTokenAdapter extends ListAdapter<MfaToken, MfaTokenAdapter.VH>
{
    private final static int TIME_STEP = 30;
    private final static long TICK_INTERVAL = 1000L;

    // DiffUtil 比较器：教 ListAdapter 怎么判断"是不是同一条"
    private final static DiffUtil.ItemCallback<MfaToken> DIFF = ItemDiffer.of(MfaToken::getId, MfaToken::getId);   // id一致、时间一致、内容一致、格式一致

    private final static Object PAYLOAD_COUNTDOWN = new Object();

    /** 点击列表项：复制code */
    private OnClickListener<String> clickListener;

    /** 长按列表项：进入编辑页（用 id 跳转） */
    private OnClickListener<MfaToken> longClickListener;

    private boolean ticking = false;

    public MfaTokenAdapter()
    {
        super(DIFF);
    }

    /**
     * 设置点击回调（复制code）
     */
    public void setOnClickListener(OnClickListener<String> listener)
    {
        this.clickListener = listener;
    }

    /**
     * 设置长按回调（长按进入编辑页）
     */
    public void setOnLongClickListener(OnClickListener<MfaToken> listener)
    {
        this.longClickListener = listener;
    }

    private final Runnable tick = new Runnable() {
        @Override
        public void run()
        {
            if(!ticking)
            {
                return;
            }
            if(getItemCount() == 0)
            {                              // 双保险：无令牌时跳过刷新，但保持自调度
                AppContext.postDelayed(this, TICK_INTERVAL);
                return;
            }
            long now = System.currentTimeMillis();
            long stepMillis = TIME_STEP * 1000L;
            // 跨越时间步时刷新验证码，其余情况只刷新倒计时
            if(now / stepMillis != lastStep)
            {
                notifyDataSetChanged();
            }
            else
            {
                notifyCountdownChanged();
            }
            long delay = stepMillis - (now % stepMillis) + 50;
            AppContext.postDelayed(this, Math.min(delay, TICK_INTERVAL));
        }
    };

    private long lastStep = -1;

    /**
     * 获取指定位置的令牌（数据源是 tokens 字段，不是 ListAdapter 的 currentList）
     */
    public MfaToken getTokenAt(int position)
    {
        if(position < 0 || position >= getItemCount())
        {
            return null;
        }
        return getItem(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        ItemMfaTokenBinding binding = ItemMfaTokenBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position)
    {
        holder.bind(getItem(position), clickListener, longClickListener);
        applyTopMargin(holder, position);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position, @NonNull List<Object> payloads)
    {
        if(!payloads.isEmpty() && payloads.contains(PAYLOAD_COUNTDOWN))
        {
            holder.bindCountdown();
        }
        else
        {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    public void startUpdating()
    {
        if(ticking)
        {
            return;
        }
        ticking = true;
        lastStep = -1;
        AppContext.cancel(tick);
        AppContext.post(tick);
    }

    public void stopUpdating()
    {
        ticking = false;
        AppContext.cancel(tick);
    }

    private void notifyCountdownChanged()
    {
        for(int i = 0; i < getItemCount(); i++)
        {
            notifyItemChanged(i, PAYLOAD_COUNTDOWN);
        }
    }

    /**
     * 设置列表项的顶部间距：第一条数据不留间距。
     * <p>
     * 间距用 marginTop 而不是 marginBottom：
     * 分页追加时最后一条的身后还会长出新数据，"最后一条"是动态的；
     * 而"第一条"永远固定在下标 0，判定稳定。
     * 若用 marginBottom + 最后一条清零，加载第二页时
     * 第一页最后一条与第二页第一条之间就没有间距了。
     */
    private void applyTopMargin(@NonNull VH vh, int position)
    {
        // 第一条数据紧贴 Tab 栏下方（RecyclerView 已有 padding），不再额外留白
        /*if(position == 0)
        {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) vh.binding.getRoot().getLayoutParams();

            lp.topMargin = 0;
            vh.binding.getRoot().setLayoutParams(lp);
        }*/
    }

    static class VH extends RecyclerView.ViewHolder
    {
        final ItemMfaTokenBinding binding;

        VH(ItemMfaTokenBinding binding)
        {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MfaToken token, OnClickListener<String> clickListener, OnClickListener<MfaToken> longClickListener)
        {
            binding.tvName.setText(token.getName());

            String account = token.getAccount();
            if(account != null && !account.isEmpty())
            {
                binding.tvAccount.setText(account);
                binding.tvAccount.setVisibility(View.VISIBLE);
            }
            else
            {
                binding.tvAccount.setVisibility(View.GONE);
            }

            binding.tvAvatar.setText(buildAvatarText(token));

            // 应用头像底色：随机分配的颜色已持久化到数据库，直接读取
            Drawable avatarBg = binding.tvAvatar.getBackground().mutate();
            avatarBg.setTint(token.getAvatarColor());
            binding.tvAvatar.setBackground(avatarBg);

            // Generate and display TOTP code, 3 位一组空格分隔
            String code = TotpUtil.getCode(token.getSecret());
            binding.tvCode.setText(splitCode(code));

            // 点击则复制code
            binding.getRoot().setOnClickListener(v -> {
                if(clickListener != null)
                {
                    clickListener.click(code);
                }
            });

            // 长按进入编辑页
            binding.getRoot().setOnLongClickListener(v -> {
                if(longClickListener != null)
                {
                    longClickListener.click(token);
                    return true;
                }
                return false;
            });

            bindCountdown();
        }

        public void bindCountdown()
        {
            int remainingSeconds = TotpUtil.getRemainingSeconds();
            binding.tvTimer.setText(String.valueOf(remainingSeconds));
            binding.countdownRing.setProgress(remainingSeconds / (float) TIME_STEP);

            // 剩余 <5 秒时验证码与圆环进度都变红
            int color = AppContext.getColor(remainingSeconds > 4 ? R.color.text_primary : R.color.red);
            binding.tvCode.setTextColor(color);
            binding.tvTimer.setTextColor(color);
            binding.countdownRing.setProgressColor(color);
        }

        private String splitCode(String code)
        {
            if(code == null || code.length() <= 3)
            {
                return code == null ? "" : code;
            }

            StringBuilder sb = new StringBuilder();
            for(int i = 0; i < code.length(); i++)
            {
                if(i > 0 && i % 3 == 0)
                {
                    sb.append(' ');
                }
                sb.append(code.charAt(i));
            }
            return sb.toString();
        }

        private String buildAvatarText(MfaToken token)
        {
            String source = token.getName();
            if(source == null || source.trim().isEmpty())
            {
                source = token.getAccount();
            }
            if(source == null || source.trim().isEmpty())
            {
                return "?";
            }

            source = source.trim();
            String[] words = source.split("[\\s\\-_]+");
            if(words.length >= 2 && !words[0].isEmpty() && !words[1].isEmpty())
            {
                return (words[0].substring(0, 1) + words[1].substring(0, 1)).toUpperCase();
            }
            return source.substring(0, Math.min(2, source.length())).toUpperCase();
        }
    }
}
