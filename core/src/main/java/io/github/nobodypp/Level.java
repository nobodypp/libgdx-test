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
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class Level implements Disposable
{
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final TiledMapTileLayer groundLayer;
    private final MapLayer objectLayer;
    private final PlayerFigure player;
    private final SpriteBatch spriteBatch;
    static final float[] PRZEKATNA = {0, 1, 1.4142135623730951f};
    
    private final int gridWidth;
    private final int gridHeight;
    private final float tileWidth;
    private final float tileHeight;
    
    public Level()
    {
        map = new TmxMapLoader().load("tiled-map.tmx");
        renderer = new OrthogonalTiledMapRenderer(map, .5f);
        groundLayer = (TiledMapTileLayer) map.getLayers().get("ground");
        tileWidth = groundLayer.getTileWidth() * renderer.getUnitScale();
        tileHeight = groundLayer.getTileHeight() * renderer.getUnitScale();
        
        objectLayer = map.getLayers().get("objects");
        player = new PlayerFigure(getStartingPosition());
        spriteBatch = new SpriteBatch();
        
        
        gridWidth = groundLayer.getWidth() + 1;
        gridHeight = groundLayer.getHeight() + 1;
    }

    public void render(OrthographicCamera camera, float delta)
    {
        renderer.setView(camera);
        renderer.render();
        
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        
        player.render(spriteBatch, delta);
        
        spriteBatch.end();
    }

    @Override
    public void dispose()
    {
        map.dispose();
        renderer.dispose();
        spriteBatch.dispose();
        player.dispose();
    }

    @Contract(" -> new")
    private @NotNull Vector2 getStartingPosition()
    {
        Vector2 position = new Vector2(((PointMapObject) objectLayer.getObjects().get("start")).getPoint());
        position.scl(renderer.getUnitScale());
        return pixelToClosestWorldPosition(position);
    }
    
    @Contract("_ -> new")
    private @NotNull Vector2 pixelToClosestWorldPosition(@NotNull Vector2 pixelPosition)
    {
        float x = Math.round(pixelPosition.x / tileWidth) * tileWidth;
        float y = Math.round(pixelPosition.y / tileHeight) * tileHeight;

        return new Vector2(x, y);
    }
    
    public void mouseClicked(Vector2 mouseWorldPosition)
    {
        Vector2 playerWorldPosition = pixelToClosestWorldPosition(player.getPosition());
        int startX = (int) (playerWorldPosition.x / tileWidth);
        int startY = (int) (playerWorldPosition.y / tileHeight);
        Vector2 destinationWorldPosition = pixelToClosestWorldPosition(mouseWorldPosition);
        int destX = (int) (destinationWorldPosition.x / tileWidth);
        int destY = (int) (destinationWorldPosition.y / tileHeight);
        Array<Integer> path = findPath(startX, startY, destX, destY);
        if (path.size >= 2)
        {
            player.targetPosition(new Vector2(coordsToX(path.get(1)) * tileWidth, coordsToY(path.get(1)) * tileHeight));
        }
    }
    
    public Vector2 getPlayerPosition()
    {
        return player.getPosition();
    }
    
    public boolean areCoordsFree(int x, int y)
    {
        return x > 0 && x < gridWidth && y > 0 && y < gridHeight;
    }
    
    private int calculateCoords(int x, int y) {return x * gridHeight + y;}
    private int coordsToX(int coords) {return  coords / gridHeight; }
    private int coordsToY(int coords) {return coords % gridHeight;}
    private float heuristic(int x, int y, int endX, int endY)
    {
        int dx = Math.abs(endX - x);
        int dy = Math.abs(endY - y);
        int min = Math.min(dx, dy);
        int max = Math.max(dx, dy);
        return max + (1.41421356f - 1f) * min;
    }
    
    public Array<Integer> findPath(int startX, int startY, int endX, int endY)
    {
        if (!areCoordsFree(endX, endY)) return new Array<>();
        
        float[][] score = new float[gridWidth][gridHeight];
        int[][] whereToGo = new int[gridWidth][gridHeight];
        
        for (int x = 0; x < gridWidth; x++)
        {
            Arrays.fill(score[x], Float.POSITIVE_INFINITY);
            Arrays.fill(whereToGo[x], -1);
        }
        score[endX][endY] = 0f;
        
        PriorityQueue<Map.Entry<Float, Integer>> queue = new PriorityQueue<>(Comparator.comparingDouble(Map.Entry::getKey));
        queue.add(new AbstractMap.SimpleEntry<>(heuristic(endX, endY, startX, startY), calculateCoords(endX, endY)));
        
        boolean foundPath = false;
        int x, y, nx, ny;
        while (!queue.isEmpty())
        {
            Map.Entry<Float, Integer> entry = queue.poll();
            int current = entry.getValue();
            x = coordsToX(current);
            y = coordsToY(current);
            if (entry.getKey() > score[x][y] + heuristic(x, y, startX, startY))
                continue;
            
            if (x == startX && y == startY)
            {
                foundPath = true;
                break;
            }
            
            for (int dx = -1; dx <= 1; dx++)
            {
                for (int dy = -1; dy <= 1; dy++)
                {
                    if (dx == 0 && dy == 0) continue;
                    
                    nx = x + dx; ny = y + dy;
                    if (!areCoordsFree(nx, ny)) continue;
                    
                    float tentativeScore = score[x][y] + PRZEKATNA[(dx * dx) + (dy * dy)];
                    if (tentativeScore < score[nx][ny])
                    {
                        whereToGo[nx][ny] = current;
                        score[nx][ny] = tentativeScore;
                        
                        float priority = tentativeScore + heuristic(nx, ny, startX, startY);
                        queue.add(new AbstractMap.SimpleEntry<>(priority, calculateCoords(nx, ny)
                        ));
                    }
                }
            }
        }
        
        if (!foundPath) return new Array<>();
        
        Array<Integer> path = new Array<>();
        int current = calculateCoords(startX, startY);
        path.add(current);
        while (current != calculateCoords(endX, endY))
        {
            current = whereToGo[coordsToX(current)][coordsToY(current)];
            if (current == -1) return new Array<>();
            path.add(current);
        }
        return path;
    }
}
