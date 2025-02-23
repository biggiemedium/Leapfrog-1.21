package dev.px.leapfrog.UI.Containers;

public class Scroll {

    private double scrollAmount;
    private double targetScroll;
    private double maxScroll;
    private double minScroll;
    private double scrollSpeed;

    public Scroll() {
        this.scrollAmount = 0;
        this.targetScroll = 0;
        this.maxScroll = 0;
        this.minScroll = 0;
        this.scrollSpeed = 0.5; // Increased from 0.3 for more responsive scrolling
    }

    public void onScroll(double amount, double multiplier) {
        // Add small delta to prevent floating point issues
        double delta = 0.001;

        this.targetScroll = Math.max(
                Math.min(targetScroll + (amount * multiplier), maxScroll + delta),
                minScroll - delta
        );
    }

    public void updateScroll() {
        if (scrollAmount != targetScroll) {
            scrollAmount += (targetScroll - scrollAmount) * scrollSpeed;

            if (Math.abs(scrollAmount - targetScroll) < 0.1) {
                scrollAmount = targetScroll;
            }
        }
    }

    public void setMaxScroll(double maxScroll) {
        this.maxScroll = maxScroll;
        this.targetScroll = Math.max(Math.min(targetScroll, maxScroll), minScroll);
        this.scrollAmount = Math.max(Math.min(scrollAmount, maxScroll), minScroll);
    }

    public void setMinScroll(double minScroll) {
        this.minScroll = minScroll;
        this.targetScroll = Math.max(Math.min(targetScroll, maxScroll), minScroll);
        this.scrollAmount = Math.max(Math.min(scrollAmount, maxScroll), minScroll);
    }

    public double getScrollAmount() {
        return scrollAmount;
    }

    public void setScrollAmount(double scrollAmount) {
        this.scrollAmount = Math.max(Math.min(scrollAmount, maxScroll), minScroll);
        this.targetScroll = this.scrollAmount;
    }

    public void reset() {
        this.scrollAmount = 0;
        this.targetScroll = 0;
    }

    public double getMaxScroll() {
        return maxScroll;
    }

    public double getMinScroll() {
        return minScroll;
    }

    public void setScrollSpeed(double scrollSpeed) {
        this.scrollSpeed = scrollSpeed;
    }

    public double getScrollSpeed() {
        return scrollSpeed;
    }
}