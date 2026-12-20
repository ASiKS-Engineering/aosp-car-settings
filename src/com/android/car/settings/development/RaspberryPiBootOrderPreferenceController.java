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

import androidx.annotation.VisibleForTesting;

import com.android.car.settings.R;
import com.android.car.settings.common.FragmentController;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows the BOOT_ORDER of the bootloader EEPROM config (vendor.rpi.boot.eeprom_order), decoded
 * into the boot media, with a warning if a cold start would not try NVMe first.
 */
public class RaspberryPiBootOrderPreferenceController
        extends RaspberryPiBootPropertyPreferenceController {

    static final String PROPERTY = "vendor.rpi.boot.eeprom_order";

    /** BOOT_ORDER nibbles (read right to left) that stand for a boot medium. */
    @VisibleForTesting
    static final int MODE_SD = 0x1;
    @VisibleForTesting
    static final int MODE_NETWORK = 0x2;
    @VisibleForTesting
    static final int MODE_USB = 0x4;
    @VisibleForTesting
    static final int MODE_NVME = 0x6;
    private static final int MODE_RPIBOOT = 0x3;
    private static final int MODE_BCM_USB = 0x5;
    private static final int MODE_HTTP = 0x7;
    private static final int MODE_STOP = 0xe;
    private static final int MODE_RESTART = 0xf;

    public RaspberryPiBootOrderPreferenceController(Context context, String preferenceKey,
            FragmentController fragmentController, CarUxRestrictions uxRestrictions) {
        super(context, preferenceKey, fragmentController, uxRestrictions, PROPERTY);
    }

    @Override
    protected CharSequence formatValue(String value) {
        List<Integer> modes = parseBootOrder(value);
        if (modes == null) {
            // "unset" (EEPROM default) or anything we cannot decode: show it as is.
            return value;
        }

        List<String> names = new ArrayList<>();
        for (int mode : modes) {
            names.add(modeName(mode));
        }
        String order = String.join(" → ", names);
        boolean nvmeFirst = !modes.isEmpty() && modes.get(0) == MODE_NVME;
        return getContext().getString(nvmeFirst
                ? R.string.raspberry_pi_boot_order_summary
                : R.string.raspberry_pi_boot_order_summary_not_nvme, order, value);
    }

    /**
     * Returns the boot media of a BOOT_ORDER value ("0xf416" -> [NVMe, USB, SD]) in the order the
     * bootloader tries them, without the restart/stop markers, or null if it is not a hex value.
     */
    @VisibleForTesting
    static List<Integer> parseBootOrder(String value) {
        if (value == null) {
            return null;
        }
        String hex = value.trim().toLowerCase();
        if (hex.startsWith("0x")) {
            hex = hex.substring(2);
        }
        if (hex.isEmpty() || hex.length() > 8) {
            return null;
        }
        long order;
        try {
            order = Long.parseLong(hex, 16);
        } catch (NumberFormatException e) {
            return null;
        }

        List<Integer> modes = new ArrayList<>();
        for (int i = 0; i < hex.length(); i++) {
            int mode = (int) ((order >> (4 * i)) & 0xf);
            if (mode == MODE_STOP || mode == MODE_RESTART) {
                break;
            }
            modes.add(mode);
        }
        return modes;
    }

    private String modeName(int mode) {
        switch (mode) {
            case MODE_SD:
                return getContext().getString(R.string.raspberry_pi_boot_medium_sd);
            case MODE_NETWORK:
            case MODE_HTTP:
                return getContext().getString(R.string.raspberry_pi_boot_medium_network);
            case MODE_USB:
            case MODE_BCM_USB:
            case MODE_RPIBOOT:
                return getContext().getString(R.string.raspberry_pi_boot_medium_usb);
            case MODE_NVME:
                return getContext().getString(R.string.raspberry_pi_boot_medium_nvme);
            default:
                return "0x" + Integer.toHexString(mode);
        }
    }
}
