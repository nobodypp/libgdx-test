package io.github.nobodypp;

import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game
{
    private CombatScreen screen;

    @Override
    public void create()
    {
        screen = new CombatScreen();
        setScreen(screen);
    }

    @Override
    public void dispose()
    {
        super.dispose();
        screen.dispose();
    }
}
