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
import com.badlogic.gdx.utils.ObjectSet;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import javax.xml.stream.events.NotationDeclaration;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class Level implements Disposable
{
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final TiledMapTileLayer groundLayer;
    private final MapLayer objectLayer;
    private final PlayerFigure player;
    private final SpriteBatch spriteBatch;
    
    public static class Node
    {
        public final int x;
        public final int y;
        
        public Node(int x, int y)
        {
            this.x = x;
            this.y = y;
        }
        
        @Override
        public boolean equals(Object obj)
        {
            if (this == obj) return true;
            if (!(obj instanceof Node other)) return false;
            
            return x == other.x && y == other.y;
        }
        
        @Override
        public int hashCode()
        {
            return 31 * x + y;
        }
    }
    
    private static class QueueEntry
    {
        final Node node;
        final float fScore;
        
        QueueEntry(Node node, float fScore)
        {
            this.node = node;
            this.fScore = fScore;
        }
    }

    public Level()
    {
        map = new TmxMapLoader().load("tiled-map.tmx");
        renderer = new OrthogonalTiledMapRenderer(map, .5f);
        groundLayer = (TiledMapTileLayer) map.getLayers().get("ground");
        objectLayer = map.getLayers().get("objects");
        player = new PlayerFigure(getStartingPosition());
        spriteBatch = new SpriteBatch();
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
        return pixelToClosestWorldPosition(((PointMapObject) objectLayer.getObjects().get("start")).getPoint().scl(renderer.getUnitScale()));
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
        Vector2 playerWorldPosition = pixelToClosestWorldPosition(player.getPosition());
        playerWorldPosition.x /= groundLayer.getTileWidth() * renderer.getUnitScale();
        playerWorldPosition.y /= groundLayer.getTileHeight() * renderer.getUnitScale();
        Vector2 destinationWorldPosition = pixelToClosestWorldPosition(mouseWorldPosition);
        destinationWorldPosition.x /= groundLayer.getTileWidth() * renderer.getUnitScale();
        destinationWorldPosition.y /= groundLayer.getTileHeight() * renderer.getUnitScale();
        Array<Node> path = findPath(new Node((int) playerWorldPosition.x, (int) playerWorldPosition.y), new Node((int) destinationWorldPosition.x, (int) destinationWorldPosition.y));
        if (path.size >= 2)
        {
            player.targetPosition(new Vector2(path.get(1).x * groundLayer.getTileWidth() * renderer.getUnitScale(), path.get(1).y * groundLayer.getTileHeight() * renderer.getUnitScale()));
        }
        
//        player.targetPosition(pixelToClosestWorldPosition(mouseWorldPosition));
    }
    
    public Vector2 getPlayerPosition()
    {
        return player.getPosition();
    }
    
    public boolean isNodeFree(@NotNull Node node)
    {
        return node.x > 0 && node.x <= groundLayer.getWidth() && node.y > 0 && node.y <= groundLayer.getHeight();
    }
    
    private float heuristic(@NotNull Node a, @NotNull Node b)
    {
        int dx = Math.abs(a.x - b.x);
        int dy = Math.abs(a.y - b.y);
        return Math.max(dx, dy) + (1.41421356f - 1f) * Math.min(dx, dy);
    }
    
    private @NotNull Array<Node> reconstructPath(Map<Node, Node> cameFrom, Node current)
    {
        Array<Node> path = new Array<>();
        
        while (current != null)
        {
            path.add(current);
            current = cameFrom.get(current);
        }
        
        path.reverse();
        return path;
    }
    
    public Array<Node> findPath(Node start, Node end)
    {
        Map<Node, Float> gScore = new HashMap<>();
        Map<Node, Node> cameFrom = new HashMap<>();
        ObjectSet<Node> closedSet = new ObjectSet<>();
        PriorityQueue<QueueEntry> openSet = new PriorityQueue<>(Comparator.comparingDouble(entry -> entry.fScore));
        
        gScore.put(start, 0f);
        openSet.add(new QueueEntry(start, heuristic(start, end)));
        
        while (!openSet.isEmpty())
        {
            QueueEntry entry = openSet.poll();
            Node current = entry.node;
            
            if (current.equals(end)) return reconstructPath(cameFrom, current);
            
            if (entry.fScore > gScore.get(current) + heuristic(current, end)) continue;
            if (!closedSet.add(current)) continue;
            
            for (int dx = -1; dx <= 1; dx++)
            {
                for (int dy = -1; dy <= 1; dy++)
                {
                    if (dx == 0 && dy == 0) continue;
                    
                    Node neighbor = new Node(current.x + dx, current.y + dy);
                    
                    if (!isNodeFree(neighbor) || closedSet.contains(neighbor)) continue;
                    
                    float tentativeGScore = gScore.get(current) +
                            dx != 0 && dy != 0 ? 1.41421356f : 1f;
                    
                    if (tentativeGScore < gScore.getOrDefault(neighbor, Float.POSITIVE_INFINITY))
                    {
                        cameFrom.put(neighbor, current);
                        gScore.put(neighbor, tentativeGScore);
                        openSet.add(new QueueEntry(neighbor, tentativeGScore + heuristic(neighbor, end) ));
                    }
                }
            }
        }
        
        return new Array<>();
    }
}
