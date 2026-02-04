package th.ac.swu.flappybird;

import com.badlogic.gdx.scenes.scene2d.Group;

public interface SceneListener {
    void sceneClosed(Group scene);
    void switchToStartScene();
    void switchToMainScene();
    void switchToPrepareScene();
}
