package eu.faircode.xlua;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.TextView;

/** Opt-in, native text fading. Does not replace text or change line/scroll limits. */
public final class FadeTextView {
    private FadeTextView() {
    }

    /** Call again after adding new children. Existing installations are idempotent. */
    public static void install(View root) {
        if (root instanceof TextView && !(root instanceof EditText)) {
            TextView text = (TextView) root;
            // A foreground cannot isolate text from this view's own background. In
            // particular, do not replace button ripples or other existing foregrounds.
            if (text.getForeground() == null && text.getBackground() == null) {
                text.setEllipsize(null);
                FadeDrawable fade = new FadeDrawable(text);
                text.setForeground(fade);
                text.addOnAttachStateChangeListener(fade);
                if (text.isAttachedToWindow())
                    fade.onViewAttachedToWindow(text);
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++)
                install(group.getChildAt(i));
        }
    }

    private static final class FadeDrawable extends Drawable implements
            View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final TextView text;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Rect lineBounds = new Rect();
        private final RectF mask = new RectF();
        private final RectF nextMask = new RectF();
        private ViewTreeObserver observer;
        private boolean rtl;
        private boolean layered;
        private boolean ownsLayer;
        private boolean renderingPolicyChanged;
        private int previousLayer;
        private int installedLayer;

        FadeDrawable(TextView text) {
            this.text = text;
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            if (observer != null && observer.isAlive())
                observer.removeOnPreDrawListener(this);
            observer = text.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            if (observer != null && observer.isAlive())
                observer.removeOnPreDrawListener(this);
            observer = null;
            releaseLayer();
        }

        @Override
        public boolean onPreDraw() {
            // Re-read Layout, padding, gravity and scrolling after every layout pass;
            // neither text updates nor RecyclerView reuse require cached measurements.
            boolean nextRtl = updateMask(nextMask);
            boolean changed = !mask.equals(nextMask) || rtl != nextRtl;
            mask.set(nextMask);
            rtl = nextRtl;
            if (!mask.isEmpty()) {
                if (!layered) {
                    previousLayer = text.getLayerType();
                    ownsLayer = previousLayer == View.LAYER_TYPE_NONE;
                    installedLayer = ownsLayer
                            ? (text.isHardwareAccelerated()
                                ? View.LAYER_TYPE_HARDWARE : View.LAYER_TYPE_SOFTWARE)
                            : previousLayer;
                    // Leave an existing layer (and its possibly custom paint) intact.
                    if (ownsLayer)
                        text.setLayerType(installedLayer, null);
                    layered = true;
                    changed = true;
                } else if (text.getLayerType() != installedLayer) {
                    // A later owner changed rendering policy: do not fight it.
                    layered = false;
                    renderingPolicyChanged = true;
                    mask.setEmpty();
                }
            } else {
                releaseLayer();
            }
            if (changed) {
                if (!mask.isEmpty()) {
                    paint.setShader(new LinearGradient(mask.left, 0, mask.right, 0,
                            rtl ? Color.BLACK : Color.TRANSPARENT,
                            rtl ? Color.TRANSPARENT : Color.BLACK, Shader.TileMode.CLAMP));
                }
                text.invalidate();
            }
            return true;
        }

        private void releaseLayer() {
            if (layered && ownsLayer && text.getLayerType() == installedLayer)
                text.setLayerType(previousLayer, null);
            layered = false;
            ownsLayer = false;
        }

        private boolean updateMask(RectF out) {
            out.setEmpty();
            if (renderingPolicyChanged || text.getForeground() != this || text.getBackground() != null
                    || text.getVisibility() != View.VISIBLE)
                return false;
            Layout layout = text.getLayout();
            if (layout == null || layout.getLineCount() == 0 || text.getWidth() <= 0)
                return false;

            // Foreground drawing uses the view's scrolled content coordinates.
            float left = text.getScrollX() + text.getCompoundPaddingLeft();
            float right = text.getScrollX() + text.getWidth() - text.getCompoundPaddingRight();
            float top = text.getScrollY() + text.getExtendedPaddingTop();
            float bottom = text.getScrollY() + text.getHeight() - text.getExtendedPaddingBottom();
            if (right <= left || bottom <= top)
                return false;

            // getLineBounds includes TextView's vertical gravity offset, unlike
            // Layout.getLineTop. It does not remove scrollY.
            text.getLineBounds(0, lineBounds);
            int originY = lineBounds.top - layout.getLineTop(0);
            int line = layout.getLineForVertical((int) Math.ceil(bottom - originY) - 1);
            text.getLineBounds(line, lineBounds);
            if (lineBounds.bottom <= top || lineBounds.top >= bottom)
                return false;

            float lineLeft = text.getCompoundPaddingLeft() + layout.getLineLeft(line);
            float lineRight = text.getCompoundPaddingLeft() + layout.getLineRight(line);
            boolean isRtl = layout.getParagraphDirection(line) == Layout.DIR_RIGHT_TO_LEFT;
            boolean horizontalOverflow = isRtl ? lineLeft < left - 0.5f : lineRight > right + 0.5f;
            boolean verticalOverflow = line < layout.getLineCount() - 1
                    || lineBounds.bottom > bottom + 0.5f;
            if (!horizontalOverflow && !verticalOverflow)
                return isRtl;

            // Use the actual final visible line's ink advance, not the empty end
            // of a wide TextView. Keep compound drawables and padding outside it.
            float visibleLeft = Math.max(left, lineLeft);
            float visibleRight = Math.min(right, lineRight);
            float width = Math.min(24f * text.getResources().getDisplayMetrics().density,
                    Math.max(0f, visibleRight - visibleLeft) / 2f);
            if (width <= 0)
                return isRtl;
            out.set(isRtl ? visibleLeft : visibleRight - width,
                    Math.max(top, lineBounds.top),
                    isRtl ? visibleLeft + width : visibleRight,
                    Math.min(bottom, lineBounds.bottom));
            return isRtl;
        }

        @Override
        public void draw(Canvas canvas) {
            // saveLayer here would isolate only the mask, not the already drawn
            // text. The TextView's own layer isolates DST_OUT from its ancestors.
            if (layered && !mask.isEmpty() && text.getForeground() == this
                    && text.getBackground() == null && text.getLayerType() == installedLayer)
                canvas.drawRect(mask, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            // This is an alpha mask, not a theme-colored overlay.
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
