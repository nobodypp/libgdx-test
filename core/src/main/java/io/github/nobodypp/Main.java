package io.github.nobodypp;

import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game
{
    private LocationScreen screen;

    @Override
    public void create() {
        screen = new LocationScreen();
        setScreen(screen);
    }

    @Override
    public void dispose()
    {
        super.dispose();
        screen.dispose();
    }
}
