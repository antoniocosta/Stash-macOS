package androidx.media3.exoplayer.trackselection;

import androidx.media3.common.Format;
import androidx.media3.common.TrackGroup;

/** media3's ExoTrackSelection (the tracks chosen from a group). The desktop player decodes the whole stream. */
public interface ExoTrackSelection {
  TrackGroup getTrackGroup();

  int length();

  Format getFormat(int index);

  int getIndexInTrackGroup(int index);
}
