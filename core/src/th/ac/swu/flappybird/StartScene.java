package th.ac.swu.flappybird;

import com.badlogic.gdx.Gdx; 
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import th.ac.swu.gamelib.FontCache;
import th.ac.swu.gamelib.TextureCache;
import th.ac.swu.oop13.sub14button.MyImageButton;

public class StartScene extends Group {
    private SceneListener listener;
    private Image ground1;
    private Image ground2;
    private float sceneSpeed = 300;
    @SuppressWarnings("unused")
    private Stage stage;

    public StartScene(Stage stage, SceneListener listener) {
    	this.stage = stage;
    	this.listener = listener; 
    	
    	// กำหนด Background
        Texture bgTexture = TextureCache.get("Background2.png");
        var bgActor = new Image(bgTexture);
        bgActor.setSize(stage.getWidth(), stage.getHeight()); // ปรับขนาด Background ตามขนาดหน้าจอ
        bgActor.setPosition(0, 100); // กำหนดตำแหน่ง Background ให้เขยิบขึ้นไป 100 หน่วยในแนวแกน Y
        addActor(bgActor);
        addClickListener(bgActor);
        
        // กำหนด Font 
        var font = FontCache.get("Font.ttf", 30);
        float screenWidth = stage.getViewport().getWorldWidth(); // เก็บค่าความยาวหน้าจอ
        float screenHeight = stage.getViewport().getWorldHeight(); // เก็บค่าความสูงหน้าจอ
        
        // เพิ่ม Background พื้น
        Texture groundTexture = TextureCache.get("stage_ground.png");
        ground1 = new Image(groundTexture);
        ground2 = new Image(groundTexture);

        ground1.setSize(stage.getWidth(), groundTexture.getHeight());
        ground2.setSize(stage.getWidth(), groundTexture.getHeight());

        ground1.setPosition(0, 0); // กำหนดความสูงเริ่มที่ 0 หน่วยในแนวแกน Y
        ground2.setPosition(ground1.getWidth(), 0);

        addActor(ground1);
        addActor(ground2);
        
        // Flappy Bird Logo
        Image logoImage = new Image(TextureCache.get("Logo.png"));
        float logoWidth = logoImage.getWidth() * logoImage.getScaleX();
        float logoHeight = logoImage.getHeight() * logoImage.getScaleY();

        // ทำให้ Logo อยู่กึ่งกลางหน้าจอ
        logoImage.setPosition((screenWidth - logoWidth) / 2, (screenHeight - logoHeight) / 2 + logoHeight + 20); // Adjust the "+ 20" value for spacing between button and logo
        addActor(logoImage);
        
        // Start Button
        Image bgImage = new Image(TextureCache.get("StartButton.png")); 
        // กำหนด Scale ภาพให้เหลือ 0.6
        bgImage.setScale(0.6f);
        MyImageButton imageButton = new MyImageButton(bgImage, "", font, Color.BLACK);
        
        float buttonWidth = bgImage.getWidth() * bgImage.getScaleX();
        float buttonHeight = bgImage.getHeight() * bgImage.getScaleY();
        
        imageButton.setPosition((screenWidth - buttonWidth) / 2, ((screenHeight - 400) - buttonHeight) / 2);
        addActor(imageButton);
        addActor(imageButton);
        imageButton.addButtonListener(() -> {
            Gdx.app.log("image button", "clicked");
            if (listener != null) {
                listener.switchToPrepareScene(); // เมื่อกด Button ให้ไปหน้า PrepareScene
            }
        });
    }

    private void addClickListener(Image bgActor) {
        bgActor.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (StartScene.this.listener != null) {
                    StartScene.this.listener.sceneClosed(StartScene.this);
                }
            }
        });
    }

    @Override
    public void act(float delta) {
        super.act(delta);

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
}


