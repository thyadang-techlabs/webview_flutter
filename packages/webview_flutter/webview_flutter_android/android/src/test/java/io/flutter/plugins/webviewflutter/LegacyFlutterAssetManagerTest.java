// Copyright 2013 The Flutter Authors
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.

package io.flutter.plugins.webviewflutter;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

import android.content.res.AssetManager;
import io.flutter.plugins.webviewflutter.FlutterAssetManager.LegacyFlutterAssetManager;
import org.junit.Test;

public class LegacyFlutterAssetManagerTest {
  @Test
  public void getAssetFilePathByName_joinsAssetPathAndName() {
    LegacyFlutterAssetManager manager =
        new LegacyFlutterAssetManager(mock(AssetManager.class), "flutter_assets");
    assertEquals("flutter_assets/assets/a.html", manager.getAssetFilePathByName("assets/a.html"));
  }
}
