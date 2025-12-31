package creator.com.cmft.servlet;

import com.google.gson.Gson;
import creator.com.cmft.model.FuelStats;
import creator.com.cmft.services.CarService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Manual servlet implementation demonstrating HTTP request lifecycle.
 * This servlet manually parses query parameters and explicitly sets
 * Content-Type and status codes.
 */

@WebServlet("/servlet/fuel-stats")
public class FuelStatsServlet extends HttpServlet {
    private CarService carService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        carService = CarService.getInstance();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        try {
            String carIdParam = req.getParameter("carId");
            if (carIdParam == null || carIdParam.trim().isEmpty()) {
                // Explicitly set 400 Bad Request status
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\": \"Missing carId parameter\"}");
                out.flush();
                return;
            }

            // Parse the carId
            Long carId;
            try {
                carId = Long.parseLong(carIdParam);
            } catch (NumberFormatException e) {
                // Explicitly set 400 Bad Request status
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\": \"Invalid carId format\"}");
                out.flush();
                return;
            }

            // Fetch fuel statistics using shared service layer
            FuelStats stats = carService.getFuelStats(carId);

            if (stats == null) {
                // Explicitly set 404 Not Found status
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"Car not found\"}");
                out.flush();
                return;
            }

            // Explicitly set 200 OK status
            resp.setStatus(HttpServletResponse.SC_OK);

            // Convert to JSON and send response
            out.print(gson.toJson(stats));
            out.flush();
        } catch (Exception e) {
            // Explicitly set 500 Internal Server Error status
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"Internal server error: " + e.getMessage() + "\"}");
            out.flush();
        }
    }
}