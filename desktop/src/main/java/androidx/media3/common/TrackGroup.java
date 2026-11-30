package androidx.media3.common;

import androidx.annotation.Nullable;
import java.util.Arrays;

/**
 * Desktop port of media3's TrackGroup: formats of the same content. The desktop player builds one
 * per stream from ffprobe's view of it (one audio format).
 */
public final class TrackGroup {
  public final int length;
  public final String id;
  public final @C.TrackType int type;
  private final Format[] formats;

  public TrackGroup(Format... formats) {
    this("", formats);
  }

  public TrackGroup(String id, Format... formats) {
    if (formats.length == 0) throw new IllegalArgumentException("a TrackGroup needs a format");
    this.id = id;
    this.formats = formats.clone();
    this.length = formats.length;
    this.type = trackTypeOf(formats[0].sampleMimeType);
  }

  public Format getFormat(int index) {
    return formats[index];
  }

  public int indexOf(Format format) {
    for (int i = 0; i < formats.length; i++) {
      if (formats[i] == format) return i;
    }
    return C.INDEX_UNSET;
  }

  private static int trackTypeOf(@Nullable String mimeType) {
    if (mimeType == null) return C.TRACK_TYPE_UNKNOWN;
    if (mimeType.startsWith("audio/")) return C.TRACK_TYPE_AUDIO;
    if (mimeType.startsWith("video/")) return C.TRACK_TYPE_VIDEO;
    if (mimeType.startsWith("image/")) return C.TRACK_TYPE_IMAGE;
    if (mimeType.startsWith("text/") || mimeType.startsWith("application/x-subrip")) return C.TRACK_TYPE_TEXT;
    return C.TRACK_TYPE_UNKNOWN;
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (this == obj) return true;
    if (!(obj instanceof TrackGroup)) return false;
    TrackGroup other = (TrackGroup) obj;
    return id.equals(other.id) && Arrays.equals(formats, other.formats);
  }

  @Override
  public int hashCode() {
    return 31 * id.hashCode() + Arrays.hashCode(formats);
  }
}
