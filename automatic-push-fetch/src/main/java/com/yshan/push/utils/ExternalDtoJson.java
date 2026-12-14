package com.yshan.push.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Feign 的 data 往往是 Map。默认 Gson 会按普通对象反射 java.time.LocalDateTime 的内部字段，JDK 16+ 会拒绝。
 */
public final class ExternalDtoJson {

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    private ExternalDtoJson() {
    }

    public static <T> T convert(Object data, Class<T> type) {
        if (data == null) {
            return null;
        }
        return GSON.fromJson(GSON.toJson(data), type);
    }

    private static final class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                out.value(value.toString());
            }
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            JsonToken token = in.peek();
            if (token == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            if (token == JsonToken.STRING) {
                String text = in.nextString();
                if (text == null || text.trim().isEmpty()) {
                    return null;
                }
                try {
                    return LocalDateTime.parse(text.trim());
                } catch (Exception ignored) {
                    return null;
                }
            }
            if (token == JsonToken.NUMBER) {
                long epoch = in.nextLong();
                long millis = Math.abs(epoch) < 100000000000L ? epoch * 1000L : epoch;
                return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
            }
            in.skipValue();
            return null;
        }
    }
}
