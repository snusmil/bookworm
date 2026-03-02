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
        backgroundPaint.setColor(Color.parseColor("#E0E0E0")); // Светло-серый
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setStrokeWidth(STROKE_WIDTH);
        backgroundPaint.setStrokeCap(Paint.Cap.ROUND);

        // Круг прогресса
        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setColor(Color.parseColor("#4CAF50")); // Зеленый
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(STROKE_WIDTH);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        // Основной текст
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#212121")); // Темно-серый
        textPaint.setTextSize(TEXT_SIZE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        // Дополнительный текст
        subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subTextPaint.setColor(Color.parseColor("#757575")); // Серый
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

        // Рассчитываем размер круга (отступ для stroke)
        float padding = STROKE_WIDTH / 2;
        float size = Math.min(viewWidth, viewHeight) - padding * 2;
        float left = (viewWidth - size) / 2;
        float top = (viewHeight - size) / 2;
        float right = left + size;
        float bottom = top + size;

        RectF rect = new RectF(left, top, right, bottom);

        // Рисуем фоновый круг
        canvas.drawArc(rect, 0, 360, false, backgroundPaint);

        // Рисуем прогресс (начинаем с -90 градусов, чтобы начало было сверху)
        float sweepAngle = 360 * progress / 100;
        canvas.drawArc(rect, -90, sweepAngle, false, progressPaint);

        // Рисуем текст в центре
        float centerX = viewWidth / 2f;
        float centerY = viewHeight / 2f;

        // Основной текст (процент или минуты)
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textHeight = fm.descent - fm.ascent;
        float textOffset = (textHeight / 2) - fm.descent;

        // Если есть дополнительный текст, позиционируем основной выше
        if (!subText.isEmpty()) {
            canvas.drawText(mainText, centerX, centerY - 10, textPaint);

            // Дополнительный текст ниже
            Paint.FontMetrics subFm = subTextPaint.getFontMetrics();
            float subTextHeight = subFm.descent - subFm.ascent;
            float subTextOffset = (subTextHeight / 2) - subFm.descent;
            canvas.drawText(subText, centerX, centerY + 25, subTextPaint);
        } else {
            canvas.drawText(mainText, centerX, centerY + textOffset, textPaint);
        }
    }

    public void setProgress(float progress) {
        this.progress = Math.min(100, Math.max(0, progress));
        this.mainText = String.format("%.0f%%", this.progress);
        invalidate();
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
        if (current >= goal) {
            progressPaint.setColor(Color.parseColor("#4CAF50")); // Зеленый - цель выполнена
        } else if (current > 0) {
            progressPaint.setColor(Color.parseColor("#FF9800")); // Оранжевый - читали, но не выполнили
        } else {
            progressPaint.setColor(Color.parseColor("#F44336")); // Красный - не читали
        }

        invalidate();
    }

    public void setProgressColor(int color) {
        progressPaint.setColor(color);
        invalidate();
    }

    public void setBackgroundColor(int color) {
        backgroundPaint.setColor(color);
        invalidate();
    }

    public void setTextSize(float size) {
        textPaint.setTextSize(size);
        invalidate();
    }

    public void setStrokeWidth(float width) {
        backgroundPaint.setStrokeWidth(width);
        progressPaint.setStrokeWidth(width);
        invalidate();
    }
}