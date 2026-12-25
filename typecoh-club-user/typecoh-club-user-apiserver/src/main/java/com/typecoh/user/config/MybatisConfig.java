package com.typecoh.user.config;

import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusProperties;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusPropertiesCustomizer;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.incrementer.DefaultIdentifierGenerator;
import com.baomidou.mybatisplus.core.injector.ISqlInjector;
import com.baomidou.mybatisplus.extension.MybatisMapWrapperFactory;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.typecoh.common.handler.DefaultMetaObjectHandler;
import com.typecoh.model.mybatis.injector.ExtSqlInjector;
import com.typecoh.user.handler.UserStatusEnumTypeHandler;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.type.TypeHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;
import java.util.Random;

/**
 * MyBatis-Plus 装配：分页 / 乐观锁 / 审计字段自动填充 / 枚举 TypeHandler
 *
 * @author Typecoh
 */
@Configuration
@EnableConfigurationProperties(MybatisPlusProperties.class)
@RequiredArgsConstructor
@MapperScan(
        basePackages = {"com.typecoh.user.infrastructure.persistence.mapper"},
        annotationClass = Mapper.class
)
public class MybatisConfig {

    private final DataSource dataSource;

    @Bean
    public DataSourceTransactionManager dataSourceTransactionManager() {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory(ISqlInjector iSqlInjector) throws Exception {
        MybatisSqlSessionFactoryBean mybatisSqlSessionFactoryBean = new MybatisSqlSessionFactoryBean();
        mybatisSqlSessionFactoryBean.setDataSource(dataSource);
        mybatisSqlSessionFactoryBean.setTypeHandlers(typeHandlers());
        mybatisSqlSessionFactoryBean.setGlobalConfig(globalConfig(iSqlInjector));
        mybatisSqlSessionFactoryBean.setConfiguration(mybatisConfiguration());
        mybatisSqlSessionFactoryBean.setMapperLocations(
                new PathMatchingResourcePatternResolver().getResources("classpath:mapper/**/*.xml"));
        return mybatisSqlSessionFactoryBean.getObject();
    }

    private TypeHandler<?>[] typeHandlers() {
        return new TypeHandler[]{
                new UserStatusEnumTypeHandler()
        };
    }

    private MybatisConfiguration mybatisConfiguration() {
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        // 分页插件
        mybatisPlusInterceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        // 乐观锁插件，配合 @Version 使用
        mybatisPlusInterceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        MybatisConfiguration mybatisConfiguration = new MybatisConfiguration();
        mybatisConfiguration.addInterceptor(mybatisPlusInterceptor);
        return mybatisConfiguration;
    }

    private GlobalConfig globalConfig(ISqlInjector iSqlInjector) {
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setMetaObjectHandler(new DefaultMetaObjectHandler());
        globalConfig.setSqlInjector(iSqlInjector);
        return globalConfig;
    }

    @Bean
    public ConfigurationCustomizer mybatisConfigurationCustomizer() {
        // 自动驼峰命名转换
        return configuration -> configuration.setObjectWrapperFactory(new MybatisMapWrapperFactory());
    }

    @Bean
    public MybatisPlusPropertiesCustomizer plusPropertiesCustomizer() {
        Random random = new Random();
        return plusProperties -> plusProperties.getGlobalConfig()
                .setIdentifierGenerator(new DefaultIdentifierGenerator(
                        random.nextInt(0, 31), random.nextInt(0, 31)));
    }

    @Bean
    public ISqlInjector iSqlInjector() {
        return new ExtSqlInjector();
    }
}
