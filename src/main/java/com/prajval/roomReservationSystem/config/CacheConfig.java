package com.prajval.roomReservationSystem.config;

import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.cache.RedisCache;
import java.time.Duration;
import org.springframework.boot.ApplicationRunner;
import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableCaching
@Slf4j
public class CacheConfig {


    @Bean
    public ApplicationRunner cacheStats(CacheManager cacheManager) {
        return args -> {
            RedisCache cache = (RedisCache) cacheManager.getCache("hotelInfo");

            log.info("Redis Cache Statistics: hits={}, misses={}",
                    cache.getStatistics().getHits(),
                    cache.getStatistics().getMisses());
        };
    }


    @Bean
    public CacheManager cacheManager(
            RedisConnectionFactory redisConnectionFactory) {

        var validator = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("com.prajval.roomReservationSystem.dto.")
                .build();

        GenericJackson2JsonRedisSerializer serializer =
                GenericJackson2JsonRedisSerializer.builder()
                        .defaultTyping(true)
                        .build();

        RedisCacheConfiguration redisCacheConfiguration =
                RedisCacheConfiguration.defaultCacheConfig()
                        .prefixCacheNameWith("room-reservation:")
                        .entryTtl(Duration.ofSeconds(60))
                        .enableTimeToIdle()
                        .disableCachingNullValues()
                        .serializeKeysWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(new StringRedisSerializer())
                        )
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(serializer)
                        );

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(redisCacheConfiguration)
                .enableStatistics()
                .build();
    }
}