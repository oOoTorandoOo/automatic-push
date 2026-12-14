package com.yshan.push.utils;

import com.yshan.push.assets.vo.MediaRefVO;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class HtmlUtils {

    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"']+");
    private static final int TITLE_LENGTH = 80;

    public static boolean imageUrl(String url) {
        if (url == null) {
            return false;
        }
        String value = url.toLowerCase(Locale.ROOT);
        return value.matches(".*\\.(jpg|jpeg|png|gif|webp)(\\?.*)?$") || value.contains("pbs.twimg.com/media");
    }

    public static String trimUrl(String url) {
        String value = PushUtils.trimToNull(url);
        if (value == null) {
            return null;
        }
        while (value.endsWith(".") || value.endsWith(",") || value.endsWith(")") || value.endsWith("]")
                || value.endsWith(";")) {
            value = value.substring(0, value.length() - 1);
        }
        return value.isEmpty() ? null : value;
    }

    public static boolean videoUrl(String url) {
        if (url == null) {
            return false;
        }
        String value = url.toLowerCase(Locale.ROOT);
        return value.matches(".*\\.(mp4|m3u8|webm|mov)(\\?.*)?$") || value.contains("video.twimg.com");
    }

    public static String toHtml(String article, List<MediaRefVO> media) {
        StringBuilder html = new StringBuilder();
        html.append(paragraphs(article));
        if (media == null) {
            return html.toString();
        }
        for (MediaRefVO item : media) {
            if ("image".equals(item.getKind())) {
                html.append("<p><img src=\"").append(escapeHtml(item.getSrc())).append("\"/></p>");
                continue;
            }
            if ("video".equals(item.getKind())) {
                html.append("<p><video controls src=\"").append(escapeHtml(item.getSrc())).append("\"");
                if (item.getPoster() != null) {
                    html.append(" poster=\"").append(escapeHtml(item.getPoster())).append("\"");
                }
                html.append("></video></p>");
                continue;
            }
            html.append("<p><a href=\"").append(escapeHtml(item.getSrc())).append("\" target=\"_blank\">")
                    .append(escapeHtml(item.getSrc())).append("</a></p>");
        }
        return html.toString();
    }

    /**
     * 按换行拆成段落。已经带段落或换行标签的正文保持原样。
     */
    public static String paragraphs(String article) {
        if (article == null || article.isEmpty()) {
            return "";
        }
        if (article.contains("<p>") || article.contains("<p ") || article.contains("<br")) {
            return article;
        }
        String[] lines = article.split("\\r?\\n+");
        StringBuilder html = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            String value = lines[i].trim();
            if (value.isEmpty()) {
                continue;
            }
            html.append("<p>").append(escapeHtml(value)).append("</p>");
        }
        return html.toString();
    }

    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static String title(String text) {
        String oneLine = text.replaceAll("\\s+", " ").trim();
        if (oneLine.length() <= TITLE_LENGTH) {
            return oneLine;
        }
        return oneLine.substring(0, TITLE_LENGTH) + "…";
    }

    /**
     * 去掉正文里的链接，只保留可读文字。字数判断和翻译都用这段纯文本。
     */
    public static String plainText(String fullText) {
        String text = URL_PATTERN.matcher(fullText).replaceAll(" ");
        text = text.replace('\u00A0', ' ');
        text = text.replaceAll("[ \\t]+", " ");
        text = text.replaceAll(" *\\n *", "\n");
        return text.trim();
    }

}
