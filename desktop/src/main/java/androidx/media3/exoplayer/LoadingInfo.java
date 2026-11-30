package androidx.media3.exoplayer;

/** media3's LoadingInfo: the player's position when it asks a period to load more. */
public final class LoadingInfo {
  public final long playbackPositionUs;
  public final float playbackSpeed;
  public final long lastRebufferRealtimeMs;

  public LoadingInfo(long playbackPositionUs, float playbackSpeed, long lastRebufferRealtimeMs) {
    this.playbackPositionUs = playbackPositionUs;
    this.playbackSpeed = playbackSpeed;
    this.lastRebufferRealtimeMs = lastRebufferRealtimeMs;
  }
}
