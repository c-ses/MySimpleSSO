package com.cs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
// import org.springframework.data.redis.connection.RedisConnectionFactory;
// import org.springframework.data.redis.core.StringRedisTemplate;
// import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
// import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class Clien1BackEndApplication {

    public static void main(String[] args) {
        SpringApplication.run(Clien1BackEndApplication.class, args);
    }

    // @Bean
    // public RedisSerializer<Object> springSessionDefaultRedisSerializer(){
    //     return new GenericJackson2JsonRedisSerializer();
    // }
    //
    // @Bean
    // public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory redisConnectionFactor, RedisSerializer<Object> serializer){
    //     StringRedisTemplate template = new StringRedisTemplate(redisConnectionFactor);
    //     template.setDefaultSerializer(serializer);
    //     return template;
    // }

    @Bean
    public RestTemplate restTemplate(){
        return new RestTemplate();
    }

}
