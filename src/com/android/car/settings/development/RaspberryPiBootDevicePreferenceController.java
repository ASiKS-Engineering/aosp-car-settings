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

import com.android.car.settings.R;
import com.android.car.settings.common.FragmentController;

/** Shows the medium the current boot came from (vendor.rpi.boot.device). */
public class RaspberryPiBootDevicePreferenceController
        extends RaspberryPiBootPropertyPreferenceController {

    static final String PROPERTY = "vendor.rpi.boot.device";

    public RaspberryPiBootDevicePreferenceController(Context context, String preferenceKey,
            FragmentController fragmentController, CarUxRestrictions uxRestrictions) {
        super(context, preferenceKey, fragmentController, uxRestrictions, PROPERTY);
    }

    @Override
    protected CharSequence formatValue(String value) {
        switch (value) {
            case "nvme":
                return getContext().getString(R.string.raspberry_pi_boot_medium_nvme);
            case "sd":
                return getContext().getString(R.string.raspberry_pi_boot_medium_sd);
            case "usb":
                return getContext().getString(R.string.raspberry_pi_boot_medium_usb);
            case "network":
            case "http":
                return getContext().getString(R.string.raspberry_pi_boot_medium_network);
            default:
                return value;
        }
    }
}
