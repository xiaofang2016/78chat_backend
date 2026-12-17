package com.bx.implatform.contant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UedCsRepliesTest {

    @Test
    void promptChipsUseFixedAnswers() {
        assertEquals(UedCsReplies.WEBSITE, UedCsReplies.reply("UED的官网是什么？"));
        assertEquals(UedCsReplies.DOWNLOAD, UedCsReplies.reply("下载球迷说链接"));
        assertEquals(UedCsReplies.LOCKED, UedCsReplies.reply("账号被锁，怎么办"));
    }

    @Test
    void otherTextGetsTheFallback() {
        assertEquals(UedCsReplies.FALLBACK, UedCsReplies.reply("你好"));
        assertNull(UedCsReplies.reply("  "));
    }

    @Test
    void searchIds() {
        assertEquals(OfficialCsNames.UED_SERVICE_ID, OfficialCsNames.uedDeskIdForSearch("260"));
        assertEquals(OfficialCsNames.UED_SERVICE_ID, OfficialCsNames.uedDeskIdForSearch("400260"));
        assertEquals(OfficialCsNames.UED_ACTIVITY_ID, OfficialCsNames.uedDeskIdForSearch("400426"));
        assertNull(OfficialCsNames.uedDeskIdForSearch("426"));
        assertEquals("260", OfficialCsNames.uedPublicUserName(OfficialCsNames.UED_SERVICE_ID));
        assertTrue(OfficialCsNames.ownsUedDesk(OfficialCsNames.UED_SERVICE_ID, "260"));
        assertTrue(OfficialCsNames.ownsUedDesk(OfficialCsNames.UED_SERVICE_ID, "400260"));
        assertFalse(OfficialCsNames.ownsUedDesk(OfficialCsNames.UED_SERVICE_ID, "18631382609"));
    }
}
