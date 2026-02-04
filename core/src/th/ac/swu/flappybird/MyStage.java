package th.ac.swu.flappybird;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.Viewport;

import th.ac.swu.gamelib.EventTester;
import th.ac.swu.gamelib.OnScreenLogger;
import th.ac.swu.gamelib.collision.CollisionDetection;

public class MyStage extends Stage implements SceneListener {
    private MainScene mainScene;
    private StartScene startScene;
    private PrepareScene prepareScene;
    private Group holder;
    @SuppressWarnings("unused")
	private CollisionDetection collisionDetection;
    private Sound isStart;

    public MyStage(Viewport viewport, Batch batch, CollisionDetection collisionDetection) {
        super(viewport, batch);
        this.collisionDetection = collisionDetection;
        startScene = new StartScene(this, this);
        mainScene = new MainScene(this, this, collisionDetection);
        prepareScene = new PrepareScene(this, this);
        holder = new Group();
        addActor(holder);
        
        // เปิดใช้งาน StartScene เป็นอันดับแรก
        useOnlyStartScene();
        
        // ตรวจจับการกดปุ่มต่าง ๆ บนหน้าจอ Log ปิดได้เมื่อต้องการ
        //addActor(new OnScreenLogger());
        //addListener(new EventTester());
        addActor(new SoundTest());
    }

    // Method ในการเรียกใช้ StartScene
    private void useOnlyStartScene() {
    	holder.clear();
        holder.addActor(startScene);
    }
    
    // Method ในการเรียกใช้ PrepareScene
    private void useOnlyPrepareScene() {
    	holder.clear();
    	isStart = Gdx.audio.newSound(Gdx.files.internal("startSound.mp3"));
        isStart.play();
        holder.addActor(prepareScene);
    }
    
    // Method ในการเรียกใช้ MainScene
    private void useOnlyMainScene() {
    	holder.clear();
        holder.addActor(mainScene);
    }
    
    @Override
    public void sceneClosed(Group scene) {
        if (scene == startScene) {
        	useOnlyStartScene();
        } else if (scene == prepareScene) {
        	useOnlyPrepareScene();
        } else if (scene == mainScene) {
        	useOnlyMainScene();
        } 
    }
    
    // Method ในการเปลี่ยนหน้าเป็น StartScene
    @Override
	public void switchToStartScene() {
		useOnlyStartScene();
	}
    
    // Method ในการเปลี่ยนหน้าเป็น PrepareScene
 	@Override
 	public void switchToPrepareScene() {
 		useOnlyPrepareScene();
 	}
    
    // Method ในการเปลี่ยนหน้าเป็น MainScene
    @Override
    public void switchToMainScene() {
        useOnlyMainScene();
    }
}


