package androidx.media3.exoplayer.source;

import androidx.media3.common.StreamKey;
import androidx.media3.exoplayer.LoadingInfo;
import androidx.media3.exoplayer.SeekParameters;
import androidx.media3.exoplayer.trackselection.ExoTrackSelection;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * media3 1.9's MediaPeriod, its exact interface. On the desktop a period is the stream as the
 * player reads it: a source's createPeriod chain ends in a DesktopMediaPeriod, which the player
 * prepares once the stream has opened and been probed (its track groups are ffprobe's formats),
 * so periods that wrap it (upstream's add-on check) see what media3 would show them. Loading and
 * track selection belong to the desktop player, so those calls are answered but never made.
 */
public interface MediaPeriod {

  interface Callback {
    void onPrepared(MediaPeriod mediaPeriod);

    /** media3's SequenceableLoader.Callback. */
    void onContinueLoadingRequested(MediaPeriod source);
  }

  void prepare(Callback callback, long positionUs);

  void maybeThrowPrepareError() throws IOException;

  TrackGroupArray getTrackGroups();

  default List<StreamKey> getStreamKeys(List<ExoTrackSelection> trackSelections) {
    return Collections.emptyList();
  }

  // media3 annotates the elements @NullableType (Kotlin overrides declare Array<T?>).
  long selectTracks(
      ExoTrackSelection[] selections,
      boolean[] mayRetainStreamFlags,
      SampleStream[] streams,
      boolean[] streamResetFlags,
      long positionUs);

  void discardBuffer(long positionUs, boolean toKeyframe);

  long readDiscontinuity();

  long seekToUs(long positionUs);

  long getAdjustedSeekPositionUs(long positionUs, SeekParameters seekParameters);

  long getBufferedPositionUs();

  long getNextLoadPositionUs();

  boolean continueLoading(LoadingInfo loadingInfo);

  boolean isLoading();

  void reevaluateBuffer(long positionUs);
}
