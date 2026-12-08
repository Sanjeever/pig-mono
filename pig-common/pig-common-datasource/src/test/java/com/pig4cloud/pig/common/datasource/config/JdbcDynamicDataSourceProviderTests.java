package com.pig4cloud.pig.common.datasource.config;

import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import org.jasypt.encryption.StringEncryptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link JdbcDynamicDataSourceProvider} 单元测试：验证 query-ds-enabled 开关的默认开启与显式关闭行为
 *
 * @author lengleng
 * @date 2026/7/6
 */
class JdbcDynamicDataSourceProviderTests {

	@Test
	void enablesJdbcTableLoadingByDefault() {
		DynamicDataSourceQueryProperties properties = new DynamicDataSourceQueryProperties();
		JdbcDynamicDataSourceProvider provider = newProvider(properties);

		assertThat(provider.isQueryDsEnabled()).isTrue();
	}

	@Test
	void skipsJdbcTableLoadingWhenDisabledExplicitly() {
		DynamicDataSourceQueryProperties properties = new DynamicDataSourceQueryProperties();
		properties.setQueryDsEnabled(false);

		JdbcDynamicDataSourceProvider provider = newProvider(properties);

		assertThat(provider.loadDataSources()).isEmpty();
		assertThat(provider.isQueryDsEnabled()).isFalse();
	}

	private static JdbcDynamicDataSourceProvider newProvider(DynamicDataSourceQueryProperties queryProperties) {
		StringEncryptor stringEncryptor = new StringEncryptor() {
			@Override
			public String encrypt(String message) {
				return message;
			}

			@Override
			public String decrypt(String encryptedMessage) {
				return encryptedMessage;
			}
		};
		return new JdbcDynamicDataSourceProvider(new DefaultDataSourceCreator(), stringEncryptor, new DataSourceProperties(),
				queryProperties);
	}

}
