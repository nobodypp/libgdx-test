package io.github.nobodypp;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.objects.PointMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

public class Level implements Disposable
{
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final TiledMapTileLayer groundLayer;
    private final MapLayer objectLayer;

    public Level()
    {
        map = new TmxMapLoader().load("tiled-map.tmx");
        renderer = new OrthogonalTiledMapRenderer(map, .5f);
        groundLayer = (TiledMapTileLayer) map.getLayers().get("ground");
        objectLayer = map.getLayers().get("objects");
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
        return ((PointMapObject) objectLayer.getObjects().get("start")).getPoint().scl(renderer.getUnitScale());
    }

    public Vector2 pixelsToTilePos(Vector2 pixelPos)
    {
        return new Vector2((float) Math.floor(pixelPos.x / groundLayer.getTileWidth()), (float) Math.floor(pixelPos.y / groundLayer.getTileHeight()));
    }

    public Vector2 tilePosToPixels( Vector2 tilePos)
    {
        return new Vector2(tilePos.x * groundLayer.getTileWidth(), tilePos.y * groundLayer.getTileHeight());
    }

    public Vector2 pixelToClosestWorldPosition(Vector2 pixelPosition)
    {
        float tileWidth = groundLayer.getTileWidth() * renderer.getUnitScale();
        float tileHeight = groundLayer.getTileHeight() * renderer.getUnitScale();

        float x = Math.round(pixelPosition.x / tileWidth) * tileWidth;
        float y = Math.round(pixelPosition.y / tileHeight) * tileHeight;

        return new Vector2(x, y);
    }
}
