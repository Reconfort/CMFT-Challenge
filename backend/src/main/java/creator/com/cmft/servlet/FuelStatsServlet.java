package creator.com.cmft.servlet;

import com.google.gson.Gson;
import creator.com.cmft.model.FuelStats;
import creator.com.cmft.services.CarService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.NoSuchElementException;

/**
 * Manual servlet for fuel stats endpoint.
 * Demonstrates manual query parameter parsing and explicit status code setting.
 */
@WebServlet("/servlet/fuel-stats")
public class FuelStatsServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(FuelStatsServlet.class);
    private CarService carService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        carService = CarService.getInstance();
        gson = ServletUtils.getGson();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        logger.info("GET request received: {}?{}", req.getRequestURI(), req.getQueryString());
        
        ServletUtils.setJsonResponseHeaders(resp);
        PrintWriter out = resp.getWriter();

        try {
            String carIdParam = req.getParameter("carId");
            
            if (carIdParam == null || carIdParam.trim().isEmpty()) {
                logger.warn("Missing carId parameter");
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "carId parameter is required");
                return;
            }

            Long carId;
            try {
                carId = Long.parseLong(carIdParam);
            } catch (NumberFormatException e) {
                logger.warn("Invalid carId format: {}", carIdParam);
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Invalid carId format. Must be a number");
                return;
            }

            logger.debug("Fetching fuel stats for carId: {}", carId);

            FuelStats stats = carService.getFuelStats(carId);

            logger.info("Fuel stats retrieved successfully for carId: {}", carId);

            resp.setStatus(HttpServletResponse.SC_OK);
            String responseJson = gson.toJson(stats);
            logger.debug("Response for carId {}: {}", carId, responseJson);
            out.print(responseJson);
            out.flush();

        } catch (IllegalArgumentException e) {
            logger.warn("Validation error: {}", e.getMessage());
            ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NoSuchElementException e) {
            logger.warn("Car not found: {}", e.getMessage());
            ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error processing GET request", e);
            ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                    "Internal server error");
        }
    }
}
