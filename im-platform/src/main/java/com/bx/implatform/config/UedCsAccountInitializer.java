package com.bx.implatform.config;

import com.bx.implatform.contant.OfficialCsNames;
import com.bx.implatform.entity.User;
import com.bx.implatform.enums.UserStatus;
import com.bx.implatform.enums.UserType;
import com.bx.implatform.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

/**
 * 球迷说查找用户用的两个 UED 账号。已有同号真人时不覆盖。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UedCsAccountInitializer implements ApplicationRunner {

    private static final String PASSWORD = "bot_disabled_login";

    private final UserMapper userMapper;

    @Override
    public void run(ApplicationArguments args) {
        ensure(OfficialCsNames.UED_SERVICE_ID, "260", OfficialCsNames.UED_SERVICE_NAME,
            OfficialCsNames.UED_SERVICE_SIGNATURE, "ued-400260.jpg", "u400260");
        ensure(OfficialCsNames.UED_ACTIVITY_ID, "400426", OfficialCsNames.UED_ACTIVITY_NAME,
            OfficialCsNames.UED_ACTIVITY_SIGNATURE, "ued-400426.jpg", "u400426");
    }

    private void ensure(long id, String userName, String nickName, String signature, String avatarFile, String slug) {
        String avatar = OfficialCsNames.UED_AVATAR_BASE + avatarFile;
        User existing = userMapper.selectById(id);
        if (existing == null) {
            User user = new User();
            user.setId(id);
            user.setUserName(userName);
            user.setNickName(nickName);
            user.setSignature(signature);
            user.setHeadImage(avatar);
            user.setHeadImageThumb(avatar);
            user.setPassword(PASSWORD);
            user.setSex(0);
            user.setType(UserType.NORMAL.getValue());
            user.setStatus(UserStatus.NORMAL.getValue());
            user.setIsBanned(false);
            user.setTalkEnabled(true);
            user.setTalkSlug(slug);
            user.setMerchantNo(OfficialCsNames.SPORT_MERCHANT);
            try {
                userMapper.insert(user);
                log.info("[ued-cs] created id={} name={}", id, nickName);
            } catch (DuplicateKeyException ex) {
                log.warn("[ued-cs] skip id={} because user name is taken", id);
            }
            return;
        }
        if (!OfficialCsNames.ownsUedDesk(id, existing.getUserName())) {
            log.warn("[ued-cs] skip id={} owned by userName={}", id, existing.getUserName());
            return;
        }
        existing.setUserName(userName);
        existing.setNickName(nickName);
        existing.setSignature(signature);
        existing.setHeadImage(avatar);
        existing.setHeadImageThumb(avatar);
        existing.setStatus(UserStatus.NORMAL.getValue());
        existing.setIsBanned(false);
        if (existing.getTalkSlug() == null || existing.getTalkSlug().isBlank()) {
            existing.setTalkSlug(slug);
        }
        existing.setTalkEnabled(true);
        try {
            userMapper.updateById(existing);
        } catch (DuplicateKeyException ex) {
            log.warn("[ued-cs] skip rename id={} because user name {} is taken", id, userName);
        }
    }
}
