/*
 * Copyright (C) 2026 ASiKS Engineering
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
 */

package com.android.car.settings.qc;

import static android.car.media.CarAudioManager.AUDIO_FEATURE_DYNAMIC_ROUTING;
import static android.media.AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE;
import static android.media.AudioAttributes.USAGE_MEDIA;

import android.car.media.CarAudioManager;
import android.media.AudioAttributes;
import android.media.AudioManager;

/**
 * Volume sliders for a car audio service in legacy mode.
 *
 * <p>Without dynamic routing the car audio service has no audio zone for the occupant and only
 * knows the music, alarm and ring streams, so the group based sliders stay empty. Here the
 * sliders work on the stream that the usage plays on instead.
 *
 * <p>The default audio policy puts navigation guidance on the media stream. The navigation app
 * therefore speaks its prompts with the assistant usage (and ducks media through audio focus),
 * so the navigation slider sets the assistant stream.
 */
final class LegacyVolume {
    static final int NO_STREAM = -1;

    private static final Object sLock = new Object();
    private static int sLastSetStream = NO_STREAM;
    private static int sLastSetIndex = Integer.MIN_VALUE;

    private LegacyVolume() {
    }

    /** Whether the sliders must use streams because the car audio service has no zone. */
    static boolean isActive(CarAudioManager carAudioManager, int zoneId) {
        return zoneId == CarAudioManager.INVALID_AUDIO_ZONE
                && !carAudioManager.isAudioFeatureEnabled(AUDIO_FEATURE_DYNAMIC_ROUTING);
    }

    /**
     * The stream that the volume of {@code usage} is set on, or {@link #NO_STREAM} when it is
     * the media stream and {@code usage} is not media: such a slider would only repeat the media
     * slider.
     */
    static int streamFor(int usage) {
        if (usage == USAGE_ASSISTANCE_NAVIGATION_GUIDANCE) {
            return AudioManager.STREAM_ASSISTANT;
        }
        int stream = streamOf(usage);
        if (usage != USAGE_MEDIA && stream == streamOf(USAGE_MEDIA)) {
            return NO_STREAM;
        }
        return stream;
    }

    /** Sets the volume and remembers it, so that its own change does not redraw the slider. */
    static void setVolume(AudioManager audioManager, int stream, int index) {
        synchronized (sLock) {
            sLastSetStream = stream;
            sLastSetIndex = index;
        }
        audioManager.setStreamVolume(stream, index, /* flags= */ 0);
    }

    /** Whether a volume change of {@code stream} to {@code index} came from a slider. */
    static boolean isOwnChange(int stream, int index) {
        synchronized (sLock) {
            return stream == sLastSetStream && index == sLastSetIndex;
        }
    }

    private static int streamOf(int usage) {
        return new AudioAttributes.Builder().setUsage(usage).build().getVolumeControlStream();
    }
}
