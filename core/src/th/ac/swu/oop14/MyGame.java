package th.ac.swu.oop14;

import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import th.ac.swu.flappybird.MyStage;
import th.ac.swu.gamelib.GameUtil;
import th.ac.swu.gamelib.MyOneStageGame;

public class MyGame extends MyOneStageGame {
	Stage stage;
	PolygonSpriteBatch batch;
	Viewport viewport;
	
	@Override
	public void create () {
		super.initStep1(GameUtil.color(0, 0, 0));
		
		// กำหนดขนาดหน้าจอ
		viewport = new FitViewport(1920, 1080);
		batch = new PolygonSpriteBatch();
		stage = new MyStage(viewport, batch, getCollisionDetection());
		super.initStep2(stage);
	}
}