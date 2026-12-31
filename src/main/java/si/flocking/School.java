package si.flocking;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class School {
    static final int MAX_FISH = 120;

    final List<Fish> fish = new ArrayList<>();
    final Vector2 predator = new Vector2();
    final Vector2 target = new Vector2();
    final Vector2 direction = new Vector2();
    boolean separation, alignment, cohesion;

    public School() {
        reset();
    }

    void reset() {
        fish.clear();
        separation = alignment = cohesion = true;
        predator.set(265, 325);
        target.set(predator);
        direction.set(1, 0);

        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 10 - 2 * Math.abs(row - 3); col++) {
                float x = 515 + col * 51 + Math.abs(row - 3) * 26;
                float y = 255 + row * 42 + MathUtils.sin(x / 95) * 38;
                fish.add(new Fish(x + MathUtils.random(-10, 10), y + MathUtils.random(-9, 9),
                        MathUtils.random(-22, 16)));
            }
        }
    }

    void addFish(float x, float y) {
        if (fish.size() < MAX_FISH) {
            fish.add(new Fish(x, y, MathUtils.random(360f)));
        }
    }

    void update(float dt) {
        if (!predator.epsilonEquals(target, 0.1f)) {
            direction.set(target).sub(predator);
            predator.mulAdd(direction, Math.min(1, 440 * dt / direction.len()));
        }
        for (Fish f : fish) {
            f.steer(fish, predator, separation, alignment, cohesion);
        }
        for (Fish f : fish) {
            f.move(dt);
        }
    }
}
