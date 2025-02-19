package dev.px.leapfrog.Util.ADT;

public class Toggle {

    protected boolean toggled;

    public Toggle(boolean toggled) {
        this.toggled = toggled;
    }

    public boolean isToggled() {
        return toggled;
    }

    public void setToggled(boolean toggled) {
        this.toggled = toggled;
    }
}
