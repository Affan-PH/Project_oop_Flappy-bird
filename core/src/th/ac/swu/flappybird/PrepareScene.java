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

//Class PrepareScene เป็นหน้าเตรียมความพร้อมสำหรับ Player ก่อนเล่นจริง
public class PrepareScene extends Group {
    private SceneListener listener;
    private Image ground1;
    private Image ground2;
    private float sceneSpeed = 300; // ความเร็วการเลื่อน Scene ของ Ground
    private Player player;
    @SuppressWarnings("unused")
    private Stage stage;


    public PrepareScene(Stage stage, SceneListener listener) {
        this.stage = stage;
        this.listener = listener;

        // กำหนด Background
        Texture bgTexture = TextureCache.get("Background2.png"); // รับภาพ Background หลัก
        var bgActor = new Image(bgTexture);
        bgActor.setSize(stage.getWidth(), stage.getHeight()); // ปรับขนาด Background ตามขนาดหน้าจอ
        bgActor.setPosition(0, 100); // กำหนดตำแหน่ง Background ให้เขยิบขึ้นไป 100 หน่วยในแนวแกน Y
        addActor(bgActor);
        addClickListener(bgActor);
        
        // กำหนด Font 
        var font = FontCache.get("Font.ttf", 30);
        float screenWidth = stage.getViewport().getWorldWidth(); // เก็บค่าความยาวหน้าจอ
        float screenHeight = stage.getViewport().getWorldHeight(); // เก็บค่าความสูงหน้าจอ
        
        // สร้าง Player ใหม่ที่เป็นตัวละครในการเล่น
        player = new Player(TextureCache.get("Player2.png")); // ส่งรูป Player เข้าไป
        player.setGravityEnabled(false); // ปิดใช้งานแรงโน้มถ่วงเพื่อให้ตัวละคร Player อยู่เฉย ๆ
        player.setButtonEnabled(false); // ปิดการใช้งานปุ่มกดต่าง ๆ ในหน้า PrepareScene
        addActor(player);
        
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
        
        Image readyImage = new Image(TextureCache.get("get_ready.png"));
        float readyWidth = readyImage.getWidth() * readyImage.getScaleX();
        float readyHeight = readyImage.getHeight() * readyImage.getScaleY();

        readyImage.setPosition((screenWidth - readyWidth) / 2, (screenHeight - readyHeight) / 2 + readyHeight + 20);
        addActor(readyImage);
        
        // ทำให้ให้ปุ่มกดอยู่กึ่งกลางหน้าจอ
        Image bgImage = new Image(TextureCache.get("tap.png"));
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
                listener.switchToMainScene(); // เมื่อกด Button ให้ไปหน้า MainScene
            }
        });
    }

    private void addClickListener(Image bgActor) {
        bgActor.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (PrepareScene.this.listener != null) {
                    PrepareScene.this.listener.sceneClosed(PrepareScene.this);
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




