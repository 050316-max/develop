package com.campus.lab.qa;

import com.campus.lab.config.Cfg;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 可选的大模型问答（OpenAI 兼容的 /chat/completions 接口）。
 *
 * <p>未配置 {@code lab.llm.url} / {@code lab.llm.key} 时，本类不参与，
 * 系统自动使用本地检索式问答；配置后即为「检索 + 生成」的 RAG 流程，
 * 大模型只负责把检索到的资料组织成自然语言，降低幻觉。</p>
 *
 * <p>刻意不引入 HTTP/JSON 第三方库：JDK 自带的 HttpClient 足够，
 * 响应只取 choices[0].message.content，用正则提取后反转义。</p>
 */
public final class LlmClient {

    private static final Pattern CONTENT = Pattern.compile("\"content\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    private LlmClient() {
    }

    public static boolean enabled() {
        return Cfg.llmEnabled();
    }

    /**
     * 让大模型基于检索到的资料回答。
     *
     * @return 回答文本；不可用或调用失败时返回 null（调用方回退到本地答案）
     */
    public static String chat(String question, String context) {
        if (!enabled()) {
            return null;
        }
        try {
            String system = "你是校园实验设备管理平台的知识助手。只根据下面提供的资料回答，"
                    + "资料没有覆盖的内容要明确说明，不要编造规则、金额或时间。回答用简洁的中文，不超过 200 字。\n\n"
                    + "【资料】\n" + context;
            String body = "{\"model\":" + quote(Cfg.llmModel())
                    + ",\"temperature\":0.2,\"max_tokens\":600"
                    + ",\"messages\":[{\"role\":\"system\",\"content\":" + quote(system) + "}"
                    + ",{\"role\":\"user\",\"content\":" + quote(question) + "}]}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(Cfg.llmUrl()))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + Cfg.llmKey())
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                return null;
            }
            Matcher m = CONTENT.matcher(resp.body());
            if (!m.find()) {
                return null;
            }
            String text = unescape(m.group(1)).trim();
            return text.isEmpty() ? null : text;
        } catch (Exception e) {
            // 网络/配额/格式问题一律降级到本地答案，不影响主流程
            return null;
        }
    }

    private static String quote(String s) {
        return com.campus.lab.common.Json.quote(s);
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) {
                sb.append(c);
                continue;
            }
            char n = s.charAt(++i);
            switch (n) {
                case 'n' -> sb.append('\n');
                case 'r' -> sb.append('\r');
                case 't' -> sb.append('\t');
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case '"' -> sb.append('"');
                case '\\' -> sb.append('\\');
                case '/' -> sb.append('/');
                case 'u' -> {
                    if (i + 4 < s.length()) {
                        try {
                            sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                            i += 4;
                        } catch (NumberFormatException e) {
                            sb.append(n);
                        }
                    }
                }
                default -> sb.append(n);
            }
        }
        return sb.toString();
    }
}
