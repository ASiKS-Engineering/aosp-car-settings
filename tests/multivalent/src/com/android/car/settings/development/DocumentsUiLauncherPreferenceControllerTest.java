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

import static com.android.car.settings.common.PreferenceController.AVAILABLE;
import static com.android.car.settings.common.PreferenceController.UNSUPPORTED_ON_DEVICE;

import static com.google.common.truth.Truth.assertThat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.car.drivingstate.CarUxRestrictions;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;

import androidx.preference.SwitchPreference;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.android.car.settings.common.FragmentController;
import com.android.car.settings.common.PreferenceControllerTestUtil;
import com.android.car.settings.testutils.TestLifecycleOwner;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class DocumentsUiLauncherPreferenceControllerTest {
    private static final ComponentName LAUNCHER = new ComponentName(
            "com.android.documentsui", "com.android.documentsui.LauncherActivity");

    private PackageManager mPackageManager;
    private SwitchPreference mPreference;
    private DocumentsUiLauncherPreferenceController mController;

    @Before
    public void setUp() {
        Context context = spy(ApplicationProvider.getApplicationContext());
        mPackageManager = mock(PackageManager.class);
        mPreference = new SwitchPreference(context);
        doReturn(mPackageManager).when(context).getPackageManager();
        CarUxRestrictions restrictions = new CarUxRestrictions.Builder(/* reqOpt= */ true,
                CarUxRestrictions.UX_RESTRICTIONS_BASELINE, /* timestamp= */ 0).build();
        mController = new DocumentsUiLauncherPreferenceController(context, "files",
                mock(FragmentController.class), restrictions);
        PreferenceControllerTestUtil.assignPreference(mController, mPreference);
    }

    @Test
    public void missingLauncher_screenCreationHidesSwitchWithoutReadingComponentState()
            throws Exception {
        when(mPackageManager.getActivityInfo(LAUNCHER, PackageManager.MATCH_DISABLED_COMPONENTS))
                .thenThrow(new PackageManager.NameNotFoundException());

        assertThat(mController.getAvailabilityStatus()).isEqualTo(UNSUPPORTED_ON_DEVICE);
        mController.onCreate(new TestLifecycleOwner());

        assertThat(mPreference.isVisible()).isFalse();
        verify(mPackageManager, never()).getComponentEnabledSetting(any(ComponentName.class));
    }

    @Test
    public void disabledLauncher_remainsAvailableAndUnchecked() throws Exception {
        when(mPackageManager.getActivityInfo(LAUNCHER, PackageManager.MATCH_DISABLED_COMPONENTS))
                .thenReturn(new ActivityInfo());
        when(mPackageManager.getComponentEnabledSetting(LAUNCHER))
                .thenReturn(PackageManager.COMPONENT_ENABLED_STATE_DISABLED);

        assertThat(mController.getAvailabilityStatus()).isEqualTo(AVAILABLE);
        mController.updateState(mPreference);

        assertThat(mPreference.isChecked()).isFalse();
    }

    @Test
    public void defaultState_usesManifestEnabledValue() throws Exception {
        ActivityInfo info = new ActivityInfo();
        info.enabled = true;
        when(mPackageManager.getActivityInfo(LAUNCHER, PackageManager.MATCH_DISABLED_COMPONENTS))
                .thenReturn(info);
        when(mPackageManager.getComponentEnabledSetting(LAUNCHER))
                .thenReturn(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT);

        mController.updateState(mPreference);

        assertThat(mPreference.isChecked()).isTrue();
    }

    @Test
    public void enablingLauncher_updatesExistingComponent() throws Exception {
        when(mPackageManager.getActivityInfo(LAUNCHER, PackageManager.MATCH_DISABLED_COMPONENTS))
                .thenReturn(new ActivityInfo());

        assertThat(mController.handlePreferenceChanged(mPreference, true)).isTrue();

        verify(mPackageManager).setComponentEnabledSetting(LAUNCHER,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
    }
}
