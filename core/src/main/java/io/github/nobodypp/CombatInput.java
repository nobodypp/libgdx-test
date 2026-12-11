package io.github.nobodypp;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

public class CombatInput extends InputAdapter
{
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final PlayerFigure player;
    
    private boolean dragging = false;
    private boolean clicking = false;
    private final Vector2 previousMousePos = new Vector2();
    
    public CombatInput(OrthographicCamera camera, Viewport viewport, PlayerFigure player)
    {
        this.camera = camera;
        this.viewport = viewport;
        this.player = player;
    }
    
    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button)
    {
        if (button != Input.Buttons.LEFT) return false;
        
        dragging = true;
        clicking = true;
        previousMousePos.set(screenX, screenY);
        
        return true;
    }
    
    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button)
    {
        if (button != Input.Buttons.LEFT) return false;
        
        if (clicking)
        {
            player.targetPosition(viewport.unproject(new Vector2(screenX, screenY)));
        }
        dragging = false;
        return true;
    }
    
    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer)
    {
        if (!dragging) return false;
        
        clicking = false;
        
        Vector2 previous = viewport.unproject(previousMousePos.cpy());
        Vector2 current = viewport.unproject(new Vector2(screenX, screenY));
        
        camera.translate(previous.sub(current));
        previousMousePos.set(screenX, screenY);
        
        return true;
    }
    
    @Override
    public boolean scrolled(float amountX, float amountY)
    {
        camera.zoom = (float) (camera.zoom + amountY * 0.1);
        camera.zoom = MathUtils.clamp(camera.zoom, 0.1f, 2.f);
        return true;
    }
}