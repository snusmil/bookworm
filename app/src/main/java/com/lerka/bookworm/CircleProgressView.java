package com.lerka.bookworm;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class CircleProgressView extends View {

    private Paint backgroundPaint;
    private Paint progressPaint;
    private Paint textPaint;
    private Paint subTextPaint;

    private float progress = 0; // 0-100
    private String mainText = "0%";
    private String subText = "";
    private int currentMinutes = 0;
    private int goalMinutes = 60;

    private int viewWidth;
    private int viewHeight;

    private static final float STROKE_WIDTH = 15f;
    private static final float TEXT_SIZE = 28f;
    private static final float SUB_TEXT_SIZE = 16f;

    public CircleProgressView(Context context) {
        super(context);
        init();
    }

    public CircleProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Фоновый круг
        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setColor(Color.parseColor("#E0E0E0"));
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setStrokeWidth(STROKE_WIDTH);
        backgroundPaint.setStrokeCap(Paint.Cap.ROUND);

        // Круг прогресса
        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setColor(Color.parseColor("#4CAF50"));
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(STROKE_WIDTH);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        // Основной текст
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#212121"));
        textPaint.setTextSize(TEXT_SIZE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        // Дополнительный текст
        subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subTextPaint.setColor(Color.parseColor("#757575"));
        subTextPaint.setTextSize(SUB_TEXT_SIZE);
        subTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        viewWidth = w;
        viewHeight = h;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (viewWidth == 0 || viewHeight == 0) return;

        float centerX = viewWidth / 2f;
        float centerY = viewHeight / 2f;

        // Рассчитываем размер круга
        float radius = Math.min(viewWidth, viewHeight) / 2f - STROKE_WIDTH / 2f;

        RectF rect = new RectF(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
        );

        // Рисуем фоновый круг
        canvas.drawArc(rect, 0, 360, false, backgroundPaint);

        // Рисуем прогресс (начинаем с -90 градусов, чтобы начало было сверху)
        if (progress > 0) {
            float sweepAngle = 360 * progress / 100;
            canvas.drawArc(rect, -90, sweepAngle, false, progressPaint);
        }

        // Рисуем текст в центре
        if (!subText.isEmpty()) {
            // Основной текст выше
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textHeight = fm.descent - fm.ascent;
            float textY = centerY - textHeight / 4;
            canvas.drawText(mainText, centerX, textY, textPaint);

            // Дополнительный текст ниже
            Paint.FontMetrics subFm = subTextPaint.getFontMetrics();
            float subTextHeight = subFm.descent - subFm.ascent;
            float subTextY = centerY + subTextHeight / 2;
            canvas.drawText(subText, centerX, subTextY, subTextPaint);
        } else {
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textHeight = fm.descent - fm.ascent;
            float textY = centerY + textHeight / 4;
            canvas.drawText(mainText, centerX, textY, textPaint);
        }
    }

    public void setProgress(int current, int goal) {
        this.currentMinutes = current;
        this.goalMinutes = goal;

        if (goal > 0) {
            float progress = (current * 100f) / goal;
            this.progress = Math.min(100, Math.max(0, progress));

            // Форматируем текст
            if (current < 60) {
                this.mainText = current + " мин";
                this.subText = String.format("%.0f%%", this.progress);
            } else {
                int hours = current / 60;
                int minutes = current % 60;
                if (minutes == 0) {
                    this.mainText = hours + " ч";
                } else {
                    this.mainText = hours + " ч " + minutes + " мин";
                }
                this.subText = String.format("%.0f%%", this.progress);
            }
        } else {
            this.progress = 0;
            this.mainText = "0 мин";
            this.subText = "0%";
        }

        // Меняем цвет в зависимости от выполнения цели
        if (current >= goal && goal > 0) {
            progressPaint.setColor(Color.parseColor("#4CAF50")); // Зеленый
        } else if (current > 0) {
            progressPaint.setColor(Color.parseColor("#FF9800")); // Оранжевый
        } else {
            progressPaint.setColor(Color.parseColor("#F44336")); // Красный
        }

        invalidate();
    }
}