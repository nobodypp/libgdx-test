package io.github.nobodypp;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class PlayerFigure
{
    private static final float walkingSpeed = 400.f;

    private final Sprite sprite;
    private Vector2 targetPosition;
    private boolean reachedTarget = true;
    private final Animation<Texture> runningAnimation;
    private float runningStateTime;
    private final Texture texture;
    private final Level level;


    public PlayerFigure(Level level)
    {
        this.level = level;

        texture = new Texture("man.png");
        sprite = new Sprite(texture);
        sprite.setOriginCenter();
        sprite.setPosition(level.getStartingPosition().x, level.getStartingPosition().y);

        Array<Texture> textures = new Array<>();
        textures.add(new Texture("running/running_0001.png"));
        textures.add(new Texture("running/running_0002.png"));
        textures.add(new Texture("running/running_0003.png"));
        textures.add(new Texture("running/running_0004.png"));
        textures.add(new Texture("running/running_0005.png"));
        textures.add(new Texture("running/running_0006.png"));
        textures.add(new Texture("running/running_0007.png"));
        textures.add(new Texture("running/running_0008.png"));
        textures.add(new Texture("running/running_0009.png"));
        textures.add(new Texture("running/running_0010.png"));
        textures.add(new Texture("running/running_0011.png"));
        textures.add(new Texture("running/running_0012.png"));
        textures.add(new Texture("running/running_0013.png"));

        runningAnimation = new Animation<>(0.07f, textures, Animation.PlayMode.LOOP);
    }

    public void render(SpriteBatch batch, float delta)
    {
        if (!reachedTarget)
        {
            Vector2 spritePos = sprite.getBoundingRectangle().getCenter(new Vector2());
            if (spritePos.cpy().sub(targetPosition).len() < delta * walkingSpeed)
            {
                sprite.setCenter(targetPosition.x, targetPosition.y);
                reachedTarget = true;
                sprite.setTexture(texture);
            }
            else
            {
                Vector2 movement = targetPosition.cpy().sub(spritePos).setLength(walkingSpeed * delta);
                sprite.translate(movement.x, movement.y);
                sprite.setTexture(runningAnimation.getKeyFrame(runningStateTime));
                runningStateTime += delta;
            }
        }

        sprite.draw(batch);
    }

    public Vector2 getPosition() {return new Vector2(sprite.getX(), sprite.getY()); }

    public void targetPosition(Vector2 position)
    {
        targetPosition = level.pixelToClosestWorldPosition(position);
        reachedTarget = false;
        if (targetPosition.cpy().sub(sprite.getBoundingRectangle().getCenter(new Vector2())).x < 0) sprite.setScale(-1, 1);
        else sprite.setScale(1, 1);
        runningStateTime = 0f;
    }
}
