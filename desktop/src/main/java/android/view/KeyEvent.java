package android.view;

import android.os.Parcelable;

/**
 * Desktop port of android.view.KeyEvent: the media keys upstream sends as media-button intents
 * (its home screen widget's). Only the action and key code are carried.
 */
public class KeyEvent implements Parcelable {
  public static final int ACTION_DOWN = 0;
  public static final int ACTION_UP = 1;

  public static final int KEYCODE_UNKNOWN = 0;
  public static final int KEYCODE_HEADSETHOOK = 79;
  public static final int KEYCODE_MEDIA_PLAY_PAUSE = 85;
  public static final int KEYCODE_MEDIA_STOP = 86;
  public static final int KEYCODE_MEDIA_NEXT = 87;
  public static final int KEYCODE_MEDIA_PREVIOUS = 88;
  public static final int KEYCODE_MEDIA_REWIND = 89;
  public static final int KEYCODE_MEDIA_FAST_FORWARD = 90;
  public static final int KEYCODE_MEDIA_PLAY = 126;
  public static final int KEYCODE_MEDIA_PAUSE = 127;

  private final int action;
  private final int keyCode;

  public KeyEvent(int action, int code) {
    this.action = action;
    this.keyCode = code;
  }

  public final int getAction() {
    return action;
  }

  public final int getKeyCode() {
    return keyCode;
  }

  public final int getRepeatCount() {
    return 0;
  }

  @Override
  public String toString() {
    return "KeyEvent { action=" + action + ", keyCode=" + keyCode + " }";
  }
}
