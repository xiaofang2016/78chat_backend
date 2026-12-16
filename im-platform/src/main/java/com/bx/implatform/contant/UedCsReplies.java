package com.bx.implatform.contant;

/**
 * UED 客服和活动运营专员的固定回答。客服页底部三条提示点下去走这里，不另编网址。
 */
public final class UedCsReplies {

    public static final String WEBSITE = "UED 官方永久域名是 ut88.me。";

    public static final String DOWNLOAD = "球迷说 APP 下载地址：https://qiumishuo.cc";

    public static final String LOCKED = "账号被锁时，请在这个对话里把账号发过来，客服核对后处理。"
        + "UED 不会通过电话、短信索要账号密码和验证码，也不会通过支付宝或微信私聊要求修改提款方式。";

    public static final String FALLBACK = "可以点下面的问题，或直接说您要办的事。官方永久域名：ut88.me";

    public static final String WELCOME_SERVICE = "您好，这里是 UED 官方客服，请问有什么需要帮助吗？\n官方永久域名：ut88.me";

    public static final String WELCOME_ACTIVITY = "您好，这里是 UED 活动运营专员。上班时间 10:00-19:00 (周六日休息)。\n官方永久域名：ut88.me";

    private UedCsReplies() {
    }

    public static String welcome(Long botId) {
        if (OfficialCsNames.isUedService(botId)) {
            return WELCOME_SERVICE;
        }
        if (botId != null && botId == OfficialCsNames.UED_ACTIVITY_ID) {
            return WELCOME_ACTIVITY;
        }
        return null;
    }

    /**
     * 三条提示和意思相同的说法走固定回答。别的话给一句引导，不编域名。
     *
     * @param text 用户发出的文字
     * @return 回复，空白问题时为空
     */
    public static String reply(String text) {
        String normalized = normalize(text);
        if (normalized.isEmpty()) {
            return null;
        }
        if (normalized.contains("被锁") || normalized.contains("锁定")) {
            return LOCKED;
        }
        if (normalized.contains("下载") && normalized.contains("球迷说")) {
            return DOWNLOAD;
        }
        if (normalized.contains("官网")) {
            return WEBSITE;
        }
        return FALLBACK;
    }

    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return text.trim()
            .replace("？", "")
            .replace("?", "")
            .replace("！", "")
            .replace("!", "")
            .replace("。", "")
            .replace("，", "")
            .replace(",", "")
            .replace(" ", "");
    }
}
