package android.media;

/**
 * Desktop shim for android.media.AudioDeviceCallback. Java, as on Android, so Kotlin overrides may
 * declare the device arrays nullable or not (upstream does both).
 */
public abstract class AudioDeviceCallback {
  public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {}

  public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {}
}
