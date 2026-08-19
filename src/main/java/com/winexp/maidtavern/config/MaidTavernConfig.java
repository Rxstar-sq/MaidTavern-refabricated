package com.winexp.maidtavern.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.winexp.maidtavern.MaidTavern;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MaidTavernConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("maidtavern.json");

    /**
     * 注释说明（JSON 里玩家可见，用于解释配置项含义）。
     */
    public String _comment = "Maid Tavern 配置文件。enable_drinking: 女仆是否允许喝背包里的酒（true=会喝掉酿好的成品酒，false=不喝，防止成品酒被偷喝）";

    /**
     * 女仆是否允许喝酒。原版默认为 true（女仆会偷喝自己酿的酒）。
     */
    public boolean enable_drinking = false;

    private static MaidTavernConfig INSTANCE = new MaidTavernConfig();

    public static MaidTavernConfig get() {
        return INSTANCE;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                MaidTavernConfig loaded = GSON.fromJson(Files.readString(CONFIG_PATH), MaidTavernConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                }
            } catch (Exception e) {
                MaidTavern.LOGGER.warn("[MaidTavern] 配置文件解析失败，使用默认值: {}", e.toString());
            }
        }
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            MaidTavern.LOGGER.warn("[MaidTavern] 配置文件写入失败: {}", e.toString());
        }
    }
}
