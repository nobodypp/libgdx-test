package io.github.nobodypp;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.objects.PointMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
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
    private final Figure player;
    private final SpriteBatch spriteBatch;
    static final float[] PRZEKATNA = {0, 1, 1.4142135623730951f};
    
    private final int gridWidth;
    private final int gridHeight;
    private final boolean[][] blockedTiles;
    
    public Level()
    {
        map = new TmxMapLoader().load("tiled-map.tmx");
        renderer = new OrthogonalTiledMapRenderer(map);
        groundLayer = (TiledMapTileLayer) map.getLayers().get("ground");
        
        objectLayer = map.getLayers().get("objects");
        player = new Figure(getStartingPosition());
        spriteBatch = new SpriteBatch();
        
        gridWidth = groundLayer.getWidth() + 1;
        gridHeight = groundLayer.getHeight() + 1;
        
        blockedTiles = new boolean[groundLayer.getWidth()][groundLayer.getHeight()];
        prepareBlockedTiles();
    }
    
    private void prepareBlockedTiles()
    {
        for (RectangleMapObject rectangleMapObject : objectLayer.getObjects().getByType(RectangleMapObject.class))
        {
            if (!"Blocker".equals(rectangleMapObject.getProperties().get("type"))) continue;
            
            Rectangle rectangle = rectangleMapObject.getRectangle();
            
            int x1 = Math.max((int) Math.floor(rectangle.x / groundLayer.getTileWidth()), 0);
            int y1 = Math.max((int) Math.floor(rectangle.y / groundLayer.getTileHeight()), 0);
            int x2 = Math.min((int) Math.ceil((rectangle.x + rectangle.width) / groundLayer.getTileWidth()), groundLayer.getWidth());
            int y2 = Math.min((int) Math.ceil((rectangle.y + rectangle.height) / groundLayer.getTileHeight()), groundLayer.getHeight());
            
            for (int x = x1; x < x2; x++)
            {
                for (int y = y1; y < y2; y++)
                {
                    blockedTiles[x][y] = true;
                }
            }
        }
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
        for (PointMapObject point : objectLayer.getObjects().getByType(PointMapObject.class))
        {
            if ("Start".equals(point.getProperties().get("type"))) return pixelToClosestWorldPosition(point.getPoint());
        }
        return new Vector2();
    }
    
    @Contract("_ -> new")
    private @NotNull Vector2 pixelToClosestWorldPosition(@NotNull Vector2 pixelPosition)
    {
        float x = Math.round(pixelPosition.x / groundLayer.getTileWidth()) * groundLayer.getTileWidth();
        float y = Math.round(pixelPosition.y / groundLayer.getTileHeight()) * groundLayer.getTileHeight();

        return new Vector2(x, y);
    }
    
    public void mouseClicked(Vector2 mouseWorldPosition)
    {
        Vector2 playerWorldPosition = pixelToClosestWorldPosition(player.getPosition());
        int startX = (int) (playerWorldPosition.x / groundLayer.getTileWidth());
        int startY = (int) (playerWorldPosition.y / groundLayer.getTileHeight());
        Vector2 destinationWorldPosition = pixelToClosestWorldPosition(mouseWorldPosition);
        int destX = (int) (destinationWorldPosition.x / groundLayer.getTileWidth());
        int destY = (int) (destinationWorldPosition.y / groundLayer.getTileHeight());
        Array<Integer> path = findPath(startX, startY, destX, destY);
        if (path.size >= 2)
        {
            player.targetPosition(new Vector2(coordsToX(path.get(1)) * groundLayer.getTileWidth(), coordsToY(path.get(1)) * groundLayer.getTileHeight()));
        }
    }
    
    public Vector2 getPlayerPosition()
    {
        return player.getPosition();
    }
    
    private boolean areCoordsBlocked(int x, int y)
    {
        if (x <= 0 || x >= gridWidth - 1 || y <= 0 || y >= gridHeight - 1) return true;
        return blockedTiles[x][y] || blockedTiles[x - 1][y] || blockedTiles[x][y - 1] || blockedTiles[x - 1][y - 1];
    }
    private boolean isWayBlocked(int x, int y, int dx, int dy)
    {
        return areCoordsBlocked(x + dx, y) || areCoordsBlocked(x, y + dy) || areCoordsBlocked(x + dx, y + dy);
    }
    
    private int calculateCoords(int x, int y)
    {
        return x * gridHeight + y;
    }
    private int coordsToX(int coords)
    {
        return  coords / gridHeight;
    }
    private int coordsToY(int coords)
    {
        return coords % gridHeight;
    }
    private float heuristic(int x, int y, int endX, int endY)
    {
        int dx = Math.abs(endX - x);
        int dy = Math.abs(endY - y);
        int min = Math.min(dx, dy);
        int max = Math.max(dx, dy);
        return max + (1.41421356f - 1f) * min;
    }
    
    private @NotNull Array<Integer> findPath(int startX, int startY, int endX, int endY)
    {
        if (areCoordsBlocked(endX, endY)) return new Array<>();
        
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
            if (entry.getKey() > score[x][y] + heuristic(x, y, startX, startY)) continue;
            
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
                    if (isWayBlocked(x, y, dx, dy)) continue;
                    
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
