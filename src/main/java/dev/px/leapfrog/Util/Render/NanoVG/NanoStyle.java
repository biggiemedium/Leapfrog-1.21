package dev.px.leapfrog.Util.Render.NanoVG;

import java.awt.*;

/**
 * Style configuration for NanoVG components
 */
public class NanoStyle {
    private Color fillColor = Color.WHITE;
    private Color strokeColor = Color.BLACK;
    private float strokeWidth = 1.0f;
    private String fontName = "default";
    private float fontSize = 16.0f;
    private float cornerRadius = 0.0f;

    // Advanced rendering properties
    private boolean dropShadow = false;
    private Color shadowColor = new Color(0, 0, 0, 100);
    private float shadowOffsetX = 2.0f;
    private float shadowOffsetY = 2.0f;
    private float shadowBlur = 5.0f;

    private boolean blur = false;
    private float blurAmount = 5.0f;

    private boolean gradient = false;
    private Color gradientStartColor = Color.WHITE;
    private Color gradientEndColor = new Color(200, 200, 200);
    private NanoShape.GradientType gradientType = NanoShape.GradientType.LINEAR_VERTICAL;

    /**
     * Set fill color
     * @param color Fill color
     * @return This style for method chaining
     */
    public NanoStyle fill(Color color) {
        this.fillColor = color;
        return this;
    }

    /**
     * Set stroke color and width
     * @param color Stroke color
     * @param width Stroke width
     * @return This style for method chaining
     */
    public NanoStyle stroke(Color color, float width) {
        this.strokeColor = color;
        this.strokeWidth = width;
        return this;
    }

    /**
     * Set font properties
     * @param name Font name
     * @param size Font size
     * @return This style for method chaining
     */
    public NanoStyle font(String name, float size) {
        this.fontName = name;
        this.fontSize = size;
        return this;
    }

    /**
     * Set corner radius for rounded shapes
     * @param radius Corner radius
     * @return This style for method chaining
     */
    public NanoStyle cornerRadius(float radius) {
        this.cornerRadius = radius;
        return this;
    }

    /**
     * Enable drop shadow
     * @param color Shadow color
     * @param offsetX X offset
     * @param offsetY Y offset
     * @param blur Shadow blur amount
     * @return This style for method chaining
     */
    public NanoStyle shadow(Color color, float offsetX, float offsetY, float blur) {
        this.dropShadow = true;
        this.shadowColor = color;
        this.shadowOffsetX = offsetX;
        this.shadowOffsetY = offsetY;
        this.shadowBlur = blur;
        return this;
    }

    /**
     * Enable blur effect
     * @param amount Blur amount (0-20 recommended)
     * @return This style for method chaining
     */
    public NanoStyle blur(float amount) {
        this.blur = true;
        this.blurAmount = amount;
        return this;
    }

    /**
     * Set horizontal gradient
     * @param startColor Start color
     * @param endColor End color
     * @return This style for method chaining
     */
    public NanoStyle horizontalGradient(Color startColor, Color endColor) {
        this.gradient = true;
        this.gradientStartColor = startColor;
        this.gradientEndColor = endColor;
        this.gradientType = NanoShape.GradientType.LINEAR_HORIZONTAL;
        return this;
    }

    /**
     * Set vertical gradient
     * @param startColor Start color
     * @param endColor End color
     * @return This style for method chaining
     */
    public NanoStyle verticalGradient(Color startColor, Color endColor) {
        this.gradient = true;
        this.gradientStartColor = startColor;
        this.gradientEndColor = endColor;
        this.gradientType = NanoShape.GradientType.LINEAR_VERTICAL;
        return this;
    }

    /**
     * Set radial gradient
     * @param innerColor Inner color
     * @param outerColor Outer color
     * @return This style for method chaining
     */
    public NanoStyle radialGradient(Color innerColor, Color outerColor) {
        this.gradient = true;
        this.gradientStartColor = innerColor;
        this.gradientEndColor = outerColor;
        this.gradientType = NanoShape.GradientType.RADIAL;
        return this;
    }

    /**
     * Get fill color
     * @return Fill color
     */
    public Color getFillColor() {
        return fillColor;
    }

    /**
     * Get stroke color
     * @return Stroke color
     */
    public Color getStrokeColor() {
        return strokeColor;
    }

    /**
     * Get stroke width
     * @return Stroke width
     */
    public float getStrokeWidth() {
        return strokeWidth;
    }

    /**
     * Get font name
     * @return Font name
     */
    public String getFontName() {
        return fontName;
    }

    /**
     * Get font size
     * @return Font size
     */
    public float getFontSize() {
        return fontSize;
    }

    /**
     * Get corner radius
     * @return Corner radius
     */
    public float getCornerRadius() {
        return cornerRadius;
    }

    /**
     * Check if drop shadow is enabled
     * @return True if drop shadow is enabled
     */
    public boolean hasShadow() {
        return dropShadow;
    }

    /**
     * Get shadow color
     * @return Shadow color
     */
    public Color getShadowColor() {
        return shadowColor;
    }

    /**
     * Get shadow X offset
     * @return Shadow X offset
     */
    public float getShadowOffsetX() {
        return shadowOffsetX;
    }

    /**
     * Get shadow Y offset
     * @return Shadow Y offset
     */
    public float getShadowOffsetY() {
        return shadowOffsetY;
    }

    /**
     * Get shadow blur amount
     * @return Shadow blur amount
     */
    public float getShadowBlur() {
        return shadowBlur;
    }

    /**
     * Check if blur is enabled
     * @return True if blur is enabled
     */
    public boolean hasBlur() {
        return blur;
    }

    /**
     * Get blur amount
     * @return Blur amount
     */
    public float getBlurAmount() {
        return blurAmount;
    }

    /**
     * Check if gradient is enabled
     * @return True if gradient is enabled
     */
    public boolean hasGradient() {
        return gradient;
    }

    /**
     * Get gradient start color
     * @return Gradient start color
     */
    public Color getGradientStartColor() {
        return gradientStartColor;
    }

    /**
     * Get gradient end color
     * @return Gradient end color
     */
    public Color getGradientEndColor() {
        return gradientEndColor;
    }

    /**
     * Get gradient type
     * @return Gradient type
     */
    public NanoShape.GradientType getGradientType() {
        return gradientType;
    }
}
