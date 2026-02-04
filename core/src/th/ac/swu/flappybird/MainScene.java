package th.ac.swu.flappybird;

import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;

import th.ac.swu.gamelib.FontCache;
import th.ac.swu.gamelib.TextureCache;
import th.ac.swu.gamelib.collision.CollisionDetection;
import th.ac.swu.gamelib.ui.BoundRectTracker;
import th.ac.swu.oop13.sub14button.MyImageButton;

// Class MainScene เป็น Class หลักในการแสดงผล Player และ Obstacle
@SuppressWarnings("unused")
public class MainScene extends Group {
    private SceneListener listener;
    private Player player;
    private Image ground1;
    private Image ground2;
    private CollisionDetection collisionDetection;
    
    private float obstaclePositionX = 1920; // เพิ่มตัวแปรเก็บระยะ X เริ่มต้นก่อนที่จะเจอ Obstacle 
	private static final int MIN_GAP_HEIGHT = 400; // ความสูงของช่องว่างระหว่าง ObstacleTop และ Bottom ขั้นต่ำ
	private static final int MAX_GAP_HEIGHT = 450; // ความสูงของช่องว่างระหว่าง ObstacleTop และ Bottom มากสุด
	private static float OBSTACLE_SPACING = 500; // ระยะห่างแนวแกน X ระหว่าง Obstacle กับ Obstacle
    private Array<Obstacle> obstacles = new Array<>(); // สร้าง Array สำหรับเก็บ Obstacle
    
    private boolean stopScene = false;
    private float sceneSpeed = 300; // ความเร็วการเลื่อน Scene ของ Ground
    private int score = 0;
    private Label label;
    
    private Sound isCollideSound;
    private Sound isPassedSound;
    
    public MainScene(Stage stage, SceneListener listener, CollisionDetection collisionDetection) {
    	this.listener = listener;
        this.setBounds(0, 0, stage.getWidth(), stage.getHeight());
        this.collisionDetection = collisionDetection; // เปิดการใช้งานการตรวจสอบการชนของวัตถุ
        setUpScene(stage);
        
        isCollideSound = Gdx.audio.newSound(Gdx.files.internal("isCollide.mp3"));
        isPassedSound = Gdx.audio.newSound(Gdx.files.internal("isPassed.mp3"));
    }
    
    private void setUpScene(Stage stage) {
    	// กำหนด Background หลัก
        Texture bg = TextureCache.get("Background2.png");
        Image bgImage = new Image(new TextureRegion(bg)); // New Object Image
        bgImage.setSize(stage.getWidth(), stage.getHeight()); // ปรับขนาด Background ตามขนาดหน้าจอ
        bgImage.setPosition(0, 100); // กำหนดตำแหน่ง Background ให้เขยิบขึ้นไป 100 หน่วยในแนวแกน Y
        addActor(bgImage);
        
        // สร้าง Player ใหม่ที่เป็นตัวละครในการเล่น
        player = new Player(TextureCache.get("Player2.png"));
        player.setMainScene(this);
        addActor(player);
        //addActor(new BoundRectTracker(player));
        
        // เพิ่ม Background พื้น
        Texture groundTexture = TextureCache.get("stage_ground.png");
        ground1 = new Image(groundTexture); // ตัวที่ 1
        ground2 = new Image(groundTexture); // ตัวที่ 2

        ground1.setSize(stage.getWidth(), groundTexture.getHeight()); // กำหนดขนาดตัวที่ 1
        ground2.setSize(stage.getWidth(), groundTexture.getHeight()); // กำหนดขนาดตัวที่ 2

        ground1.setPosition(0, 0); // กำหนดความสูงของ Ground ตัวที่ 1 เริ่มที่จุด 0, 0
        ground2.setPosition(ground1.getWidth(), 0); // // กำหนดความสูงของ Ground ตัวที่ 2 เริ่มที่จุด ความยาวต่อจากตัวที่ 1, 0

        addActor(ground1);
        addActor(ground2);
    }

    private void gameOverScene(Stage stage, SceneListener listener) {
    	var font = FontCache.get("Font.ttf", 30);
        float screenWidth = stage.getViewport().getWorldWidth(); // เก็บค่าความยาวหน้าจอ
        float screenHeight = stage.getViewport().getWorldHeight(); // เก็บค่าความสูงหน้าจอ

        if(stopScene) {
        	Image gameOverImage = new Image(TextureCache.get("game_over.png"));
            float gameOverWidth = gameOverImage.getWidth() * gameOverImage.getScaleX();
            float gameOverHeight = gameOverImage.getHeight() * gameOverImage.getScaleY();

            gameOverImage.setPosition((screenWidth - gameOverWidth) / 2, (screenHeight - gameOverHeight) / 2 + gameOverHeight + 20);
            addActor(gameOverImage);
            
        	Image bgImage = new Image(TextureCache.get("ok.png"));
            bgImage.setScale(1.1f);
            MyImageButton imageButton = new MyImageButton(bgImage, "", font, Color.BLACK);
            
            float buttonWidth = bgImage.getWidth() * bgImage.getScaleX();
            float buttonHeight = bgImage.getHeight() * bgImage.getScaleY();
            
            // ปรับความสูงของปุ่มให้สูงขึ้นจากพื้น 200 หน่วยในแนวแกน Y 
            imageButton.setPosition((screenWidth - buttonWidth) / 2, ((screenHeight - 200) - buttonHeight) / 2);
            addActor(imageButton);
            imageButton.addButtonListener(() -> {
                Gdx.app.log("image button", "clicked");
                if (listener != null) {
                	resetScene();
                    listener.switchToStartScene(); // เมื่อกด Button ให้ไปหน้า MainScene
                }
            });
        }
    }

    // Method ในการสร้างสิ่งกีดขวาง
    private void addObstacle(float PositionX) {
    	//เปิดใช้งานการ Random Java
    	Random random = new Random();
    	// สุ่มความกว้างช่องว่างระหว่าง TopObstacle และ BottomObstacle ให้ Player ผ่าน
    	float OBSTACLE_GAP_HEIGHT = MIN_GAP_HEIGHT + random.nextFloat() * (MAX_GAP_HEIGHT - MIN_GAP_HEIGHT);
    	
    	// กำหนดความสูงสุดที่ ObstacleBody จะยึดไปได้
    	float maxY = getHeight() - OBSTACLE_GAP_HEIGHT - 200;
    	// กำหนดความต่ำสุดที่ ObstacleBody จะหดไปได้
    	float minY = 100 + 100;
    	
    	// สุ่มความสูงของ ObstacleBody
    	float gapY = minY + random.nextFloat() * maxY;
    	
    	// ป้องกันให้ ObstacleBody ไม่สูงน้อยไปกว่า 100 หรือ ความสูงขั้นต่ำของ ObstacleBody
    	// ไม่ว่าช่องว่างระหว่าง TopObstacle และ BottomObstacle จะสูงเท่าไหร่ ยังไงความสูงของตัว Body จะไม่มีทางน้อยไปกว่า 100
    	if (gapY > getHeight() - OBSTACLE_GAP_HEIGHT - 100) {
            gapY = getHeight() - OBSTACLE_GAP_HEIGHT - 100;
        }

    	// New Object Obstacle
    	Obstacle obstacle = new Obstacle(PositionX, gapY, OBSTACLE_GAP_HEIGHT, getHeight());
        addActor(obstacle);
        
        obstacles.add(obstacle); // Add สมาชิกตัวใหม่เก็บไว้ใน Array
        PositionX += OBSTACLE_SPACING; // รับค่า Parameter บวกเพิ่มไประยะ Obstacle_Space
    }
    
    private void showScore() {
    	if (label != null) {
            label.remove();
        }
    	
    	var font = FontCache.get("Font.ttf", 72, Color.BLUE, 2, 2);
		var style = new LabelStyle(font, Color.WHITE);
		label = new Label(String.format("%2d", score), style);//label.setText("test text");
		var table = new Table();
		table.setFillParent(true);
		table.setTouchable(Touchable.disabled);
		table.add(label);
		addActor(table);
    }   
    
    // Method อัพเดทการเปลี่ยนแปลงของ MainScene
    public void act(float delta) {
    	if (!stopScene) { 
    		moveObstacle(delta);
            updateObstacle();
            isPassedObstacle();
            showScore();
            if (player.getY() == 100) {
            	gameOver();
            }
            // อัพเดทตำแหน่งของ Ground Background ให้แสดงผลวนลูป เหมือนกับว่าวัตถุนี้กำลังเคลื่อนที่
            ground1.moveBy(-sceneSpeed * delta, 0);
            ground2.moveBy(-sceneSpeed * delta, 0);

            if (ground1.getX() + ground1.getWidth() <= 0) {
                ground1.setPosition(ground2.getX() + ground2.getWidth(), ground1.getY());
            }
            if (ground2.getX() + ground2.getWidth() <= 0) {
                ground2.setPosition(ground1.getX() + ground1.getWidth(), ground2.getY());
            }
    	}
    	super.act(delta);
    }

    // Method ในการทำให้ Obstacle เคลื่อนที่ไปทางซ้าย
    private void moveObstacle(float delta) {
    	for (Obstacle obstacle : obstacles) {
            float obstacleSpeed = 300; // ความเร็วของ Obstacle เมื่อเคลื่อนที่ไปหา Player
            obstacle.moveBy(-obstacleSpeed * delta, 0); // เคลื่อนที่ Obstacle ไปทางซ้ายในแนวแกน X
        }
    }
    
    // Method ในการจัดการจำนวน Obstacle ไม่ให้มากหรือน้อยจนเกินไป
    private void updateObstacle() {
        if (obstacles.size < 4) { // ถ้า Array Obstacles มีจำนวนสมาชิกน้อยกว่า 4 
            if (obstacles.size < 1) { // ถ้า Array Obstacles มีจำนวนสมาชิกน้อยกว่า 1
               addObstacle(obstaclePositionX); // เรียกใช้ Method สร้าง Obstacle โดยใส่ระยะเริ่มต้นคือ 1920
            } else { // หลังจาก Array มีจำนวนสมาชิกแล้วอย่างน้อย 1 ตัว
                Obstacle lastObstacle = obstacles.peek(); // ดึงค่าสมาชิกตัวล่าสุดใน Array มาเก็บไว้ในตัวแปร โดยที่สมาชิกใน Array ไม่ได้โดน Pop ออกมา
                float lastObstacleX = lastObstacle.getTopHeadX() + OBSTACLE_SPACING; // คำนวณตำแหน่งล่าสุดที่อยู่แล้วบวกไปอีก 500
                addObstacle(lastObstacleX); // สร้าง Obstacle ตามระยะล่าสุด
            }
        }
        
        for (int i = obstacles.size - 1; i >= 0; i--) { // ถ้า Array มีสมาชิกแล้ว
            Obstacle obstacle = obstacles.get(i);
            // ตรวจสอบแค่ตำแหน่ง X ของส่วน TopHead ของ Obstacle เมื่อเข้าจอ
            if (obstacle.getTopHeadX() < - 125) { // ถ้าระยะ ObstacleTopHead พ้นระยะการมองเห็นไป
                obstacles.removeIndex(i);
                obstacle.remove(); // ให้ลบตัวนั้นออกจาก Array
            }
        }
    }
    
    private void isPassedObstacle() {
    	for (int i = 0; i < obstacles.size; i++) {
    		Obstacle obstacle = obstacles.get(i);
    		if (!obstacle.isPassed() && player.getX() >= obstacle.getTopHeadX()) {
    			score += 1;
    			isPassedSound.play();
    			obstacle.setPassed(true);
    		}
    	}
    }
     
    public void gameOver() {
    	isCollideSound.play();
    	stopScene = true;
        player.setButtonEnabled(false);
        // แสดงข้อความ GameOver
        gameOverScene(getStage(), listener);
        label.setText(String.format("Your Score: %2d", score));
    }
   
    private void resetScene() {
    	obstacles.clear();
    	obstaclePositionX = 1920;
    	stopScene = false;
    	clear();
    	score = 0;
    	setUpScene(getStage());
    	gameOverScene(getStage(), listener);
    }
}




