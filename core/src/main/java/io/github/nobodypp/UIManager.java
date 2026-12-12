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

//        rootTable.setDebug(true, true);
        rootTable.add(leftDivider).expand().fill();
        rootTable.row();
        rootTable.add(bottomBar).height(Value.percentHeight(0.1f, rootTable)).expandX().fillX();

//        leftDivider.setDebug(true);
        leftDivider.add(leftBar).width(Value.percentWidth(0.06f, leftDivider)).expandY().fillY().top()
                .padLeft(Value.percentWidth(0.01f, leftDivider)).padTop(Value.percentHeight(0.02f, leftDivider));
        leftDivider.add(topAndRight).expand().fill();

//        leftBar.setDebug(true);
        Value leftButtonHeight = Value.percentHeight(0.2f, leftDivider);
        Value leftButtonBottomPadding = Value.percentHeight(0.01f, leftDivider);
        leftBar.add(new TextButton("A", skin)).expandX().fill().height(leftButtonHeight).padBottom(leftButtonBottomPadding); leftBar.row();
        leftBar.add(new TextButton("B", skin)).expandX().fill().height(leftButtonHeight).padBottom(leftButtonBottomPadding); leftBar.row();
        leftBar.add(new TextButton("C", skin)).expandX().fill().height(leftButtonHeight).padBottom(leftButtonBottomPadding); leftBar.row();
        leftBar.add(new TextButton("D", skin)).expand().fillX().height(leftButtonHeight).top();

        topAndRight.setDebug(true);
        topAndRight.add(topButtons).height(Value.percentHeight(0.15f, topAndRight)).right().expandX()
                .padRight(Value.percentWidth(0.01f, topAndRight));
        topAndRight.row();
        topAndRight.add(apBar).expand().bottom().right().width(Value.percentWidth(0.02f, topAndRight)).height(Value.percentHeight(0.6f, topAndRight))
                .padRight(Value.percentWidth(0.005f, topAndRight)).padBottom(Value.percentHeight(0.01f, topAndRight));
//
//        topButtons.add(new TextButton("-", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("+", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("> <", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("SAV", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("OPT", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("MENU", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.row();
//        topButtons.add(new TextButton("INV", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("CHA", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("MAG", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("MAP", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("JRN", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//        topButtons.add(new TextButton("TEAM", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
//
//        apBar.setValue(20);
//
////        bottomBar.setDebug(true);
//        bottomBar.add(abilitiesTable).expand().fill().uniform().left().padBottom(Value.percentHeight(0.1f, bottomBar));
//        bottomBar.add(activeWeapons).expandY().fill().width(Value.percentWidth(0.24f, bottomBar));
//        bottomBar.add(combatControls).expand().uniform().right().fill();
//
////        abilitiesTable.setDebug(true);
//        for(int i = 0; i < 16; i++)
//        {
//            abilitiesTable.add(new TextButton("", skin)).expandY().size(Value.percentHeight(0.5f, abilitiesTable)).pad(Value.percentHeight(0.02f, abilitiesTable));
//            if (i == 7) abilitiesTable.row();
//        }
//
//        Value weaponPadding = Value.percentHeight(0.07f, bottomBar);
//
//        activeWeapons.add(new TextButton("WEAPON 1", skin)).expand().fill().pad(weaponPadding);
//        activeWeapons.add(new TextButton("WEAPON 2", skin)).expand().fill().pad(weaponPadding);
//
//        combatControls.add(attackTypes).width(Value.percentWidth(0.6f, combatControls)).expandY().fill().pad(Value.percentHeight(0.1f, combatControls));
//        combatControls.add(turnButtons).width(Value.percentWidth(0.15f, combatControls)).expand().fillY().right().pad(Value.percentHeight(0.1f, combatControls));
//
//        attackTypes.add(new TextButton("1. Weak", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
//        attackTypes.add(new TextButton("2. Normal", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
//        attackTypes.row();
//        attackTypes.add(new TextButton("3. Strong", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
//        attackTypes.add(new TextButton("4. Head", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
//        attackTypes.row();
//        attackTypes.add(new TextButton("5. Torso", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
//        attackTypes.add(new TextButton("6. Legs", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
//
//        turnButtons.add(new TextButton("TURN", skin)).expand().fill().padBottom(Value.percentHeight(0.15f, turnButtons));
//        turnButtons.row();
//        turnButtons.add(new TextButton("END", skin)).expand().fill();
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
