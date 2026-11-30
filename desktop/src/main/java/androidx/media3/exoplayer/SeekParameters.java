package androidx.media3.exoplayer;

/** media3's SeekParameters (how far a seek may move to land on a sync point). */
public final class SeekParameters {
  public static final SeekParameters EXACT = new SeekParameters(0, 0);
  public static final SeekParameters DEFAULT = EXACT;
  public static final SeekParameters CLOSEST_SYNC = new SeekParameters(Long.MAX_VALUE, Long.MAX_VALUE);

  public final long toleranceBeforeUs;
  public final long toleranceAfterUs;

  public SeekParameters(long toleranceBeforeUs, long toleranceAfterUs) {
    this.toleranceBeforeUs = toleranceBeforeUs;
    this.toleranceAfterUs = toleranceAfterUs;
  }
}
