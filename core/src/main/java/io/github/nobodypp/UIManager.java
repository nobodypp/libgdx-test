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
        
        leftDivider.add(leftBar).width(Value.percentWidth(0.06f, leftDivider)).expandY().top()
                .padLeft(Value.percentWidth(0.01f, leftDivider)).padTop(Value.percentHeight(0.02f, leftDivider));
        leftDivider.add(topAndRight).expand().fill();
        
        leftBar.add(new TextButton("A", skin)).expandX().fillX().height(150).padBottom(Value.percentHeight(0.02f, leftBar)); leftBar.row();
        leftBar.add(new TextButton("B", skin)).expandX().fillX().height(150).padBottom(Value.percentHeight(0.02f, leftBar)); leftBar.row();
        leftBar.add(new TextButton("C", skin)).expandX().fillX().height(150).padBottom(Value.percentHeight(0.02f, leftBar)); leftBar.row();
        leftBar.add(new TextButton("D", skin)).expandX().fillX().height(150);
        
        topAndRight.add(topButtons).width(Value.percentHeight(4.5f, topButtons)).height(Value.percentHeight(0.15f, topAndRight)).right().expandX()
                .padRight(Value.percentWidth(0.01f, topAndRight));
        topAndRight.row();
        topAndRight.add(apBar).expand().bottom().right().width(Value.percentWidth(0.02f, topAndRight)).height(Value.percentHeight(0.6f, topAndRight))
                .padRight(Value.percentWidth(0.005f, topAndRight)).padBottom(Value.percentHeight(0.01f, topAndRight));
        
        topButtons.add(new TextButton("-", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("+", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("> <", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("SAV", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("OPT", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("MENU", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.row();
        topButtons.add(new TextButton("INV", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("CHA", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("MAG", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("MAP", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("JRN", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        topButtons.add(new TextButton("TEAM", skin)).expand().fill().pad(Value.percentHeight(0.07f, topButtons));
        
        apBar.setValue(20);
        
        bottomBar.add(abilitiesTable).expandX().uniform().left().padLeft(20);
        bottomBar.add(activeWeapons).fill();
        bottomBar.add(combatControls).expandX().uniform().right().fill();
        
        for(int i = 0; i < 8; i++) abilitiesTable.add(new TextButton("", skin)).pad(5).height(50).width(50);
        abilitiesTable.row();
        for(int i = 0; i < 8; i++) abilitiesTable.add(new TextButton("", skin)).pad(5).height(50).width(50);
        
        activeWeapons.add(new TextButton("WEAPON 1", skin)).width(200).height(100).pad(10);
        activeWeapons.add(new TextButton("WEAPON 2", skin)).width(200).height(100).pad(10);
        
        combatControls.add(attackTypes).width(Value.percentWidth(0.6f, combatControls)).expandY().fill().pad(Value.percentHeight(0.1f, combatControls));
        combatControls.add(turnButtons).width(Value.percentWidth(0.15f, combatControls)).expand().fillY().right().pad(Value.percentHeight(0.1f, combatControls));
        
        attackTypes.add(new TextButton("1. Weak", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
        attackTypes.add(new TextButton("2. Normal", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
        attackTypes.row();
        attackTypes.add(new TextButton("3. Strong", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
        attackTypes.add(new TextButton("4. Head", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
        attackTypes.row();
        attackTypes.add(new TextButton("5. Torso", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
        attackTypes.add(new TextButton("6. Legs", skin)).expand().fill().pad(Value.percentHeight(0.05f, attackTypes));
        
        turnButtons.add(new TextButton("TURN", skin)).expand().fill().padBottom(Value.percentHeight(0.15f, turnButtons));
        turnButtons.row();
        turnButtons.add(new TextButton("END", skin)).expand().fill();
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
