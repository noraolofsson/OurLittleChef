package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class PieCountdownView extends View {
    private Paint paint;
    private int slices = 10;
    private int currentSlice = 0;
    private RectF oval;

    public PieCountdownView(Context context) {
        super(context);
        init();
    }

    public PieCountdownView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PieCountdownView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLUE);
        paint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int radius = Math.min(width, height) / 2;
        int cx = width / 2;
        int cy = height / 2;

        if (oval == null) {
            oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);
        }

        float angleStep = 360.0f / slices;
        float gap = 2.0f; // Small gap between slices to distinguish them

        for (int i = 0; i < currentSlice; i++) {
            float startAngle = i * angleStep + gap;
            float sweepAngle = angleStep - gap * 2; // Reduce sweep to add gap on both sides
            canvas.drawArc(oval, startAngle, sweepAngle, true, paint);
        }
    }

    public void setCurrentSlice(int slice) {
        if (slice >= 0 && slice <= slices) {
            this.currentSlice = slice;
            invalidate();  // Force the view to redraw
        }
    }
}
