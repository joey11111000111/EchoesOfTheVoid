package hu.kovtamas.echoesofthevoid;

public final class ZoomStepsTest {
    public static void main(String[] args) {
        ZoomSteps zoom = new ZoomSteps();
        long t = 100_000_000L;
        assert zoom.scale(0) == 1;
        assert zoom.scale(t/2) == .625f;
        assert zoom.scale(t) == .25f;
        zoom.scroll(.5, t);
        assert zoom.scale(2*t) == .25f;
        zoom.scroll(.5, 2*t);
        assert zoom.scale(2*t) == .25f;
        assert zoom.scale(3*t) == 1f/6;
        zoom.scroll(1, 3*t);
        assert zoom.scale(4*t) == .125f;
        zoom.scroll(15, 4*t);
        assert zoom.scale(5*t) == .125f;
        zoom.scroll(-1, 5*t);
        float halfway = zoom.scale(5*t+t/2);
        assert halfway > .125f && halfway < 1f/6;
        zoom.scroll(-10, 5*t+t/2);
        assert zoom.scale(5*t+t/2) == halfway;
        assert zoom.scale(7*t) == .25f;
        zoom.scroll(2.5, 7*t);
        zoom.reset();
        assert zoom.scale(8*t) == 1;
        zoom.scroll(.5, 8*t);
        assert zoom.scale(9*t) == .25f;
    }
}
