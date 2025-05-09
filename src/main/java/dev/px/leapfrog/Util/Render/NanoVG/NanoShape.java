package dev.px.leapfrog.Util.Render.NanoVG;

import dev.px.leapfrog.Leapfrog;

import java.awt.*;

/**
 * Shape component for NanoVG rendering with advanced rendering capabilities
 */
public class NanoShape implements NanoComponent {
    private float x;
    private float y;
    private float width;
    private float height;
    private float radius;
    private Color fillColor = Color.WHITE;
    private Color strokeColor = Color.BLACK;
    private float strokeWidth = 0.0f;
    private ShapeType type = ShapeType.RECT;

    // Advanced rendering properties
    private boolean blur = false;
    private float blurAmount = 10.0f;
    private boolean shadow = false;
    private Color shadowColor = new Color(0, 0, 0, 80);
    private float shadowOffsetX = 3.0f;
    private float shadowOffsetY = 3.0f;
    private float shadowBlur = 10.0f;
    private boolean glow = false;
    private Color glowColor = new Color(255, 255, 255, 100);
    private float glowSize = 10.0f;
    private GradientType gradientType = GradientType.NONE;
    private Color gradientStartColor;
    private Color gradientEndColor;

    public enum ShapeType {
        RECT,
        ROUNDED_RECT,
        CIRCLE,
        LINE,
        BEZIER,
        CUSTOM_PATH
    }

    public enum GradientType {
        NONE,
        LINEAR_HORIZONTAL,
        LINEAR_VERTICAL,
        RADIAL
    }

    /**
     * Set shape type to rectangle
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @return This shape for method chaining
     */
    public NanoShape rect(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.type = ShapeType.RECT;
        return this;
    }

    /**
     * Set shape type to rounded rectangle
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     * @return This shape for method chaining
     */
    public NanoShape roundedRect(float x, float y, float width, float height, float radius) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.radius = radius;
        this.type = ShapeType.ROUNDED_RECT;
        return this;
    }

    /**
     * Set shape type to circle
     * @param x Center X
     * @param y Center Y
     * @param radius Circle radius
     * @return This shape for method chaining
     */
    public NanoShape circle(float x, float y, float radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.type = ShapeType.CIRCLE;
        return this;
    }

    /**
     * Set shape type to line
     * @param x1 Start X position
     * @param y1 Start Y position
     * @param x2 End X position
     * @param y2 End Y position
     * @return This shape for method chaining
     */
    public NanoShape line(float x1, float y1, float x2, float y2) {
        this.x = x1;
        this.y = y1;
        this.width = x2;
        this.height = y2;
        this.type = ShapeType.LINE;
        return this;
    }

    /**
     * Set fill color
     * @param color Fill color
     * @return This shape for method chaining
     */
    public NanoShape fill(Color color) {
        this.fillColor = color;
        return this;
    }

    /**
     * Set stroke properties
     * @param color Stroke color
     * @param width Stroke width
     * @return This shape for method chaining
     */
    public NanoShape stroke(Color color, float width) {
        this.strokeColor = color;
        this.strokeWidth = width;
        return this;
    }

    /**
     * Add blur effect to the shape
     * @param amount Blur amount (0-20 recommended)
     * @return This shape for method chaining
     */
    public NanoShape blur(float amount) {
        this.blur = true;
        this.blurAmount = amount;
        return this;
    }

    /**
     * Add shadow effect to the shape
     * @param color Shadow color
     * @param offsetX X offset
     * @param offsetY Y offset
     * @param blur Shadow blur amount
     * @return This shape for method chaining
     */
    public NanoShape shadow(Color color, float offsetX, float offsetY, float blur) {
        this.shadow = true;
        this.shadowColor = color;
        this.shadowOffsetX = offsetX;
        this.shadowOffsetY = offsetY;
        this.shadowBlur = blur;
        return this;
    }

    /**
     * Add glow effect to the shape
     * @param color Glow color
     * @param size Glow size
     * @return This shape for method chaining
     */
    public NanoShape glow(Color color, float size) {
        this.glow = true;
        this.glowColor = color;
        this.glowSize = size;
        return this;
    }

    /**
     * Add linear horizontal gradient
     * @param startColor Start color
     * @param endColor End color
     * @return This shape for method chaining
     */
    public NanoShape horizontalGradient(Color startColor, Color endColor) {
        this.gradientType = GradientType.LINEAR_HORIZONTAL;
        this.gradientStartColor = startColor;
        this.gradientEndColor = endColor;
        return this;
    }

    /**
     * Add linear vertical gradient
     * @param startColor Start color
     * @param endColor End color
     * @return This shape for method chaining
     */
    public NanoShape verticalGradient(Color startColor, Color endColor) {
        this.gradientType = GradientType.LINEAR_VERTICAL;
        this.gradientStartColor = startColor;
        this.gradientEndColor = endColor;
        return this;
    }

    /**
     * Add radial gradient
     * @param innerColor Inner color
     * @param outerColor Outer color
     * @return This shape for method chaining
     */
    public NanoShape radialGradient(Color innerColor, Color outerColor) {
        this.gradientType = GradientType.RADIAL;
        this.gradientStartColor = innerColor;
        this.gradientEndColor = outerColor;
        return this;
    }

    /**
     * Apply style settings from a NanoStyle object
     * @param style Style to apply
     * @return This shape for method chaining
     */
    public NanoShape style(NanoStyle style) {
        this.fillColor = style.getFillColor();
        this.strokeColor = style.getStrokeColor();
        this.strokeWidth = style.getStrokeWidth();

        if (type == ShapeType.ROUNDED_RECT && this.radius == 0) {
            this.radius = style.getCornerRadius();
        }

        if (style.hasBlur()) {
            this.blur = true;
            this.blurAmount = style.getBlurAmount();
        }

        if (style.hasShadow()) {
            this.shadow = true;
            this.shadowColor = style.getShadowColor();
            this.shadowOffsetX = style.getShadowOffsetX();
            this.shadowOffsetY = style.getShadowOffsetY();
            this.shadowBlur = style.getShadowBlur();
        }

        return this;
    }

    @Override
    public void render() {
        if (Leapfrog.NANOVG == null || !Leapfrog.NANOVG.isInitialized()) {
            return;
        }

        long vg = Leapfrog.NANOVG.getContext();
        if (vg == 0) return;

        // Save state for proper layering
        NanoVGRenderer.save(vg);

        // Apply shadow effect first if enabled
        if (shadow) {
            NanoVGRenderer.beginPath(vg);
            drawShapePath(vg);
            NanoVGRenderer.boxShadow(vg, x, y, width, height, shadowBlur, shadowOffsetX, shadowOffsetY, shadowColor);
        }

        // Apply glow effect - completely revised to avoid ring appearance
        if (glow) {
            // Get shape dimensions for proper glow calculation
            float shapeX, shapeY, shapeWidth, shapeHeight;

            if (type == ShapeType.CIRCLE) {
                shapeX = x - radius;
                shapeY = y - radius;
                shapeWidth = radius * 2;
                shapeHeight = radius * 2;
            } else {
                shapeX = x;
                shapeY = y;
                shapeWidth = width;
                shapeHeight = height;
            }

            // Create a smooth radial gradient for the glow
            // We'll use a single shape with a smooth gradient instead of rings
            float centerX = shapeX + shapeWidth / 2;
            float centerY = shapeY + shapeHeight / 2;
            float maxDimension = Math.max(shapeWidth, shapeHeight);
            float outerRadius = maxDimension / 2 + glowSize;

            // Create expanded shape for glow
            NanoVGRenderer.save(vg);

            // For the circle shape, glow is simple
            if (type == ShapeType.CIRCLE) {
                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.circle(vg, x, y, radius + glowSize);

                // Create inner and outer colors with proper alpha
                Color innerGlow = new Color(
                        glowColor.getRed(),
                        glowColor.getGreen(),
                        glowColor.getBlue(),
                        glowColor.getAlpha()
                );

                Color outerGlow = new Color(
                        glowColor.getRed(),
                        glowColor.getGreen(),
                        glowColor.getBlue(),
                        0
                );

                // Apply a radial gradient from inner to outer edge
                NanoVGRenderer.radialGradient(vg, x, y, radius, radius + glowSize, innerGlow, outerGlow);
                NanoVGRenderer.fill(vg);
            }
            // For rectangle and rounded rectangle
            else {
                // First create a larger shape with the glow color
                float expandedX = shapeX - glowSize;
                float expandedY = shapeY - glowSize;
                float expandedWidth = shapeWidth + (glowSize * 2);
                float expandedHeight = shapeHeight + (glowSize * 2);
                float expandedRadius = type == ShapeType.ROUNDED_RECT ? radius + glowSize/2 : 0;

                // Create a box gradient that simulates a glow
                NanoVGRenderer.beginPath(vg);

                if (type == ShapeType.ROUNDED_RECT) {
                    NanoVGRenderer.roundedRect(vg, expandedX, expandedY, expandedWidth, expandedHeight, expandedRadius);
                } else {
                    NanoVGRenderer.rect(vg, expandedX, expandedY, expandedWidth, expandedHeight);
                }

                // Create a box gradient from the shape's edge outward
                Color innerGlow = glowColor;
                Color outerGlow = new Color(
                        glowColor.getRed(),
                        glowColor.getGreen(),
                        glowColor.getBlue(),
                        0
                );

                NanoVGRenderer.boxGradient(vg, shapeX, shapeY, shapeWidth, shapeHeight,
                        expandedRadius, glowSize, innerGlow, outerGlow);
                NanoVGRenderer.fill(vg);
            }

            NanoVGRenderer.restore(vg);
        }

        // Apply blur effect if enabled
        if (blur) {
            NanoVGRenderer.beginPath(vg);
            drawShapePath(vg);
            NanoVGRenderer.blur(vg, x, y, width, height, blurAmount);
        }

        // Draw the main shape with gradient or solid fill
        NanoVGRenderer.beginPath(vg);
        drawShapePath(vg);

        if (gradientType != GradientType.NONE && gradientStartColor != null && gradientEndColor != null) {
            switch (gradientType) {
                case LINEAR_HORIZONTAL:
                    NanoVGRenderer.linearGradient(vg, x, y, x + width, y, gradientStartColor, gradientEndColor);
                    break;
                case LINEAR_VERTICAL:
                    NanoVGRenderer.linearGradient(vg, x, y, x, y + height, gradientStartColor, gradientEndColor);
                    break;
                case RADIAL:
                    float cx = type == ShapeType.CIRCLE ? x : x + width / 2;
                    float cy = type == ShapeType.CIRCLE ? y : y + height / 2;
                    float rad = type == ShapeType.CIRCLE ? radius : Math.min(width, height) / 2;
                    NanoVGRenderer.radialGradient(vg, cx, cy, 0, rad, gradientStartColor, gradientEndColor);
                    break;
            }
            NanoVGRenderer.fill(vg);
        } else {
            NanoVGRenderer.setFillColor(vg, fillColor);
            NanoVGRenderer.fill(vg);
        }

        // Add stroke if needed
        if (strokeWidth > 0) {
            NanoVGRenderer.beginPath(vg);
            drawShapePath(vg);
            NanoVGRenderer.setStrokeColor(vg, strokeColor);
            NanoVGRenderer.setStrokeWidth(vg, strokeWidth);
            NanoVGRenderer.stroke(vg);
        }

        // Restore state
        NanoVGRenderer.restore(vg);
    }

    /**
     * Helper method to draw the appropriate path based on shape type
     * @param vg NanoVG context
     */
    private void drawShapePath(long vg) {
        switch (type) {
            case RECT:
                NanoVGRenderer.rect(vg, x, y, width, height);
                break;
            case ROUNDED_RECT:
                NanoVGRenderer.roundedRect(vg, x, y, width, height, radius);
                break;
            case CIRCLE:
                NanoVGRenderer.circle(vg, x, y, radius);
                break;
            case LINE:
                NanoVGRenderer.moveTo(vg, x, y);
                NanoVGRenderer.lineTo(vg, width, height);
                break;
        }
    }
}