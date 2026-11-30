package androidx.media3.exoplayer.source;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.TrackGroup;
import java.util.Arrays;

/** media3's TrackGroupArray: a period's track groups. */
public final class TrackGroupArray {
  public static final TrackGroupArray EMPTY = new TrackGroupArray();

  public final int length;
  private final TrackGroup[] trackGroups;

  public TrackGroupArray(TrackGroup... trackGroups) {
    this.trackGroups = trackGroups.clone();
    this.length = trackGroups.length;
  }

  public TrackGroup get(int index) {
    return trackGroups[index];
  }

  public int indexOf(TrackGroup group) {
    for (int i = 0; i < trackGroups.length; i++) {
      if (trackGroups[i] == group) return i;
    }
    return C.INDEX_UNSET;
  }

  public boolean isEmpty() {
    return length == 0;
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    return this == obj || (obj instanceof TrackGroupArray && Arrays.equals(trackGroups, ((TrackGroupArray) obj).trackGroups));
  }

  @Override
  public int hashCode() {
    return Arrays.hashCode(trackGroups);
  }
}
