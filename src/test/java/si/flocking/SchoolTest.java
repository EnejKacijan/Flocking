package si.flocking;

import com.badlogic.gdx.math.Vector2;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SchoolTest {
    private final Fish fish = new Fish(600, 360, 0);
    private final Vector2 farPredator = new Vector2(220, 360);

    @Test
    public void separationPushesFishApart() {
        Fish neighbor = new Fish(620, 360, 0);
        fish.steer(List.of(fish, neighbor), farPredator, true, false, false);
        assertTrue(fish.acceleration.x < 0);
    }

    @Test
    public void alignmentTurnsFishTowardsNeighborVelocity() {
        Fish neighbor = new Fish(530, 360, 90);
        fish.steer(List.of(fish, neighbor), farPredator, false, true, false);
        assertTrue(fish.acceleration.y > 0);
        assertTrue(fish.acceleration.x < 0);
    }

    @Test
    public void cohesionAttractsOnlyNearbyFish() {
        Fish left = new Fish(540, 360, 0);
        Fish right = new Fish(900, 360, 0);
        fish.steer(List.of(fish, left, right), farPredator, false, false, true);
        assertTrue(fish.acceleration.x < 0);
    }

    @Test
    public void fishEscapesPredatorEvenWithAllRulesOff() {
        fish.steer(List.of(fish), new Vector2(620, 360), false, false, false);
        assertTrue(fish.acceleration.x < 0);
    }

    @Test
    public void resetRestoresStartingSchool() {
        School school = new School();
        int count = school.fish.size();
        for (int i = 0; i < 150; i++) school.addFish(600, 360);
        assertEquals(School.MAX_FISH, school.fish.size());
        school.separation = false;
        school.reset();
        assertTrue(school.separation);
        assertEquals(count, school.fish.size());
    }
}
