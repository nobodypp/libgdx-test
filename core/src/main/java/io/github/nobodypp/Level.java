package io.github.nobodypp;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.objects.PointMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class Level implements Disposable
{
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final TiledMapTileLayer groundLayer;
    private final MapLayer objectLayer;
    private final PlayerFigure player;
    private final SpriteBatch spriteBatch;

    public Level()
    {
        map = new TmxMapLoader().load("tiled-map.tmx");
        renderer = new OrthogonalTiledMapRenderer(map, .5f);
        groundLayer = (TiledMapTileLayer) map.getLayers().get("ground");
        objectLayer = map.getLayers().get("objects");
        player = new PlayerFigure(pixelToClosestWorldPosition(getStartingPosition()));
        spriteBatch = new SpriteBatch();
    }

    public void render(OrthographicCamera camera, float delta)
    {
        renderer.setView(camera);
        renderer.render();
        
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        
        spriteBatch.disableBlending();
        player.render(spriteBatch, delta);
        
//        spriteBatch.enableBlending();
        spriteBatch.end();
    }

    @Override
    public void dispose()
    {
        map.dispose();
        renderer.dispose();
        spriteBatch.dispose();
    }

    public Vector2 getStartingPosition()
    {
        return ((PointMapObject) objectLayer.getObjects().get("start")).getPoint().scl(renderer.getUnitScale());
    }

    public Vector2 pixelsToTilePos(@NotNull Vector2 pixelPos)
    {
        return new Vector2((float) Math.floor(pixelPos.x / groundLayer.getTileWidth()), (float) Math.floor(pixelPos.y / groundLayer.getTileHeight()));
    }

    public Vector2 tilePosToPixels(@NotNull Vector2 tilePos)
    {
        return new Vector2(tilePos.x * groundLayer.getTileWidth(), tilePos.y * groundLayer.getTileHeight());
    }

    @Contract("_ -> new")
    private @NotNull Vector2 pixelToClosestWorldPosition(@NotNull Vector2 pixelPosition)
    {
        float tileWidth = groundLayer.getTileWidth() * renderer.getUnitScale();
        float tileHeight = groundLayer.getTileHeight() * renderer.getUnitScale();

        float x = Math.round(pixelPosition.x / tileWidth) * tileWidth;
        float y = Math.round(pixelPosition.y / tileHeight) * tileHeight;

        return new Vector2(x, y);
    }
    
    public void mouseClicked(Vector2 mouseWorldPosition)
    {
        player.targetPosition(pixelToClosestWorldPosition(mouseWorldPosition));
    }
    
    public Vector2 getPlayerPosition()
    {
        return player.getPosition();
    }
}
