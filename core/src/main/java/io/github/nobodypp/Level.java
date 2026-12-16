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

import java.util.PriorityQueue;

public class Level implements Disposable
{
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final TiledMapTileLayer groundLayer;
    private final MapLayer objectLayer;
    private final PlayerFigure player;
    private final SpriteBatch spriteBatch;
    
    public class Node implements Comparable<Node>
    {
        public final int x;
        public final int y;
        public float cost;
        private static final int maxSize = 1000;
        private static final float sqrt2 = 1.41421356f;
        
        public Node(int x, int y)
        {
            this.x = x;
            this.y = y;
            cost = 0;
        }
        
        public Node(int x, int y, float cost)
        {
            this.x = x;
            this.y = y;
            this.cost = cost;
        }
        
        public Node translated(int deltaX, int deltaY)
        {
            assert -1 <= deltaX && deltaX <= 1 && -1 <= deltaY && deltaY <= 1;
            Node node = new Node(x - deltaX, y - deltaY, cost);
            if (deltaX != 0 && deltaY != 0) node.cost += sqrt2;
            else if (deltaX != 0 || deltaY != 0) node.cost += 1;
            return node;
        }
        
        @Override
        public int compareTo(@NotNull Node o) { return Float.compare(cost, o.cost); }
        
//        @Override
//        public boolean equals(Object obj)
//        {
//            if (this == obj) return true;
//
//            if (!(obj instanceof Node other)) return false;
//
//            return x == other.x && y == other.y;
//        }
        
        @Override
        public int hashCode()
        {
            return maxSize * x + y;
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
        player.targetPosition(pixelToClosestWorldPosition(mouseWorldPosition));
    }
    
    public Vector2 getPlayerPosition()
    {
        return player.getPosition();
    }
    
    public boolean isNodeFree(@NotNull Node node)
    {
        return node.x > 0 && node.x <= groundLayer.getWidth() && node.y > 0 && node.y <= groundLayer.getHeight();
    }
    
    public Array<Node> findPath(Node start, Node end)
    {
        Array<Node> path = new Array<>();
        PriorityQueue<Node> queue = new PriorityQueue<>();
        ObjectSet<Node> visited = new ObjectSet<>();
        start.cost = 0;
        queue.add(start);
        
        Node node;
        while (!queue.isEmpty())
        {
            node = queue.poll();
            visited.add(node);
            if (isNodeFree(node))
            {
            
            }
        }
        
        return path;
    }
}
