package th.ac.swu.flappybird;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import th.ac.swu.gamelib.TextureCache;
import th.ac.swu.gamelib.collision.CollisionObj;
import th.ac.swu.gamelib.ui.RectangleActor;

@SuppressWarnings("unused")
// Class Obstacle เป็น Class ในการประมวลผลขอบเขต ระยะ และขนาดต่าง ๆ ของ Obstacle และ Image ที่จะไปแสดงผลใน MainScene อีกที
public class Obstacle extends Group {
    private Image topHead;
    private Image topBody;
    private Image bottomHead;
    private Image bottomBody;
    private boolean isPassed;
    
    public Obstacle(float x, float gapY, float gapHeight, float screenHeight) {
        Texture bodyTexture = TextureCache.get("pipe_body.png"); // รับภาพส่วน Body
        Texture headTopTexture = TextureCache.get("pipe_head_1.png"); // รับภาพส่วน TopHead
        Texture headBottomTexture = TextureCache.get("pipe_head_2.png"); // รับภาพส่วน BottomHead

        bottomBody = new Image(bodyTexture); // สร้าง Obstacle ส่วน BottomBody
        bottomHead = new Image(headBottomTexture); // สร้าง Obstacle ส่วน BottomHead

        topBody = new Image(bodyTexture); // สร้าง Obstacle ส่วน TopBody
        topHead = new Image(headTopTexture); // สร้าง Obstacle ส่วน TopHead

        // คำนวณระยะความสูงของ TopBody
        // ความสูงของจอ ลบด้วยผลรวมของ (ช่องว่างของสิ่งกีดขวางตามแนวแกนตั้ง + ความสูงของ TopBody + ความสูงของ TopHead)
        float topBodyHeight = screenHeight - (gapY + gapHeight + headTopTexture.getHeight());
        
        // คำนวณระยะความสูงของ BottomBody
        // ช่องว่างของสิ่งกีดขวางตามแนวแกนตั้ง ลบด้วย ความสูงของ BottomHead
        float bottomBodyHeight = gapY - headBottomTexture.getHeight();

        // กำหนดขนาดของ TopBody และ BottomBody
        topBody.setSize(topBody.getWidth(), topBodyHeight);
        bottomBody.setSize(bottomBody.getWidth(), bottomBodyHeight);

        // คำนวน bodyX โดยมาจาก ค่า x ที่รับมา + (ความยาว TopHead - ความยาวของ Body) / 2
        float bodyX = x + (headTopTexture.getWidth() - bodyTexture.getWidth()) / 2;

        // กำหนดตำแหน่งของ TopHead, TopBody, BottomHead และ BottomBody
        topHead.setPosition(x, screenHeight - topHead.getHeight() - topBodyHeight);
        topBody.setPosition(bodyX, screenHeight - topBody.getHeight());

        bottomHead.setPosition(x, bottomBodyHeight + 100);
        bottomBody.setPosition(bodyX, 100);

        addActor(topHead);
        addActor(topBody);
        addActor(bottomBody);
        addActor(bottomHead);

        makeCollisionObjects();
    }
    
    public boolean isPassed() {
        return isPassed;
    }

    public void setPassed(boolean isPassed) {
        this.isPassed = isPassed;
    }

    // Method ในการ Add TopHead, TopBody, BottomHead และ BottomBody เข้าเป็นส่วนหนึ่งของ Class CollisionObj
    private void makeCollisionObjects() {
    	topHead.setUserObject(new CollisionObj(topHead, 0));
    	topBody.setUserObject(new CollisionObj(topBody, 0));
    	bottomHead.setUserObject(new CollisionObj(bottomHead, 0));
        bottomBody.setUserObject(new CollisionObj(bottomBody, 0));
    }
    
    // Method ในการให้ Class ภายนอก เคลื่อนย้าย Position ของ TopHead, TopBody, BottomHead และ BottomBody
    public void moveBy(float x, float y) {
        topHead.moveBy(x, y);
        topBody.moveBy(x, y);
        bottomHead.moveBy(x, y);
        bottomBody.moveBy(x, y);
    }
    
    // Method ในการให้ Class ภายนอกเข้าถึงตำแหน่ง X ของ TopHead, TopBody, BottomHead และ BottomBody
    public float getTopHeadX() {
        return topHead.getX();
    }

    public float getTopBodyX() {
        return topBody.getX();
    }

    public float getBottomHeadX() {
        return bottomHead.getX();
    }

    public float getBottomBodyX() {
        return bottomBody.getX();
    }
    
    // Method ในการให้ Class ภายนอกเข้าถึงความยาว ของ TopHead, TopBody, BottomHead และ BottomBody
    public float getWidthTopHead() {
    	return topHead.getWidth();
    }
    
    public float getWidthTopBody() {
    	return topBody.getWidth();
    }
    
    public float getWidthBottomHead() {
    	return bottomHead.getWidth();
    }
    
    public float getWidthBottomBody() {
    	return bottomBody.getWidth();
    }
}


