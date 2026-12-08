package com.gramess.mfaauth.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.gramess.mfaauth.R;

/**
 * 倒计时圆环，从 12 点方向顺时针绘制进度弧
 */
public class CountdownRingView extends View
{
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private float progress = 1f;

    public CountdownRingView(Context context)
    {
        this(context, null);
    }

    public CountdownRingView(Context context, @Nullable AttributeSet attrs)
    {
        this(context, attrs, 0);
    }

    public CountdownRingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr)
    {
        super(context, attrs, defStyleAttr);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setStrokeWidth(dp(1.5f));
    }

    /**
     * @param progress 剩余进度，范围 0~1
     */
    public void setProgress(float progress)
    {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas)
    {
        super.onDraw(canvas);

        float stroke = paint.getStrokeWidth();
        float inset = stroke / 2f + dp(0.5f);
        oval.set(inset, inset, getWidth() - inset, getHeight() - inset);

        paint.setColor(ContextCompat.getColor(getContext(), R.color.ring_track));
        canvas.drawArc(oval, -90f, 360f, false, paint);

        if(progress > 0f)
        {
            paint.setColor(ContextCompat.getColor(getContext(), R.color.ring_progress));
            canvas.drawArc(oval, -90f, 360f * progress, false, paint);
        }
    }

    private float dp(float value)
    {
        return value * getResources().getDisplayMetrics().density;
    }
}
