package com.pig4cloud.pig.daemon.quartz.config;

import org.junit.jupiter.api.Test;
import org.quartz.impl.jdbcjobstore.StdRowLockSemaphore;
import org.quartz.impl.jdbcjobstore.Util;

import java.sql.Connection;
import java.sql.SQLException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LowercaseQuartzJobStoreTests {

    @Test
    void lowercasesLockSqlAndPreservesSchedulerName() throws SQLException {
        Connection connection = mock(Connection.class);
        Connection quartzConnection = new LowercaseQuartzJobStore().getAttributeRestoringConnection(connection);
        String sql = Util.rtp(StdRowLockSemaphore.SELECT_FOR_LOCK, "qrtz_", "'Cluster''ed$Scheduler'");

        quartzConnection.prepareStatement(sql);

        verify(connection).prepareStatement(
                "select * from qrtz_locks where sched_name = 'Cluster''ed$Scheduler' and lock_name = ? for update");
    }

}
