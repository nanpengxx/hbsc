package com.ifacebox.web.common.manager;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.Collections;
import java.util.Set;

@Component
public class JedisManager {
    @Autowired
    private JedisPool jedisPool;

    public static final String ERROR_VALUE = "ERROR";
    /**
     * 获取Jedis资源
     * @return
     */
    public Jedis getJedis(int index){
        Jedis resource = jedisPool.getResource();
        resource.select(index);
        return resource;
    }
    /**
     * 释放Jedis连接
     */
    public void close(Jedis jedis){
        if(jedis!=null){
            jedis.close();
        }
    }

    public boolean setValue(String key,String value,int index) throws Exception {
        Jedis jedis = getJedis(index);
        try {
            jedis.set(key, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("异常!");
        } finally {
            close(jedis);
        }
    }

    /**
     * 设置生存时间：
     * EXPIRE  <key> <ttl>：用于将键key的生存时间设置为ttl秒
     * PEXPIRE <key> <ttl>：用于将键key的生存时间设置为ttl毫秒
     * @param key
     * @param value
     * @param time 过期时间(秒)
     * @param index
     * @return
     */
    public boolean expire(String key,String value,int index,int time) throws Exception {
        Jedis jedis = getJedis(index);
        try {
            jedis.set(key, value);
            jedis.expire(key, time);
            return true;
        } catch (Exception e) {
            throw new Exception("异常!");
        } finally {
            close(jedis);
        }
    }

    /**
     * 设置过期时间：
     * EXPIREAT  <key> <timestamp>：用于将键key的过期时间设置为timestamp所指定的秒数时间戳
     * PEXPIREAT <key> <timestamp>：用于将键key的过期时间设置为timestamp所指定的毫秒数时间戳
     * @param key
     * @param value
     * @param time 过期时间(秒)
     * @param index
     * @return
     */
    public boolean expireAt(String key,String value,int index,long time) throws Exception {
        Jedis jedis = getJedis(index);
        try {
            jedis.set(key, value);
            jedis.expireAt(key, time);
            return true;
        } catch (Exception e) {
            throw new Exception("异常!");
        } finally {
            close(jedis);
        }
    }

    public boolean exists(String key,int index) throws Exception {
        Jedis jedis = getJedis(index);
        try {
            return jedis.exists(key);
        } catch (Exception e) {
            throw new Exception("异常!");
        } finally {
            close(jedis);
        }
    }

    public Boolean delKey(String key,int index) throws Exception {
        Jedis jedis = getJedis(index);
        try {
            jedis.del(key);
        } catch (Exception e) {
            throw new Exception("异常!");
        } finally {
            close(jedis);
        }
        return true;
    }

    /**
     * 取值
     * @param key
     * @param index
     * @return
     */
    public String getValue(String key, int index) throws Exception {
        Jedis jedis = getJedis(index);
        try {
            return jedis.get(key);
        } catch (Exception e) {
            throw new Exception("异常!");
        } finally {
            close(jedis);
        }
    }

    /**
     * 遍历库,返回Map集合
     * @param index 库序号
     */
    public Set<String> getAllKey(int index) throws Exception {
        Jedis jedis= getJedis(index);
        try {
            return jedis.keys("*");
        } catch (Exception e) {
            throw new Exception("异常!");
        }finally{
            close(jedis);
        }
    }

    /**
     * 累加
     * @param key
     * @param index
     * @return
     */
    public Long SeqGenerator(String key, int index) throws Exception {
        Jedis jedis = getJedis(index);
        try {
            return jedis.incr(key);
        } catch (Exception e) {
            throw new Exception("异常!");
        } finally {
            close(jedis);
        }
    }

    public boolean tryGetDistributedLock(int index, String lockKey, String requestId, int expireTime) {
        Jedis jedis = getJedis(index);
        try {
            Long result = jedis.setnx(lockKey, requestId);
            if (result==1) {
                jedis.expire(lockKey, expireTime);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            close(jedis);
        }
    }

    public boolean releaseDistributedLock(int index, String lockKey, String requestId) {
        Long RELEASE_SUCCESS = 1L;
        Jedis jedis = null;
        try {
            jedis = getJedis(index);
            String script = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";
            Object result = jedis.eval(script, Collections.singletonList(lockKey), Collections.singletonList(requestId));
            if (RELEASE_SUCCESS.equals(result)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            close(jedis);
        }
    }
}
