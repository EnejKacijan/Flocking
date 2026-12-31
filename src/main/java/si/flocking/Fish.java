package si.flocking;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.List;

public class Fish {
    private static final float SIGHT = 145;
    private static final float SPACING = 54;
    private static final float DANGER = 180;

    final Vector2 position;
    final Vector2 velocity;
    final Vector2 acceleration = new Vector2();
    final int color = MathUtils.random(2);
    final float size = MathUtils.random(0.82f, 1.15f);
    final float phase = MathUtils.random(MathUtils.PI2);

    private final Vector2 separation = new Vector2();
    private final Vector2 alignment = new Vector2();
    private final Vector2 cohesion = new Vector2();
    private final Vector2 away = new Vector2();

    public Fish(float x, float y, float angle) {
        position = new Vector2(x, y);
        velocity = new Vector2(105, 0).rotateDeg(angle);
    }

    void steer(List<Fish> fish, Vector2 predator, boolean separate, boolean align, boolean group) {
        separation.setZero();
        alignment.setZero();
        cohesion.setZero();
        int neighbors = 0;

        for (Fish other : fish) {
            if (other == this) continue;
            float distance = position.dst(other.position);
            if (distance > SIGHT) continue;

            if (distance < SPACING) {
                away.set(position).sub(other.position).nor();
                separation.mulAdd(away, 1 - distance / SPACING);
            }
            alignment.add(other.velocity);
            cohesion.add(other.position);
            neighbors++;
        }

        acceleration.setZero();
        if (separate) acceleration.mulAdd(separation, 630);
        if (neighbors > 0) {
            if (align) {
                alignment.scl(1f / neighbors).sub(velocity);
                acceleration.mulAdd(alignment, 2.2f);
            }
            if (group) {
                cohesion.scl(1f / neighbors).sub(position);
                acceleration.mulAdd(cohesion, 1.8f);
            }
        }

        if (position.x < 225) acceleration.x += (225 - position.x) * 3;
        if (position.x > 1055) acceleration.x -= (position.x - 1055) * 3;
        if (position.y < 202) acceleration.y += (202 - position.y) * 4;
        if (position.y > 518) acceleration.y -= (position.y - 518) * 4;

        float distance = position.dst(predator);
        if (distance < DANGER) {
            away.set(position).sub(predator);
            if (distance == 0) away.set(velocity).rotate90(1);
            acceleration.mulAdd(away.nor(), 950 * (1 - distance / DANGER));
        }
    }

    void move(float dt) {
        velocity.mulAdd(acceleration.limit(650), dt);
        float speed = MathUtils.lerp(velocity.len(), 105, 1.6f * dt);
        velocity.setLength(MathUtils.clamp(speed, 65, 245));
        position.mulAdd(velocity, dt);

        if (position.x < 22 || position.x > 1258) velocity.x *= -1;
        if (position.y < 102 || position.y > 625) velocity.y *= -1;
        position.x = MathUtils.clamp(position.x, 22, 1258);
        position.y = MathUtils.clamp(position.y, 102, 625);
    }
}
