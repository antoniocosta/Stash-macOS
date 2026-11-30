/*
 * Copyright (C) 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Desktop port (Stash macOS): media3 1.9.2 Tracks without Bundle serialization. The desktop
 * player reports the stream it decodes as one selected, supported audio group (see
 * DesktopExoPlayer), as ExoPlayer does once its extractor has read the stream.
 */
package androidx.media3.common;

import androidx.annotation.Nullable;
import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.List;

public final class Tracks {

  public static final class Group {
    public final int length;
    private final TrackGroup mediaTrackGroup;
    private final boolean adaptiveSupported;
    private final @C.FormatSupport int[] trackSupport;
    private final boolean[] trackSelected;

    public Group(
        TrackGroup mediaTrackGroup,
        boolean adaptiveSupported,
        @C.FormatSupport int[] trackSupport,
        boolean[] trackSelected) {
      length = mediaTrackGroup.length;
      if (length != trackSupport.length || length != trackSelected.length) {
        throw new IllegalArgumentException("one support and selection flag per track");
      }
      this.mediaTrackGroup = mediaTrackGroup;
      this.adaptiveSupported = adaptiveSupported && length > 1;
      this.trackSupport = trackSupport.clone();
      this.trackSelected = trackSelected.clone();
    }

    public TrackGroup getMediaTrackGroup() {
      return mediaTrackGroup;
    }

    public Format getTrackFormat(int trackIndex) {
      return mediaTrackGroup.getFormat(trackIndex);
    }

    public @C.FormatSupport int getTrackSupport(int trackIndex) {
      return trackSupport[trackIndex];
    }

    public boolean isTrackSupported(int trackIndex) {
      return isTrackSupported(trackIndex, false);
    }

    public boolean isTrackSupported(int trackIndex, boolean allowExceedsCapabilities) {
      return trackSupport[trackIndex] == C.FORMAT_HANDLED
          || (allowExceedsCapabilities && trackSupport[trackIndex] == C.FORMAT_EXCEEDS_CAPABILITIES);
    }

    public boolean isSelected() {
      for (boolean selected : trackSelected) {
        if (selected) return true;
      }
      return false;
    }

    public boolean isSupported() {
      return isSupported(false);
    }

    public boolean isSupported(boolean allowExceedsCapabilities) {
      for (int i = 0; i < trackSupport.length; i++) {
        if (isTrackSupported(i, allowExceedsCapabilities)) return true;
      }
      return false;
    }

    public boolean isAdaptiveSupported() {
      return adaptiveSupported;
    }

    public boolean isTrackSelected(int trackIndex) {
      return trackSelected[trackIndex];
    }

    public @C.TrackType int getType() {
      return mediaTrackGroup.type;
    }

    @Override
    public boolean equals(@Nullable Object other) {
      if (this == other) return true;
      if (other == null || getClass() != other.getClass()) return false;
      Group that = (Group) other;
      return adaptiveSupported == that.adaptiveSupported
          && mediaTrackGroup.equals(that.mediaTrackGroup)
          && Arrays.equals(trackSupport, that.trackSupport)
          && Arrays.equals(trackSelected, that.trackSelected);
    }

    @Override
    public int hashCode() {
      int result = mediaTrackGroup.hashCode();
      result = 31 * result + (adaptiveSupported ? 1 : 0);
      result = 31 * result + Arrays.hashCode(trackSupport);
      result = 31 * result + Arrays.hashCode(trackSelected);
      return result;
    }
  }

  public static final Tracks EMPTY = new Tracks(ImmutableList.of());

  private final ImmutableList<Group> groups;

  public Tracks(List<Group> groups) {
    this.groups = ImmutableList.copyOf(groups);
  }

  public ImmutableList<Group> getGroups() {
    return groups;
  }

  public boolean isEmpty() {
    return groups.isEmpty();
  }

  public boolean containsType(@C.TrackType int trackType) {
    for (Group group : groups) {
      if (group.getType() == trackType) return true;
    }
    return false;
  }

  public boolean isTypeSupportedOrEmpty(@C.TrackType int trackType) {
    return isTypeSupportedOrEmpty(trackType, false);
  }

  public boolean isTypeSupportedOrEmpty(@C.TrackType int trackType, boolean allowExceedsCapabilities) {
    return !containsType(trackType) || isTypeSupported(trackType, allowExceedsCapabilities);
  }

  public boolean isTypeSupported(@C.TrackType int trackType) {
    return isTypeSupported(trackType, false);
  }

  public boolean isTypeSupported(@C.TrackType int trackType, boolean allowExceedsCapabilities) {
    for (Group group : groups) {
      if (group.getType() == trackType && group.isSupported(allowExceedsCapabilities)) return true;
    }
    return false;
  }

  public boolean isTypeSelected(@C.TrackType int trackType) {
    for (Group group : groups) {
      if (group.getType() == trackType && group.isSelected()) return true;
    }
    return false;
  }

  @Override
  public boolean equals(@Nullable Object other) {
    if (this == other) return true;
    if (other == null || getClass() != other.getClass()) return false;
    return groups.equals(((Tracks) other).groups);
  }

  @Override
  public int hashCode() {
    return groups.hashCode();
  }
}
