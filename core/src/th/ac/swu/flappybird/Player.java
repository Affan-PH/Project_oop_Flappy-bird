package th.ac.swu.flappybird;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;

import th.ac.swu.gamelib.Actors;
import th.ac.swu.gamelib.animation.MyAnimation;
import th.ac.swu.gamelib.collision.CollideData;
import th.ac.swu.gamelib.collision.CollisionObj;

//Class Player เป็นคลาสสำหรับการจัดการข้อมูลตัวละครของผู้เล่นทั้งหมด รวมถึงการตรวจสอบการชนของ Player กับ Object อื่นๆ
public class Player extends Image {
	private Vector2 velocity; //กำหนดตัวแปรระดับความเร็วในแนวดิ่งของ Player
    private final float gravity = -2000; // กำหนดแรงโน้มถ่วง
    private final float jumpStrength = 700; // กำหนดความสูงในการกระโดด 1 ครั้ง
    private TextureRegion[][] regions2d; // กำหนด array 2 มิติ
    private TextureRegion[] regions1d; // กำหนด array 1 มิติ
    private boolean rotatedUp = false; // กำหนดค่าเริ่มต้นเป็น false
    private boolean gravityEnabled = true; // กำหนดค่าเริ่มต้นของแรงโน้มถ่วง
    private boolean buttonEnabled = true; // กำหนดค่าเริ่มต้นของการใช้งานปุ่ม
    private boolean isCollideX = false;
    private boolean isCollideY = false;
    private boolean onButton = true;
    
    private MainScene mainScene;
    public Player(Texture texture) {
        super(texture);
        Image actor = new Image(); 
        // Split เป็น array 2 มิติ
        regions2d = TextureRegion.split(texture, 180, 140); // Split ภาพออกจากกันเพื่อแยกอนิเมชั่น

        // ทำให้เป็น array 1 มิติ
        regions1d = new TextureRegion[regions2d.length * regions2d[0].length];
        int index = 0;
        for (TextureRegion[] regions : regions2d) {
            for (TextureRegion region : regions) {
                regions1d[index++] = region;
            }
        }

        this.setSize(130, 110); // กำหนดขนาดการแสดงผลของ Player
        actor.setSize(130, 110);
        this.setPosition(600, 500); // กำหนดตำแหน่งเริ่มต้นของ Player
        actor.setPosition(600, 500);
        velocity = new Vector2(0, 0); 
        
        // เริ่มอนิเมชั่น
        addAction(new MyAnimation(this, regions1d, 0.5f));
        addCollisionObj();
    }
    
    public void setMainScene(MainScene mainScene) {
        this.mainScene = mainScene;
    }

    
    // Method ในการตรวจสอบการชน
    public void addCollisionObj() {
    	this.setUserObject(new CollisionObj(this, 0) {
    		@Override
    		public void OnCollide(CollisionObj objB, CollideData collideData) {
    			var direction = this.RelativeDirection(collideData.overlapRect());
    			if(direction.y != 0 && !isCollideY)
				{
    				Actors.changePosition(this.actor, new Vector2(0, -collideData.overlapRect().height * direction.y));
    				velocity.y = 0;
    				 if (mainScene != null) {
                         mainScene.gameOver();
                     }
    				 isCollideY = true;
				}
				if (direction.x != 0 && !isCollideX)
				{
					Actors.changePosition(this.actor, new Vector2(-collideData.overlapRect().width * direction.x, 0));
                    velocity.x = 0;
                    if (mainScene != null) {
                        mainScene.gameOver();
                    }
                    isCollideX = true;
				}
    		}
    	});
    }
    
    @Override
    public void act(float delta) {
    	// ถ้า gravityEnabled เป็น true
    	if (gravityEnabled) {
            // คำนวณความเร็วในแนวดิ่ง
            velocity.y += gravity * delta;
        }
    	
    	// กำหนด Position โดยการ New Vector2 มิติ
    	Vector2 position = new Vector2(getX(), getY()).add(velocity.cpy().scl(delta));

    	// ถ้า buttonEnabled เป็น true
    	if (buttonEnabled) {
    		// ตรวจสอบการกดของ User ว่าเป็น Spacebar หรือ คลิกซ้ายหรือไม่
            if (onButton && (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isButtonJustPressed(Input.Buttons.LEFT))) {
                velocity.y = jumpStrength;
                // หมุนทวนเข็มนาฬิกา 25 องศาเป็นเวลา 0.25 วินาที เมื่อมีการกด Spacebar หรือเมื่อมีการคลิกซ้าย
                if (!rotatedUp) {
                    addAction(Actions.rotateTo(25, 0.25f));
                    rotatedUp = true; // set ค่าเป็น true
                }
                onButton = false;
            }

            // ตรวจสอบการปล่อย Spacebar หรือ ไม่ทำการคลิกซ้าย
            if (!Gdx.input.isKeyPressed(Input.Keys.SPACE) && !Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            	// หมุนตามเข็มนาฬิกา 10 องศาเป็นเวลา 0.5 วินาที หลังจากการปล่อย Spacebar หรือเมื่อไม่ทำการคลิกซ้าย
            	if (rotatedUp) {
                    addAction(Actions.rotateTo(-10, 0.5f));
                    rotatedUp = false; // set ค่ากลับเป็น false
                }
            }
            
            if (!onButton && (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isButtonJustPressed(Input.Buttons.LEFT))) {
            	onButton = true; // กำหนดให้สามารถกระโดดได้อีกหลังจากปล่อยปุ่ม
            }
    	}

    	// คำนวนระยะการกระจัดในแนวแกน Y
    	float displacementY = velocity.y * delta;
    	position.y = getY() + displacementY;
    	
        // ตรวจสอบให้แน่ใจว่าผู้เล่นไม่ได้ออกไปนอกจอทั้งบนและล่าง
        // ถ้าระดับความสูงน้อยกว่า 100
        if (position.y < 100) { 
        	position.y = 100; // ระดับความสูงต่ำสุดในแนวแกน y คือ 100
        	if (velocity.y < 0) { 
                velocity.y = 0; // กำหนดความเร็วในแนวดิ่งกลับเป็น 0
            }
        } else if (position.y + getHeight() > getStage().getHeight()) {
        	// ถ้าระดับความสูงสูงเกินขนาดสูงสุดของหน้าจอ
        	position.y = getStage().getHeight() - getHeight();
            velocity.y = 0; // กำหนดความเร็วในแนวดิ่งกลับเป็น 0
        }

        // Update ระดับความสูง
        setY(position.y);
        super.act(delta);
    }
    
    public void setGravityEnabled(boolean enabled) {
        this.gravityEnabled = enabled;
    }
    
    public void setButtonEnabled(boolean enabled) {
        this.buttonEnabled = enabled;
    }
}

