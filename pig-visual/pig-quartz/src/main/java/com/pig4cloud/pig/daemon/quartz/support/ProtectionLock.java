package com.pig4cloud.pig.daemon.quartz.support;

import lombok.Getter;

@Getter
public final class ProtectionLock {

    private final String lockKey;

    private final String token;

    private final boolean acquired;

    private final boolean releasable;

    /**
     * 创建一个锁句柄。
     * @param lockKey Redis 锁键，防护关闭时允许为空
     * @param token 当前线程持有的锁值，防护关闭时允许为空
     * @param acquired 是否已成功获取锁
     * @param releasable 当前锁是否需要在结束时释放
     */
    public ProtectionLock(String lockKey, String token, boolean acquired, boolean releasable) {
        this.lockKey = lockKey;
        this.token = token;
        this.acquired = acquired;
        this.releasable = releasable;
    }

    /**
     * 创建一个“防护关闭”场景下的空锁句柄。
     * @return 视为已获取且无需释放的空锁句柄
     */
    public static ProtectionLock disabled() {
        return new ProtectionLock(null, null, true, false);
    }

}
