package ph.edu.todolist_clone;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class CircularProgressView extends View {

    private Paint bgPaint, progressPaint;
    private RectF rectF;
    private float progress = 0f;

    public CircularProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(0xFFBDBDBD);
        bgPaint.setStyle(Paint.Style.STROKE);
        bgPaint.setStrokeWidth(12f);

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setColor(0xFFFBFF98);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(12f);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        rectF = new RectF();
    }

    public void setProgress(float progress) {
        this.progress = progress;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float padding = 16f;
        rectF.set(padding, padding, getWidth() - padding, getHeight() - padding);
        canvas.drawOval(rectF, bgPaint);
        float sweepAngle = (progress / 100f) * 360f;
        canvas.drawArc(rectF, -90f, sweepAngle, false, progressPaint);
    }
}