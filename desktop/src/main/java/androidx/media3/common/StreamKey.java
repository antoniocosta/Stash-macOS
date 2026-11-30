package androidx.media3.common;

/** media3's StreamKey (which stream of a period an offline copy keeps); the desktop keeps none. */
public final class StreamKey {
  public final int periodIndex;
  public final int groupIndex;
  public final int streamIndex;

  public StreamKey(int periodIndex, int groupIndex, int streamIndex) {
    this.periodIndex = periodIndex;
    this.groupIndex = groupIndex;
    this.streamIndex = streamIndex;
  }

  public StreamKey(int groupIndex, int streamIndex) {
    this(0, groupIndex, streamIndex);
  }
}
