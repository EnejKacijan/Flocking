package si.flocking;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class FlockingGame extends ApplicationAdapter {
    private static final float STEP = 1f / 60;
    private final FitViewport viewport = new FitViewport(1280, 720);
    private final Vector2 mouse = new Vector2();
    private final School school = new School();
    private final Texture[] fishImages = new Texture[3];
    private SpriteBatch batch;
    private Texture background, predatorImage, bubble;
    private TextureAtlas atlas;
    private float time, accumulator;
    private boolean paused, help;

    @Override
    public void create() {
        batch = new SpriteBatch();
        background = loadImage("greben.png");
        predatorImage = loadImage("kenney/plenilec.png");
        bubble = loadImage("kenney/mehur.png");
        for (int i = 0; i < fishImages.length; i++) {
            fishImages[i] = loadImage("kenney/riba" + i + ".png");
        }
        atlas = new TextureAtlas("morje.atlas");

        Gdx.input.setInputProcessor(new Controls());
    }

    private Texture loadImage(String path) {
        Texture image = new Texture(Gdx.files.internal(path), true);
        image.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
        return image;
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        if (!paused && !help) {
            accumulator += Math.min(Gdx.graphics.getDeltaTime(), 0.1f);
            while (accumulator >= STEP) {
                school.update(STEP);
                time += STEP;
                accumulator -= STEP;
            }
        }

        ScreenUtils.clear(0.01f, 0.07f, 0.14f, 1);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.draw(background, 0, 0, 1280, 720);
        drawBubbles();
        for (Fish f : school.fish) {
            float sway = 7 * MathUtils.sin(time * 10 + f.phase);
            drawSwimmer(fishImages[f.color], f.position, f.velocity, 42 * f.size, sway);
        }
        drawSwimmer(predatorImage, school.predator, school.direction, 130, 4 * MathUtils.sin(time * 5));
        drawControls();
        batch.end();
    }

    private void drawSwimmer(Texture image, Vector2 position, Vector2 direction, float width, float sway) {
        float height = width * image.getHeight() / image.getWidth();
        float angle = direction.angleDeg();
        batch.draw(image, position.x - width / 2, position.y - height / 2,
                width / 2, height / 2, width, height, 1, 1, angle + sway,
                0, 0, image.getWidth(), image.getHeight(), false, direction.x < 0);
    }

    private void drawBubbles() {
        batch.setColor(1, 1, 1, 0.35f);
        for (int i = 0; i < 42; i++) {
            float y = (i * 193 + time * (18 + i % 23)) % 760 - 20;
            float x = (i * 731 + 83) % 1280 + 17 * MathUtils.sin(y / 42 + i);
            float size = 5 + i % 12;
            batch.draw(bubble, x, y, size, size);
        }
        batch.setColor(1, 1, 1, 1);
    }

    private void draw(String name, float x, float y) {
        TextureRegion image = atlas.findRegion(name);
        batch.draw(image, x, y, image.getRegionWidth() / 2f, image.getRegionHeight() / 2f);
    }

    private void drawControls() {
        draw("naslov", 30, 641);
        draw("stevec", 219, 652);
        String number = String.valueOf(school.fish.size());
        for (int i = 0; i < number.length(); i++) {
            draw("n" + number.charAt(i), 259 - (number.length() - i) * 11.5f, 657);
        }
        draw(help ? "zapri" : "pomoc", 1082, 644);
        if (help) {
            draw("navodila", 360, 146);
            return;
        }
        draw("ponovi", 1142, 644);
        draw(paused ? "naprej" : "premor", 1202, 644);

        draw(school.separation ? "pravilo0st1" : "pravilo0st0", 352, 24);
        draw(school.alignment ? "pravilo1st1" : "pravilo1st0", 518, 24);
        draw(school.cohesion ? "pravilo2st1" : "pravilo2st0", 729, 24);
        if (paused) draw("pavza", 546, 623);
    }

    private class Controls extends InputAdapter {
        @Override
        public boolean keyDown(int key) {
            if (key == Input.Keys.H || (help && key == Input.Keys.ESCAPE)) {
                help = !help;
                return true;
            }
            if (help) return false;
            switch (key) {
                case Input.Keys.NUM_1 -> school.separation = !school.separation;
                case Input.Keys.NUM_2 -> school.alignment = !school.alignment;
                case Input.Keys.NUM_3 -> school.cohesion = !school.cohesion;
                case Input.Keys.SPACE -> paused = !paused;
                case Input.Keys.R -> {
                    school.reset();
                    paused = false;
                    time = 0;
                    accumulator = 0;
                }
                default -> { return false; }
            }
            return true;
        }

        @Override
        public boolean mouseMoved(int x, int y) {
            viewport.unproject(mouse.set(x, y));
            if (!paused && !help && mouse.x >= 0 && mouse.x <= 1280 && mouse.y >= 88 && mouse.y <= 636) {
                school.target.set(MathUtils.clamp(mouse.x, 85, 1195), mouse.y);
            }
            return true;
        }

        @Override
        public boolean touchDragged(int x, int y, int pointer) {
            return mouseMoved(x, y);
        }

        @Override
        public boolean touchDown(int x, int y, int pointer, int button) {
            if (button != Input.Buttons.LEFT) return false;
            viewport.unproject(mouse.set(x, y));
            if (mouse.y >= 644 && mouse.y <= 692) {
                if (mouse.x >= 1082 && mouse.x <= 1130) return keyDown(Input.Keys.H);
                if (mouse.x >= 1142 && mouse.x <= 1190) return keyDown(Input.Keys.R);
                if (mouse.x >= 1202 && mouse.x <= 1250) return keyDown(Input.Keys.SPACE);
            }
            if (help) return false;
            if (mouse.y >= 24 && mouse.y <= 74) {
                if (mouse.x >= 352 && mouse.x <= 506) return keyDown(Input.Keys.NUM_1);
                if (mouse.x >= 518 && mouse.x <= 717) return keyDown(Input.Keys.NUM_2);
                if (mouse.x >= 729 && mouse.x <= 928) return keyDown(Input.Keys.NUM_3);
            }
            if (!paused && mouse.x >= 22 && mouse.x <= 1258 && mouse.y >= 102 && mouse.y <= 625) {
                school.addFish(mouse.x, mouse.y);
                return true;
            }
            return false;
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        background.dispose();
        predatorImage.dispose();
        bubble.dispose();
        for (Texture image : fishImages) image.dispose();
        atlas.dispose();
    }
}
