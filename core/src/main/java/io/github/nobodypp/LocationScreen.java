package io.github.nobodypp;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class LocationScreen implements Screen
{
    private final UIManager uiManager;
    private final OrthographicCamera camera;
    private final ScreenViewport viewport;
    private final Level level;
    
    public LocationScreen()
    {
        camera = new OrthographicCamera();
        viewport = new ScreenViewport(camera);
        level = new Level();
        uiManager = new UIManager();
        LocationInput input = new LocationInput(camera, viewport, level);
        InputMultiplexer inputMultiplexer = new InputMultiplexer();
        
        camera.position.set(level.getPlayerPosition().x, level.getPlayerPosition().y, 0);
        camera.update();
        
        inputMultiplexer.addProcessor(uiManager.getStage());
        inputMultiplexer.addProcessor(input);
        Gdx.input.setInputProcessor(inputMultiplexer);
    }
    
    @Override
    public void show()
    {
    
    }
    
    @Override
    public void render(float delta)
    {
        
        ScreenUtils.clear(Color.BLACK, true);
        
        camera.update();
        viewport.apply();
        
        level.render(camera, delta);
        uiManager.render(delta);
    }
    
    @Override
    public void resize(int width, int height)
    {
        if (width <= 0 || height <= 0) return;
        
        viewport.update(width, height, false);
        uiManager.getStage().getViewport().update(width, height, true);
    }
    
    @Override
    public void pause()
    {
    
    }
    
    @Override
    public void resume()
    {
    
    }
    
    @Override
    public void hide()
    {
    
    }
    
    @Override
    public void dispose()
    {
        uiManager.dispose();
        level.dispose();
    }
}