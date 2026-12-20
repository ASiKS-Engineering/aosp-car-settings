/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.android.car.settings.development;

import android.car.drivingstate.CarUxRestrictions;
import android.content.Context;
import android.os.SystemProperties;
import android.text.TextUtils;

import androidx.annotation.VisibleForTesting;
import androidx.preference.Preference;

import com.android.car.settings.common.FragmentController;
import com.android.car.settings.common.PreferenceController;

/**
 * Read-only entry that shows one of the vendor.rpi.boot.* properties. They are published once per
 * boot by the vendor tool set_reboot_order ("status" mode). The entry is hidden if the property
 * is missing.
 */
public abstract class RaspberryPiBootPropertyPreferenceController
        extends PreferenceController<Preference> {

    private final String mPropertyName;

    protected RaspberryPiBootPropertyPreferenceController(Context context, String preferenceKey,
            FragmentController fragmentController, CarUxRestrictions uxRestrictions,
            String propertyName) {
        super(context, preferenceKey, fragmentController, uxRestrictions);
        mPropertyName = propertyName;
    }

    /** Converts the raw property value into the summary text. */
    protected abstract CharSequence formatValue(String value);

    @Override
    protected Class<Preference> getPreferenceType() {
        return Preference.class;
    }

    @Override
    protected int getDefaultAvailabilityStatus() {
        return TextUtils.isEmpty(getPropertyValue())
                ? CONDITIONALLY_UNAVAILABLE : AVAILABLE_FOR_VIEWING;
    }

    @Override
    protected void updateState(Preference preference) {
        preference.setSummary(formatValue(getPropertyValue()));
    }

    @VisibleForTesting
    String getPropertyValue() {
        return SystemProperties.get(mPropertyName, "");
    }
}
