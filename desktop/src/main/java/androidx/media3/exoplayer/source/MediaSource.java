package androidx.media3.exoplayer.source;

import androidx.media3.common.MediaItem;
import androidx.media3.datasource.DataSource;
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider;
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy;

public interface MediaSource {
  MediaItem getMediaItem();

  DataSource createDataSource();

  /** media3's MediaPeriodId (the period uid a composite source hands its child). */
  final class MediaPeriodId {
    public final Object periodUid;

    public MediaPeriodId(Object periodUid) {
      this.periodUid = periodUid;
    }
  }

  default boolean canUpdateMediaItem(MediaItem mediaItem) {
    return false;
  }

  default void updateMediaItem(MediaItem mediaItem) {
    throw new UnsupportedOperationException();
  }

  /**
   * media3's period model. A plain desktop source's period is the stream itself: a
   * DesktopMediaPeriod over this source's data source, which is made now (as media3's
   * ProgressiveMediaPeriod makes its own) and read by the player.
   */
  default MediaPeriod createPeriod(MediaPeriodId id, androidx.media3.exoplayer.upstream.Allocator allocator, long startPositionUs) {
    return new DesktopMediaPeriod(this);
  }

  default void releasePeriod(MediaPeriod mediaPeriod) {}

  interface Factory {
    Factory setDrmSessionManagerProvider(DrmSessionManagerProvider drmSessionManagerProvider);

    Factory setLoadErrorHandlingPolicy(LoadErrorHandlingPolicy loadErrorHandlingPolicy);

    int[] getSupportedTypes();

    MediaSource createMediaSource(MediaItem mediaItem);
  }
}
