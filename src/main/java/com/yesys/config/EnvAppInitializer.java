package com.yesys.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.yesys.code.CodeCache;
import com.yesys.prprt.PrprtCache;
import com.yesys.user.UserCache;

/**
 * 웹서비스 시작 후 Spring MVC 컨테이너가 완전히 기동된 시점에 기초 정보(코드, 사용자)를 1회 읽어와 메모리에 저장
 */
@Component
public class EnvAppInitializer {
    private static final Logger logger = LogManager.getLogger(EnvAppInitializer.class);

    private boolean initialized = false;

    @EventListener(ContextRefreshedEvent.class)
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // Root Context(부모 컨테이너) 구동 완료 시점에만 1회 실행
        if (event.getApplicationContext().getParent() == null && !initialized) {
            logger.info("=== [EnvAppInitializer] Spring MVC 구동 완료: 기초 정보(코드, 사용자, 환경설정) 로딩 ===");
            try {
                CodeCache.refresh();
                UserCache.refresh();
                PrprtCache.refresh();
                logger.info("=== [EnvAppInitializer] 코드그룹 로딩 ({}건) ===", CodeCache.getCodeGrpList().size());
                logger.info("=== [EnvAppInitializer] 코드   로딩 ({}건) ===", CodeCache.getCodeList().size());
                logger.info("=== [EnvAppInitializer] 사용자  로딩 ({}건) ===", UserCache.getUserList().size());
                logger.info("=== [EnvAppInitializer] 환경설정 로딩 ({}건) ===", PrprtCache.getPrprtList().size());
                initialized = true;
            } catch (Exception e) {
                logger.error("=== [EnvAppInitializer] 기초 정보 로딩 실패 ===", e);
            }
        }
    }
}
