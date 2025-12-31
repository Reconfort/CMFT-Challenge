package creator.com.cmft.servlet;

import com.google.gson.Gson;
import creator.com.cmft.api.ErrorResponse;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Common servlet utilities.
 */
public class ServletUtils {
    private static final Gson gson = new Gson();

    public static String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    public static void sendErrorResponse(HttpServletResponse resp, int statusCode, String errorMessage) 
            throws IOException {
        resp.setStatus(statusCode);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();
        ErrorResponse errorResponse = new ErrorResponse(errorMessage, statusCode);
        out.print(gson.toJson(errorResponse));
        out.flush();
    }

    public static void setJsonResponseHeaders(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
    }

    public static Long extractCarIdFromPath(String requestURI) {
        try {
            String[] pathParts = requestURI.split("/");
            
            for (int i = 0; i < pathParts.length; i++) {
                if ("cars".equals(pathParts[i]) && i + 1 < pathParts.length) {
                    return Long.parseLong(pathParts[i + 1]);
                }
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }

    public static Gson getGson() {
        return gson;
    }
}
