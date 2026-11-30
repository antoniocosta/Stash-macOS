package androidx.media3.exoplayer.source;

import java.io.IOException;

/** media3's SampleStream (a selected track's samples). The desktop player never selects tracks. */
public interface SampleStream {
  boolean isReady();

  void maybeThrowError() throws IOException;

  int skipData(long positionUs);
}
