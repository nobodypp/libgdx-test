package io.github.nobodypp;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import org.jetbrains.annotations.NotNull;

public class PlayerFigure implements Disposable
{
    private static final float walkingSpeed = 400.f;

    private final Sprite sprite;
    private Vector2 targetPosition;
    private boolean reachedTarget = true;
    private final Animation<Texture> runningAnimation;
    private float runningStateTime;
    private final Texture standingTexture;
    private final Array<Texture> runningFrames = new Array<>();

    public PlayerFigure(@NotNull Vector2 startingPosition)
    {
        standingTexture = new Texture("man.png");
        sprite = new Sprite(standingTexture);
        sprite.setOriginCenter();
        sprite.setPosition(startingPosition.x, startingPosition.y);

        runningFrames.add(new Texture("running/running_0001.png"));
        runningFrames.add(new Texture("running/running_0002.png"));
        runningFrames.add(new Texture("running/running_0003.png"));
        runningFrames.add(new Texture("running/running_0004.png"));
        runningFrames.add(new Texture("running/running_0005.png"));
        runningFrames.add(new Texture("running/running_0006.png"));
        runningFrames.add(new Texture("running/running_0007.png"));
        runningFrames.add(new Texture("running/running_0008.png"));
        runningFrames.add(new Texture("running/running_0009.png"));
        runningFrames.add(new Texture("running/running_0010.png"));
        runningFrames.add(new Texture("running/running_0011.png"));
        runningFrames.add(new Texture("running/running_0012.png"));
        runningFrames.add(new Texture("running/running_0013.png"));

        runningAnimation = new Animation<>(0.07f, runningFrames, Animation.PlayMode.LOOP);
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
                sprite.setTexture(standingTexture);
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

    public Vector2 getPosition() {return sprite.getBoundingRectangle().getCenter(new Vector2()); }

    public void targetPosition(Vector2 levelPosition)
    {
        targetPosition = levelPosition;
        reachedTarget = false;
        if (targetPosition.cpy().sub(sprite.getBoundingRectangle().getCenter(new Vector2())).x < 0) sprite.setScale(-1, 1);
        else sprite.setScale(1, 1);
        runningStateTime = 0f;
    }
    
    @Override
    public void dispose()
    {
        standingTexture.dispose();
        for (int i = 0; i < runningFrames.size; i++)
        {
            runningFrames.get(i).dispose();
        }
    }
}
