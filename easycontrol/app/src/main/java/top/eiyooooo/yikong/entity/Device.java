package top.eiyooooo.yikong.entity;

public class Device {
  public final String uuid;
  public String name;
  public String address;
  public boolean isAudio;
  public int maxSize;
  public int maxFps;
  public int maxVideoBit;
  public boolean defaultFull;
  public boolean useH265;
  public boolean useOpus;
  public boolean clipboardSync;
  public boolean nightModeSync;
  public int small_p_p_x;
  public int small_p_p_y;
  public int small_p_p_width;
  public int small_p_p_height;
  public int small_p_l_x;
  public int small_p_l_y;
  public int small_p_l_width;
  public int small_p_l_height;
  public int small_l_p_x;
  public int small_l_p_y;
  public int small_l_p_width;
  public int small_l_p_height;
  public int small_l_l_x;
  public int small_l_l_y;
  public int small_l_l_width;
  public int small_l_l_height;
  public static int SMALL_X = 0;
  public static int SMALL_Y = 0;
  public static int SMALL_WIDTH = 0;
  public static int SMALL_HEIGHT = 0;
  public int mini_y;
  public static int MINI_Y =200;
  public int connection = -1; // -1:未检查连接 0:检查连接中 1:可以连接 2:无法连接

  public Device(String uuid,
                String name,
                String address,
                boolean isAudio,
                int maxSize,
                int maxFps,
                int maxVideoBit,
                boolean defaultFull,
                boolean useH265,
                boolean useOpus,
                boolean clipboardSync,
                boolean nightModeSync,
                int small_p_p_x, int small_p_p_y, int small_p_p_width, int small_p_p_height,
                int small_p_l_x, int small_p_l_y, int small_p_l_width, int small_p_l_height,
                int small_l_p_x, int small_l_p_y, int small_l_p_width, int small_l_p_height,
                int small_l_l_x, int small_l_l_y, int small_l_l_width, int small_l_l_height,
                int mini_y) {
    this.uuid = uuid;
    this.name = name;
    this.address = address;
    this.isAudio = isAudio;
    this.maxSize = maxSize;
    this.maxFps = maxFps;
    this.maxVideoBit = maxVideoBit;
    this.defaultFull = defaultFull;
    this.useH265 = useH265;
    this.useOpus = useOpus;
    this.clipboardSync = clipboardSync;
    this.nightModeSync = nightModeSync;
    this.small_p_p_x = small_p_p_x;
    this.small_p_p_y = small_p_p_y;
    this.small_p_p_width = small_p_p_width;
    this.small_p_p_height = small_p_p_height;
    this.small_p_l_x = small_p_l_x;
    this.small_p_l_y = small_p_l_y;
    this.small_p_l_width = small_p_l_width;
    this.small_p_l_height = small_p_l_height;
    this.small_l_p_x = small_l_p_x;
    this.small_l_p_y = small_l_p_y;
    this.small_l_p_width = small_l_p_width;
    this.small_l_p_height = small_l_p_height;
    this.small_l_l_x = small_l_l_x;
    this.small_l_l_y = small_l_l_y;
    this.small_l_l_width = small_l_l_width;
    this.small_l_l_height = small_l_l_height;
    this.mini_y = mini_y;
  }

  public Device(String uuid) {
    this.uuid = uuid;
  }

  public static void copyDevice(Device source, Device target) {
    target.name = source.name;
    target.address = source.address;
    target.isAudio = source.isAudio;
    target.maxSize = source.maxSize;
    target.maxFps = source.maxFps;
    target.maxVideoBit = source.maxVideoBit;
    target.defaultFull = source.defaultFull;
    target.useH265 = source.useH265;
    target.useOpus = source.useOpus;
    target.clipboardSync = source.clipboardSync;
    target.nightModeSync = source.nightModeSync;
    target.small_p_p_x = source.small_p_p_x;
    target.small_p_p_y = source.small_p_p_y;
    target.small_p_p_width = source.small_p_p_width;
    target.small_p_p_height = source.small_p_p_height;
    target.small_p_l_x = source.small_p_l_x;
    target.small_p_l_y = source.small_p_l_y;
    target.small_p_l_width = source.small_p_l_width;
    target.small_p_l_height = source.small_p_l_height;
    target.small_l_p_x = source.small_l_p_x;
    target.small_l_p_y = source.small_l_p_y;
    target.small_l_p_width = source.small_l_p_width;
    target.small_l_p_height = source.small_l_p_height;
    target.small_l_l_x = source.small_l_l_x;
    target.small_l_l_y = source.small_l_l_y;
    target.small_l_l_width = source.small_l_l_width;
    target.small_l_l_height = source.small_l_l_height;
    target.mini_y = source.mini_y;
  }

  public static Device getDefaultDevice(String uuid) {
    return new Device(uuid, uuid, "", AppData.setting.getDefaultIsAudio(), AppData.setting.getDefaultMaxSize(), AppData.setting.getDefaultMaxFps(), AppData.setting.getDefaultMaxVideoBit(), AppData.setting.getDefaultFull(), AppData.setting.getDefaultUseH265(), AppData.setting.getDefaultUseOpus(), AppData.setting.getDefaultClipboardSync(), AppData.setting.getDefaultNightModeSync(), SMALL_X, SMALL_Y, SMALL_WIDTH, SMALL_HEIGHT, SMALL_X, SMALL_Y, SMALL_WIDTH, SMALL_HEIGHT, SMALL_X, SMALL_Y, SMALL_WIDTH, SMALL_HEIGHT, SMALL_X, SMALL_Y, SMALL_WIDTH, SMALL_HEIGHT,MINI_Y);
  }

}
