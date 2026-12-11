package io.github.nobodypp;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.objects.PointMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

public class Level implements Disposable
{
    TiledMap map;
    OrthogonalTiledMapRenderer renderer;

    public Level()
    {
        map = new TmxMapLoader().load("tiled-map.tmx");
        renderer = new OrthogonalTiledMapRenderer(map, 1);
    }
    
    public void render(OrthographicCamera camera)
    {
        renderer.setView(camera);
        renderer.render();
    }
    
    @Override
    public void dispose()
    {
        map.dispose();
        renderer.dispose();
    }
    
    public Vector2 getStartingPosition()
    {
        return ((PointMapObject) map.getLayers().get("objects").getObjects().get("start")).getPoint();
    }
    
    public Vector2 pixelsToTilePos(Vector2 pixelPos)
    {
        TiledMapTileLayer layer = (TiledMapTileLayer) map.getLayers().get("ground");
        return new Vector2((float) Math.floor(pixelPos.x / layer.getTileWidth()), (float) Math.floor(pixelPos.y / layer.getTileHeight()));
    }
    
    public Vector2 tilePosToPixels(Vector2 tilePos)
    {
        TiledMapTileLayer layer = (TiledMapTileLayer) map.getLayers().get("ground");
        return new Vector2(tilePos.x * layer.getTileWidth(), tilePos.y * layer.getTileHeight());
    }
}
