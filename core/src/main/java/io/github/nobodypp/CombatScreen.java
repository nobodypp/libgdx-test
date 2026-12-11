package io.github.nobodypp;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class CombatScreen implements Screen
{
    private final UIManager uiManager;
    private final OrthographicCamera camera;
    private final ScreenViewport viewport;
    private final Level level;
    private final SpriteBatch spriteBatch;
    
    private final PlayerFigure player;
    
    public CombatScreen()
    {
        spriteBatch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new ScreenViewport(camera);
        level = new Level();
        player = new PlayerFigure(level.getStartingPosition());
        uiManager = new UIManager();
        
        camera.position.set(player.getPosition().x, player.getPosition().y, 0);
        camera.update();
        
        CombatInput input = new CombatInput(camera, viewport, player);
        InputMultiplexer inputMultiplexer = new InputMultiplexer();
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
        
        level.render(camera);
        
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        
        player.render(spriteBatch, delta);
        
        spriteBatch.end();
        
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
        spriteBatch.dispose();
        level.dispose();
    }
}