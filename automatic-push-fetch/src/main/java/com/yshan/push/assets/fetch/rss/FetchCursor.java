package com.yshan.push.assets.fetch.rss;

import lombok.Getter;

/**
 * 内容源增量游标。库里按 ETag 与 Last-Modified 拼成一条，长度不超过字段上限。
 */
@Getter
public class FetchCursor {

    static final int MAX_LENGTH = 256;
    private static final char SEPARATOR = '\u001f';

    private final String etag;

    private final String lastModified;

    public FetchCursor(String etag, String lastModified) {
        this.etag = blankToNull(etag);
        this.lastModified = blankToNull(lastModified);
    }

    public static FetchCursor parse(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return new FetchCursor(null, null);
        }
        String value = raw.trim();
        int split = value.indexOf(SEPARATOR);
        if (split >= 0) {
            return new FetchCursor(stripPrefix(value.substring(0, split), "E:"), stripPrefix(value.substring(split + 1), "M:"));
        }
        if (value.startsWith("E:")) {
            return new FetchCursor(value.substring(2), null);
        }
        if (value.startsWith("M:")) {
            return new FetchCursor(null, value.substring(2));
        }
        if (value.startsWith("\"") || value.startsWith("W/")) {
            return new FetchCursor(value, null);
        }
        return new FetchCursor(null, value);
    }

    public String format() {
        String etagPart = etag == null ? "" : "E:" + etag;
        String modifiedPart = lastModified == null ? "" : "M:" + lastModified;
        String joined;
        if (etagPart.isEmpty()) {
            joined = modifiedPart;
        }
        else if (modifiedPart.isEmpty()) {
            joined = etagPart;
        }
        else {
            joined = etagPart + SEPARATOR + modifiedPart;
        }
        if (joined.length() <= MAX_LENGTH) {
            return joined;
        }
        if (!etagPart.isEmpty() && etagPart.length() <= MAX_LENGTH) {
            return etagPart;
        }
        if (!modifiedPart.isEmpty() && modifiedPart.length() <= MAX_LENGTH) {
            return modifiedPart;
        }
        return joined.substring(0, MAX_LENGTH);
    }

    public FetchCursor merge(String responseEtag, String responseLastModified) {
        String nextEtag = blankToNull(responseEtag);
        String nextModified = blankToNull(responseLastModified);
        return new FetchCursor(nextEtag != null ? nextEtag : etag, nextModified != null ? nextModified : lastModified);
    }

    private static String stripPrefix(String value, String prefix) {
        if (value != null && value.startsWith(prefix)) {
            return value.substring(prefix.length());
        }
        return value;
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
