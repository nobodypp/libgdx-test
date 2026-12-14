package io.github.nobodypp;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class UIManager implements Disposable
{
    private final Stage stage;

    public UIManager()
    {
        Skin skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        stage = new Stage(new ScreenViewport());
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        stage.addActor(rootTable);
        
        Table leftDivider = new Table();
        Table bottomBar = new Table();
        Table leftBar = new Table();
        Table topButtons = new Table();
        Table topAndRight = new Table();
        Table abilitiesTable = new Table();
        Table activeWeapons = new Table();
        Table combatControls = new Table();
        Table attackTypes = new Table();
        Table turnButtons = new Table();
        ProgressBar apBar = new ProgressBar(0, 100, 1, true, skin);
        
        rootTable.add(leftDivider).expand().fill();
        rootTable.row();
        rootTable.add(bottomBar).height(Value.percentHeight(0.1f, rootTable)).expandX().fillX();
        
        leftDivider.add(leftBar).width(Value.percentWidth(0.06f, leftDivider)).expandY().fillY().top()
                .padLeft(Value.percentWidth(0.01f, leftDivider)).padTop(Value.percentHeight(0.02f, leftDivider));
        leftDivider.add(topAndRight).expand().fill();

        leftBar.defaults().expandX().height(Value.percentHeight(0.2f, leftDivider)).padBottom(Value.percentHeight(0.01f, leftDivider));
        leftBar.add(new TextButton("A", skin)).fill(); leftBar.row();
        leftBar.add(new TextButton("B", skin)).fill(); leftBar.row();
        leftBar.add(new TextButton("C", skin)).fill(); leftBar.row();
        leftBar.add(new TextButton("D", skin)).fillX().top().pad(0f).expandY();

        topAndRight.add(topButtons).height(Value.percentHeight(0.15f, topAndRight)).right().expandX()
                .padRight(Value.percentWidth(0.01f, topAndRight));
        topAndRight.row();
        topAndRight.add(apBar).expand().bottom().right().width(Value.percentWidth(0.02f, topAndRight)).height(Value.percentHeight(0.6f, topAndRight))
                .padRight(Value.percentWidth(0.005f, topAndRight)).padBottom(Value.percentHeight(0.01f, topAndRight));

        topButtons.defaults().expand().fill().uniform().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("-", skin));
        topButtons.add(new TextButton("+", skin));
        topButtons.add(new TextButton("> <", skin));
        topButtons.add(new TextButton("SAV", skin));
        topButtons.add(new TextButton("OPT", skin));
        topButtons.add(new TextButton("MENU", skin));
        topButtons.row();
        topButtons.add(new TextButton("INV", skin));
        topButtons.add(new TextButton("CHA", skin));
        topButtons.add(new TextButton("MAG", skin));
        topButtons.add(new TextButton("MAP", skin));
        topButtons.add(new TextButton("JRN", skin));
        topButtons.add(new TextButton("TEAM", skin));

        apBar.setValue(20);

        bottomBar.add(abilitiesTable).expand().fill().uniform().left().padBottom(Value.percentHeight(0.1f, bottomBar));
        bottomBar.add(activeWeapons).expandY().fill().width(Value.percentWidth(0.24f, bottomBar));
        bottomBar.add(combatControls).expand().uniform().right().fill();

        abilitiesTable.defaults().expandY().size(Value.percentHeight(0.4f, abilitiesTable)).pad(Value.percentHeight(0.02f, abilitiesTable));
        for(int i = 0; i < 16; i++)
        {
            abilitiesTable.add(new TextButton("", skin));
            if (i == 7) abilitiesTable.row();
        }

        activeWeapons.defaults().expand().fill().pad(Value.percentHeight(0.07f, bottomBar));
        activeWeapons.add(new TextButton("WEAPON 1", skin));
        activeWeapons.add(new TextButton("WEAPON 2", skin));

        combatControls.defaults().expandY().fillY().pad(Value.percentHeight(0.05f, bottomBar));
        combatControls.add(attackTypes).width(Value.percentWidth(0.6f, combatControls)).fill();
        combatControls.add(turnButtons).width(Value.percentWidth(0.15f, combatControls)).expandX().right();

        attackTypes.defaults().expand().fill().minHeight(0f).pad(Value.percentHeight(0.05f, bottomBar));
        attackTypes.add(new TextButton("", skin));
        attackTypes.add(new TextButton("", skin));
        attackTypes.row();
        attackTypes.add(new TextButton("", skin));
        attackTypes.add(new TextButton("", skin));
        attackTypes.row();
        attackTypes.add(new TextButton("", skin));
        attackTypes.add(new TextButton("", skin));

        turnButtons.defaults().expand().fill().minHeight(0f);
        turnButtons.add(new TextButton("", skin)).padBottom(Value.percentHeight(0.05f, bottomBar));
        turnButtons.row();
        turnButtons.add(new TextButton("", skin));
    }

    public Stage getStage() {return stage;}

    public void render(float delta)
    {
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {stage.dispose();}
}
