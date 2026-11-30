package androidx.media3.exoplayer.source

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Timeline
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import java.io.IOException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Desktop port of media3's CompositeMediaSource on the desktop source model. The source is
 * prepared the first time the player opens it ([prepareForPlayback]), and prepares its children
 * in turn ([prepareChildSource]). The player then waits for the source's info ([refreshSourceInfo],
 * as media3's player waits for a timeline) and creates its period, whose chain ends in the
 * child's [DesktopMediaPeriod]. [createDataSource] reads through the child for callers that
 * read a source directly.
 */
abstract class CompositeMediaSource<T> protected constructor() : MediaSource {
    private val child = CompletableFuture<MediaSource>()
    private val info = CompletableFuture<Timeline>()
    @Volatile private var prepared = false
    @Volatile private var timeline: Timeline = Timeline.EMPTY

    protected open fun prepareSourceInternal(mediaTransferListener: TransferListener?) {}

    protected open fun releaseSourceInternal() {}

    protected fun prepareChildSource(id: T, mediaSource: MediaSource) {
        DesktopSourceTree.attach(mediaSource, this, id)
        child.complete(mediaSource)
        if (mediaSource is CompositeMediaSource<*>) {
            // Its info reaches this source when it has some (DesktopSourceTree), as a media3 child's does.
            mediaSource.prepareForPlayback()
            mediaSource.knownInfo()?.let { onChildSourceInfoRefreshed(id, mediaSource, it) }
        } else {
            // A plain source is ready at once, with no timeline yet (the stream's comes when the player probes it).
            onChildSourceInfoRefreshed(id, mediaSource, Timeline.EMPTY)
        }
    }

    protected abstract fun onChildSourceInfoRefreshed(childSourceId: T, mediaSource: MediaSource, newTimeline: Timeline)

    @Suppress("UNCHECKED_CAST")
    internal fun childInfoRefreshed(childSourceId: Any?, mediaSource: MediaSource, newTimeline: Timeline) =
        onChildSourceInfoRefreshed(childSourceId as T, mediaSource, newTimeline)

    protected fun refreshSourceInfo(timeline: Timeline) {
        this.timeline = timeline
        info.complete(timeline)
        DesktopSourceTree.refreshed(this, timeline)
    }

    abstract override fun createPeriod(id: MediaSource.MediaPeriodId, allocator: androidx.media3.exoplayer.upstream.Allocator, startPositionUs: Long): MediaPeriod

    abstract override fun releasePeriod(mediaPeriod: MediaPeriod)

    /** Prepares the source on the application thread (media3's thread rule), once. */
    internal fun prepareForPlayback() {
        if (prepared) return
        synchronized(this) {
            if (prepared) return
            prepared = true
            if (javax.swing.SwingUtilities.isEventDispatchThread()) prepareSourceInternal(null)
            else javax.swing.SwingUtilities.invokeAndWait { prepareSourceInternal(null) }
        }
    }

    /** The source's info, if it has any yet. */
    internal fun knownInfo(): Timeline? = if (info.isDone) timeline else null

    /** Waits for the source's first info (its child prepared), as media3's player waits for a timeline. */
    internal fun awaitSourceInfo() {
        prepareForPlayback()
        try {
            info.get(CHILD_TIMEOUT_S, TimeUnit.SECONDS)
        } catch (e: TimeoutException) {
            throw IOException("Source didn't resolve within ${CHILD_TIMEOUT_S}s", e)
        } catch (e: java.util.concurrent.ExecutionException) {
            throw IOException(e.cause ?: e)
        }
    }

    override fun createDataSource(): DataSource = object : DataSource {
        private var active: DataSource? = null
        private val listeners = ArrayList<TransferListener>()

        override fun addTransferListener(transferListener: TransferListener) {
            listeners += transferListener
        }

        override fun open(dataSpec: DataSpec): Long {
            prepareForPlayback()
            val source = try {
                child.get(CHILD_TIMEOUT_S, TimeUnit.SECONDS)
            } catch (e: TimeoutException) {
                throw IOException("Source didn't resolve within ${CHILD_TIMEOUT_S}s", e)
            }
            val ds = source.createDataSource().also { d -> listeners.forEach(d::addTransferListener) }
            active = ds
            val itemUri = source.mediaItem.localConfiguration?.uri
            val spec = if (itemUri != null && dataSpec.uri == mediaItem.localConfiguration?.uri) dataSpec.buildUpon().setUri(itemUri).build() else dataSpec
            return ds.open(spec)
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
            active?.read(buffer, offset, length) ?: throw IOException("not open")

        override fun getUri(): Uri? = active?.uri

        override fun close() {
            try { active?.close() } finally { active = null }
        }
    }

    private companion object {
        const val CHILD_TIMEOUT_S = 60L
    }
}

/** media3's WrappingMediaSource: a composite of one child, forwarding its periods and info. */
abstract class WrappingMediaSource protected constructor(@JvmField protected val mediaSource: MediaSource) : CompositeMediaSource<Void?>() {

    final override fun prepareSourceInternal(mediaTransferListener: TransferListener?) = prepareSourceInternal()

    protected open fun prepareSourceInternal() = prepareChildSource()

    protected fun prepareChildSource() = prepareChildSource(null, mediaSource)

    override fun getMediaItem(): MediaItem = mediaSource.mediaItem

    override fun canUpdateMediaItem(mediaItem: MediaItem): Boolean = mediaSource.canUpdateMediaItem(mediaItem)

    override fun updateMediaItem(mediaItem: MediaItem) = mediaSource.updateMediaItem(mediaItem)

    override fun createPeriod(id: MediaSource.MediaPeriodId, allocator: androidx.media3.exoplayer.upstream.Allocator, startPositionUs: Long): MediaPeriod =
        mediaSource.createPeriod(id, allocator, startPositionUs)

    override fun releasePeriod(mediaPeriod: MediaPeriod) = mediaSource.releasePeriod(mediaPeriod)

    final override fun onChildSourceInfoRefreshed(childSourceId: Void?, mediaSource: MediaSource, newTimeline: Timeline) =
        onChildSourceInfoRefreshed(newTimeline)

    protected open fun onChildSourceInfoRefreshed(newTimeline: Timeline) = refreshSourceInfo(newTimeline)
}

/**
 * Which composite prepared which child, so a timeline learnt at the bottom of a source chain (the
 * player's probe of the stream) reaches every composite above it, as media3's child callbacks do.
 */
internal object DesktopSourceTree {
    private class Parent(val source: CompositeMediaSource<*>, val id: Any?)

    private val parents = java.util.Collections.synchronizedMap(java.util.WeakHashMap<MediaSource, Parent>())

    fun attach(child: MediaSource, parent: CompositeMediaSource<*>, id: Any?) {
        parents[child] = Parent(parent, id)
    }

    /** [source]'s timeline changed: its parent hears of it (and, through refreshSourceInfo, its parent's parent). */
    fun refreshed(source: MediaSource, timeline: Timeline) {
        val parent = parents[source] ?: return
        parent.source.childInfoRefreshed(parent.id, source, timeline)
    }
}

/** A one-window, one-period timeline of known length: what a progressive source learns from its stream. */
internal class DesktopStreamTimeline(private val item: MediaItem, private val durationUs: Long) : Timeline() {
    override fun getWindowCount(): Int = 1

    override fun getWindow(windowIndex: Int, window: Timeline.Window, defaultPositionProjectionUs: Long): Timeline.Window =
        window.set(Timeline.Window.SINGLE_WINDOW_UID, item, null, C.TIME_UNSET, C.TIME_UNSET, C.TIME_UNSET, true, false, 0L, durationUs, 0, 0, 0L)

    override fun getPeriodCount(): Int = 1

    override fun getPeriod(periodIndex: Int, period: Timeline.Period, setIds: Boolean): Timeline.Period =
        period.set(if (setIds) PERIOD_UID else null, if (setIds) PERIOD_UID else null, 0, durationUs, 0L)

    override fun getIndexOfPeriod(uid: Any): Int = if (uid == PERIOD_UID) 0 else C.INDEX_UNSET

    override fun getUidOfPeriod(periodIndex: Int): Any = PERIOD_UID

    private companion object {
        val PERIOD_UID = Any()
    }
}

/**
 * The desktop's period: the stream as the player reads it. Its data source is made with the period
 * (a placeholder's data source then knows which period it opens for: upstream's OpenedStream). The
 * player opens and probes the stream, then [prepared] gives the period its track groups and length
 * and tells whatever wraps it, which may refuse the stream ([MediaPeriod.maybeThrowPrepareError]).
 */
class DesktopMediaPeriod internal constructor(val source: MediaSource) : MediaPeriod {
    val dataSource: DataSource = source.createDataSource()

    init {
        DesktopPeriods.created(this)
    }

    @Volatile private var callback: MediaPeriod.Callback? = null
    @Volatile private var groups: TrackGroupArray = TrackGroupArray.EMPTY

    /** The player's prepare reached this period (a wrapper that refused it up front never passes it on). */
    val isPrepareRequested: Boolean get() = callback != null

    override fun prepare(callback: MediaPeriod.Callback, positionUs: Long) {
        this.callback = callback
    }

    /** The stream is open and probed: [formats] are its streams (none when unknown), [durationUs] its length. */
    fun prepared(formats: List<androidx.media3.common.Format>, durationUs: Long) {
        if (durationUs != C.TIME_UNSET && durationUs > 0L) {
            DesktopSourceTree.refreshed(source, DesktopStreamTimeline(source.mediaItem, durationUs))
        }
        groups = TrackGroupArray(*formats.map { androidx.media3.common.TrackGroup(it) }.toTypedArray())
        callback?.onPrepared(this)
    }

    override fun maybeThrowPrepareError() {}
    override fun getTrackGroups(): TrackGroupArray = groups
    override fun selectTracks(
        selections: Array<out androidx.media3.exoplayer.trackselection.ExoTrackSelection?>,
        mayRetainStreamFlags: BooleanArray,
        streams: Array<out SampleStream?>,
        streamResetFlags: BooleanArray,
        positionUs: Long,
    ): Long = positionUs
    override fun discardBuffer(positionUs: Long, toKeyframe: Boolean) {}
    override fun readDiscontinuity(): Long = C.TIME_UNSET
    override fun seekToUs(positionUs: Long): Long = positionUs
    override fun getAdjustedSeekPositionUs(positionUs: Long, seekParameters: androidx.media3.exoplayer.SeekParameters): Long = positionUs
    override fun getBufferedPositionUs(): Long = C.TIME_END_OF_SOURCE
    override fun getNextLoadPositionUs(): Long = C.TIME_END_OF_SOURCE
    override fun continueLoading(loadingInfo: androidx.media3.exoplayer.LoadingInfo): Boolean = false
    override fun isLoading(): Boolean = false
    override fun reevaluateBuffer(positionUs: Long) {}
}

/**
 * The player's side of the period model: [open] creates and prepares a source's period, and
 * finds the [DesktopMediaPeriod] at the bottom of its chain (the one created while it ran).
 */
object DesktopPeriods {
    private val capturing = ThreadLocal<MutableList<DesktopMediaPeriod>?>()

    internal fun created(period: DesktopMediaPeriod) {
        capturing.get()?.add(period)
    }

    /** One played period of a source: [top] is what the source created, [stream] the one the player reads. */
    class Opened internal constructor(private val owner: MediaSource, val top: MediaPeriod, val stream: DesktopMediaPeriod) : AutoCloseable {
        @Volatile private var preparedSeen = false

        internal val callback = object : MediaPeriod.Callback {
            override fun onPrepared(mediaPeriod: MediaPeriod) {
                preparedSeen = true
            }

            override fun onContinueLoadingRequested(source: MediaPeriod) {}
        }

        /** Throws what the period chain holds against this stream (an add-on's refusal) when it didn't prepare. */
        fun throwIfNotPrepared() {
            if (preparedSeen) return
            top.maybeThrowPrepareError()
            throw IOException("The stream's period did not prepare")
        }

        /** The stream was refused before it was opened (the chain never passed the player's prepare down). */
        fun throwIfRefusedUpFront() {
            if (!stream.isPrepareRequested) throwIfNotPrepared()
        }

        /** Reports the probed stream to the chain and throws if the chain refuses it. */
        fun prepared(formats: List<androidx.media3.common.Format>, durationUs: Long) {
            stream.prepared(formats, durationUs)
            throwIfNotPrepared()
        }

        override fun close() {
            runCatching { owner.releasePeriod(top) }
        }
    }

    fun open(source: MediaSource, startPositionUs: Long): Opened {
        (source as? CompositeMediaSource<*>)?.awaitSourceInfo()
        val created = ArrayList<DesktopMediaPeriod>()
        val outer = capturing.get()
        capturing.set(created)
        val top = try {
            source.createPeriod(MediaSource.MediaPeriodId(Any()), DesktopAllocator, startPositionUs)
        } finally {
            capturing.set(outer)
        }
        val stream = created.lastOrNull() ?: (top as? DesktopMediaPeriod)
            ?: throw IOException("${source.javaClass.simpleName} made no desktop period")
        return Opened(source, top, stream).also { top.prepare(it.callback, startPositionUs) }
    }

    private object DesktopAllocator : androidx.media3.exoplayer.upstream.Allocator
}

/** A source whose media is an adaptive manifest (HLS / DASH): the desktop player hands its URI to ffmpeg. */
interface DesktopManifestMediaSource : MediaSource {
    val manifestUri: Uri

    /** Reads the manifest and its segments (the factory the app built the source with). */
    val manifestDataSourceFactory: DataSource.Factory
}

private class ManifestMediaSource(
    private val item: MediaItem,
    private val dataSourceFactory: DataSource.Factory,
) : DesktopManifestMediaSource {
    override val manifestDataSourceFactory: DataSource.Factory get() = dataSourceFactory
    override val manifestUri: Uri get() = checkNotNull(item.localConfiguration?.uri) { "manifest item without a URI" }
    override fun getMediaItem(): MediaItem = item
    override fun createDataSource(): DataSource = dataSourceFactory.createDataSource()
}

/** Shared Factory body of the manifest sources. */
abstract class ManifestSourceFactory internal constructor(private val dataSourceFactory: DataSource.Factory) : MediaSource.Factory {
    protected var errorPolicy: LoadErrorHandlingPolicy = DefaultLoadErrorHandlingPolicy()
    override fun setDrmSessionManagerProvider(drmSessionManagerProvider: DrmSessionManagerProvider): MediaSource.Factory = this
    override fun setLoadErrorHandlingPolicy(loadErrorHandlingPolicy: LoadErrorHandlingPolicy): MediaSource.Factory = apply { errorPolicy = loadErrorHandlingPolicy }
    override fun createMediaSource(mediaItem: MediaItem): MediaSource = ManifestMediaSource(mediaItem, dataSourceFactory)
}
