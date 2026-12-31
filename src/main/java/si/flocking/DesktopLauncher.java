package si.flocking;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Jata rib – Flocking");
        config.setWindowedMode(1280, 720);
        config.setWindowSizeLimits(800, 450, -1, -1);
        config.setWindowIcon("ikona.png");
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new FlockingGame(), config);
    }
}
