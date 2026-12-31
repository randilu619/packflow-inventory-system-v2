package com.wonder.framework.redis;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

/**
 * Spring Redis utility class
 */
@SuppressWarnings(value = { "unchecked", "rawtypes" })
@Component
public class RedisCache
{
    private static final Logger log = LoggerFactory.getLogger(RedisCache.class);

    @Autowired(required = false)
    public RedisTemplate redisTemplate;

    /**
     * Cache basic objects such as Integer, String, or entity classes
     */
    public <T> void set(final String key, final T value)
    {
        if (redisTemplate == null || value == null) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception ex) {
            log.warn("Redis SET failed for key '{}': {}", key, ex.getMessage());
        }
    }

    /**
     * Cache basic objects with expiration timeout and time unit
     */
    public void set(final String key, final Object value, final long timeout, final TimeUnit timeUnit)
    {
        if (redisTemplate == null || value == null) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
        } catch (Exception ex) {
            log.warn("Redis SET with unit failed for key '{}': {}", key, ex.getMessage());
        }
    }

    /**
     * Set cache value with TTL in minutes and graceful fallback
     */
    public void set(final String key, final Object value, final long ttlMinutes)
    {
        if (redisTemplate == null || value == null) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(key, value, ttlMinutes, TimeUnit.MINUTES);
        } catch (Exception ex) {
            log.warn("Redis SET failed for key '{}', continuing with MySQL as source of truth: {}", key, ex.getMessage());
        }
    }

    /**
     * Evict (delete) a cache entry with graceful fallback
     */
    public void evict(final String key)
    {
        if (redisTemplate == null || key == null) {
            return;
        }
        try {
            redisTemplate.delete(key);
        } catch (Exception ex) {
            log.warn("Redis EVICT failed for key '{}': {}", key, ex.getMessage());
        }
    }

    /**
     * Acquire a Redis atomic distributed lock (SETNX + TTL) for concurrent stock updates.
     * Returns a fallback token if Redis is unavailable so MySQL @Transactional continues safely.
     */
    public String acquireLock(final String lockKey, final long ttlSeconds)
    {
        String token = UUID.randomUUID().toString();
        if (redisTemplate == null) {
            return "FALLBACK_NO_REDIS_" + token;
        }
        try {
            Boolean acquired = redisTemplate.opsForValue()
                    .setIfAbsent(lockKey, token, Duration.ofSeconds(ttlSeconds));
            return Boolean.TRUE.equals(acquired) ? token : null;
        } catch (Exception ex) {
            log.warn("Redis LOCK failed for key '{}', falling back to MySQL transaction: {}", lockKey, ex.getMessage());
            return "FALLBACK_NO_REDIS_" + token;
        }
    }

    /**
     * Release the distributed lock only if the stored token matches
     */
    public void releaseLock(final String lockKey, final String token)
    {
        if (redisTemplate == null || token == null || token.startsWith("FALLBACK_NO_REDIS_")) {
            return;
        }
        try {
            Object currentVal = redisTemplate.opsForValue().get(lockKey);
            if (token.equals(currentVal)) {
                redisTemplate.delete(lockKey);
            }
        } catch (Exception ex) {
            log.warn("Redis UNLOCK failed for key '{}': {}", lockKey, ex.getMessage());
        }
    }

    /**
     * Set expiration time in seconds
     */
    public boolean expire(final String key, final long timeout)
    {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * Set expiration time with time unit
     */
    public boolean expire(final String key, final long timeout, final TimeUnit unit)
    {
        if (redisTemplate == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, unit));
        } catch (Exception ex) {
            log.warn("Redis EXPIRE failed for key '{}': {}", key, ex.getMessage());
            return false;
        }
    }

    /**
     * Retrieve cached object (returns null on failure to fall back to MySQL)
     */
    public Object get(final String key)
    {
        if (redisTemplate == null) {
            return null;
        }
        try {
            ValueOperations<String, Object> operation = redisTemplate.opsForValue();
            return operation.get(key);
        } catch (Exception ex) {
            log.warn("Redis GET failed for key '{}', falling back to MySQL: {}", key, ex.getMessage());
            return null;
        }
    }

    public <T> void setCacheObject(final String key, final T value)
    {
        set(key, value);
    }

    public <T> void setCacheObject(final String key, final T value, final Integer timeout, final TimeUnit timeUnit)
    {
        set(key, value, timeout, timeUnit);
    }

    public <T> T getCacheObject(final String key)
    {
        if (redisTemplate == null) {
            return null;
        }
        try {
            ValueOperations<String, T> operation = redisTemplate.opsForValue();
            return operation.get(key);
        } catch (Exception ex) {
            log.warn("Redis GET object failed for key '{}': {}", key, ex.getMessage());
            return null;
        }
    }

    public boolean delete(final String key)
    {
        if (redisTemplate == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.delete(key));
        } catch (Exception ex) {
            log.warn("Redis DELETE failed for key '{}': {}", key, ex.getMessage());
            return false;
        }
    }

    public void remove(String key) {
        if (exists(key)) {
            delete(key);
        }
    }

    public boolean exists(String key) {
        if (redisTemplate == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception ex) {
            log.warn("Redis EXISTS failed for key '{}': {}", key, ex.getMessage());
            return false;
        }
    }

    public long deleteObject(final Collection collection)
    {
        if (redisTemplate == null || collection == null) {
            return 0L;
        }
        try {
            Long deleted = redisTemplate.delete(collection);
            return deleted == null ? 0L : deleted;
        } catch (Exception ex) {
            log.warn("Redis DELETE collection failed: {}", ex.getMessage());
            return 0L;
        }
    }

    public long setList(final String key, final List<Object> dataList)
    {
        if (redisTemplate == null || dataList == null) {
            return 0L;
        }
        try {
            Long count = redisTemplate.opsForList().rightPushAll(key, dataList);
            return count == null ? 0L : count;
        } catch (Exception ex) {
            log.warn("Redis SET list failed for key '{}': {}", key, ex.getMessage());
            return 0L;
        }
    }

    public List<Object> getList(final String key)
    {
        if (redisTemplate == null) {
            return null;
        }
        try {
            return redisTemplate.opsForList().range(key, 0, -1);
        } catch (Exception ex) {
            log.warn("Redis GET list failed for key '{}': {}", key, ex.getMessage());
            return null;
        }
    }

    public long setSet(final String key, final Set<Object> dataSet)
    {
        if (redisTemplate == null || dataSet == null) {
            return 0L;
        }
        try {
            Long count = redisTemplate.opsForSet().add(key, dataSet);
            return count == null ? 0L : count;
        } catch (Exception ex) {
            log.warn("Redis SET set failed for key '{}': {}", key, ex.getMessage());
            return 0L;
        }
    }

    public Set<Object> getSet(final String key)
    {
        if (redisTemplate == null) {
            return null;
        }
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception ex) {
            log.warn("Redis GET set failed for key '{}': {}", key, ex.getMessage());
            return null;
        }
    }

    public SetOperations<Object, Object> getOpsForSet()
    {
        return redisTemplate == null ? null : redisTemplate.opsForSet();
    }

    public void setMap(final String key, final Map<String, Object> dataMap)
    {
        if (redisTemplate == null || dataMap == null) {
            return;
        }
        try {
            redisTemplate.opsForHash().putAll(key, dataMap);
        } catch (Exception ex) {
            log.warn("Redis SET map failed for key '{}': {}", key, ex.getMessage());
        }
    }

    public Map<String, Object> getMap(final String key)
    {
        if (redisTemplate == null) {
            return null;
        }
        try {
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception ex) {
            log.warn("Redis GET map failed for key '{}': {}", key, ex.getMessage());
            return null;
        }
    }

    public void setMapValue(final String key, final String hKey, final Object value)
    {
        if (redisTemplate == null) {
            return;
        }
        try {
            redisTemplate.opsForHash().put(key, hKey, value);
        } catch (Exception ex) {
            log.warn("Redis SET map value failed for key '{}': {}", key, ex.getMessage());
        }
    }

    public Object getMapValue(final String key, final String hKey)
    {
        if (redisTemplate == null) {
            return null;
        }
        try {
            HashOperations<String, String, Object> opsForHash = redisTemplate.opsForHash();
            return opsForHash.get(key, hKey);
        } catch (Exception ex) {
            log.warn("Redis GET map value failed for key '{}': {}", key, ex.getMessage());
            return null;
        }
    }

    public List<Object> getMultiMapValue(final String key, final Collection<Object> hKeys)
    {
        if (redisTemplate == null) {
            return null;
        }
        try {
            return redisTemplate.opsForHash().multiGet(key, hKeys);
        } catch (Exception ex) {
            log.warn("Redis GET multi map value failed for key '{}': {}", key, ex.getMessage());
            return null;
        }
    }

    public Boolean setLock(final String key, final String value, final Integer timeout, final TimeUnit timeUnit)
    {
        if (redisTemplate == null) {
            return Boolean.TRUE;
        }
        try {
            return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, timeUnit);
        } catch (Exception ex) {
            log.warn("Redis SETLOCK failed for key '{}': {}", key, ex.getMessage());
            return Boolean.TRUE;
        }
    }

    public List lGet(String key, long start, long end) {
        if (redisTemplate == null) {
            return null;
        }
        try {
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean lSet(String key, Object value) {
        if (redisTemplate == null) {
            return false;
        }
        try {
            redisTemplate.opsForList().rightPush(key, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Collection<String> keys(final String pattern)
    {
        if (redisTemplate == null) {
            return null;
        }
        try {
            return redisTemplate.keys(pattern);
        } catch (Exception ex) {
            log.warn("Redis KEYS failed for pattern '{}': {}", pattern, ex.getMessage());
            return null;
        }
    }
}