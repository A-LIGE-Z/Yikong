package top.eiyooooo.yikong.entity;

import android.content.SharedPreferences;

public final class Setting {
  private final SharedPreferences sharedPreferences;

  private final SharedPreferences.Editor editor;

  public String getDefaultLocale() {
    return sharedPreferences.getString("defaultLocale", "");
  }

  public void setDefaultLocale(String value) {
    editor.putString("defaultLocale", value);
    editor.apply();
  }

  public boolean getDefaultIsAudio() {
    return sharedPreferences.getBoolean("defaultIsAudio", true);
  }

  public void setDefaultIsAudio(boolean value) {
    editor.putBoolean("defaultIsAudio", value);
    editor.apply();
  }

  public int getDefaultMaxSize() {
    return sharedPreferences.getInt("defaultMaxSize", 1600);
  }

  public void setDefaultMaxSize(int value) {
    editor.putInt("defaultMaxSize", value);
    editor.apply();
  }

  public int getDefaultMaxFps() {
    return sharedPreferences.getInt("defaultMaxFps", 60);
  }

  public void setDefaultMaxFps(int value) {
    editor.putInt("defaultMaxFps", value);
    editor.apply();
  }

  public int getDefaultMaxVideoBit() {
    return sharedPreferences.getInt("defaultMaxVideoBit", 4);
  }

  public void setDefaultMaxVideoBit(int value) {
    editor.putInt("defaultMaxVideoBit", value);
    editor.apply();
  }

  public boolean getDefaultUseH265() {
    return sharedPreferences.getBoolean("defaultUseH265", true);
  }

  public void setDefaultUseH265(boolean value) {
    editor.putBoolean("defaultUseH265", value);
    editor.apply();
  }

  public boolean getDefaultUseOpus() {
    return sharedPreferences.getBoolean("defaultUseOpus", true);
  }

  public void setDefaultUseOpus(boolean value) {
    editor.putBoolean("defaultUseOpus", value);
    editor.apply();
  }

  public boolean getDefaultClipboardSync() {
    return sharedPreferences.getBoolean("defaultClipboardSync", false);
  }

  public void setDefaultClipboardSync(boolean value) {
    editor.putBoolean("defaultClipboardSync", value);
    editor.apply();
  }

  public boolean getDefaultNightModeSync() {
    return sharedPreferences.getBoolean("defaultNightModeSync", false);
  }

  public void setDefaultNightModeSync(boolean value) {
    editor.putBoolean("defaultNightModeSync", value);
    editor.apply();
  }

  public boolean getDefaultFull() {
    return sharedPreferences.getBoolean("defaultFull", false);
  }

  public void setDefaultFull(boolean value) {
    editor.putBoolean("defaultFull", value);
    editor.apply();
  }

  public boolean getTurnOnScreenIfStart() {
    return sharedPreferences.getBoolean("TurnOnScreenIfStart", true);
  }

  public void setTurnOnScreenIfStart(boolean value) {
    editor.putBoolean("TurnOnScreenIfStart", value);
    editor.apply();
  }

  public boolean getTurnOffScreenIfStart() {
    return sharedPreferences.getBoolean("TurnOffScreenIfStart", false);
  }

  public void setTurnOffScreenIfStart(boolean value) {
    editor.putBoolean("TurnOffScreenIfStart", value);
    editor.apply();
  }

  public boolean getTurnOffScreenIfStop() {
    return sharedPreferences.getBoolean("TurnOffScreenIfStop", false);
  }

  public void setTurnOffScreenIfStop(boolean value) {
    editor.putBoolean("TurnOffScreenIfStop", value);
    editor.apply();
  }

  public boolean getTurnOnScreenIfStop() {
    return sharedPreferences.getBoolean("TurnOnScreenIfStop", true);
  }

  public void setTurnOnScreenIfStop(boolean value) {
    editor.putBoolean("TurnOnScreenIfStop", value);
    editor.apply();
  }

  public boolean getKeepAwake() {
    return sharedPreferences.getBoolean("keepAwake", true);
  }

  public void setKeepAwake(boolean value) {
    editor.putBoolean("keepAwake", value);
    editor.apply();
  }

  public boolean getDefaultShowNavBar() {
    return sharedPreferences.getBoolean("defaultShowNavBar", true);
  }

  public void setDefaultShowNavBar(boolean value) {
    editor.putBoolean("defaultShowNavBar", value);
    editor.apply();
  }

  public boolean getDefaultMiniOnOutside() {
    return sharedPreferences.getBoolean("defaultMiniOnOutside", false);
  }

  public void setDefaultMiniOnOutside(boolean value) {
    editor.putBoolean("defaultMiniOnOutside", value);
    editor.apply();
  }

  public boolean getMiniRecoverOnTimeout() {
    return sharedPreferences.getBoolean("miniRecoverOnTimeout", false);
  }

  public void setMiniRecoverOnTimeout(boolean value) {
    editor.putBoolean("miniRecoverOnTimeout", value);
    editor.apply();
  }

  public boolean getFullToMiniOnExit() {
    return sharedPreferences.getBoolean("fullToMiniOnExit", true);
  }

  public void setFullToMiniOnExit(boolean value) {
    editor.putBoolean("fullToMiniOnExit", value);
    editor.apply();
  }

  public boolean getFillFull() {
    return sharedPreferences.getBoolean("fillFull", false);
  }

  public void setFillFull(boolean value) {
    editor.putBoolean("fillFull", value);
    editor.apply();
  }

  public boolean getNewMirrorMode() {
    return sharedPreferences.getBoolean("newMirrorMode", true);
  }

  public void setNewMirrorMode(boolean value) {
    editor.putBoolean("newMirrorMode", value);
    editor.apply();
  }

  public boolean getShowReconnect() {
    return sharedPreferences.getBoolean("showReconnect", true);
  }

  public void setShowReconnect(boolean value) {
    editor.putBoolean("showReconnect", value);
    editor.apply();
  }

  public String getCountdownTime() {
    return sharedPreferences.getString("countdownTime", "5");
  }

  public void setCountdownTime(String value) {
    editor.putString("countdownTime", value);
    editor.apply();
  }

  public boolean getShowUsage() {
    return sharedPreferences.getBoolean("showUsage", false);
  }

  public void setShowUsage(boolean value) {
    editor.putBoolean("showUsage", value);
    editor.apply();
  }

  // 顶部工具条不可见但仍可点击/拖动
  public boolean getHideTopBar() {
    return sharedPreferences.getBoolean("hideTopBar", false);
  }

  public void setHideTopBar(boolean value) {
    editor.putBoolean("hideTopBar", value);
    editor.apply();
  }

  // 小窗是否显示投影阴影
  public boolean getSmallWindowShadow() {
    return sharedPreferences.getBoolean("smallWindowShadow", true);
  }

  public void setSmallWindowShadow(boolean value) {
    editor.putBoolean("smallWindowShadow", value);
    editor.apply();
  }

  public void registerOnSharedPreferenceChangeListener(SharedPreferences.OnSharedPreferenceChangeListener listener) {
    sharedPreferences.registerOnSharedPreferenceChangeListener(listener);
  }

  public void unregisterOnSharedPreferenceChangeListener(SharedPreferences.OnSharedPreferenceChangeListener listener) {
    sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener);
  }

  public boolean getSetFullScreen() {
    return sharedPreferences.getBoolean("setFullScreen", true);
  }

  public void setSetFullScreen(boolean value) {
    editor.putBoolean("setFullScreen", value);
    editor.apply();
  }

  public int getAudioChannel() {
    return sharedPreferences.getInt("audioChannel", 0);
  }

  public void setAudioChannel(int value) {
    editor.putInt("audioChannel", value);
    editor.apply();
  }

  public Setting(SharedPreferences sharedPreferences) {
    this.sharedPreferences = sharedPreferences;
    this.editor = sharedPreferences.edit();
  }
}
