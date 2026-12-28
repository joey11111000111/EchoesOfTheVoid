package hu.kovtamas.echoesofthevoid;

public final class ZoomStepsTest {
    public static void main(String[] args) {
        ZoomSteps zoom = new ZoomSteps();
        long t = 100_000_000L;
        assert zoom.scale(0) == 1;
        assert Math.abs(zoom.scale(t/2) - 2f/3) < 1e-6f;
        assert zoom.scale(t) == 1f/3;
        zoom.scroll(.5, t);
        assert zoom.scale(2*t) == 1f/3;
        zoom.scroll(.5, 2*t);
        assert zoom.scale(2*t) == 1f/3;
        assert Math.abs(1 / zoom.scale(3*t) - (3 + 5.0/3)) < 1e-6;
        zoom.scroll(1, 3*t);
        assert Math.abs(1 / zoom.scale(4*t) - (3 + 10.0/3)) < 1e-6;
        zoom.scroll(1, 4*t);
        assert zoom.scale(5*t) == .125f;
        zoom.scroll(15, 5*t);
        assert zoom.scale(6*t) == .125f;
        zoom.scroll(-1, 6*t);
        float halfway = zoom.scale(6*t+t/2);
        assert halfway > .125f && halfway < 3f/19;
        zoom.scroll(-10, 6*t+t/2);
        assert zoom.scale(6*t+t/2) == halfway;
        assert zoom.scale(8*t) == 1f/3;
        zoom.scroll(2.5, 8*t);
        zoom.reset();
        assert zoom.scale(9*t) == 1;
        zoom.scroll(.5, 9*t);
        assert zoom.scale(10*t) == 1f/3;
    }
}
