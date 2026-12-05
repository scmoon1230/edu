package com.yesys.user;

import java.util.Locale;
import org.apache.ibatis.session.SqlSession;

/** Called inside the attachment service's database-wide ID lock and save transaction. */
final class UserIds {
    private UserIds() {}

    static String next(SqlSession session) {
        Number maximum = session.selectOne("com.yesys.user.UserMapper.selectMaxUserNumber");
        long next = maximum.longValue() + 1;
        if (next > 9999999) throw new IllegalArgumentException("교사 ID 발급 범위(u0000001~u9999999)를 초과했습니다.");
        return String.format(Locale.ROOT, "u%07d", next);
    }
}