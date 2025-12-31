package creator.com.cmft.servlet;

import com.google.gson.Gson;
import creator.com.cmft.api.AddFuelRequest;
import creator.com.cmft.model.FuelEntry;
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

@WebServlet(urlPatterns = {"/api/cars/*"})
public class FuelServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(FuelServlet.class);
    private CarService carService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        carService = CarService.getInstance();
        gson = ServletUtils.getGson();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        logger.info("POST request received: {}", req.getRequestURI());
        ServletUtils.setJsonResponseHeaders(resp);
        PrintWriter out = resp.getWriter();

        try {
            String requestURI = req.getRequestURI();
            
            if (!requestURI.endsWith("/fuel")) {
                logger.warn("Invalid endpoint: {}", requestURI);
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_NOT_FOUND, 
                        "Endpoint not found");
                return;
            }
            
            Long carId = ServletUtils.extractCarIdFromPath(requestURI);
            if (carId == null) {
                logger.warn("Invalid car ID in URL: {}", requestURI);
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Invalid car ID in URL");
                return;
            }

            String requestBody = ServletUtils.readRequestBody(req);
            if (requestBody == null || requestBody.trim().isEmpty()) {
                logger.warn("Empty request body for carId: {}", carId);
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Request body is required");
                return;
            }

            logger.debug("Request body for carId {}: {}", carId, requestBody);

            AddFuelRequest request;
            try {
                request = gson.fromJson(requestBody, AddFuelRequest.class);
            } catch (Exception e) {
                logger.error("JSON parsing error for carId {}: {}", carId, e.getMessage());
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Invalid JSON format");
                return;
            }

            if (request == null) {
                logger.warn("Null request DTO for carId: {}", carId);
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Invalid request data");
                return;
            }

            try {
                request.validate();
            } catch (IllegalArgumentException e) {
                logger.warn("DTO validation error for carId {}: {}", carId, e.getMessage());
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                return;
            }

            FuelEntry entry = carService.addFuelEntry(
                    carId, 
                    request.getLiters(), 
                    request.getPrice(), 
                    request.getOdometer()
            );

            logger.info("Fuel entry added successfully for carId: {}", carId);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            String responseJson = gson.toJson(entry);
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
            logger.error("Unexpected error processing POST request", e);
            ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                    "Internal server error");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        logger.info("GET request received: {}", req.getRequestURI());
        ServletUtils.setJsonResponseHeaders(resp);
        PrintWriter out = resp.getWriter();

        try {
            String requestURI = req.getRequestURI();
            
            if (!requestURI.endsWith("/fuel/stats")) {
                logger.warn("Invalid endpoint: {}", requestURI);
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_NOT_FOUND, 
                        "Endpoint not found");
                return;
            }
            
            Long carId = ServletUtils.extractCarIdFromPath(requestURI);
            if (carId == null) {
                logger.warn("Invalid car ID in URL: {}", requestURI);
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Invalid car ID in URL");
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
