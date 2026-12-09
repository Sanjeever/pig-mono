package com.pig4cloud.pig.common.log.event;

import com.pig4cloud.pig.admin.api.dto.SysLogDTO;
import com.pig4cloud.pig.admin.api.service.AuditLogWriter;
import com.pig4cloud.pig.common.log.config.PigLogProperties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link SysLogListener} 请求参数过滤测试
 *
 * @author lengleng
 */
class SysLogListenerTests {

    /**
     * MultipartFile 参数必须在序列化前被剔除，且日志仍正常保存
     */
    @Test
    void filtersMultipartFileBeforeSerializingRequestParams() {
        AuditLogWriter auditLogWriter = mock(AuditLogWriter.class);
        when(auditLogWriter.saveLog(any(SysLogDTO.class))).thenReturn(Boolean.TRUE);

        PigLogProperties logProperties = new PigLogProperties();
        logProperties.setExcludeFields(List.of());
        SysLogListener listener = new SysLogListener(auditLogWriter, logProperties);
        listener.afterPropertiesSet();

        SysLogDTO sysLog = new SysLogDTO();
        sysLog.setBody(new Object[] { new ThrowingMultipartFile() });

        listener.saveSysLog(new SysLogEvent(sysLog));

        ArgumentCaptor<SysLogDTO> captor = ArgumentCaptor.forClass(SysLogDTO.class);
        verify(auditLogWriter).saveLog(captor.capture());
        assertThat(captor.getValue().getParams()).isEqualTo("[]");
        assertThat(captor.getValue().getBody()).isNull();
    }

}
