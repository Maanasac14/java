import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/*
 * Put GEMINI_API_KEY=your_key_here in config.properties (or set GEMINI_API_KEY env var).
 */
public class AIService {

    private static final String MODEL_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-4-hydrogen:generateContent";

    private static String getApiKey() {
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            Properties props = new Properties();
            props.load(fis);
            String key = props.getProperty("GEMINI_API_KEY");
            if (key != null && !key.trim().isEmpty()) {
                return key.trim();
            }
        } catch (Exception ignored) {
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        return envKey != null ? envKey.trim() : "";
    }

    public static String getAISolution(String error) {
        if (error == null || error.trim().isEmpty()) {
            return "Please paste a Java error first.";
        }

        String apiKey = getApiKey();
        if (apiKey.isEmpty()) {
            return "Offline Mode: GEMINI_API_KEY not found in config.properties or environment.";
        }

        try {
            URL url = new URL(MODEL_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("x-goog-api-key", apiKey);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setDoOutput(true);

            String prompt = "Explain fix for Java error: " + error + " in 4 simple lines for beginner";
            String escaped = prompt
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
            String jsonBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + escaped + "\"}]}]}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                ? conn.getInputStream()
                : conn.getErrorStream();

            StringBuilder response = new StringBuilder();
            if (stream != null) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                }
            }

            if (status >= 200 && status < 300) {
                String answer = extractText(response.toString());
                if (!answer.isEmpty()) {
                    return "AI Solution (Gemini):\n" + answer;
                }
            }
            return "Offline Mode: Could not get AI solution (HTTP " + status + ").";
        } catch (Exception e) {
            return "Offline Mode: Unable to connect to Gemini AI (" + e.getMessage() + ").";
        }
    }

    private static String extractText(String json) {
        int keyIndex = json.indexOf("\"text\"");
        if (keyIndex == -1) return "";
        int colon = json.indexOf(':', keyIndex);
        int start = json.indexOf('"', colon) + 1;
        StringBuilder out = new StringBuilder();
        boolean escaped = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                if (c == 'n') out.append('\n');
                else if (c == 't') out.append('\t');
                else out.append(c);
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                break;
            } else {
                out.append(c);
            }
        }
        return out.toString().trim();
    }
}
