package org.archfinance.advisor.adapter.out.memory;

import java.time.Duration;
import java.util.List;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

public final class RedisChatMemoryStore implements ChatMemoryStore {
    private static final RedisScript<Long> APPEND = RedisScript.of("""
            redis.call('RPUSH', KEYS[1], ARGV[1])
            redis.call('LTRIM', KEYS[1], -tonumber(ARGV[2]), -1)
            return redis.call('PEXPIRE', KEYS[1], ARGV[3])
            """, Long.class);
    private static final RedisScript<Long> REPLACE = RedisScript.of("""
            redis.call('DEL', KEYS[1])
            redis.call('RPUSH', KEYS[1], ARGV[1])
            return redis.call('PEXPIRE', KEYS[1], ARGV[2])
            """, Long.class);

    private final StringRedisTemplate redis;
    private final String ttlMillis;
    private final int maxTurns;

    public RedisChatMemoryStore(StringRedisTemplate redis, Duration ttl, int maxTurns) {
        if (ttl.toMillis() < 1 || maxTurns < 1) throw new IllegalArgumentException("Invalid memory settings");
        this.redis = redis;
        this.ttlMillis = Long.toString(ttl.toMillis());
        this.maxTurns = maxTurns;
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        var batches = redis.opsForList().range(key(memoryId), -maxTurns, -1);
        return batches == null ? List.of() : batches.stream()
                .flatMap(batch -> ChatMessageDeserializer.messagesFromJson(batch).stream()).toList();
    }

    public void append(Object memoryId, ChatMessage question, ChatMessage answer) {
        String pair = ChatMessageSerializer.messagesToJson(List.of(question, answer));
        redis.execute(APPEND, List.of(key(memoryId)), pair, Integer.toString(maxTurns), ttlMillis);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        int from = Math.max(0, messages.size() - maxTurns * 2);
        if (messages.isEmpty()) {
            deleteMessages(memoryId);
            return;
        }
        var recent = messages.subList(from, messages.size());
        redis.execute(REPLACE, List.of(key(memoryId)), ChatMessageSerializer.messagesToJson(recent), ttlMillis);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        redis.delete(key(memoryId));
    }

    private static String key(Object memoryId) {
        return "arch-finance:chat:" + memoryId;
    }
}
