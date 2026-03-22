package com.org.airagagent.ugc.config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

/**
 * 工程内存在多数据源，MyBatis 自动装配不会生效，需显式绑定 primary 数据源。
 */
@Configuration
@MapperScan(basePackages = "com.org.airagagent.ugc.mapper", sqlSessionFactoryRef = "ugcSqlSessionFactory")
public class UgcMybatisConfig {

    @Bean(name = "ugcSqlSessionFactory")
    public SqlSessionFactory ugcSqlSessionFactory(@Qualifier("primaryDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setMapperLocations(
                new PathMatchingResourcePatternResolver().getResources("classpath:mapper/**/*.xml"));
        factoryBean.setTypeAliasesPackage("com.org.airagagent.ugc.entity");
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setMapUnderscoreToCamelCase(true);
        factoryBean.setConfiguration(configuration);
        return factoryBean.getObject();
    }
}
