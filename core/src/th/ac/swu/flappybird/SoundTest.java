package th.ac.swu.flappybird;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class SoundTest extends Actor {
	Music music;
	Sound jump;
	public SoundTest() {
		music = Gdx.audio.newMusic(Gdx.files.internal("mainMusic.mp3"));
		music.setLooping(true);
		music.play();
		
		jump = Gdx.audio.newSound(Gdx.files.internal("jump.mp3"));
		
		//sound = Gdx.audio.newSound(Gdx.files.internal("bump.wav"));
		
		/*this.addListener(new InputListener() {
			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				processKey(keycode);
				return false;
			}			
		});*/
	}
	
	@Override
	public void act(float delta) {
		super.act(delta);
		
		if(Gdx.input.isKeyJustPressed(Input.Keys.SPACE))
			processKey(Input.Keys.SPACE);
		if(Gdx.input.isButtonJustPressed(Input.Buttons.LEFT))
			processKey(Input.Buttons.LEFT);
	}

	private void processKey(int keycode) {
		if(keycode == Input.Keys.SPACE || keycode == Input.Buttons.LEFT) {
			jump.play();
		}
	}
	
}
