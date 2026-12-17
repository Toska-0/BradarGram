package app.exteraless.appearance;

import org.telegram.messenger.bradargram.BradarConfig;
import java.util.Arrays;
import java.util.List;
import tw.nekomimi.nekogram.config.ConfigItem;

public final class AppearanceConfig {
    private AppearanceConfig() {}

    public static final ConfigItem md3Player = new ConfigItem("OEAppearanceMd3Player", ConfigItem.configTypeBool, true) {
        @Override
        public void setConfigBool(boolean v) {
            super.setConfigBool(v);
            if (BradarConfig.useMaterial3Player != v) {
                BradarConfig.useMaterial3Player = v;
                BradarConfig.saveBoolean("useMaterial3Player", v);
            }
        }
    };
    public static final ConfigItem md3MiniPlayer = new ConfigItem("OEAppearanceMd3MiniPlayer", ConfigItem.configTypeBool, true);
    public static final ConfigItem lrclibAllowed = new ConfigItem("OEPlayerLrclibAllowed", ConfigItem.configTypeBool, false);
    public static final ConfigItem playerCoverStyle = new ConfigItem("OEPlayerCoverStyle", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerCoverSize = new ConfigItem("OEPlayerCoverSize", ConfigItem.configTypeInt, 100);
    public static final ConfigItem playerCoverRadius = new ConfigItem("OEPlayerCoverRadius", ConfigItem.configTypeInt, 28);
    public static final ConfigItem playerDiscSpin = new ConfigItem("OEPlayerDiscSpin", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerCoverSwipe = new ConfigItem("OEPlayerCoverSwipe", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerTitleAlign = new ConfigItem("OEPlayerTitleAlign", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerTitleSize = new ConfigItem("OEPlayerTitleSize", ConfigItem.configTypeInt, 1);
    public static final ConfigItem playerTitleAbove = new ConfigItem("OEPlayerTitleAbove", ConfigItem.configTypeBool, false);
    public static final ConfigItem playerOrder = new ConfigItem("OEPlayerOrder", ConfigItem.configTypeString, "");
    public static final ConfigItem playerShowActions = new ConfigItem("OEPlayerShowActions", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerShowModes = new ConfigItem("OEPlayerShowModes", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerShowLike = new ConfigItem("OEPlayerShowLike", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerShowSource = new ConfigItem("OEPlayerShowSource", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerWavy = new ConfigItem("OEPlayerWavy", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerControlsSize = new ConfigItem("OEPlayerControlsSize", ConfigItem.configTypeInt, 1);
    public static final ConfigItem playerActionsStyle = new ConfigItem("OEPlayerActionsStyle", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerColors = new ConfigItem("OEPlayerColors", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerBackground = new ConfigItem("OEPlayerBackground", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerCoverExtend = new ConfigItem("OEPlayerCoverExtend", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerMiniCover = new ConfigItem("OEPlayerMiniCover", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerMiniShape = new ConfigItem("OEPlayerMiniShape", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerMiniProgress = new ConfigItem("OEPlayerMiniProgress", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerMiniColors = new ConfigItem("OEPlayerMiniColors", ConfigItem.configTypeInt, 1);
    public static final ConfigItem playerMiniCompact = new ConfigItem("OEPlayerMiniCompact", ConfigItem.configTypeBool, false);
    public static final ConfigItem playerMiniArtist = new ConfigItem("OEPlayerMiniArtist", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerMiniPrevious = new ConfigItem("OEPlayerMiniPrevious", ConfigItem.configTypeBool, false);
    public static final ConfigItem playerMiniNext = new ConfigItem("OEPlayerMiniNext", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerMiniClose = new ConfigItem("OEPlayerMiniClose", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerMiniTop = new ConfigItem("OEPlayerMiniTop", ConfigItem.configTypeBool, false);

    public static void ensureLoaded() {
    }

    public static boolean md3Player() {
        return md3Player.Bool();
    }

    public static boolean md3MiniPlayer() {
        return md3MiniPlayer.Bool();
    }

    public static List<ConfigItem> playerStyleItems() {
        return Arrays.asList(
            playerCoverStyle, playerCoverSize, playerCoverRadius, playerDiscSpin, playerCoverSwipe,
            playerTitleAlign, playerTitleSize, playerTitleAbove, playerOrder, playerShowActions,
            playerShowModes, playerShowLike, playerShowSource, playerWavy, playerControlsSize, playerActionsStyle,
            playerColors, playerBackground, playerCoverExtend, playerMiniCover, playerMiniShape, playerMiniProgress,
            playerMiniColors, playerMiniCompact, playerMiniArtist, playerMiniPrevious, playerMiniNext,
            playerMiniClose
        );
    }
}
